package com.escaque.backend.repository;

import com.escaque.backend.entity.Puzzle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PuzzleRepository extends JpaRepository<Puzzle, Long> {

    @Query("""
            SELECT p FROM Puzzle p
            WHERE p.rating BETWEEN :ratingMin AND :ratingMax
              AND (:tema = '' OR EXISTS (SELECT t FROM p.temas t WHERE t.codigo = :tema))
            """)
    Page<Puzzle> buscar(@Param("tema") String tema,
                        @Param("ratingMin") int ratingMin,
                        @Param("ratingMax") int ratingMax,
                        Pageable pageable);

    long countByRatingBetween(int ratingMin, int ratingMax);

    Optional<Puzzle> findByFenAndSolucion(String fen, String solucion);

    @Modifying
    @Query("""
            DELETE FROM Puzzle p
            WHERE p.id IN :ids
              AND NOT EXISTS (SELECT cp FROM ColeccionPuzzle cp WHERE cp.puzzle = p)
              AND NOT EXISTS (SELECT i FROM Intento i WHERE i.puzzle = p)
            """)
    int borrarSinUso(@Param("ids") List<Long> ids);

    Page<Puzzle> findByRatingBetween(int ratingMin, int ratingMax, Pageable pageable);
}
