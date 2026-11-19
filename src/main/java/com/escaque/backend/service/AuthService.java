package com.escaque.backend.service;

import com.escaque.backend.dto.AuthResponse;
import com.escaque.backend.dto.DisponibilidadDto;
import com.escaque.backend.dto.LoginRequest;
import com.escaque.backend.dto.RegistroRequest;
import com.escaque.backend.dto.UsuarioDto;
import com.escaque.backend.entity.Usuario;
import com.escaque.backend.exception.ConflictoException;
import com.escaque.backend.repository.UsuarioRepository;
import com.escaque.backend.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegistroRequest datos) {
        String email = datos.email().trim().toLowerCase();
        if (usuarioRepository.existsByEmail(email)) {
            throw new ConflictoException("Ya existe una cuenta con ese email");
        }
        if (usuarioRepository.existsByNombreUsuario(datos.nombreUsuario())) {
            throw new ConflictoException("Ese nombre de usuario ya está en uso");
        }
        Usuario usuario = new Usuario(datos.nombreUsuario(), email, passwordEncoder.encode(datos.contrasena()));
        if (datos.nivelPreferido() != null) {
            usuario.setNivelPreferido(datos.nivelPreferido());
        }
        usuarioRepository.save(usuario);
        return new AuthResponse(jwtService.generarToken(usuario), UsuarioDto.de(usuario));
    }

    @Transactional(readOnly = true)
    public DisponibilidadDto disponibilidad(String email, String nombreUsuario) {
        boolean emailLibre = email == null || email.isBlank()
                || !usuarioRepository.existsByEmail(email.trim().toLowerCase());
        boolean nombreLibre = nombreUsuario == null || nombreUsuario.isBlank()
                || !usuarioRepository.existsByNombreUsuario(nombreUsuario.trim());
        return new DisponibilidadDto(emailLibre, nombreLibre);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest datos) {
        Usuario usuario = usuarioRepository.findByEmail(datos.email().trim().toLowerCase())
                .filter(u -> passwordEncoder.matches(datos.contrasena(), u.getHashContrasena()))
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña incorrectos"));
        return new AuthResponse(jwtService.generarToken(usuario), UsuarioDto.de(usuario));
    }
}
