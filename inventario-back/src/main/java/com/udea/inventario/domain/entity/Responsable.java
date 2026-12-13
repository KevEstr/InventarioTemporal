package com.udea.inventario.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Persona responsable de un conjunto de bienes (por ejemplo, Víctor o Juan Diego).
 *
 * <p>La cédula es el identificador natural usado para cruzar inventarios, traslados
 * y reintegros, ya que es el dato común y estable entre todos los documentos Excel.</p>
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(
        name = "responsable",
        indexes = {
                @Index(name = "idx_responsable_cedula", columnList = "cedula"),
                @Index(name = "idx_responsable_correo", columnList = "correo")
        }
)
public class Responsable extends BaseEntity {

    /** Cédula del responsable (opcional; puede completarse desde el Control de Bienes). */
    @Column(name = "cedula", length = 20)
    private String cedula;

    /** Código de empleado tal como aparece en el encabezado del Control de Bienes. */
    @Column(name = "codigo_empleado", length = 30)
    private String codigoEmpleado;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "correo", length = 150)
    private String correo;

    /** Facultad a la que pertenece (forma canónica). */
    @Column(name = "facultad", length = 150)
    private String facultad;

    /** Departamento o dependencia interna (forma canónica). */
    @Column(name = "departamento", length = 150)
    private String departamento;

    @Column(name = "dependencia", length = 200)
    private String dependencia;

    @Column(name = "centro_costo", length = 30)
    private String centroCosto;

    @Column(name = "ubicacion", length = 60)
    private String ubicacion;

    /**
     * Texto de dependencia para los documentos oficiales. Prioriza la combinación
     * facultad + departamento capturada en el registro; si no existe, usa el valor
     * heredado del Control de Bienes.
     */
    public String dependenciaParaDocumento() {
        if (facultad != null && !facultad.isBlank()) {
            if (departamento != null && !departamento.isBlank()) {
                return facultad + " - " + departamento;
            }
            return facultad;
        }
        return dependencia;
    }
}
