package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.Reclamacion;
import com.udea.inventario.domain.enums.EstadoReclamacion;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReclamacionRepository extends JpaRepository<Reclamacion, Long> {

    List<Reclamacion> findByResponsableOrigenIdOrderByCreatedAtDesc(Long responsableOrigenId);

    /** Reclamaciones recibidas paginadas, más recientes primero. */
    Page<Reclamacion> findByResponsableOrigenIdOrderByCreatedAtDesc(Long responsableOrigenId, Pageable pageable);

    /** Reclamaciones PENDIENTES recibidas paginadas, más recientes primero. */
    Page<Reclamacion> findByResponsableOrigenIdAndEstadoOrderByCreatedAtDesc(
            Long responsableOrigenId, EstadoReclamacion estado, Pageable pageable);

    List<Reclamacion> findByResponsableOrigenIdAndEstado(Long responsableOrigenId, EstadoReclamacion estado);

    long countByResponsableOrigenIdAndEstado(Long responsableOrigenId, EstadoReclamacion estado);
}
