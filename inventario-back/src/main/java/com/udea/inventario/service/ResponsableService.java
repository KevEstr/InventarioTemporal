package com.udea.inventario.service;

import com.udea.inventario.domain.entity.Responsable;
import com.udea.inventario.exception.ResourceNotFoundException;
import com.udea.inventario.repository.ResponsableRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * Operaciones de consulta y mantenimiento de responsables.
 */
@Service
public class ResponsableService {

    private final ResponsableRepository responsableRepository;

    public ResponsableService(ResponsableRepository responsableRepository) {
        this.responsableRepository = responsableRepository;
    }

    @Transactional(readOnly = true)
    public Responsable obtenerPorId(Long id) {
        return responsableRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Responsable", id));
    }

    @Transactional(readOnly = true)
    public java.util.List<Responsable> listar() {
        return responsableRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Responsable> buscarPorCorreo(String correo) {
        return responsableRepository.findByCorreo(correo);
    }

    @Transactional
    public Responsable guardar(Responsable responsable) {
        return responsableRepository.save(responsable);
    }

    /** Actualiza los datos de contacto (correo, ubicación) de un responsable. */
    @Transactional
    public Responsable actualizarContacto(Long responsableId, String correo, String ubicacion) {
        Responsable responsable = obtenerPorId(responsableId);
        aplicarSiPresente(correo, responsable::setCorreo);
        aplicarSiPresente(ubicacion, responsable::setUbicacion);
        return responsableRepository.save(responsable);
    }

    /**
     * Completa metadatos del responsable (cédula, código de empleado, dependencia y
     * centro de costo) a partir del encabezado de un Control de Bienes. No modifica el
     * nombre ni el correo, que provienen de la cuenta registrada.
     */
    @Transactional
    public Responsable completarDatosDesdeInventario(Long responsableId, String cedula,
                                                     String codigoEmpleado, String dependencia,
                                                     String centroCosto) {
        Responsable responsable = obtenerPorId(responsableId);
        aplicarSiPresente(cedula, responsable::setCedula);
        aplicarSiPresente(codigoEmpleado, responsable::setCodigoEmpleado);
        aplicarSiPresente(dependencia, responsable::setDependencia);
        aplicarSiPresente(centroCosto, responsable::setCentroCosto);
        return responsableRepository.save(responsable);
    }

    private void aplicarSiPresente(String valor, java.util.function.Consumer<String> setter) {
        if (StringUtils.hasText(valor)) {
            setter.accept(valor.trim());
        }
    }
}
