package com.escaque.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "usuario")
public class Usuario {

    public static final int XP_POR_NIVEL = 100;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 30)
    private String nombreUsuario;

    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @Column(name = "hash_contrasena", nullable = false, length = 100)
    private String hashContrasena;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Rol rol = Rol.JUGADOR;

    @Column(nullable = false)
    private int rating = 1200;

    @Column(nullable = false)
    private int xp = 0;

    @Column(name = "racha_actual", nullable = false)
    private int rachaActual = 0;

    @Column(name = "racha_maxima", nullable = false)
    private int rachaMaxima = 0;

    @Column(name = "ultimo_dia_jugado")
    private LocalDate ultimoDiaJugado;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "nivel_preferido", nullable = false, length = 10)
    private NivelPreferido nivelPreferido = NivelPreferido.FACIL;

    @Column(name = "creado_en", nullable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @OneToMany(mappedBy = "autor")
    private List<Coleccion> colecciones = new ArrayList<>();

    public Usuario() {
    }

    public Usuario(String nombreUsuario, String email, String hashContrasena) {
        this.nombreUsuario = nombreUsuario;
        this.email = email;
        this.hashContrasena = hashContrasena;
    }

    public int getNivel() {
        return xp / XP_POR_NIVEL + 1;
    }

    public Long getId() { return id; }

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getHashContrasena() { return hashContrasena; }
    public void setHashContrasena(String hashContrasena) { this.hashContrasena = hashContrasena; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }

    public int getRachaActual() { return rachaActual; }
    public void setRachaActual(int rachaActual) { this.rachaActual = rachaActual; }

    public int getRachaMaxima() { return rachaMaxima; }
    public void setRachaMaxima(int rachaMaxima) { this.rachaMaxima = rachaMaxima; }

    public LocalDate getUltimoDiaJugado() { return ultimoDiaJugado; }
    public void setUltimoDiaJugado(LocalDate ultimoDiaJugado) { this.ultimoDiaJugado = ultimoDiaJugado; }

    public String getAvatarUrl() { return avatarUrl; }
    public void setAvatarUrl(String avatarUrl) { this.avatarUrl = avatarUrl; }

    public NivelPreferido getNivelPreferido() { return nivelPreferido; }
    public void setNivelPreferido(NivelPreferido nivelPreferido) { this.nivelPreferido = nivelPreferido; }

    public LocalDateTime getCreadoEn() { return creadoEn; }

    public List<Coleccion> getColecciones() { return colecciones; }
}
