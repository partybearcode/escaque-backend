package com.escaque.backend.dto;

import com.escaque.backend.entity.TipoLogro;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LogroRequest(
        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "^[A-Z0-9_]{3,30}$", message = "El código lleva de 3 a 30 mayúsculas, números o guiones bajos")
        String codigo,

        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 50, message = "El nombre no puede pasar de 50 caracteres")
        String nombre,

        @NotBlank(message = "La descripción es obligatoria")
        @Size(max = 255, message = "La descripción no puede pasar de 255 caracteres")
        String descripcion,

        @NotNull(message = "El tipo es obligatorio")
        TipoLogro tipo,

        @NotNull(message = "El umbral es obligatorio")
        @Min(value = 1, message = "El umbral mínimo es 1")
        @Max(value = 100000, message = "El umbral máximo es 100000")
        Integer umbral,

        @NotNull(message = "La experiencia es obligatoria")
        @Min(value = 0, message = "La experiencia no puede ser negativa")
        @Max(value = 10000, message = "La experiencia máxima es 10000")
        Integer xpRecompensa
) {
}
