package com.escaque.backend.controller;

import com.escaque.backend.dto.EstadisticasDto;
import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.dto.UsuarioDto;
import com.escaque.backend.service.UsuarioService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios/me")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping
    public UsuarioDto perfil(@AuthenticationPrincipal Long usuarioId) {
        return usuarioService.perfil(usuarioId);
    }

    @GetMapping("/estadisticas")
    public EstadisticasDto estadisticas(@AuthenticationPrincipal Long usuarioId) {
        return usuarioService.estadisticas(usuarioId);
    }

    @GetMapping("/logros")
    public List<LogroDto> logros(@AuthenticationPrincipal Long usuarioId) {
        return usuarioService.logros(usuarioId);
    }
}
