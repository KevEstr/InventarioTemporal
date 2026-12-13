package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.AvisoReintegro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface AvisoReintegroRepository extends JpaRepository<AvisoReintegro, Long> {

    List<AvisoReintegro> findByResponsableDestinoIdOrderByCreatedAtDesc(Long responsableDestinoId);

    long countByResponsableDestinoIdAndEstado(Long responsableDestinoId, AvisoReintegro.Estado estado);

    @Query("""
            SELECT i.bien.id FROM AvisoReintegroItem i
            WHERE i.avisoReintegro.reportante.id = :reportanteId
              AND i.avisoReintegro.estado = 'PENDIENTE'
            """)
    Set<Long> findBienIdsNotificadosPorReportante(@Param("reportanteId") Long reportanteId);
}
