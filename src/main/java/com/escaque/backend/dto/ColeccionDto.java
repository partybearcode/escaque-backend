package com.escaque.backend.dto;

import java.time.LocalDateTime;

public record ColeccionDto(
        Long id,
        String nombre,
        String descripcion,
        String imagenUrl,
        boolean publica,
        boolean oficial,
        boolean importada,
        Long autorId,
        String autorNombre,
        long numPuzzles,
        Long resueltos,
        String fenPortada,
        LocalDateTime actualizadaEn
) {
}
