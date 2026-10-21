package com.escaque.backend.service;

import com.escaque.backend.dto.IntentoRequest;
import com.escaque.backend.dto.IntentoResultadoDto;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class IntentoServiceTest {

    @Autowired private IntentoService intentoService;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private PuzzleRepository puzzleRepository;

    @Test
    void resolverSinFallosSubeRatingXpYRachaYDaElPrimerLogro() {
        Usuario usuario = usuarioRepository.save(new Usuario("elo", "elo@test.com", "hash"));
        Puzzle puzzle = puzzleRepository.save(new Puzzle("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1200, "test"));

        IntentoResultadoDto r = intentoService.registrar(
                new IntentoRequest(puzzle.getId(), true, 0, 0, 20), usuario.getId());

        assertThat(r.ratingAntes()).isEqualTo(1200);
        assertThat(r.ratingDespues()).isEqualTo(1216);
        assertThat(puzzle.getRating()).isEqualTo(1192);
        assertThat(r.xpGanada()).isEqualTo(10);
        assertThat(r.rachaActual()).isEqualTo(1);
        assertThat(r.logrosNuevos()).extracting("codigo").containsExactly("RESUELTOS_1");
        assertThat(usuario.getXp()).isEqualTo(30);
    }

    @Test
    void conPistaNoCuentaComoVictoria() {
        Usuario usuario = usuarioRepository.save(new Usuario("pista", "pista@test.com", "hash"));
        Puzzle puzzle = puzzleRepository.save(new Puzzle("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1200, "test"));

        IntentoResultadoDto r = intentoService.registrar(
                new IntentoRequest(puzzle.getId(), true, 0, 1, 20), usuario.getId());

        assertThat(r.ratingDespues()).isEqualTo(1184);
        assertThat(r.xpGanada()).isEqualTo(5);
    }
}
