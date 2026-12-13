package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.Reintegro;
import com.udea.inventario.domain.enums.EstadoReintegro;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReintegroRepository extends JpaRepository<Reintegro, Long> {

    List<Reintegro> findByResponsableIdOrderByCreatedAtDesc(Long responsableId);

    /** Reintegros paginados del responsable, ordenados por fecha descendente. */
    Page<Reintegro> findByResponsableIdOrderByCreatedAtDesc(Long responsableId, Pageable pageable);

    long countByResponsableIdAndEstado(Long responsableId, EstadoReintegro estado);
}
