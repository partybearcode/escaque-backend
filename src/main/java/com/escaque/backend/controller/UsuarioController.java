package com.escaque.backend.controller;

import com.escaque.backend.dto.ActualizarUsuarioRequest;
import com.escaque.backend.dto.CambiarContrasenaRequest;
import com.escaque.backend.dto.EstadisticasDto;
import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.dto.UsuarioDto;
import com.escaque.backend.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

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

    @PutMapping
    public UsuarioDto actualizar(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody ActualizarUsuarioRequest datos) {
        return usuarioService.actualizar(usuarioId, datos);
    }

    @PutMapping("/contrasena")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cambiarContrasena(@AuthenticationPrincipal Long usuarioId, @Valid @RequestBody CambiarContrasenaRequest datos) {
        usuarioService.cambiarContrasena(usuarioId, datos);
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal Long usuarioId) {
        usuarioService.eliminar(usuarioId);
    }
}
