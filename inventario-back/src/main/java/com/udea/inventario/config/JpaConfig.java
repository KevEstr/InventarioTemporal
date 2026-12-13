package com.udea.inventario.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Habilita la auditoría de JPA para poblar automáticamente los campos
 * {@code createdAt} y {@code updatedAt} de {@code BaseEntity}.
 */
@Configuration
@EnableJpaAuditing
public class JpaConfig {
}
