package com.udea.inventario.domain.entity;

import com.udea.inventario.domain.enums.EstadoBien;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Bien (activo fijo) del inventario.
 *
 * <p>La identidad de negocio de un bien es la combinación de código de activo y
 * número de inventario. El campo {@code responsableActual} apunta a quien tiene el
 * bien a cargo en este momento; cambia cuando un traslado se completa.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "bien",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_bien_codigo_inventario",
                columnNames = {"codigo_activo", "numero_inventario"}),
        indexes = {
                @Index(name = "idx_bien_numero_inventario", columnList = "numero_inventario"),
                @Index(name = "idx_bien_responsable", columnList = "responsable_actual_id"),
                @Index(name = "idx_bien_estado", columnList = "estado")
        }
)
public class Bien extends BaseEntity {

    /** Código del activo, p. ej. {@code 280100012702-0}. */
    @Column(name = "codigo_activo", nullable = false, length = 30)
    private String codigoActivo;

    /** Número de inventario, p. ej. {@code 118585}. Puede ser alfanumérico. */
    @Column(name = "numero_inventario", length = 30)
    private String numeroInventario;

    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "marca", length = 120)
    private String marca;

    @Column(name = "serial", length = 120)
    private String serial;

    @Column(name = "ubicacion", length = 60)
    private String ubicacion;

    @Column(name = "centro_costo", length = 30)
    private String centroCosto;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoBien estado = EstadoBien.ACTIVO;

    /** Nombre de la persona que tiene el bien físicamente (nota del responsable). */
    @Column(name = "tenedor_nombre", length = 200)
    private String tenedorNombre;

    /** Ubicación donde está el bien físicamente (nota del responsable). */
    @Column(name = "tenedor_ubicacion", length = 200)
    private String tenedorUbicacion;

    /** Responsable que tiene el bien a cargo actualmente. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_actual_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_bien_responsable"))
    private Responsable responsableActual;
}
