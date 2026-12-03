package com.escaque.backend.controller;

import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.UsuarioLogro;
import com.escaque.backend.repository.LogroRepository;
import com.escaque.backend.repository.UsuarioLogroRepository;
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
class LogroApiTest {

    private static final String LOGRO = """
            {"codigo":"RESUELTOS_7","nombre":"Siete de siete","descripcion":"Resuelve 7 puzzles",
             "tipo":"RESUELTOS","umbral":7,"xpRecompensa":30}""";

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private EntityManager em;
    @Autowired private LogroRepository logroRepository;
    @Autowired private UsuarioLogroRepository usuarioLogroRepository;
    @Autowired private UsuarioRepository usuarioRepository;

    private String tokenAdmin;
    private String tokenJugador;

    @BeforeEach
    void preparar() throws Exception {
        tokenJugador = registrar("jugador", "jugador@test.com");
        registrar("jefe", "jefe@test.com");
        var admin = usuarioRepository.findByEmail("jefe@test.com").orElseThrow();
        admin.setRol(Rol.ADMIN);
        usuarioRepository.flush();
        tokenAdmin = entrar("jefe@test.com");
    }

    @Test
    void crearLeerActualizarYBorrar() throws Exception {
        String creado = mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("RESUELTOS_7"))
                .andReturn().getResponse().getContentAsString();
        long id = json.readTree(creado).get("id").asLong();
        String url = "/api/logros/" + id;

        mvc.perform(get(url).header("Authorization", "Bearer " + tokenJugador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.umbral").value(7));

        mvc.perform(get("/api/logros").header("Authorization", "Bearer " + tokenJugador))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo == 'RESUELTOS_7')]").exists());

        mvc.perform(put(url).header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGRO.replace("Siete de siete", "Racha de siete").replace("\"umbral\":7", "\"umbral\":8")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Racha de siete"))
                .andExpect(jsonPath("$.umbral").value(8));

        var jugador = usuarioRepository.findByEmail("jugador@test.com").orElseThrow();
        usuarioLogroRepository.save(new UsuarioLogro(jugador, logroRepository.findById(id).orElseThrow()));
        em.flush();
        em.clear();

        mvc.perform(delete(url).header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isNoContent());
        em.flush();
        em.clear();

        assertThat(logroRepository.findById(id)).isEmpty();
        assertThat(usuarioLogroRepository.existsByUsuarioIdAndLogroId(jugador.getId(), id)).isFalse();
        mvc.perform(get(url).header("Authorization", "Bearer " + tokenJugador)).andExpect(status().isNotFound());
    }

    @Test
    void validacionesYPermisos() throws Exception {
        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.nombre").exists())
                .andExpect(jsonPath("$.errores.tipo").exists())
                .andExpect(jsonPath("$.errores.umbral").exists());

        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(LOGRO.replace("RESUELTOS_7", "mal codigo").replace("\"umbral\":7", "\"umbral\":0")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.codigo").exists())
                .andExpect(jsonPath("$.errores.umbral").exists());

        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO.replace("RESUELTOS\",", "INVENTADO\",")))
                .andExpect(status().isBadRequest());

        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO))
                .andExpect(status().isConflict());

        mvc.perform(put("/api/logros/999999").header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO))
                .andExpect(status().isNotFound());

        mvc.perform(post("/api/logros").header("Authorization", "Bearer " + tokenJugador)
                        .contentType(MediaType.APPLICATION_JSON).content(LOGRO))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/logros")).andExpect(status().isUnauthorized());
        mvc.perform(delete("/api/logros/1")).andExpect(status().isUnauthorized());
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
