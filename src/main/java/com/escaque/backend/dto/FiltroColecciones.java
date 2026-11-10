package com.escaque.backend.dto;

import com.escaque.backend.entity.NivelPreferido;

public record FiltroColecciones(String texto, String tema, NivelPreferido dificultad,
                                int minPuzzles, int maxPuzzles, String orden) {
}
