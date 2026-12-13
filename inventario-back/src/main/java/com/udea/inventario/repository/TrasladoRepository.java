package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.Traslado;
import com.udea.inventario.domain.enums.EstadoTraslado;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TrasladoRepository extends JpaRepository<Traslado, Long> {

    List<Traslado> findByEstado(EstadoTraslado estado);

    List<Traslado> findByOrigenId(Long origenId);

    List<Traslado> findByDestinoId(Long destinoId);

    List<Traslado> findByOrigenIdOrDestinoIdOrderByCreatedAtDesc(Long origenId, Long destinoId);

    /** Traslados paginados del responsable (como origen o destino), ordenados por fecha descendente. */
    Page<Traslado> findByOrigenIdOrDestinoIdOrderByCreatedAtDesc(Long origenId, Long destinoId, Pageable pageable);

    /** Traslados paginados donde el responsable es el ORIGEN (generados por él). */
    Page<Traslado> findByOrigenIdOrderByCreatedAtDesc(Long origenId, Pageable pageable);

    /** Traslados paginados donde el responsable es el DESTINO (recibidos por él). */
    Page<Traslado> findByDestinoIdOrderByCreatedAtDesc(Long destinoId, Pageable pageable);

    // -------------------------------------------------------------------------
    // Consultas con filtro de estado (para separar pendientes de historial)
    // -------------------------------------------------------------------------

    /** Traslados del responsable (origen o destino) filtrados por estado. */
    @Query("""
            SELECT t FROM Traslado t
            WHERE (t.origen.id = :origenId OR t.destino.id = :destinoId)
              AND t.estado IN :estados
            ORDER BY t.createdAt DESC
            """)
    Page<Traslado> findByOrigenIdOrDestinoIdAndEstadoInOrderByCreatedAtDesc(
            @Param("origenId") Long origenId,
            @Param("destinoId") Long destinoId,
            @Param("estados") List<EstadoTraslado> estados,
            Pageable pageable);

    /** Traslados donde el responsable es el ORIGEN, filtrados por estado. */
    @Query("""
            SELECT t FROM Traslado t
            WHERE t.origen.id = :origenId
              AND t.estado IN :estados
            ORDER BY t.createdAt DESC
            """)
    Page<Traslado> findByOrigenIdAndEstadoInOrderByCreatedAtDesc(
            @Param("origenId") Long origenId,
            @Param("estados") List<EstadoTraslado> estados,
            Pageable pageable);

    /** Traslados donde el responsable es el DESTINO, filtrados por estado. */
    @Query("""
            SELECT t FROM Traslado t
            WHERE t.destino.id = :destinoId
              AND t.estado IN :estados
            ORDER BY t.createdAt DESC
            """)
    Page<Traslado> findByDestinoIdAndEstadoInOrderByCreatedAtDesc(
            @Param("destinoId") Long destinoId,
            @Param("estados") List<EstadoTraslado> estados,
            Pageable pageable);

    /** Traslados enviados cuyo destino coincide con un responsable dado. */
    @Query("""
            select t from Traslado t
            where t.estado = com.udea.inventario.domain.enums.EstadoTraslado.ENVIADO
              and t.destino.id = :destinoId
            """)
    List<Traslado> findEnviadosByDestino(@Param("destinoId") Long destinoId);
}
