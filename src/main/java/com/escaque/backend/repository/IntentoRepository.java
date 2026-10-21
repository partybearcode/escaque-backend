package com.escaque.backend.repository;

import com.escaque.backend.entity.Intento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IntentoRepository extends JpaRepository<Intento, Long> {

    long countByUsuarioId(Long usuarioId);

    long countByUsuarioIdAndResueltoTrue(Long usuarioId);

    List<Intento> findTop50ByUsuarioIdOrderByRealizadoEnDesc(Long usuarioId);

    @Query("""
            SELECT COUNT(DISTINCT i.puzzle.id) FROM Intento i
            WHERE i.usuario.id = :usuarioId AND i.resuelto = true
              AND i.puzzle.id IN (SELECT cp.puzzle.id FROM ColeccionPuzzle cp WHERE cp.coleccion.id = :coleccionId)
            """)
    long contarResueltosEnColeccion(@Param("usuarioId") Long usuarioId, @Param("coleccionId") Long coleccionId);
}
