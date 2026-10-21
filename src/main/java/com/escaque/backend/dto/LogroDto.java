package com.escaque.backend.dto;

import com.escaque.backend.entity.Logro;
import com.escaque.backend.entity.TipoLogro;

import java.time.LocalDateTime;

public record LogroDto(
        Long id,
        String codigo,
        String nombre,
        String descripcion,
        TipoLogro tipo,
        int umbral,
        int xpRecompensa,
        LocalDateTime conseguidoEn
) {
    public static LogroDto de(Logro l, LocalDateTime conseguidoEn) {
        return new LogroDto(l.getId(), l.getCodigo(), l.getNombre(), l.getDescripcion(), l.getTipo(),
                l.getUmbral(), l.getXpRecompensa(), conseguidoEn);
    }
}
