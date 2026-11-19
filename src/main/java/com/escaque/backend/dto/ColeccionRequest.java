package com.escaque.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ColeccionRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede pasar de 80 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede pasar de 500 caracteres")
        String descripcion,

        @Size(max = 255, message = "La URL de la imagen no puede pasar de 255 caracteres")
        @Pattern(regexp = "^(https?://.*)?$", message = "La imagen debe ser una URL http o https")
        String imagenUrl,

        boolean publica
) {
}
