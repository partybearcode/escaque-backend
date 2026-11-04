package com.escaque.backend.repository;

import com.escaque.backend.entity.Coleccion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    @Query("""
            SELECT c FROM Coleccion c
            WHERE c.publica = true
              AND (:texto = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:tema = '' OR EXISTS (
                    SELECT cp FROM ColeccionPuzzle cp JOIN cp.puzzle.temas t
                    WHERE cp.coleccion = c AND t.codigo = :tema))
            """)
    Page<Coleccion> buscarPublicas(@Param("texto") String texto,
                                   @Param("tema") String tema,
                                   Pageable pageable);

    Page<Coleccion> findByAutorId(Long autorId, Pageable pageable);

    Page<Coleccion> findByAutorIsNullAndImportadaTrue(Pageable pageable);

    Page<Coleccion> findByAutorIdAndImportada(Long autorId, boolean importada, Pageable pageable);
}
