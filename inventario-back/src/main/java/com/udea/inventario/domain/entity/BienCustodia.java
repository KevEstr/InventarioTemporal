package com.udea.inventario.domain.entity;

import com.udea.inventario.domain.enums.MotivoCustodia;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Registro inmutable de cada cambio de custodia de un bien.
 *
 * <p>Se crea cada vez que un bien cambia de responsable (carga inicial, traslado
 * completado, reintegro formalizado). Permite reconstruir la cadena de custodia
 * completa sin depender de tablas de auditoría externas.</p>
 *
 * <p>Los campos {@code responsableAnterior} y {@code documentoId} son opcionales:
 * en la carga inicial no hay responsable previo ni documento asociado.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "bien_custodia",
        indexes = {
                @Index(name = "idx_custodia_bien", columnList = "bien_id"),
                @Index(name = "idx_custodia_responsable_nuevo", columnList = "responsable_nuevo_id"),
                @Index(name = "idx_custodia_created_at", columnList = "created_at")
        }
)
public class BienCustodia extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bien_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_custodia_bien"))
    private Bien bien;

    /** Responsable que tenía el bien antes del cambio. Nulo en la carga inicial. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "responsable_anterior_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_custodia_responsable_anterior"))
    private Responsable responsableAnterior;

    /** Nombre del responsable anterior en el momento del evento (snapshot). */
    @Column(name = "responsable_anterior_nombre", length = 200)
    private String responsableAnteriorNombre;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_nuevo_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_custodia_responsable_nuevo"))
    private Responsable responsableNuevo;

    /** Nombre del responsable nuevo en el momento del evento (snapshot). */
    @Column(name = "responsable_nuevo_nombre", nullable = false, length = 200)
    private String responsableNuevoNombre;

    /** Motivo del cambio de custodia. */
    @Enumerated(EnumType.STRING)
    @Column(name = "motivo", nullable = false, length = 30)
    private MotivoCustodia motivo;

    /**
     * ID del documento que originó el cambio (traslado, reintegro, etc.).
     * Nulo para carga inicial o cuando el documento no aplica.
     */
    @Column(name = "documento_id")
    private Long documentoId;

    /** Número legible del documento (ej. número de traslado, ticket de reintegro). */
    @Column(name = "documento_referencia", length = 100)
    private String documentoReferencia;

    /** Observaciones adicionales (p. ej. resultado del cruce manual, nombre reclamante). */
    @Column(name = "observaciones", length = 500)
    private String observaciones;
}
