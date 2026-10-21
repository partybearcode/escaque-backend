package com.escaque.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "puzzle")
public class Puzzle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String fen;

    @Column(nullable = false, length = 400)
    private String solucion;

    @Column(nullable = false)
    private int rating = 1200;

    @Column(length = 100)
    private String fuente;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @ManyToMany
    @JoinTable(name = "puzzle_tema",
            joinColumns = @JoinColumn(name = "puzzle_id"),
            inverseJoinColumns = @JoinColumn(name = "tema_id"))
    private Set<Tema> temas = new HashSet<>();

    public Puzzle() {
    }

    public Puzzle(String fen, String solucion, int rating, String fuente) {
        this.fen = fen;
        this.solucion = solucion;
        this.rating = rating;
        this.fuente = fuente;
    }

    public Long getId() { return id; }

    public String getFen() { return fen; }
    public void setFen(String fen) { this.fen = fen; }

    public String getSolucion() { return solucion; }
    public void setSolucion(String solucion) { this.solucion = solucion; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public String getFuente() { return fuente; }
    public void setFuente(String fuente) { this.fuente = fuente; }

    public LocalDateTime getCreadoEn() { return creadoEn; }

    public Set<Tema> getTemas() { return temas; }
}
