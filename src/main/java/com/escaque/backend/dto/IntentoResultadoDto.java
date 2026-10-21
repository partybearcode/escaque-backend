package com.escaque.backend.dto;

import java.util.List;

public record IntentoResultadoDto(
        boolean resuelto,
        int xpGanada,
        int ratingAntes,
        int ratingDespues,
        int rachaActual,
        List<LogroDto> logrosNuevos
) {
}
