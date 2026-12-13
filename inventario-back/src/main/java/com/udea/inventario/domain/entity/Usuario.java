package com.udea.inventario.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Cuenta de acceso de una persona al sistema. Cada usuario está asociado a un
 * {@link Responsable}, que es la identidad de dominio sobre la que se cargan los
 * bienes, se generan traslados y se reciben reclamaciones.
 *
 * <p>La contraseña se almacena siempre cifrada con BCrypt; nunca en texto plano.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "usuario",
        uniqueConstraints = @UniqueConstraint(name = "uk_usuario_correo", columnNames = "correo"),
        indexes = @Index(name = "idx_usuario_correo", columnList = "correo")
)
public class Usuario extends BaseEntity {

    /** Correo institucional; identificador de inicio de sesión. Se guarda en minúsculas. */
    @Column(name = "correo", nullable = false, length = 150)
    private String correo;

    /** Hash BCrypt de la contraseña. */
    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(name = "nombres", nullable = false, length = 120)
    private String nombres;

    @Column(name = "apellidos", nullable = false, length = 120)
    private String apellidos;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    /** Responsable de dominio asociado a esta cuenta. */
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "responsable_id", nullable = false,
            foreignKey = @jakarta.persistence.ForeignKey(name = "fk_usuario_responsable"))
    private Responsable responsable;

    public String nombreCompleto() {
        return (nombres + " " + apellidos).trim();
    }
}
