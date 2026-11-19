package com.escaque.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class ColeccionPuzzleId implements Serializable {

    @Column(name = "coleccion_id")
    private Long coleccionId;

    @Column(name = "puzzle_id")
    private Long puzzleId;

    public ColeccionPuzzleId() {
    }

    public ColeccionPuzzleId(Long coleccionId, Long puzzleId) {
        this.coleccionId = coleccionId;
        this.puzzleId = puzzleId;
    }

    public Long getColeccionId() { return coleccionId; }

    public Long getPuzzleId() { return puzzleId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ColeccionPuzzleId otro)) return false;
        return Objects.equals(coleccionId, otro.coleccionId) && Objects.equals(puzzleId, otro.puzzleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(coleccionId, puzzleId);
    }
}
