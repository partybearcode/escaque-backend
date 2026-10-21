package com.escaque.backend.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ImportacionRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(min = 3, max = 80, message = "El nombre debe tener entre 3 y 80 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede pasar de 500 caracteres")
        String descripcion,

        boolean publica,

        @Size(max = 100, message = "La fuente no puede pasar de 100 caracteres")
        String fuente,

        @NotNull(message = "La lista de puzzles es obligatoria")
        @Size(min = 1, max = 2000, message = "Hay que importar entre 1 y 2000 puzzles")
        List<@NotNull @Valid PuzzleImportado> puzzles
) {
    public record PuzzleImportado(
            @NotBlank(message = "El FEN es obligatorio")
            @Size(max = 100, message = "El FEN no puede pasar de 100 caracteres")
            String fen,

            @NotBlank(message = "La solución es obligatoria")
            @Size(max = 400, message = "La solución no puede pasar de 400 caracteres")
            @Pattern(regexp = "^[a-h][1-8][a-h][1-8][qrbn]?( [a-h][1-8][a-h][1-8][qrbn]?)*$",
                    message = "La solución deben ser jugadas UCI separadas por espacios")
            String solucion,

            @Min(value = 400, message = "El rating mínimo es 400")
            @Max(value = 3000, message = "El rating máximo es 3000")
            Integer rating
    ) {
    }
}
