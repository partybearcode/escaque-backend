package com.escaque.backend.dto;

public record AuthResponse(String token, UsuarioDto usuario) {
}
