package com.udea.inventario.controller;

import com.udea.inventario.dto.AuthResponse;
import com.udea.inventario.dto.LoginRequest;
import com.udea.inventario.dto.RegisterRequest;
import com.udea.inventario.dto.UsuarioDTO;
import com.udea.inventario.mapper.DomainMapper;
import com.udea.inventario.repository.UsuarioRepository;
import com.udea.inventario.security.CurrentUser;
import com.udea.inventario.service.AuthService;
import com.udea.inventario.exception.ResourceNotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints de autenticación: registro, inicio de sesión y consulta de la cuenta actual.
 */
@RestController
@RequestMapping("/v1/auth")
@Tag(name = "Autenticación", description = "Registro, inicio de sesión y sesión actual")
public class AuthController {

    private final AuthService authService;
    private final UsuarioRepository usuarioRepository;

    public AuthController(AuthService authService, UsuarioRepository usuarioRepository) {
        this.authService = authService;
        this.usuarioRepository = usuarioRepository;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Registra una cuenta nueva y devuelve un token de acceso")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    @Operation(summary = "Inicia sesión y devuelve un token de acceso")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    @Operation(summary = "Devuelve los datos de la cuenta autenticada")
    public UsuarioDTO me() {
        Long usuarioId = CurrentUser.principal().getUsuarioId();
        return usuarioRepository.findById(usuarioId)
                .map(DomainMapper::toDto)
                .orElseThrow(() -> ResourceNotFoundException.of("Usuario", usuarioId));
    }
}
