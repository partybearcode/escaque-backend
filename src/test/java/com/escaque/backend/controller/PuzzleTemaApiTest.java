package com.escaque.backend.controller;

import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.TemaRepository;
import com.escaque.backend.repository.UsuarioRepository;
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
class PuzzleTemaApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private PuzzleRepository puzzleRepository;
    @Autowired private TemaRepository temaRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    private String tokenAdmin;
    private String tokenJugador;
    private String url;
    private long mateEn1;
    private long temaFinal;

    @BeforeEach
    void preparar() throws Exception {
        tokenJugador = registrar("jugador", "jugador@test.com");
        registrar("jefe", "jefe@test.com");
        var admin = usuarioRepository.findByEmail("jefe@test.com").orElseThrow();
        admin.setRol(Rol.ADMIN);
        usuarioRepository.flush();
        tokenAdmin = entrar("jefe@test.com");

        Puzzle puzzle = puzzleRepository.save(new Puzzle("6k1/5ppp/8/8/8/8/8/R5K1 w - - 0 1", "a1a8", 1000, "test"));
        url = "/api/puzzles/" + puzzle.getId() + "/temas";
        mateEn1 = temaRepository.findByCodigo("mate_en_1").orElseThrow().getId();
        temaFinal = temaRepository.findByCodigo("final").orElseThrow().getId();
    }

    @Test
    void anadirListarSustituirYQuitar() throws Exception {
        mvc.perform(post(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"temaId\":" + mateEn1 + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("mate_en_1"));

        mvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"temaIds\":[" + temaFinal + "]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].codigo").value("final"));

        mvc.perform(delete(url + "/" + temaFinal).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());

        mvc.perform(delete(url + "/" + temaFinal).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNotFound());
    }

    @Test
    void validaciones() throws Exception {
        mvc.perform(post(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.temaId").exists());

        mvc.perform(post(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"temaId\":999999}"))
                .andExpect(status().isNotFound());

        String cuerpo = "{\"temaId\":" + mateEn1 + "}";
        mvc.perform(post(url).header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isCreated());
        mvc.perform(post(url).header("Authorization", "Bearer " + tokenAdmin)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isConflict());

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.temaIds").exists());

        mvc.perform(post(url).header("Authorization", "Bearer " + tokenJugador)
                .contentType(MediaType.APPLICATION_JSON).content(cuerpo)).andExpect(status().isForbidden());
        mvc.perform(delete(url + "/" + mateEn1)).andExpect(status().isUnauthorized());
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
