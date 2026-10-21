package com.escaque.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "coleccion_puzzle")
public class ColeccionPuzzle {

    @EmbeddedId
    private ColeccionPuzzleId id = new ColeccionPuzzleId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("coleccionId")
    @JoinColumn(name = "coleccion_id")
    private Coleccion coleccion;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("puzzleId")
    @JoinColumn(name = "puzzle_id")
    private Puzzle puzzle;

    @Column(nullable = false)
    private int orden;

    @Column(length = 200)
    private String nota;

    @Column(name = "anadido_en", nullable = false)
    private LocalDateTime anadidoEn = LocalDateTime.now();

    public ColeccionPuzzle() {
    }

    public ColeccionPuzzle(Coleccion coleccion, Puzzle puzzle, int orden, String nota) {
        this.id = new ColeccionPuzzleId(coleccion.getId(), puzzle.getId());
        this.coleccion = coleccion;
        this.puzzle = puzzle;
        this.orden = orden;
        this.nota = nota;
    }

    public ColeccionPuzzleId getId() { return id; }

    public Coleccion getColeccion() { return coleccion; }

    public Puzzle getPuzzle() { return puzzle; }

    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }

    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }

    public LocalDateTime getAnadidoEn() { return anadidoEn; }
}
