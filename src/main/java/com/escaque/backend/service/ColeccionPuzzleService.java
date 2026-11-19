package com.escaque.backend.service;

import com.escaque.backend.dto.ActualizarPuzzleRequest;
import com.escaque.backend.dto.AnadirPuzzleRequest;
import com.escaque.backend.dto.ColeccionPuzzleDto;
import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.ColeccionPuzzleId;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.exception.ConflictoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.repository.ColeccionPuzzleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ColeccionPuzzleService {

    private final ColeccionPuzzleRepository coleccionPuzzleRepository;
    private final ColeccionService coleccionService;
    private final PuzzleService puzzleService;

    public ColeccionPuzzleService(ColeccionPuzzleRepository coleccionPuzzleRepository,
                                  ColeccionService coleccionService, PuzzleService puzzleService) {
        this.coleccionPuzzleRepository = coleccionPuzzleRepository;
        this.coleccionService = coleccionService;
        this.puzzleService = puzzleService;
    }

    public List<ColeccionPuzzleDto> listar(Long coleccionId, Long usuarioId) {
        coleccionService.buscarVisible(coleccionId, usuarioId);
        return coleccionPuzzleRepository.buscarPorColeccion(coleccionId).stream()
                .map(ColeccionPuzzleDto::de)
                .toList();
    }

    @Transactional
    public ColeccionPuzzleDto anadir(Long coleccionId, AnadirPuzzleRequest datos, Long usuarioId) {
        Coleccion coleccion = coleccionService.buscarEditable(coleccionId, usuarioId);
        Puzzle puzzle = puzzleService.buscar(datos.puzzleId());
        if (coleccionPuzzleRepository.existsById(new ColeccionPuzzleId(coleccionId, puzzle.getId()))) {
            throw new ConflictoException("El puzzle " + puzzle.getId() + " ya está en esta colección");
        }
        int orden = datos.orden() != null ? datos.orden() : coleccionPuzzleRepository.maxOrden(coleccionId) + 1;
        ColeccionPuzzle fila = coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, orden, datos.nota()));
        coleccion.setActualizadaEn(LocalDateTime.now());
        return ColeccionPuzzleDto.de(fila);
    }

    @Transactional
    public ColeccionPuzzleDto actualizar(Long coleccionId, Long puzzleId, ActualizarPuzzleRequest datos, Long usuarioId) {
        Coleccion coleccion = coleccionService.buscarEditable(coleccionId, usuarioId);
        ColeccionPuzzle fila = buscarFila(coleccionId, puzzleId);
        fila.setOrden(datos.orden());
        fila.setNota(datos.nota());
        coleccion.setActualizadaEn(LocalDateTime.now());
        return ColeccionPuzzleDto.de(fila);
    }

    @Transactional
    public void quitar(Long coleccionId, Long puzzleId, Long usuarioId) {
        Coleccion coleccion = coleccionService.buscarEditable(coleccionId, usuarioId);
        ColeccionPuzzle fila = buscarFila(coleccionId, puzzleId);
        coleccion.setActualizadaEn(LocalDateTime.now());
        coleccionPuzzleRepository.delete(fila);
    }

    private ColeccionPuzzle buscarFila(Long coleccionId, Long puzzleId) {
        return coleccionPuzzleRepository.findById(new ColeccionPuzzleId(coleccionId, puzzleId))
                .orElseThrow(() -> new NoEncontradoException(
                        "El puzzle " + puzzleId + " no está en la colección " + coleccionId));
    }
}
