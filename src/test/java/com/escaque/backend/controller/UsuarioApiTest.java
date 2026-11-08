package com.escaque.backend.controller;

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
class UsuarioApiTest {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    private String token;

    @BeforeEach
    void preparar() throws Exception {
        String respuesta = mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"ana\",\"email\":\"Ana@Test.com\",\"contrasena\":\"secreta123\",\"nivelPreferido\":\"MEDIA\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.email").value("ana@test.com"))
                .andExpect(jsonPath("$.usuario.nivelPreferido").value("MEDIA"))
                .andReturn().getResponse().getContentAsString();
        token = json.readTree(respuesta).get("token").asText();
    }

    @Test
    void disponibilidadDeEmailYNombre() throws Exception {
        mvc.perform(get("/api/auth/disponibilidad?email=ana@test.com&nombreUsuario=otro"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.emailLibre").value(false))
                .andExpect(jsonPath("$.nombreUsuarioLibre").value(true));
    }

    @Test
    void registroRepetidoDevuelveConflicto() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"ana2\",\"email\":\"ana@test.com\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Ya existe una cuenta con ese email"));
    }

    @Test
    void loginCorrectoEIncorrecto() throws Exception {
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.com\",\"contrasena\":\"secreta123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.com\",\"contrasena\":\"otra12345\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void leerActualizarYEliminarLaCuenta() throws Exception {
        mvc.perform(get("/api/usuarios/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value("ana"))
                .andExpect(jsonPath("$.creadoEn").isNotEmpty());

        mvc.perform(put("/api/usuarios/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"ana_g\",\"email\":\"ana.g@test.com\",\"nivelPreferido\":\"DIFICIL\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreUsuario").value("ana_g"))
                .andExpect(jsonPath("$.nivelPreferido").value("DIFICIL"));

        mvc.perform(delete("/api/usuarios/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/auth/disponibilidad?email=ana.g@test.com"))
                .andExpect(jsonPath("$.emailLibre").value(true));
    }

    @Test
    void actualizarConEmailDeOtraCuentaDevuelveConflicto() throws Exception {
        mvc.perform(post("/api/auth/registro").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombreUsuario\":\"luis\",\"email\":\"luis@test.com\",\"contrasena\":\"secreta123\"}"));
        mvc.perform(put("/api/usuarios/me").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombreUsuario\":\"ana\",\"email\":\"luis@test.com\",\"nivelPreferido\":\"FACIL\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void cambiarContrasena() throws Exception {
        mvc.perform(put("/api/usuarios/me/contrasena").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contrasenaActual\":\"mala12345\",\"contrasenaNueva\":\"nueva12345\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasenaActual").value("La contraseña actual no es correcta"));

        mvc.perform(put("/api/usuarios/me/contrasena").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contrasenaActual\":\"secreta123\",\"contrasenaNueva\":\"sinnumeros\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errores.contrasenaNueva").value("La contraseña debe tener al menos una letra y un número"));

        mvc.perform(put("/api/usuarios/me/contrasena").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"contrasenaActual\":\"secreta123\",\"contrasenaNueva\":\"nueva12345\"}"))
                .andExpect(status().isNoContent());

        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"ana@test.com\",\"contrasena\":\"nueva12345\"}"))
                .andExpect(status().isOk());
    }

    @Test
    void sinTokenNoSePuedeLeerElPerfil() throws Exception {
        mvc.perform(get("/api/usuarios/me")).andExpect(status().isUnauthorized());
    }
}
