package com.escaque.backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record AnadirPuzzleRequest(
        @NotNull(message = "El puzzleId es obligatorio")
        Long puzzleId,

        @Min(value = 1, message = "El orden empieza en 1")
        Integer orden,

        @Size(max = 200, message = "La nota no puede pasar de 200 caracteres")
        String nota
) {
}
