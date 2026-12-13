package com.udea.inventario.service;

import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoReintegro;
import com.udea.inventario.dto.AuthResponse;
import com.udea.inventario.dto.CrearReintegroRequest;
import com.udea.inventario.dto.RegisterRequest;
import com.udea.inventario.dto.ReintegroDTO;
import com.udea.inventario.support.ControlBienesTestFactory;
import com.udea.inventario.support.ControlBienesTestFactory.FilaBien;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class ReintegroServiceTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private InventarioService inventarioService;
    @Autowired
    private ReintegroService reintegroService;

    @Test
    void flujoDeReintegroConTicket() {
        AuthResponse cuenta = authService.registrar(new RegisterRequest(
                "reintegro@udea.edu.co", "Password123", "Ana", "Lopez",
                "Facultad de Ingeniería", "DRAI"));
        Long responsableId = cuenta.usuario().responsableId();

        inventarioService.cargarControlBienes(responsableId, new ByteArrayInputStream(
                ControlBienesTestFactory.crear("0", "0", "X", "Dep", "21310001",
                        List.of(new FilaBien("280100077777-0", "777666", "MONITOR")))));

        // 1) Crear reintegro: queda PENDIENTE_TICKET y el bien EN_REINTEGRO.
        ReintegroDTO reintegro = reintegroService.crear(responsableId,
                new CrearReintegroRequest(null, "2195526", "19-323", List.of("777666")));
        assertThat(reintegro.estado()).isEqualTo(EstadoReintegro.PENDIENTE_TICKET);
        assertThat(reintegro.numeroTicket()).isNull();
        assertThat(inventarioService.bienesDeResponsable(responsableId))
                .singleElement()
                .satisfies(b -> assertThat(b.estado()).isEqualTo(EstadoBien.EN_REINTEGRO));

        // El conteo de pendientes refleja 1.
        assertThat(reintegroService.contarPendientesTicket(responsableId)).isEqualTo(1);

        // 2) Registrar ticket: pasa a REINTEGRADO y el bien queda REINTEGRADO.
        ReintegroDTO formalizado = reintegroService.registrarTicket(
                reintegro.id(), responsableId, "SOL-2026-001");
        assertThat(formalizado.estado()).isEqualTo(EstadoReintegro.REINTEGRADO);
        assertThat(formalizado.numeroTicket()).isEqualTo("SOL-2026-001");
        assertThat(reintegroService.contarPendientesTicket(responsableId)).isZero();
        assertThat(inventarioService.bienesDeResponsable(responsableId))
                .singleElement()
                .satisfies(b -> assertThat(b.estado()).isEqualTo(EstadoBien.REINTEGRADO));
    }

    @Test
    void noPermiteReintegrarUnBienQueNoEstaDisponible() {
        AuthResponse cuenta = authService.registrar(new RegisterRequest(
                "reintegro2@udea.edu.co", "Password123", "Beto", "Ramirez",
                "Facultad de Ingeniería", "DRAI"));
        Long responsableId = cuenta.usuario().responsableId();

        inventarioService.cargarControlBienes(responsableId, new ByteArrayInputStream(
                ControlBienesTestFactory.crear("0", "0", "X", "Dep", "21310001",
                        List.of(new FilaBien("280100099999-0", "999888", "MONITOR")))));

        // Primer reintegro deja el bien EN_REINTEGRO.
        reintegroService.crear(responsableId,
                new CrearReintegroRequest(null, null, null, List.of("999888")));

        // Un segundo intento sobre el mismo bien debe fallar.
        assertThatThrownBy(() -> reintegroService.crear(responsableId,
                new CrearReintegroRequest(null, null, null, List.of("999888"))))
                .hasMessageContaining("no está disponible");
    }
}
