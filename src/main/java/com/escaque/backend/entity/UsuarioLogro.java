package com.escaque.backend.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuario_logro")
public class UsuarioLogro {

    @EmbeddedId
    private UsuarioLogroId id = new UsuarioLogroId();

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("usuarioId")
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("logroId")
    @JoinColumn(name = "logro_id")
    private Logro logro;

    @Column(name = "conseguido_en", nullable = false)
    private LocalDateTime conseguidoEn = LocalDateTime.now();

    public UsuarioLogro() {
    }

    public UsuarioLogro(Usuario usuario, Logro logro) {
        this.id = new UsuarioLogroId(usuario.getId(), logro.getId());
        this.usuario = usuario;
        this.logro = logro;
    }

    public UsuarioLogroId getId() { return id; }

    public Usuario getUsuario() { return usuario; }

    public Logro getLogro() { return logro; }

    public LocalDateTime getConseguidoEn() { return conseguidoEn; }
}
