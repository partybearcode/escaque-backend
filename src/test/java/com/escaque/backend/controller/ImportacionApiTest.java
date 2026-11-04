package com.escaque.backend.controller;

import com.escaque.backend.entity.Rol;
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
class ImportacionApiTest {

    private static final String CUERPO = """
            {"nombre": "Mis partidas", "fuente": "mis.pgn",
             "puzzles": [
               {"fen": "6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "solucion": "a1a8"},
               {"fen": "6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "solucion": "a1a8"},
               {"fen": "7k/6pp/8/8/8/8/8/1Q4K1 w - - 0 1", "solucion": "b1b8", "rating": 900}
             ]}
            """;

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private PuzzleRepository puzzleRepository;
    @Autowired private EntityManager em;
    @Autowired private UsuarioRepository usuarioRepository;

    private String token;
    private String tokenUsuario;

    @BeforeEach
    void preparar() throws Exception {
        tokenUsuario = registrar("usuario", "usu@test.com");
        registrar("importador", "imp@test.com");
        var admin = usuarioRepository.findByEmail("imp@test.com").orElseThrow();
        admin.setRol(Rol.ADMIN);
        usuarioRepository.flush();
        String respuesta = mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"imp@test.com\",\"contrasena\":\"secreta123\"}"))
                .andReturn().getResponse().getContentAsString();
        token = json.readTree(respuesta).get("token").asText();
    }

    private String registrar(String nombre, String email) throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"" + nombre + "\",\"email\":\"" + email + "\",\"contrasena\":\"secreta123\"}"))
                .andReturn().getResponse().getContentAsString();
        return json.readTree(respuesta).get("token").asText();
    }

    @Test
    void unUsuarioNormalNoPuedeImportar() throws Exception {
        mvc.perform(post("/api/colecciones/importar").header("Authorization", "Bearer " + tokenUsuario)
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/colecciones/importadas").header("Authorization", "Bearer " + tokenUsuario))
                .andExpect(status().isForbidden());
    }

    @Test
    void importarListarYBorrarConSusPuzzles() throws Exception {
        long antes = puzzleRepository.count();

        String respuesta = mvc.perform(post("/api/colecciones/importar").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content(CUERPO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.importada").value(true))
                .andExpect(jsonPath("$.oficial").value(true))
                .andExpect(jsonPath("$.publica").value(true))
                .andExpect(jsonPath("$.numPuzzles").value(2))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(respuesta).get("id").asLong();
        assertThat(puzzleRepository.count()).isEqualTo(antes + 2);

        mvc.perform(get("/api/colecciones/importadas").header("Authorization", "Bearer " + token))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/colecciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ratingMedio").value(1050))
                .andExpect(jsonPath("$.dificultad").value("FACIL"));
        mvc.perform(get("/api/colecciones?dificultad=FACIL&texto=Mis partidas"))
                .andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/colecciones?dificultad=DIFICIL&texto=Mis partidas"))
                .andExpect(jsonPath("$.totalElements").value(0));

        em.flush();
        em.clear();
        mvc.perform(delete("/api/colecciones/" + id).header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        assertThat(puzzleRepository.count()).isEqualTo(antes);
    }

    @Test
    void validaLosPuzzles() throws Exception {
        mvc.perform(post("/api/colecciones/importar").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"x\",\"puzzles\":[{\"fen\":\"\",\"solucion\":\"Qh5#\",\"rating\":50}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores['puzzles[0].fen']").exists())
                .andExpect(jsonPath("$.errores['puzzles[0].solucion']").exists())
                .andExpect(jsonPath("$.errores['puzzles[0].rating']").exists());

        mvc.perform(post("/api/colecciones/importar").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Vacia\",\"puzzles\":[]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.puzzles").exists());
    }
}
