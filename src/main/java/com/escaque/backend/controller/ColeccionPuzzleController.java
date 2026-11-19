package com.escaque.backend.controller;

import com.escaque.backend.dto.ActualizarPuzzleRequest;
import com.escaque.backend.dto.AnadirPuzzleRequest;
import com.escaque.backend.dto.ColeccionPuzzleDto;
import com.escaque.backend.service.ColeccionPuzzleService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/colecciones/{coleccionId}/puzzles")
public class ColeccionPuzzleController {

    private final ColeccionPuzzleService coleccionPuzzleService;

    public ColeccionPuzzleController(ColeccionPuzzleService coleccionPuzzleService) {
        this.coleccionPuzzleService = coleccionPuzzleService;
    }

    @GetMapping
    public List<ColeccionPuzzleDto> listar(@PathVariable Long coleccionId, @AuthenticationPrincipal Long usuarioId) {
        return coleccionPuzzleService.listar(coleccionId, usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ColeccionPuzzleDto anadir(@PathVariable Long coleccionId, @Valid @RequestBody AnadirPuzzleRequest datos,
                                     @AuthenticationPrincipal Long usuarioId) {
        return coleccionPuzzleService.anadir(coleccionId, datos, usuarioId);
    }

    @PutMapping("/{puzzleId}")
    public ColeccionPuzzleDto actualizar(@PathVariable Long coleccionId, @PathVariable Long puzzleId,
                                         @Valid @RequestBody ActualizarPuzzleRequest datos,
                                         @AuthenticationPrincipal Long usuarioId) {
        return coleccionPuzzleService.actualizar(coleccionId, puzzleId, datos, usuarioId);
    }

    @DeleteMapping("/{puzzleId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitar(@PathVariable Long coleccionId, @PathVariable Long puzzleId,
                       @AuthenticationPrincipal Long usuarioId) {
        coleccionPuzzleService.quitar(coleccionId, puzzleId, usuarioId);
    }
}
