package com.escaque.backend.controller;

import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.dto.LogroRequest;
import com.escaque.backend.service.LogroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/logros")
public class LogroController {

    private final LogroService logroService;

    public LogroController(LogroService logroService) {
        this.logroService = logroService;
    }

    @GetMapping
    public List<LogroDto> listar() {
        return logroService.listar();
    }

    @GetMapping("/{id}")
    public LogroDto obtener(@PathVariable Long id) {
        return logroService.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LogroDto crear(@Valid @RequestBody LogroRequest datos) {
        return logroService.crear(datos);
    }

    @PutMapping("/{id}")
    public LogroDto actualizar(@PathVariable Long id, @Valid @RequestBody LogroRequest datos) {
        return logroService.actualizar(id, datos);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        logroService.eliminar(id);
    }
}
