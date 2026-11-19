package com.escaque.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "intento")
public class Intento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "puzzle_id", nullable = false)
    private Puzzle puzzle;

    @Column(nullable = false)
    private boolean resuelto;

    @Column(nullable = false)
    private int fallos;

    @Column(nullable = false)
    private int pistas;

    @Column(nullable = false)
    private int segundos;

    @Column(name = "rating_antes", nullable = false)
    private int ratingAntes;

    @Column(name = "rating_despues", nullable = false)
    private int ratingDespues;

    @Column(name = "xp_ganada", nullable = false)
    private int xpGanada;

    @Column(name = "realizado_en", nullable = false)
    private LocalDateTime realizadoEn = LocalDateTime.now();

    public Intento() {
    }

    public Intento(Usuario usuario, Puzzle puzzle, boolean resuelto, int fallos, int pistas, int segundos) {
        this.usuario = usuario;
        this.puzzle = puzzle;
        this.resuelto = resuelto;
        this.fallos = fallos;
        this.pistas = pistas;
        this.segundos = segundos;
    }

    public Long getId() { return id; }

    public Usuario getUsuario() { return usuario; }

    public Puzzle getPuzzle() { return puzzle; }

    public boolean isResuelto() { return resuelto; }

    public int getFallos() { return fallos; }

    public int getPistas() { return pistas; }

    public int getSegundos() { return segundos; }

    public int getRatingAntes() { return ratingAntes; }
    public void setRatingAntes(int ratingAntes) { this.ratingAntes = ratingAntes; }

    public int getRatingDespues() { return ratingDespues; }
    public void setRatingDespues(int ratingDespues) { this.ratingDespues = ratingDespues; }

    public int getXpGanada() { return xpGanada; }
    public void setXpGanada(int xpGanada) { this.xpGanada = xpGanada; }

    public LocalDateTime getRealizadoEn() { return realizadoEn; }
}
