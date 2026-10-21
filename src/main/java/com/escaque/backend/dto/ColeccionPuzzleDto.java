package com.escaque.backend.dto;

import com.escaque.backend.entity.ColeccionPuzzle;

import java.time.LocalDateTime;

public record ColeccionPuzzleDto(
        Long puzzleId,
        int orden,
        String nota,
        LocalDateTime anadidoEn,
        PuzzleDto puzzle
) {
    public static ColeccionPuzzleDto de(ColeccionPuzzle cp) {
        return new ColeccionPuzzleDto(cp.getPuzzle().getId(), cp.getOrden(), cp.getNota(), cp.getAnadidoEn(),
                PuzzleDto.de(cp.getPuzzle()));
    }
}
