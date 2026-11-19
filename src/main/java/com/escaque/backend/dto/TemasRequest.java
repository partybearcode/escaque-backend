package com.escaque.backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record TemasRequest(
        @NotNull(message = "La lista temaIds es obligatoria")
        @Size(max = 10, message = "Un puzzle puede tener como mucho 10 temas")
        List<@NotNull Long> temaIds
) {
}
