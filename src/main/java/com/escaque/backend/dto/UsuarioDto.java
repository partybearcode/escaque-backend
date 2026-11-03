package com.escaque.backend.dto;

import com.escaque.backend.entity.NivelPreferido;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.Usuario;

import java.time.LocalDateTime;

public record UsuarioDto(
        Long id,
        String nombreUsuario,
        String email,
        Rol rol,
        int rating,
        int xp,
        int nivel,
        int rachaActual,
        int rachaMaxima,
        String avatarUrl,
        NivelPreferido nivelPreferido,
        LocalDateTime creadoEn
) {
    public static UsuarioDto de(Usuario u) {
        return new UsuarioDto(u.getId(), u.getNombreUsuario(), u.getEmail(), u.getRol(), u.getRating(),
                u.getXp(), u.getNivel(), u.getRachaActual(), u.getRachaMaxima(), u.getAvatarUrl(),
                u.getNivelPreferido(), u.getCreadoEn());
    }
}
