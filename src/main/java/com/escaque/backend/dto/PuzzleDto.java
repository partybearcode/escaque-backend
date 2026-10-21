package com.escaque.backend.dto;

import com.escaque.backend.entity.Puzzle;

import java.util.Comparator;
import java.util.List;

public record PuzzleDto(
        Long id,
        String fen,
        String solucion,
        int rating,
        String fuente,
        List<TemaDto> temas
) {
    public static PuzzleDto de(Puzzle p) {
        List<TemaDto> temas = p.getTemas().stream()
                .sorted(Comparator.comparing(t -> t.getId()))
                .map(TemaDto::de)
                .toList();
        return new PuzzleDto(p.getId(), p.getFen(), p.getSolucion(), p.getRating(), p.getFuente(), temas);
    }
}
