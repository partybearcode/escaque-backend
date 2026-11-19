package com.escaque.backend.dto;

import com.escaque.backend.entity.Tema;

public record TemaDto(Long id, String codigo, String nombre, String descripcion) {

    public static TemaDto de(Tema t) {
        return new TemaDto(t.getId(), t.getCodigo(), t.getNombre(), t.getDescripcion());
    }
}
