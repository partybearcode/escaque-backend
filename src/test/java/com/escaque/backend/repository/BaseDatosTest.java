package com.escaque.backend.repository;

import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.ColeccionPuzzleId;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Usuario;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class BaseDatosTest {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PuzzleRepository puzzleRepository;
    @Autowired private ColeccionRepository coleccionRepository;
    @Autowired private ColeccionPuzzleRepository coleccionPuzzleRepository;
    @Autowired private TemaRepository temaRepository;
    @Autowired private EntityManager em;
    @Autowired private DataSource dataSource;

    private Usuario usuario;
    private Puzzle puzzle;
    private Coleccion coleccion;

    @BeforeEach
    void preparar() {
        usuario = usuarioRepository.save(new Usuario("prueba", "prueba@test.com", "hash"));
        puzzle = puzzleRepository.save(new Puzzle("8/8/8/8/8/8/6k1/4K2R w K - 0 1", "e1g1", 1000, "test"));
        coleccion = coleccionRepository.save(new Coleccion("Prueba", null, false, usuario));
    }

    @Test
    void conectaConMariaDB() throws Exception {
        try (Connection conexion = dataSource.getConnection()) {
            assertThat(conexion.isValid(2)).isTrue();
            assertThat(conexion.getMetaData().getDatabaseProductVersion()).containsIgnoringCase("mariadb");
            assertThat(conexion.getCatalog()).isEqualTo("escaque_test");
        }
    }

    @Test
    void conectaYLeeLosDatosBase() {
        assertThat(temaRepository.findByCodigo("mate_en_1")).isPresent();
        assertThat(temaRepository.count()).isEqualTo(8);
    }

    @Test
    void crudDeColeccionPuzzle() {
        ColeccionPuzzleId id = new ColeccionPuzzleId(coleccion.getId(), puzzle.getId());

        coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, 1, "nota"));
        em.flush();
        em.clear();
        assertThat(coleccionPuzzleRepository.findById(id)).get()
                .extracting(ColeccionPuzzle::getNota).isEqualTo("nota");

        ColeccionPuzzle fila = coleccionPuzzleRepository.findById(id).orElseThrow();
        fila.setOrden(5);
        em.flush();
        em.clear();
        assertThat(coleccionPuzzleRepository.findById(id).orElseThrow().getOrden()).isEqualTo(5);

        coleccionPuzzleRepository.deleteById(id);
        em.flush();
        assertThat(coleccionPuzzleRepository.existsById(id)).isFalse();
    }

    @Test
    void elCheckDeLaBaseDeDatosRechazaOrdenCero() {
        coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, 0, null));
        assertThatThrownBy(() -> em.flush()).isInstanceOf(Exception.class);
    }

    @Test
    void borrarUsuarioBorraSusColeccionesEnCascada() {
        coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, 1, null));
        em.flush();
        em.clear();

        em.createNativeQuery("DELETE FROM usuario WHERE id = :id").setParameter("id", usuario.getId()).executeUpdate();

        assertThat(coleccionRepository.findById(coleccion.getId())).isEmpty();
        assertThat(coleccionPuzzleRepository.countByColeccionId(coleccion.getId())).isZero();
        assertThat(puzzleRepository.findById(puzzle.getId())).isPresent();
    }
}
