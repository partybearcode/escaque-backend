package com.escaque.backend.service;

import com.escaque.backend.dto.IntentoRequest;
import com.escaque.backend.dto.IntentoResultadoDto;
import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.entity.Intento;
import com.escaque.backend.entity.Logro;
import com.escaque.backend.entity.Puzzle;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.entity.UsuarioLogro;
import com.escaque.backend.repository.IntentoRepository;
import com.escaque.backend.repository.LogroRepository;
import com.escaque.backend.repository.UsuarioLogroRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class IntentoService {

    private static final int K_USUARIO = 32;
    private static final int K_PUZZLE = 16;
    private static final int RATING_MIN = 100;
    private static final int RATING_MAX = 3500;

    private final IntentoRepository intentoRepository;
    private final LogroRepository logroRepository;
    private final UsuarioLogroRepository usuarioLogroRepository;
    private final UsuarioService usuarioService;
    private final PuzzleService puzzleService;

    public IntentoService(IntentoRepository intentoRepository, LogroRepository logroRepository,
                          UsuarioLogroRepository usuarioLogroRepository, UsuarioService usuarioService,
                          PuzzleService puzzleService) {
        this.intentoRepository = intentoRepository;
        this.logroRepository = logroRepository;
        this.usuarioLogroRepository = usuarioLogroRepository;
        this.usuarioService = usuarioService;
        this.puzzleService = puzzleService;
    }

    @Transactional
    public IntentoResultadoDto registrar(IntentoRequest datos, Long usuarioId) {
        Usuario usuario = usuarioService.buscar(usuarioId);
        Puzzle puzzle = puzzleService.buscar(datos.puzzleId());
        boolean resuelto = datos.resuelto();

        double esperado = 1.0 / (1.0 + Math.pow(10, (puzzle.getRating() - usuario.getRating()) / 400.0));
        double resultado = resuelto && datos.fallos() == 0 && datos.pistas() == 0 ? 1.0 : 0.0;
        int ratingAntes = usuario.getRating();
        int ratingDespues = limitar(ratingAntes + (int) Math.round(K_USUARIO * (resultado - esperado)));
        usuario.setRating(ratingDespues);
        puzzle.setRating(limitar(puzzle.getRating() - (int) Math.round(K_PUZZLE * (resultado - esperado))));

        int xp = 0;
        if (resuelto) {
            xp = resultado == 1.0 ? 10 : 5;
        }
        usuario.setXp(usuario.getXp() + xp);
        actualizarRacha(usuario);

        Intento intento = new Intento(usuario, puzzle, resuelto, datos.fallos(), datos.pistas(), datos.segundos());
        intento.setRatingAntes(ratingAntes);
        intento.setRatingDespues(ratingDespues);
        intento.setXpGanada(xp);
        intentoRepository.save(intento);

        List<LogroDto> nuevos = concederLogros(usuario);
        return new IntentoResultadoDto(resuelto, xp, ratingAntes, ratingDespues, usuario.getRachaActual(), nuevos);
    }

    private void actualizarRacha(Usuario usuario) {
        LocalDate hoy = LocalDate.now();
        LocalDate ultimo = usuario.getUltimoDiaJugado();
        if (hoy.equals(ultimo)) {
            return;
        }
        int racha = hoy.minusDays(1).equals(ultimo) ? usuario.getRachaActual() + 1 : 1;
        usuario.setRachaMaxima(Math.max(usuario.getRachaMaxima(), racha));
        usuario.setRachaActual(racha);
        usuario.setUltimoDiaJugado(hoy);
    }

    private List<LogroDto> concederLogros(Usuario usuario) {
        long resueltos = intentoRepository.countByUsuarioIdAndResueltoTrue(usuario.getId());
        List<LogroDto> nuevos = new ArrayList<>();
        for (Logro logro : logroRepository.findAll()) {
            if (usuarioLogroRepository.existsByUsuarioIdAndLogroId(usuario.getId(), logro.getId())) {
                continue;
            }
            long valor = switch (logro.getTipo()) {
                case RESUELTOS -> resueltos;
                case RACHA -> usuario.getRachaActual();
                case RATING -> usuario.getRating();
            };
            if (valor >= logro.getUmbral()) {
                UsuarioLogro conseguido = usuarioLogroRepository.save(new UsuarioLogro(usuario, logro));
                usuario.setXp(usuario.getXp() + logro.getXpRecompensa());
                nuevos.add(LogroDto.de(logro, conseguido.getConseguidoEn()));
            }
        }
        return nuevos;
    }

    private static int limitar(int rating) {
        return Math.max(RATING_MIN, Math.min(RATING_MAX, rating));
    }
}
