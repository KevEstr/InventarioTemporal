package com.udea.inventario.domain.entity;

import com.udea.inventario.domain.enums.EstadoTraslado;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Solicitud de traslado de uno o más bienes desde un responsable origen hacia un
 * responsable destino.
 *
 * <p>Cuando el responsable origen vuelve a cargar su «Control de Bienes» sin estos
 * bienes y el destino los reporta en el suyo, el sistema completa el traslado de
 * forma automática y reasigna la propiedad de los bienes.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "traslado",
        indexes = {
                @Index(name = "idx_traslado_numero", columnList = "numero"),
                @Index(name = "idx_traslado_estado", columnList = "estado")
        }
)
public class Traslado extends BaseEntity {

    /** Consecutivo del traslado («Traslado Nro.»). */
    @Column(name = "numero", length = 30)
    private String numero;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDate fechaSolicitud;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoTraslado estado = EstadoTraslado.BORRADOR;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "origen_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_traslado_origen"))
    private Responsable origen;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "destino_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_traslado_destino"))
    private Responsable destino;

    @OneToMany(mappedBy = "traslado", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "orden")
    private List<TrasladoItem> items = new ArrayList<>();

    /** Momento en que el documento fue enviado por correo, si aplica. */
    @Column(name = "enviado_at")
    private java.time.Instant enviadoAt;

    /** Momento en que el traslado se completó (cruce automático), si aplica. */
    @Column(name = "completado_at")
    private java.time.Instant completadoAt;

    /** Agrega un ítem a la solicitud manteniendo la relación bidireccional. */
    public void addItem(TrasladoItem item) {
        item.setTraslado(this);
        this.items.add(item);
    }
}
