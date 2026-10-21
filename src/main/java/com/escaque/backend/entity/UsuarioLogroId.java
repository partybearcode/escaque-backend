package com.escaque.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UsuarioLogroId implements Serializable {

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Column(name = "logro_id")
    private Long logroId;

    public UsuarioLogroId() {
    }

    public UsuarioLogroId(Long usuarioId, Long logroId) {
        this.usuarioId = usuarioId;
        this.logroId = logroId;
    }

    public Long getUsuarioId() { return usuarioId; }

    public Long getLogroId() { return logroId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsuarioLogroId otro)) return false;
        return Objects.equals(usuarioId, otro.usuarioId) && Objects.equals(logroId, otro.logroId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usuarioId, logroId);
    }
}
