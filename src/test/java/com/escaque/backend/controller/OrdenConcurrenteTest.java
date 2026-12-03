package com.escaque.backend.controller;

import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.repository.ColeccionPuzzleRepository;
import com.escaque.backend.repository.ColeccionRepository;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OrdenConcurrenteTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private ColeccionRepository coleccionRepository;
    @Autowired private ColeccionPuzzleRepository coleccionPuzzleRepository;
    @Autowired private PuzzleRepository puzzleRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    private final List<Long> puzzles = new ArrayList<>();
    private Long coleccionId;

    @Test
    void dosCambiosDeOrdenALaVezNoFallan() throws Exception {
        String token = registrar();
        var autor = usuarioRepository.findByEmail("concurrente@test.com").orElseThrow();
        Coleccion coleccion = coleccionRepository.save(new Coleccion("Orden a la vez", null, false, autor));
        coleccionId = coleccion.getId();
        for (int i = 1; i <= 2; i++) {
            Puzzle puzzle = puzzleRepository.save(new Puzzle(i == 1 ? "6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1" : "7k/6pp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1000, "test"));
            puzzles.add(puzzle.getId());
            coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, i, null));
        }

        ExecutorService hilos = Executors.newFixedThreadPool(2);
        try {
            for (int vuelta = 0; vuelta < 10; vuelta++) {
                int a = vuelta % 2 == 0 ? 2 : 1;
                int b = vuelta % 2 == 0 ? 1 : 2;
                List<Callable<Integer>> tareas = List.of(
                        () -> cambiarOrden(token, puzzles.get(0), a),
                        () -> cambiarOrden(token, puzzles.get(1), b));
                for (Future<Integer> resultado : hilos.invokeAll(tareas)) {
                    assertThat(resultado.get()).isEqualTo(200);
                }
            }
        } finally {
            hilos.shutdown();
        }
    }

    @AfterEach
    void limpiar() {
        if (coleccionId != null) {
            coleccionRepository.deleteById(coleccionId);
        }
        puzzleRepository.deleteAllById(puzzles);
        usuarioRepository.findByEmail("concurrente@test.com").ifPresent(usuarioRepository::delete);
    }

    private int cambiarOrden(String token, Long puzzleId, int orden) throws Exception {
        return mvc.perform(put("/api/colecciones/" + coleccionId + "/puzzles/" + puzzleId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"orden\":" + orden + "}"))
                .andReturn().getResponse().getStatus();
    }

    private String registrar() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"concurrente\",\"email\":\"concurrente@test.com\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("token").asText();
    }
}
