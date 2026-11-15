package com.escaque.backend.controller;

import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.repository.PuzzleRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ColeccionPuzzleApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private PuzzleRepository puzzleRepository;

    private String token;
    private long coleccionId;
    private long puzzleId;

    @BeforeEach
    void preparar() throws Exception {
        token = registrar("jugador1", "jugador1@test.com");
        Puzzle puzzle = puzzleRepository.save(new Puzzle("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1000, "test"));
        puzzleId = puzzle.getId();
        String respuesta = mvc.perform(post("/api/colecciones").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Mis mates\",\"publica\":false}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        coleccionId = json.readTree(respuesta).get("id").asLong();
    }

    @Test
    void anadirListarActualizarYQuitar() throws Exception {
        String url = "/api/colecciones/" + coleccionId + "/puzzles";

        mvc.perform(post(url).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puzzleId\":" + puzzleId + ",\"nota\":\"bonito\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.orden").value(1));

        mvc.perform(get(url).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].puzzle.fen").value("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1"));

        mvc.perform(put(url + "/" + puzzleId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orden\":4,\"nota\":\"repasar\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orden").value(4));

        mvc.perform(delete(url + "/" + puzzleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());

        mvc.perform(delete(url + "/" + puzzleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void validaciones() throws Exception {
        String url = "/api/colecciones/" + coleccionId + "/puzzles";

        mvc.perform(post(url).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"orden\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.puzzleId").exists())
                .andExpect(jsonPath("$.errores.orden").exists());

        mvc.perform(post(url).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"puzzleId\":999999}"))
                .andExpect(status().isNotFound());

        String cuerpo = "{\"puzzleId\":" + puzzleId + "}";
        mvc.perform(post(url).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isCreated());
        mvc.perform(post(url).header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isConflict());

        mvc.perform(put(url + "/" + puzzleId).header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nota\":\"" + "x".repeat(201) + "\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.orden").exists())
                .andExpect(jsonPath("$.errores.nota").exists());

        mvc.perform(put(url + "/999999").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"orden\":1}"))
                .andExpect(status().isNotFound());

        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(cuerpo))
                .andExpect(status().isUnauthorized());

        String otro = registrar("jugador2", "jugador2@test.com");
        mvc.perform(get(url).header("Authorization", "Bearer " + otro)).andExpect(status().isForbidden());
        mvc.perform(delete(url + "/" + puzzleId).header("Authorization", "Bearer " + otro))
                .andExpect(status().isForbidden());
    }

    private String registrar(String nombre, String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"" + nombre + "\",\"email\":\"" + email
                                + "\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode nodo = json.readTree(respuesta);
        return nodo.get("token").asText();
    }
}
