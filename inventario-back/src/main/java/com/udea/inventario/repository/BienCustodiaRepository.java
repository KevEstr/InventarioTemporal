package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.BienCustodia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BienCustodiaRepository extends JpaRepository<BienCustodia, Long> {

    /**
     * Historial de custodia de un bien ordenado cronológicamente (más reciente primero).
     * Incluye todos los cambios de responsable desde la carga inicial.
     */
    @Query("""
            SELECT c FROM BienCustodia c
            WHERE c.bien.id = :bienId
            ORDER BY c.createdAt ASC
            """)
    List<BienCustodia> findByBienIdOrderByCreatedAtAsc(@Param("bienId") Long bienId);
}
