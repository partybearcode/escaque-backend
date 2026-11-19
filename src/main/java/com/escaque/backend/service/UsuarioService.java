package com.escaque.backend.service;

import com.escaque.backend.dto.ActualizarUsuarioRequest;
import com.escaque.backend.dto.CambiarContrasenaRequest;
import com.escaque.backend.dto.EstadisticasDto;
import com.escaque.backend.dto.LogroDto;
import com.escaque.backend.dto.UsuarioDto;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.exception.CampoNoValidoException;
import com.escaque.backend.exception.ConflictoException;
import com.escaque.backend.exception.NoEncontradoException;
import com.escaque.backend.repository.IntentoRepository;
import com.escaque.backend.repository.UsuarioLogroRepository;
import com.escaque.backend.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final IntentoRepository intentoRepository;
    private final UsuarioLogroRepository usuarioLogroRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, IntentoRepository intentoRepository,
                          UsuarioLogroRepository usuarioLogroRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.intentoRepository = intentoRepository;
        this.usuarioLogroRepository = usuarioLogroRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new NoEncontradoException("No existe el usuario " + id));
    }

    public UsuarioDto perfil(Long id) {
        return UsuarioDto.de(buscar(id));
    }

    public EstadisticasDto estadisticas(Long id) {
        Usuario u = buscar(id);
        long intentos = intentoRepository.countByUsuarioId(id);
        long resueltos = intentoRepository.countByUsuarioIdAndResueltoTrue(id);
        int porcentaje = intentos == 0 ? 0 : (int) Math.round(resueltos * 100.0 / intentos);

        List<EstadisticasDto.PuntoRating> historial = intentoRepository.findTop50ByUsuarioIdOrderByRealizadoEnDesc(id)
                .reversed().stream()
                .map(i -> new EstadisticasDto.PuntoRating(i.getRealizadoEn(), i.getRatingDespues()))
                .toList();

        return new EstadisticasDto(u.getRating(), u.getXp(), u.getNivel(), u.getRachaActual(), u.getRachaMaxima(),
                intentos, resueltos, porcentaje, historial);
    }

    public List<LogroDto> logros(Long id) {
        return usuarioLogroRepository.buscarPorUsuario(id).stream()
                .map(ul -> LogroDto.de(ul.getLogro(), ul.getConseguidoEn()))
                .toList();
    }

    @Transactional
    public UsuarioDto actualizar(Long id, ActualizarUsuarioRequest datos) {
        Usuario usuario = buscar(id);
        String email = datos.email().trim().toLowerCase();
        String nombre = datos.nombreUsuario().trim();
        if (!email.equals(usuario.getEmail()) && usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese email");
        }
        if (!nombre.equals(usuario.getNombreUsuario()) && usuarioRepository.existsByNombreUsuario(nombre)) {
            throw new ConflictoException("Ese nombre de usuario ya está en uso");
        }
        usuario.setEmail(email);
        usuario.setNombreUsuario(nombre);
        usuario.setNivelPreferido(datos.nivelPreferido());
        return UsuarioDto.de(usuario);
    }

    @Transactional
    public void cambiarContrasena(Long id, CambiarContrasenaRequest datos) {
        Usuario usuario = buscar(id);
        if (!passwordEncoder.matches(datos.contrasenaActual(), usuario.getHashContrasena())) {
            throw new CampoNoValidoException("contrasenaActual", "La contraseña actual no es correcta");
        }
        usuario.setHashContrasena(passwordEncoder.encode(datos.contrasenaNueva()));
    }

    @Transactional
    public void eliminar(Long id) {
        usuarioRepository.delete(buscar(id));
    }
}
