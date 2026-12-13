package com.udea.inventario.domain.entity;

import com.udea.inventario.domain.enums.EstadoReintegro;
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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Solicitud de reintegro de bienes que un responsable devuelve a la división de
 * servicios logísticos.
 *
 * <p>El reintegro nace en estado {@link EstadoReintegro#PENDIENTE_TICKET}: ya está
 * generado, pero no queda formalizado hasta que el responsable registra el número de
 * ticket de soluciones.udea.edu.co. Al formalizarse, los bienes pasan a REINTEGRADO.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "reintegro",
        indexes = {
                @Index(name = "idx_reintegro_responsable", columnList = "responsable_id"),
                @Index(name = "idx_reintegro_estado", columnList = "estado")
        }
)
public class Reintegro extends BaseEntity {

    /** Responsable que reintegra los bienes (la cuenta autenticada). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reintegro_responsable"))
    private Responsable responsable;

    @Column(name = "fecha_solicitud", nullable = false)
    private LocalDate fechaSolicitud;

    @Column(name = "telefono", length = 40)
    private String telefono;

    @Column(name = "ubicacion_fisica", length = 60)
    private String ubicacionFisica;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoReintegro estado = EstadoReintegro.PENDIENTE_TICKET;

    /** Número de ticket de soluciones.udea.edu.co; presente al formalizar. */
    @Column(name = "numero_ticket", length = 60)
    private String numeroTicket;

    @Column(name = "formalizado_at")
    private Instant formalizadoAt;

    @OneToMany(mappedBy = "reintegro", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderColumn(name = "orden")
    private List<ReintegroItem> items = new ArrayList<>();

    public void addItem(ReintegroItem item) {
        item.setReintegro(this);
        this.items.add(item);
    }
}
