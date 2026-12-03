package com.escaque.backend.repository;

import com.escaque.backend.entity.Coleccion;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ColeccionRepository extends JpaRepository<Coleccion, Long> {

    @Query("""
            SELECT c FROM Coleccion c
            WHERE c.publica = true
              AND (:texto = '' OR LOWER(c.nombre) LIKE LOWER(CONCAT('%', :texto, '%')))
              AND (:tema = '' OR EXISTS (
                    SELECT cp FROM ColeccionPuzzle cp JOIN cp.puzzle.temas t
                    WHERE cp.coleccion = c AND t.codigo = :tema))
              AND (SELECT COALESCE(AVG(cp2.puzzle.rating), 0) FROM ColeccionPuzzle cp2 WHERE cp2.coleccion = c)
                    >= :ratingMin
              AND (SELECT COALESCE(AVG(cp3.puzzle.rating), 0) FROM ColeccionPuzzle cp3 WHERE cp3.coleccion = c)
                    < :ratingMax
              AND (SELECT COUNT(cp4) FROM ColeccionPuzzle cp4 WHERE cp4.coleccion = c)
                    BETWEEN :minPuzzles AND :maxPuzzles
            """)
    Page<Coleccion> buscarPublicas(@Param("texto") String texto,
                                   @Param("tema") String tema,
                                   @Param("ratingMin") double ratingMin,
                                   @Param("ratingMax") double ratingMax,
                                   @Param("minPuzzles") long minPuzzles,
                                   @Param("maxPuzzles") long maxPuzzles,
                                   Pageable pageable);

    Page<Coleccion> findByAutorId(Long autorId, Pageable pageable);

    Page<Coleccion> findByAutorIsNullAndImportadaTrue(Pageable pageable);

    Page<Coleccion> findByAutorIdAndImportada(Long autorId, boolean importada, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Coleccion c WHERE c.id = :id")
    Optional<Coleccion> buscarParaEditar(@Param("id") Long id);
}
