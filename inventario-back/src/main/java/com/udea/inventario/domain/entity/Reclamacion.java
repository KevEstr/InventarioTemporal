package com.udea.inventario.domain.entity;

import com.udea.inventario.domain.enums.EstadoReclamacion;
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
 * Aviso que hace una persona (el reclamante) indicando que tiene en su poder uno o más
 * bienes que figuran a nombre de otro responsable (el origen).
 *
 * <p>Es el eslabón colaborativo del flujo: el origen revisa las reclamaciones recibidas
 * y, a partir de ellas, genera la solicitud de traslado correspondiente.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "reclamacion",
        indexes = {
                @Index(name = "idx_reclamacion_origen", columnList = "responsable_origen_id"),
                @Index(name = "idx_reclamacion_estado", columnList = "estado")
        }
)
public class Reclamacion extends BaseEntity {

    /** Responsable a cuyo nombre figuran los bienes reclamados. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_origen_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reclamacion_origen"))
    private Responsable responsableOrigen;

    /**
     * Persona que reclama los bienes (quien los tiene). Puede estar ya registrada como
     * responsable; si no, sus datos se conservan en los campos de texto siguientes.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reclamante_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reclamacion_reclamante"))
    private Responsable reclamante;

    @Column(name = "reclamante_nombre", nullable = false, length = 200)
    private String reclamanteNombre;

    @Column(name = "reclamante_cedula", length = 20)
    private String reclamanteCedula;

    @Column(name = "reclamante_correo", length = 150)
    private String reclamanteCorreo;

    @Column(name = "reclamante_ubicacion", length = 60)
    private String reclamanteUbicacion;

    @Column(name = "observaciones", length = 500)
    private String observaciones;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoReclamacion estado = EstadoReclamacion.PENDIENTE;

    /** Traslado generado a partir de esta reclamación, una vez atendida. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "traslado_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reclamacion_traslado"))
    private Traslado traslado;

    @Column(name = "atendida_at")
    private Instant atendidaAt;

    @OneToMany(mappedBy = "reclamacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "orden")
    private List<ReclamacionItem> items = new ArrayList<>();

    public void addItem(ReclamacionItem item) {
        item.setReclamacion(this);
        this.items.add(item);
    }
}
