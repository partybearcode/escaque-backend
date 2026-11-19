package com.escaque.backend.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "logro")
public class Logro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String codigo;

    @Column(nullable = false, length = 50)
    private String nombre;

    @Column(nullable = false)
    private String descripcion;

    @Column(name = "icono_url")
    private String iconoUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoLogro tipo;

    @Column(nullable = false)
    private int umbral;

    @Column(name = "xp_recompensa", nullable = false)
    private int xpRecompensa;

    public Logro() {
    }

    public Long getId() { return id; }

    public String getCodigo() { return codigo; }

    public String getNombre() { return nombre; }

    public String getDescripcion() { return descripcion; }

    public String getIconoUrl() { return iconoUrl; }

    public TipoLogro getTipo() { return tipo; }

    public int getUmbral() { return umbral; }

    public int getXpRecompensa() { return xpRecompensa; }
}
