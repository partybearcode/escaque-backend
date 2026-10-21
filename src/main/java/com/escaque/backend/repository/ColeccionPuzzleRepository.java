package com.escaque.backend.repository;

import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.ColeccionPuzzleId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ColeccionPuzzleRepository extends JpaRepository<ColeccionPuzzle, ColeccionPuzzleId> {

    @Query("""
            SELECT cp FROM ColeccionPuzzle cp JOIN FETCH cp.puzzle
            WHERE cp.coleccion.id = :coleccionId
            ORDER BY cp.orden, cp.anadidoEn
            """)
    List<ColeccionPuzzle> buscarPorColeccion(@Param("coleccionId") Long coleccionId);

    long countByColeccionId(Long coleccionId);

    @Query("SELECT cp.puzzle.id FROM ColeccionPuzzle cp WHERE cp.coleccion.id = :coleccionId")
    List<Long> idsDePuzzles(@Param("coleccionId") Long coleccionId);

    Optional<ColeccionPuzzle> findFirstByColeccionIdOrderByOrdenAsc(Long coleccionId);

    @Query("SELECT COALESCE(MAX(cp.orden), 0) FROM ColeccionPuzzle cp WHERE cp.coleccion.id = :coleccionId")
    int maxOrden(@Param("coleccionId") Long coleccionId);
}
