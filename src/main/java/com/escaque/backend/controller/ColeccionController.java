package com.escaque.backend.controller;

import com.escaque.backend.dto.ColeccionDto;
import com.escaque.backend.dto.ColeccionRequest;
import com.escaque.backend.dto.FiltroColecciones;
import com.escaque.backend.dto.ImportacionRequest;
import com.escaque.backend.dto.PaginaDto;
import com.escaque.backend.entity.NivelPreferido;
import com.escaque.backend.service.ColeccionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/colecciones")
@Validated
public class ColeccionController {

    private final ColeccionService coleccionService;

    public ColeccionController(ColeccionService coleccionService) {
        this.coleccionService = coleccionService;
    }

    @GetMapping
    public PaginaDto<ColeccionDto> buscar(@RequestParam(defaultValue = "") String texto,
                                          @RequestParam(defaultValue = "") String tema,
                                          @RequestParam(required = false) NivelPreferido dificultad,
                                          @RequestParam(defaultValue = "0") @Min(0) @Max(10000) int minPuzzles,
                                          @RequestParam(defaultValue = "10000") @Min(0) @Max(10000) int maxPuzzles,
                                          @RequestParam(defaultValue = "recomendadas") String orden,
                                          @RequestParam(defaultValue = "0") @Min(0) int page,
                                          @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
                                          @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.buscarPublicas(new FiltroColecciones(texto, tema, dificultad, minPuzzles, maxPuzzles, orden),
                page, size, usuarioId);
    }

    @GetMapping("/mias")
    public PaginaDto<ColeccionDto> mias(@RequestParam(required = false) Boolean importadas,
                                        @RequestParam(defaultValue = "0") @Min(0) int page,
                                        @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
                                        @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.buscarMias(importadas, page, size, usuarioId);
    }

    @GetMapping("/importadas")
    public PaginaDto<ColeccionDto> importadas(@RequestParam(defaultValue = "0") @Min(0) int page,
                                              @RequestParam(defaultValue = "12") @Min(1) @Max(50) int size,
                                              @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.buscarImportadas(page, size, usuarioId);
    }

    @GetMapping("/{id}")
    public ColeccionDto obtener(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.obtener(id, usuarioId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ColeccionDto crear(@Valid @RequestBody ColeccionRequest datos, @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.crear(datos, usuarioId);
    }

    @PostMapping("/importar")
    @ResponseStatus(HttpStatus.CREATED)
    public ColeccionDto importar(@Valid @RequestBody ImportacionRequest datos, @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.importar(datos, usuarioId);
    }

    @PutMapping("/{id}")
    public ColeccionDto actualizar(@PathVariable Long id, @Valid @RequestBody ColeccionRequest datos,
                                   @AuthenticationPrincipal Long usuarioId) {
        return coleccionService.actualizar(id, datos, usuarioId);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void borrar(@PathVariable Long id, @AuthenticationPrincipal Long usuarioId) {
        coleccionService.borrar(id, usuarioId);
    }
}
