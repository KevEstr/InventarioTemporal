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
 * Línea de una reclamación: un bien específico que el reclamante afirma tener en su
 * poder. Referencia al bien y conserva una copia de su identificación.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "reclamacion_item")
public class ReclamacionItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reclamacion_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_recitem_reclamacion"))
    private Reclamacion reclamacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_recitem_bien"))
    private Bien bien;

    @Column(name = "codigo_activo", nullable = false, length = 30)
    private String codigoActivo;

    @Column(name = "numero_inventario", length = 30)
    private String numeroInventario;

    @Column(name = "descripcion", length = 300)
    private String descripcion;
}
