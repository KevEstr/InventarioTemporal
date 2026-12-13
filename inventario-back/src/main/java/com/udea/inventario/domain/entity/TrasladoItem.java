package com.udea.inventario.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Línea de una solicitud de traslado. Conserva una copia de la identificación del
 * bien para preservar el documento histórico aunque el bien cambie posteriormente.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "traslado_item")
public class TrasladoItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "traslado_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_item_traslado"))
    private Traslado traslado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_item_bien"))
    private Bien bien;

    @Column(name = "codigo_activo", nullable = false, length = 30)
    private String codigoActivo;

    @Column(name = "numero_inventario", length = 30)
    private String numeroInventario;

    @Column(name = "descripcion", length = 300)
    private String descripcion;

    @Column(name = "cantidad", nullable = false)
    private Integer cantidad = 1;
}
