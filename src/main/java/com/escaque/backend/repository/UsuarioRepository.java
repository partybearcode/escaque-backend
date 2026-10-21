package com.escaque.backend.repository;

import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByNombreUsuario(String nombreUsuario);

    boolean existsByRol(Rol rol);
}
