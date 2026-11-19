package com.escaque.backend.config;

import com.escaque.backend.entity.Coleccion;
import com.escaque.backend.entity.ColeccionPuzzle;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Rol;
import com.escaque.backend.entity.Tema;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.repository.ColeccionRepository;
import com.escaque.backend.repository.PuzzleRepository;
import com.escaque.backend.repository.TemaRepository;
import com.escaque.backend.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
public class CargaInicial implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private final UsuarioRepository usuarioRepository;
    private final PuzzleRepository puzzleRepository;
    private final TemaRepository temaRepository;
    private final ColeccionRepository coleccionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${escaque.datos.cargar}")
    private boolean cargar;

    @Value("${escaque.admin.email}")
    private String adminEmail;

    @Value("${escaque.admin.contrasena}")
    private String adminContrasena;

    public CargaInicial(UsuarioRepository usuarioRepository, PuzzleRepository puzzleRepository,
                        TemaRepository temaRepository, ColeccionRepository coleccionRepository,
                        PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.puzzleRepository = puzzleRepository;
        this.temaRepository = temaRepository;
        this.coleccionRepository = coleccionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) throws IOException {
        if (!cargar) {
            return;
        }
        crearAdmin();
        if (puzzleRepository.count() == 0) {
            cargarPuzzles();
        }
    }

    private void crearAdmin() {
        if (usuarioRepository.existsByRol(Rol.ADMIN)) {
            return;
        }
        Usuario admin = new Usuario("admin", adminEmail, passwordEncoder.encode(adminContrasena));
        admin.setRol(Rol.ADMIN);
        usuarioRepository.save(admin);
        log.info("Creado el administrador {}", adminEmail);
    }

    private void cargarPuzzles() throws IOException {
        Map<String, Tema> temas = new HashMap<>();
        temaRepository.findAll().forEach(t -> temas.put(t.getCodigo(), t));

        Map<String, Puzzle> puzzles = new HashMap<>();
        Map<String, Coleccion> colecciones = new LinkedHashMap<>();

        var recurso = new ClassPathResource("datos/tactica.csv");
        try (var lector = new BufferedReader(new InputStreamReader(recurso.getInputStream(), StandardCharsets.UTF_8))) {
            lector.readLine();
            String linea;
            while ((linea = lector.readLine()) != null) {
                String[] c = linea.split(";");
                String clave = c[3] + "|" + c[4];
                Puzzle puzzle = puzzles.get(clave);
                if (puzzle == null) {
                    puzzle = new Puzzle(c[3], c[4], Integer.parseInt(c[5]), c[2]);
                    for (String codigo : c[6].split(" ")) {
                        puzzle.getTemas().add(temas.get(codigo));
                    }
                    puzzleRepository.save(puzzle);
                    puzzles.put(clave, puzzle);
                }
                Coleccion coleccion = colecciones.computeIfAbsent(c[0], nombre ->
                        coleccionRepository.save(new Coleccion(nombre, "Ejercicios de " + nombre, true, null)));
                coleccion.getPuzzles().add(new ColeccionPuzzle(coleccion, puzzle, Integer.parseInt(c[1]), null));
            }
        }
        log.info("Cargados {} puzzles en {} colecciones", puzzles.size(), colecciones.size());
    }
}
