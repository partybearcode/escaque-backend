package com.escaque.backend.service;

import com.escaque.backend.dto.PaginaDto;
import com.escaque.backend.dto.PuzzleDto;
import com.escaque.backend.dto.PuzzleRequest;
import com.escaque.backend.dto.TemaDto;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Tema;
import com.escaque.backend.exception.ConflictoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.TemaRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@Transactional(readOnly = true)
public class PuzzleService {

    private static final int MARGEN_SIGUIENTE = 200;

    private final PuzzleRepository puzzleRepository;
    private final TemaRepository temaRepository;
    private final UsuarioService usuarioService;

    public PuzzleService(PuzzleRepository puzzleRepository, TemaRepository temaRepository,
                         UsuarioService usuarioService) {
        this.puzzleRepository = puzzleRepository;
        this.temaRepository = temaRepository;
        this.usuarioService = usuarioService;
    }

    public PaginaDto<PuzzleDto> buscar(String tema, int ratingMin, int ratingMax, int pagina, int tamano) {
        var pageable = PageRequest.of(pagina, tamano, Sort.by("rating", "id"));
        return PaginaDto.de(puzzleRepository.buscar(tema == null ? "" : tema, ratingMin, ratingMax, pageable)
                .map(PuzzleDto::de));
    }

    public PuzzleDto obtener(Long id) {
        return PuzzleDto.de(buscar(id));
    }

    public PuzzleDto siguiente(Long usuarioId) {
        int rating = usuarioId == null ? 1200 : usuarioService.buscar(usuarioId).getRating();
        int min = rating - MARGEN_SIGUIENTE;
        int max = rating + MARGEN_SIGUIENTE;
        long total = puzzleRepository.countByRatingBetween(min, max);
        if (total == 0) {
            min = 100;
            max = 3500;
            total = puzzleRepository.count();
        }
        if (total == 0) {
            throw new NoEncontradoException("No hay puzzles cargados");
        }
        int posicion = (int) ThreadLocalRandom.current().nextLong(total);
        Puzzle puzzle = puzzleRepository.findByRatingBetween(min, max, PageRequest.of(posicion, 1, Sort.by("id")))
                .getContent().getFirst();
        return PuzzleDto.de(puzzle);
    }

    @Transactional
    public PuzzleDto actualizar(Long id, PuzzleRequest datos) {
        Puzzle puzzle = buscar(id);
        puzzle.setRating(datos.rating());
        puzzle.setFuente(datos.fuente() == null || datos.fuente().isBlank() ? null : datos.fuente().trim());
        return PuzzleDto.de(puzzle);
    }

    @Transactional
    public void eliminar(Long id) {
        puzzleRepository.delete(buscar(id));
    }

    public List<TemaDto> listarTemas() {
        return temaRepository.findAllByOrderByIdAsc().stream().map(TemaDto::de).toList();
    }

    public List<TemaDto> temasDe(Long puzzleId) {
        return ordenar(buscar(puzzleId));
    }

    @Transactional
    public List<TemaDto> anadirTema(Long puzzleId, Long temaId) {
        Puzzle puzzle = buscar(puzzleId);
        Tema tema = buscarTema(temaId);
        if (!puzzle.getTemas().add(tema)) {
            throw new ConflictoException("El puzzle ya tiene el tema " + tema.getCodigo());
        }
        return ordenar(puzzle);
    }

    @Transactional
    public List<TemaDto> sustituirTemas(Long puzzleId, List<Long> temaIds) {
        Puzzle puzzle = buscar(puzzleId);
        List<Tema> nuevos = temaIds.stream().distinct().map(this::buscarTema).toList();
        puzzle.getTemas().clear();
        puzzle.getTemas().addAll(nuevos);
        return ordenar(puzzle);
    }

    @Transactional
    public void quitarTema(Long puzzleId, Long temaId) {
        Puzzle puzzle = buscar(puzzleId);
        boolean quitado = puzzle.getTemas().removeIf(t -> t.getId().equals(temaId));
        if (!quitado) {
            throw new NoEncontradoException("El puzzle " + puzzleId + " no tiene el tema " + temaId);
        }
    }

    public Puzzle buscar(Long id) {
        return puzzleRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el puzzle " + id));
    }

    private Tema buscarTema(Long id) {
        return temaRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el tema " + id));
    }

    private static List<TemaDto> ordenar(Puzzle puzzle) {
        return puzzle.getTemas().stream()
                .sorted(Comparator.comparing(Tema::getId))
                .map(TemaDto::de)
                .toList();
    }
}
