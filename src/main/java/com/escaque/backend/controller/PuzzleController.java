package com.escaque.backend.controller;

import com.escaque.backend.dto.PaginaDto;
import com.escaque.backend.dto.PuzzleDto;
import com.escaque.backend.dto.PuzzleRequest;
import com.escaque.backend.dto.TemaDto;
import com.escaque.backend.dto.TemaIdRequest;
import com.escaque.backend.dto.TemasRequest;
import com.escaque.backend.service.PuzzleService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/puzzles")
@Validated
public class PuzzleController {

    private final PuzzleService puzzleService;

    public PuzzleController(PuzzleService puzzleService) {
        this.puzzleService = puzzleService;
    }

    @GetMapping
    public PaginaDto<PuzzleDto> buscar(@RequestParam(defaultValue = "") String tema,
                                       @RequestParam(defaultValue = "100") @Min(100) @Max(3500) int ratingMin,
                                       @RequestParam(defaultValue = "3500") @Min(100) @Max(3500) int ratingMax,
                                       @RequestParam(defaultValue = "0") @Min(0) int page,
                                       @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return puzzleService.buscar(tema, ratingMin, ratingMax, page, size);
    }

    @GetMapping("/siguiente")
    public PuzzleDto siguiente(@AuthenticationPrincipal Long usuarioId) {
        return puzzleService.siguiente(usuarioId);
    }

    @GetMapping("/{id}")
    public PuzzleDto obtener(@PathVariable Long id) {
        return puzzleService.obtener(id);
    }

    @PutMapping("/{id}")
    public PuzzleDto actualizar(@PathVariable Long id, @Valid @RequestBody PuzzleRequest datos) {
        return puzzleService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        puzzleService.eliminar(id);
    }

    @GetMapping("/{id}/temas")
    public List<TemaDto> temas(@PathVariable Long id) {
        return puzzleService.temasDe(id);
    }

    @PostMapping("/{id}/temas")
    @ResponseStatus(HttpStatus.CREATED)
    public List<TemaDto> anadirTema(@PathVariable Long id, @Valid @RequestBody TemaIdRequest datos) {
        return puzzleService.anadirTema(id, datos.temaId());
    }

    @PutMapping("/{id}/temas")
    public List<TemaDto> sustituirTemas(@PathVariable Long id, @Valid @RequestBody TemasRequest datos) {
        return puzzleService.sustituirTemas(id, datos.temaIds());
    }

    @DeleteMapping("/{id}/temas/{temaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void quitarTema(@PathVariable Long id, @PathVariable Long temaId) {
        puzzleService.quitarTema(id, temaId);
    }
}
