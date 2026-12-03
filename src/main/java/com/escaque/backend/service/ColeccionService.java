package com.escaque.backend.service;

import com.escaque.backend.dto.ColeccionDto;
import com.escaque.backend.dto.ColeccionRequest;
import com.escaque.backend.dto.FiltroColecciones;
import com.escaque.backend.dto.ImportacionRequest;
import com.escaque.backend.dto.PaginaDto;
import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.NivelPreferido;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.exception.DatoNoValidoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.exception.SinPermisoException;
import com.escaque.backend.repository.ColeccionPuzzleRepository;
import com.escaque.backend.repository.ColeccionRepository;
import com.escaque.backend.repository.IntentoRepository;
import com.escaque.backend.repository.PuzzleRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class ColeccionService {

    private final ColeccionRepository coleccionRepository;
    private final ColeccionPuzzleRepository coleccionPuzzleRepository;
    private final IntentoRepository intentoRepository;
    private final PuzzleRepository puzzleRepository;
    private final UsuarioService usuarioService;

    public ColeccionService(ColeccionRepository coleccionRepository,
                            ColeccionPuzzleRepository coleccionPuzzleRepository,
                            IntentoRepository intentoRepository, PuzzleRepository puzzleRepository,
                            UsuarioService usuarioService) {
        this.coleccionRepository = coleccionRepository;
        this.coleccionPuzzleRepository = coleccionPuzzleRepository;
        this.intentoRepository = intentoRepository;
        this.puzzleRepository = puzzleRepository;
        this.usuarioService = usuarioService;
    }

    public PaginaDto<ColeccionDto> buscarPublicas(FiltroColecciones filtro, int pagina, int tamano, Long usuarioId) {
        if (filtro.minPuzzles() > filtro.maxPuzzles()) {
            throw new DatoNoValidoException("El mínimo de puzzles no puede ser mayor que el máximo");
        }
        Sort orden = switch (filtro.orden()) {
            case "recomendadas" -> Sort.by("id");
            case "nombre" -> Sort.by("nombre");
            case "recientes" -> Sort.by(Sort.Direction.DESC, "creadaEn");
            default -> throw new DatoNoValidoException("El orden tiene que ser recomendadas, nombre o recientes");
        };
        NivelPreferido dificultad = filtro.dificultad();
        int ratingMin = dificultad == null ? 0 : dificultad.getRatingMin();
        int ratingMax = dificultad == null ? Integer.MAX_VALUE : dificultad.getRatingMax();
        String texto = filtro.texto() == null ? "" : filtro.texto().trim();
        String tema = filtro.tema() == null ? "" : filtro.tema();
        return PaginaDto.de(coleccionRepository
                .buscarPublicas(texto, tema, ratingMin, ratingMax, filtro.minPuzzles(), filtro.maxPuzzles(), PageRequest.of(pagina, tamano, orden))
                .map(c -> aDto(c, usuarioId)));
    }

    public PaginaDto<ColeccionDto> buscarMias(Boolean importadas, int pagina, int tamano, Long usuarioId) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "actualizadaEn"));
        var resultado = importadas == null
                ? coleccionRepository.findByAutorId(usuarioId, pageable)
                : coleccionRepository.findByAutorIdAndImportada(usuarioId, importadas, pageable);
        return PaginaDto.de(resultado.map(c -> aDto(c, usuarioId)));
    }

    public ColeccionDto obtener(Long id, Long usuarioId) {
        return aDto(buscarVisible(id, usuarioId), usuarioId);
    }

    @Transactional
    public ColeccionDto crear(ColeccionRequest datos, Long usuarioId) {
        Usuario autor = usuarioService.buscar(usuarioId);
        Coleccion coleccion = new Coleccion(datos.nombre().trim(), datos.descripcion(), datos.publica(), autor);
        coleccion.setImagenUrl(vacioANull(datos.imagenUrl()));
        coleccionRepository.save(coleccion);
        return aDto(coleccion, usuarioId);
    }

    @Transactional
    public ColeccionDto actualizar(Long id, ColeccionRequest datos, Long usuarioId) {
        Coleccion coleccion = buscarEditable(id, usuarioId);
        if (coleccion.esOficial() && !datos.publica()) {
            throw new DatoNoValidoException("Una colección oficial tiene que ser pública");
        }
        coleccion.setNombre(datos.nombre().trim());
        coleccion.setDescripcion(datos.descripcion());
        coleccion.setImagenUrl(vacioANull(datos.imagenUrl()));
        coleccion.setPublica(datos.publica());
        coleccion.setActualizadaEn(LocalDateTime.now());
        return aDto(coleccion, usuarioId);
    }

    @Transactional
    public void borrar(Long id, Long usuarioId) {
        Coleccion coleccion = buscarEditable(id, usuarioId);
        List<Long> puzzleIds = coleccion.isImportada() ? coleccionPuzzleRepository.idsDePuzzles(id) : List.of();
        coleccionRepository.delete(coleccion);
        coleccionRepository.flush();
        if (!puzzleIds.isEmpty()) {
            puzzleRepository.borrarSinUso(puzzleIds);
        }
    }

    public PaginaDto<ColeccionDto> buscarImportadas(int pagina, int tamano, Long usuarioId) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "actualizadaEn"));
        return PaginaDto.de(coleccionRepository.findByAutorIsNullAndImportadaTrue(pageable).map(c -> aDto(c, usuarioId)));
    }

    @Transactional
    public ColeccionDto importar(ImportacionRequest datos, Long usuarioId) {
        Coleccion coleccion = new Coleccion(datos.nombre().trim(), datos.descripcion(), true, null);
        coleccion.setImportada(true);
        coleccionRepository.save(coleccion);

        Set<Long> anadidos = new HashSet<>();
        int orden = 1;
        for (ImportacionRequest.PuzzleImportado p : datos.puzzles()) {
            String fen = p.fen().trim();
            String solucion = p.solucion().trim();
            Puzzle puzzle = puzzleRepository.findByFenAndSolucion(fen, solucion)
                    .orElseGet(() -> puzzleRepository.save(new Puzzle(fen, solucion,
                            p.rating() != null ? p.rating() : 1200, datos.fuente())));
            if (anadidos.add(puzzle.getId())) {
                coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, orden++, null));
            }
        }
        return aDto(coleccion, usuarioId);
    }

    public Coleccion buscarVisible(Long id, Long usuarioId) {
        Coleccion coleccion = buscar(id);
        if (!coleccion.isPublica() && !esAutor(coleccion, usuarioId)) {
            throw new SinPermisoException("Esta colección es privada");
        }
        return coleccion;
    }

    public Coleccion buscarEditable(Long id, Long usuarioId) {
        Coleccion coleccion = coleccionRepository.buscarParaEditar(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la colección " + id));
        boolean permitido = coleccion.esOficial()
                ? usuarioService.buscar(usuarioId).getRol() == Rol.ADMIN
                : esAutor(coleccion, usuarioId);
        if (!permitido) {
            throw new SinPermisoException("Solo puedes modificar tus colecciones");
        }
        return coleccion;
    }

    private Coleccion buscar(Long id) {
        return coleccionRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe la colección " + id));
    }

    private boolean esAutor(Coleccion coleccion, Long usuarioId) {
        return usuarioId != null && coleccion.getAutor() != null && coleccion.getAutor().getId().equals(usuarioId);
    }

    private ColeccionDto aDto(Coleccion c, Long usuarioId) {
        long numPuzzles = coleccionPuzzleRepository.countByColeccionId(c.getId());
        Long resueltos = usuarioId == null ? null : intentoRepository.contarResueltosEnColeccion(usuarioId, c.getId());
        String fenPortada = coleccionPuzzleRepository.findFirstByColeccionIdOrderByOrdenAsc(c.getId())
                .map(cp -> cp.getPuzzle().getFen())
                .orElse(null);
        double ratingMedio = coleccionPuzzleRepository.ratingMedio(c.getId());
        String temaPrincipal = coleccionPuzzleRepository.temasMasRepetidos(c.getId(), PageRequest.of(0, 1))
                .stream().findFirst().orElse(null);
        Usuario autor = c.getAutor();
        return new ColeccionDto(c.getId(), c.getNombre(), c.getDescripcion(), c.getImagenUrl(), c.isPublica(),
                c.esOficial(), c.isImportada(), autor == null ? null : autor.getId(), autor == null ? null : autor.getNombreUsuario(),
                numPuzzles, resueltos, fenPortada, (int) Math.round(ratingMedio),
                NivelPreferido.segunRating(ratingMedio), temaPrincipal, c.getActualizadaEn());
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
