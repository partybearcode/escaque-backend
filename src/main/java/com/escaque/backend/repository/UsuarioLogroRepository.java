package com.escaque.backend.repository;

import com.escaque.backend.entity.UsuarioLogro;
import com.escaque.backend.entity.UsuarioLogroId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface UsuarioLogroRepository extends JpaRepository<UsuarioLogro, UsuarioLogroId> {

    @Query("SELECT ul FROM UsuarioLogro ul JOIN FETCH ul.logro WHERE ul.usuario.id = :usuarioId ORDER BY ul.conseguidoEn")
    List<UsuarioLogro> buscarPorUsuario(@Param("usuarioId") Long usuarioId);

    boolean existsByUsuarioIdAndLogroId(Long usuarioId, Long logroId);
}
