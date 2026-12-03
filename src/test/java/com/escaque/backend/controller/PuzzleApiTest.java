package com.escaque.backend.controller;

import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.repository.ColeccionPuzzleRepository;
import com.escaque.backend.repository.ColeccionRepository;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class PuzzleApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private EntityManager em;
    @Autowired private PuzzleRepository puzzleRepository;
    @Autowired private ColeccionRepository coleccionRepository;
    @Autowired private ColeccionPuzzleRepository coleccionPuzzleRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    private String tokenAdmin;
    private String tokenJugador;
    private Puzzle puzzle;
    private String url;

    @BeforeEach
    void preparar() throws Exception {
        tokenJugador = registrar("jugador", "jugador@test.com");
        registrar("jefe", "jefe@test.com");
        var admin = usuarioRepository.findByEmail("jefe@test.com").orElseThrow();
        admin.setRol(Rol.ADMIN);
        usuarioRepository.flush();
        tokenAdmin = entrar("jefe@test.com");

        puzzle = puzzleRepository.save(new Puzzle("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1000, "test"));
        url = "/api/puzzles/" + puzzle.getId();
    }

    @Test
    void crearLeerActualizarYBorrar() throws Exception {
        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(1000));

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":1350,\"fuente\":\"Revisado\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rating").value(1350))
                .andExpect(jsonPath("$.fuente").value("Revisado"));

        Coleccion coleccion = coleccionRepository.save(new Coleccion("Con el puzzle", null, true, null));
        coleccionPuzzleRepository.save(new ColeccionPuzzle(coleccion, puzzle, 1, null));
        em.flush();
        em.clear();

        mvc.perform(delete(url).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        em.flush();
        em.clear();

        assertThat(puzzleRepository.findById(puzzle.getId())).isEmpty();
        assertThat(coleccionPuzzleRepository.countByColeccionId(coleccion.getId())).isZero();
        mvc.perform(get(url)).andExpect(status().isNotFound());
    }

    @Test
    void validacionesYPermisos() throws Exception {
        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":50}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rating").exists());

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.rating").exists());

        mvc.perform(put("/api/puzzles/999999").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":1200}"))
                .andExpect(status().isNotFound());

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenJugador)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"rating\":1200}"))
                .andExpect(status().isForbidden());

        mvc.perform(delete(url)).andExpect(status().isUnauthorized());
        mvc.perform(delete(url).header("Authorization", "Bearer " + tokenJugador)).andExpect(status().isForbidden());
    }

    private String registrar(String nombre, String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"" + nombre + "\",\"email\":\"" + email
                                + "\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("token").asText();
    }

    private String entrar(String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"" + email + "\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("token").asText();
    }
}
