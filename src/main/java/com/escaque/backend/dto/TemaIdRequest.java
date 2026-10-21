package com.escaque.backend.dto;

import jakarta.validation.constraints.NotNull;

public record TemaIdRequest(@NotNull(message = "El temaId es obligatorio") Long temaId) {
}
