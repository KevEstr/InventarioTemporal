package com.udea.inventario.domain.entity;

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

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Aviso que hace una persona (el reportante) indicando que tiene en su poder bienes
 * de otro responsable y que este debería generar un reintegro. Es el equivalente de
 * {@link Reclamacion} pero para el flujo de reintegros.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "aviso_reintegro",
        indexes = {
                @Index(name = "idx_aviso_reintegro_destino", columnList = "responsable_destino_id"),
                @Index(name = "idx_aviso_reintegro_estado", columnList = "estado")
        }
)
public class AvisoReintegro extends BaseEntity {

    public enum Estado {
        PENDIENTE,
        ATENDIDO,
        RECHAZADO
    }

    /** Responsable a quien se le pide que genere el reintegro (dueño de los bienes). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_destino_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_aviso_reintegro_destino"))
    private Responsable responsableDestino;

    /** Persona que reporta que tiene los bienes (quien los tiene en bodega). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reportante_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_aviso_reintegro_reportante"))
    private Responsable reportante;

    @Column(name = "reportante_nombre", nullable = false, length = 200)
    private String reportanteNombre;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private Estado estado = Estado.PENDIENTE;

    /** Reintegro generado a partir de este aviso, una vez atendido. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reintegro_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_aviso_reintegro_reintegro"))
    private Reintegro reintegro;

    @Column(name = "atendido_at")
    private Instant atendidoAt;

    @OneToMany(mappedBy = "avisoReintegro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "orden")
    private List<AvisoReintegroItem> items = new ArrayList<>();

    public void addItem(AvisoReintegroItem item) {
        item.setAvisoReintegro(this);
        this.items.add(item);
    }
}
