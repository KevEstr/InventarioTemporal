package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.Bien;
import com.udea.inventario.domain.enums.EstadoBien;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BienRepository extends JpaRepository<Bien, Long> {

    Optional<Bien> findByCodigoActivoAndNumeroInventario(String codigoActivo, String numeroInventario);

    List<Bien> findByNumeroInventario(String numeroInventario);

    List<Bien> findByResponsableActualId(Long responsableId);

    List<Bien> findByResponsableActualIdAndEstado(Long responsableId, EstadoBien estado);

    @Query("""
            SELECT b FROM Bien b
            WHERE LOWER(b.numeroInventario) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.descripcion) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.serial) LIKE LOWER(CONCAT('%', :q, '%'))
               OR LOWER(b.codigoActivo) LIKE LOWER(CONCAT('%', :q, '%'))
            """)
    List<Bien> buscarPorTermino(@Param("q") String termino);
}
