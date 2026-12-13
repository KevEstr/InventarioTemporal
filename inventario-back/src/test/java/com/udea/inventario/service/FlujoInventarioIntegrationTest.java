package com.udea.inventario.service;

import com.udea.inventario.domain.enums.EstadoBien;
import com.udea.inventario.domain.enums.EstadoTraslado;
import com.udea.inventario.dto.AuthResponse;
import com.udea.inventario.dto.CargaInventarioResultDTO;
import com.udea.inventario.dto.CrearTrasladoRequest;
import com.udea.inventario.dto.RegisterRequest;
import com.udea.inventario.dto.TrasladoDTO;
import com.udea.inventario.repository.ResponsableRepository;
import com.udea.inventario.support.ControlBienesTestFactory;
import com.udea.inventario.support.ControlBienesTestFactory.FilaBien;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifica el flujo de negocio completo con el modelo basado en cuentas:
 * <ol>
 *   <li>Víctor y Rubén registran su cuenta.</li>
 *   <li>Cada uno sube su inventario, que queda a nombre de su cuenta.</li>
 *   <li>Víctor genera y envía la solicitud de traslado hacia Rubén.</li>
 *   <li>Rubén sube su inventario actualizado incluyendo el bien trasladado.</li>
 *   <li>El sistema cruza automáticamente y reasigna la propiedad del bien.</li>
 * </ol>
 */
@SpringBootTest
class FlujoInventarioIntegrationTest {

    @Autowired
    private AuthService authService;
    @Autowired
    private InventarioService inventarioService;
    @Autowired
    private TrasladoService trasladoService;
    @Autowired
    private ResponsableRepository responsableRepository;

    private static final String COD_ACTIVO = "280100012702-0";
    private static final String INVENTARIO = "118585";

    @Test
    void flujoCompletoDeTrasladoConCruceAutomatico() {
        // 1) Registro de cuentas.
        AuthResponse victor = authService.registrar(new RegisterRequest(
                "victor@udea.edu.co", "Password123", "Victor", "Santamaria",
                "Facultad de Ingeniería", "Decanatura"));
        AuthResponse ruben = authService.registrar(new RegisterRequest(
                "ruben@udea.edu.co", "Password123", "Ruben", "Echavarria",
                "Facultad de Ingeniería", "DRAI"));
        Long idVictor = victor.usuario().responsableId();
        Long idRuben = ruben.usuario().responsableId();

        // 2) Víctor sube su inventario (los bienes quedan a su cuenta).
        inventarioService.cargarControlBienes(idVictor, excel(
                List.of(new FilaBien(COD_ACTIVO, INVENTARIO, "MONITOR DIGITAL"),
                        new FilaBien("280100099999-0", "999999", "OTRO BIEN"))));

        // Rubén sube su inventario inicial (sin el bien).
        inventarioService.cargarControlBienes(idRuben, excel(
                List.of(new FilaBien("280100088888-0", "888888", "BIEN PROPIO DE RUBEN"))));

        // Registrar correo del destino para poder enviar el traslado.
        var rubenResp = responsableRepository.findById(idRuben).orElseThrow();
        rubenResp.setCorreo("ruben.echavarria@udea.edu.co");
        responsableRepository.save(rubenResp);

        // 3) Víctor genera y envía la solicitud de traslado hacia Rubén.
        TrasladoDTO traslado = trasladoService.crear(idVictor, new CrearTrasladoRequest(
                "TR-100", null, idRuben, null, null, List.of(INVENTARIO)));

        trasladoService.enviar(traslado.id(), idVictor);
        assertThat(trasladoService.obtener(traslado.id()).estado()).isEqualTo(EstadoTraslado.ENVIADO);

        // El bien quedó marcado EN_TRASLADO y sigue a cargo de Víctor.
        assertThat(inventarioService.bienesDeResponsable(idVictor))
                .filteredOn(b -> INVENTARIO.equals(b.numeroInventario()))
                .singleElement()
                .satisfies(b -> assertThat(b.estado()).isEqualTo(EstadoBien.EN_TRASLADO));

        // 4) Rubén sube su inventario actualizado incluyendo el bien trasladado.
        CargaInventarioResultDTO resultado = inventarioService.cargarControlBienes(idRuben, excel(
                List.of(new FilaBien("280100088888-0", "888888", "BIEN PROPIO DE RUBEN"),
                        new FilaBien(COD_ACTIVO, INVENTARIO, "MONITOR DIGITAL"))));

        // 5) El sistema completó el traslado automáticamente y reasignó la propiedad.
        assertThat(resultado.trasladosCompletados()).hasSize(1);
        assertThat(resultado.trasladosCompletados().get(0).bienesTransferidos()).isEqualTo(1);
        assertThat(trasladoService.obtener(traslado.id()).estado()).isEqualTo(EstadoTraslado.COMPLETADO);

        // El bien ya no está a cargo de Víctor y ahora pertenece a Rubén, en estado ACTIVO.
        assertThat(inventarioService.bienesDeResponsable(idVictor))
                .noneMatch(b -> INVENTARIO.equals(b.numeroInventario()));
        assertThat(inventarioService.bienesDeResponsable(idRuben))
                .filteredOn(b -> INVENTARIO.equals(b.numeroInventario()))
                .singleElement()
                .satisfies(b -> assertThat(b.estado()).isEqualTo(EstadoBien.ACTIVO));
    }

    private ByteArrayInputStream excel(List<FilaBien> bienes) {
        // El encabezado del Excel ya no determina el propietario; basta con bienes válidos.
        return new ByteArrayInputStream(ControlBienesTestFactory.crear(
                "00000000", "0", "IGNORADO", "Dependencia", "21310001", bienes));
    }
}
