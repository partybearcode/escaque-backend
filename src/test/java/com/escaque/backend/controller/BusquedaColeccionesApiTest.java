package com.escaque.backend.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class BusquedaColeccionesApiTest {

    @Autowired private MockMvc mvc;

    @Test
    void filtraPorNumeroDePuzzlesYOrdenaPorNombre() throws Exception {
        mvc.perform(get("/api/colecciones").param("minPuzzles", "1").param("maxPuzzles", "10000").param("orden", "nombre"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    void rechazaUnRangoAlReves() throws Exception {
        mvc.perform(get("/api/colecciones").param("minPuzzles", "50").param("maxPuzzles", "10"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("El mínimo de puzzles no puede ser mayor que el máximo"));
    }

    @Test
    void rechazaUnOrdenDesconocido() throws Exception {
        mvc.perform(get("/api/colecciones").param("orden", "precio")).andExpect(status().isBadRequest());
    }
}
