package com.escaque.backend.service;

import com.escaque.backend.dto.ColeccionDto;
import com.escaque.backend.dto.ColeccionRequest;
import com.escaque.backend.dto.PaginaDto;
import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.exception.DatoNoValidoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.exception.SinPermisoException;
import com.escaque.backend.repository.ColeccionPuzzleRepository;
import com.escaque.backend.repository.ColeccionRepository;
import com.escaque.backend.repository.IntentoRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class ColeccionService {

    private final ColeccionRepository coleccionRepository;
    private final ColeccionPuzzleRepository coleccionPuzzleRepository;
    private final IntentoRepository intentoRepository;
    private final UsuarioService usuarioService;

    public ColeccionService(ColeccionRepository coleccionRepository,
                            ColeccionPuzzleRepository coleccionPuzzleRepository,
                            IntentoRepository intentoRepository, UsuarioService usuarioService) {
        this.coleccionRepository = coleccionRepository;
        this.coleccionPuzzleRepository = coleccionPuzzleRepository;
        this.intentoRepository = intentoRepository;
        this.usuarioService = usuarioService;
    }

    public PaginaDto<ColeccionDto> buscarPublicas(String texto, String tema, int pagina, int tamano, Long usuarioId) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by("id"));
        return PaginaDto.de(coleccionRepository
                .buscarPublicas(texto == null ? "" : texto.trim(), tema == null ? "" : tema, pageable)
                .map(c -> aDto(c, usuarioId)));
    }

    public PaginaDto<ColeccionDto> buscarMias(int pagina, int tamano, Long usuarioId) {
        Pageable pageable = PageRequest.of(pagina, tamano, Sort.by(Sort.Direction.DESC, "actualizadaEn"));
        return PaginaDto.de(coleccionRepository.findByAutorId(usuarioId, pageable).map(c -> aDto(c, usuarioId)));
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
        coleccionRepository.delete(buscarEditable(id, usuarioId));
    }

    public Coleccion buscarVisible(Long id, Long usuarioId) {
        Coleccion coleccion = buscar(id);
        if (!coleccion.isPublica() && !esAutor(coleccion, usuarioId)) {
            throw new SinPermisoException("Esta colección es privada");
        }
        return coleccion;
    }

    public Coleccion buscarEditable(Long id, Long usuarioId) {
        Coleccion coleccion = buscar(id);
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
        Usuario autor = c.getAutor();
        return new ColeccionDto(c.getId(), c.getNombre(), c.getDescripcion(), c.getImagenUrl(), c.isPublica(),
                c.esOficial(), autor == null ? null : autor.getId(), autor == null ? null : autor.getNombreUsuario(),
                numPuzzles, resueltos, fenPortada, c.getActualizadaEn());
    }

    private static String vacioANull(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
