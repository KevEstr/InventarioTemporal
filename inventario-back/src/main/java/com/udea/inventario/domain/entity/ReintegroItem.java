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
 * Línea de una solicitud de reintegro: un bien a devolver. Conserva una copia de la
 * identificación del bien para preservar el documento histórico.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "reintegro_item")
public class ReintegroItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reintegro_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reintegro_item_reintegro"))
    private Reintegro reintegro;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bien_id",
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_reintegro_item_bien"))
    private Bien bien;

    @Column(name = "codigo_activo", nullable = false, length = 30)
    private String codigoActivo;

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
}
