package com.escaque.backend.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record IntentoRequest(
        @NotNull(message = "El puzzleId es obligatorio")
        Long puzzleId,

        @NotNull(message = "Indica si se ha resuelto")
        Boolean resuelto,

        @Min(value = 0, message = "Los fallos no pueden ser negativos")
        int fallos,

        @Min(value = 0, message = "Las pistas no pueden ser negativas")
        int pistas,

        @NotNull(message = "Los segundos son obligatorios")
        @Min(value = 0, message = "Los segundos no pueden ser negativos")
        @Max(value = 36000, message = "Un intento no puede durar más de 10 horas")
        Integer segundos
) {
}
