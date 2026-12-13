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
 * Línea de un aviso de reintegro: un bien específico que el reportante afirma tener
 * en su poder y sobre el cual pide al dueño que genere reintegro.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "aviso_reintegro_item")
public class AvisoReintegroItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "aviso_reintegro_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_aviso_reintegro_item_aviso"))
    private AvisoReintegro avisoReintegro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_aviso_reintegro_item_bien"))
    private Bien bien;

    @Column(name = "codigo_activo", nullable = false, length = 30)
    private String codigoActivo;

    @Column(name = "numero_inventario", length = 30)
    private String numeroInventario;

    @Column(name = "descripcion", length = 300)
    private String descripcion;
}
