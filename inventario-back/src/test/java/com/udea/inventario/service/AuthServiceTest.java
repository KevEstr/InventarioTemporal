package com.udea.inventario.service;

import com.udea.inventario.dto.AuthResponse;
import com.udea.inventario.dto.LoginRequest;
import com.udea.inventario.dto.RegisterRequest;
import com.udea.inventario.exception.BusinessException;
import com.udea.inventario.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AuthServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registroCreaCuentaConContrasenaCifradaYTokenYResponsable() {
        AuthResponse res = authService.registrar(new RegisterRequest(
                "ana.perez@udea.edu.co", "Password123", "Ana", "Pérez",
                "Facultad de Ingeniería", "Decanatura"));

        assertThat(res.token()).isNotBlank();
        assertThat(res.usuario().correo()).isEqualTo("ana.perez@udea.edu.co");
        assertThat(res.usuario().responsableId()).isNotNull();

        var usuario = usuarioRepository.findByCorreo("ana.perez@udea.edu.co").orElseThrow();
        // La contraseña nunca se guarda en texto plano.
        assertThat(usuario.getPasswordHash()).isNotEqualTo("Password123");
        assertThat(passwordEncoder.matches("Password123", usuario.getPasswordHash())).isTrue();
    }

    @Test
    void noPermiteRegistrarDosVecesElMismoCorreo() {
        authService.registrar(new RegisterRequest(
                "duplicado@udea.edu.co", "Password123", "Uno", "Uno",
                "Facultad de Ingeniería", "Decanatura"));
        assertThatThrownBy(() -> authService.registrar(new RegisterRequest(
                "duplicado@udea.edu.co", "Otra1234", "Dos", "Dos",
                "Facultad de Ingeniería", "Decanatura")))
                .isInstanceOf(BusinessException.class);
    }

    @Test
    void loginConCredencialesCorrectasDevuelveToken() {
        authService.registrar(new RegisterRequest(
                "login.ok@udea.edu.co", "Password123", "Luis", "Gómez",
                "Facultad de Ingeniería", "Decanatura"));

        AuthResponse res = authService.login(new LoginRequest("login.ok@udea.edu.co", "Password123"));
        assertThat(res.token()).isNotBlank();
    }

    @Test
    void loginConContrasenaIncorrectaFalla() {
        authService.registrar(new RegisterRequest(
                "login.bad@udea.edu.co", "Password123", "Luis", "Gómez",
                "Facultad de Ingeniería", "Decanatura"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("login.bad@udea.edu.co", "incorrecta")))
                .isInstanceOf(BusinessException.class);
    }
}
