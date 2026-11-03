package com.escaque.backend.controller;

import com.escaque.backend.dto.AuthResponse;
import com.escaque.backend.dto.DisponibilidadDto;
import com.escaque.backend.dto.LoginRequest;
import com.escaque.backend.dto.RegistroRequest;
import com.escaque.backend.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registro(@Valid @RequestBody RegistroRequest datos) {
        return authService.registrar(datos);
    }

    @GetMapping("/disponibilidad")
    public DisponibilidadDto disponibilidad(@RequestParam(required = false) String email,
                                            @RequestParam(required = false) String nombreUsuario) {
        return authService.disponibilidad(email, nombreUsuario);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest datos) {
        return authService.login(datos);
    }
}
