package com.udea.inventario;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Punto de entrada de la aplicación de gestión de inventarios de bienes muebles.
 *
 * <p>El sistema soporta el flujo completo de administración de activos fijos por
 * responsable: carga del inventario desde Excel, detección de bienes en poder de
 * terceros, generación de solicitudes de traslado/reintegro y el cruce automático
 * de propiedad cuando un responsable actualiza su inventario.</p>
 */
@EnableAsync
@SpringBootApplication
public class InventarioBackApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventarioBackApplication.class, args);
    }
}
