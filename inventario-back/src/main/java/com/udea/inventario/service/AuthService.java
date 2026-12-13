package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.domain.entity.Usuario;
import com.udea.inventario.dto.AuthResponse;
import com.udea.inventario.dto.LoginRequest;
import com.udea.inventario.dto.RegisterRequest;
import com.udea.inventario.dto.UsuarioDTO;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.ResponsableRepository;
import com.udea.inventario.repository.UsuarioRepository;
import com.udea.inventario.security.JwtService;
import com.udea.inventario.util.NormalizadorTexto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Servicio de autenticación: registro de cuentas e inicio de sesión.
 *
 * <p>El registro crea la cuenta {@link Usuario} y su {@link Responsable} asociado en
 * una sola transacción. Las contraseñas se cifran con BCrypt. El inicio de sesión
 * delega la verificación de credenciales en el {@link AuthenticationManager} de Spring
 * Security y, si es correcta, emite un token JWT.</p>
 */
@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final UsuarioRepository usuarioRepository;
    private final ResponsableRepository responsableRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository,
                       ResponsableRepository responsableRepository,
                       PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager,
                       JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.responsableRepository = responsableRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        String correo = request.correo().trim().toLowerCase();
        if (usuarioRepository.existsByCorreo(correo)) {
            throw new BusinessException("Ya existe una cuenta registrada con este correo");
        }

        // Buscar si ya existe un responsable con este correo (creado manualmente en un traslado).
        // Si existe, lo reutilizamos para que el usuario herede sus traslados/bienes.
        Responsable responsable = responsableRepository.findByCorreo(correo).orElse(null);

        if (responsable != null) {
            // Actualizar datos del responsable existente con los del registro
            responsable.setNombre("%s %s".formatted(request.nombres().trim(), request.apellidos().trim()));
            responsable.setFacultad(NormalizadorTexto.normalizarFacultad(request.facultad()));
            responsable.setDepartamento(NormalizadorTexto.normalizarDependencia(request.departamento()));
            responsable = responsableRepository.save(responsable);
            log.info("Responsable existente (id={}) vinculado a nueva cuenta '{}'",
                    responsable.getId(), correo);
        } else {
            // Crear nuevo responsable
            responsable = new Responsable();
            responsable.setNombre("%s %s".formatted(request.nombres().trim(), request.apellidos().trim()));
            responsable.setCorreo(correo);
            responsable.setFacultad(NormalizadorTexto.normalizarFacultad(request.facultad()));
            responsable.setDepartamento(NormalizadorTexto.normalizarDependencia(request.departamento()));
            responsable = responsableRepository.save(responsable);
        }

        Usuario usuario = new Usuario();
        usuario.setCorreo(correo);
        usuario.setPasswordHash(passwordEncoder.encode(request.password()));
        usuario.setNombres(request.nombres().trim());
        usuario.setApellidos(request.apellidos().trim());
        usuario.setActivo(true);
        usuario.setResponsable(responsable);
        usuario = usuarioRepository.save(usuario);

        log.info("Cuenta registrada: {} (responsable id={})", correo, responsable.getId());
        return emitirToken(usuario);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String correo = request.correo().trim().toLowerCase();
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(correo, request.password()));
        } catch (BadCredentialsException ex) {
            throw new BusinessException("Correo o contraseña incorrectos");
        }

        Usuario usuario = usuarioRepository.findByCorreo(correo)
                .orElseThrow(() -> new BusinessException("Correo o contraseña incorrectos"));

        log.info("Inicio de sesión: {}", correo);
        return emitirToken(usuario);
    }

    private AuthResponse emitirToken(Usuario usuario) {
        String token = jwtService.generarToken(usuario.getCorreo(), usuario.getId());
        UsuarioDTO dto = DomainMapper.toDto(usuario);
        return AuthResponse.bearer(token, dto);
    }
}
