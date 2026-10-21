package com.escaque.backend.controller;

import com.escaque.backend.dto.IntentoRequest;
import com.escaque.backend.dto.IntentoResultadoDto;
import com.escaque.backend.service.IntentoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/intentos")
public class IntentoController {

    private final IntentoService intentoService;

    public IntentoController(IntentoService intentoService) {
        this.intentoService = intentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IntentoResultadoDto registrar(@Valid @RequestBody IntentoRequest datos,
                                         @AuthenticationPrincipal Long usuarioId) {
        return intentoService.registrar(datos, usuarioId);
    }
}
