package com.escaque.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record PuzzleRequest(
        @NotNull(message = "El rating es obligatorio")
        @Min(value = 400, message = "El rating mínimo es 400")
        @Max(value = 3000, message = "El rating máximo es 3000")
        Integer rating,

        @Size(max = 100, message = "La fuente no puede pasar de 100 caracteres")
        String fuente
) {
}
