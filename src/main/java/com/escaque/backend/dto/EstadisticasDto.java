package com.escaque.backend.dto;

import java.time.LocalDateTime;
import java.util.List;

public record EstadisticasDto(
        int rating,
        int xp,
        int nivel,
        int rachaActual,
        int rachaMaxima,
        long intentos,
        long resueltos,
        int porcentajeAcierto,
        List<PuntoRating> historialRating
) {
    public record PuntoRating(LocalDateTime fecha, int rating) {
    }
}
