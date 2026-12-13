package com.udea.inventario.repository;

import com.udea.inventario.domain.entity.Responsable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResponsableRepository extends JpaRepository<Responsable, Long> {

    Optional<Responsable> findByCedula(String cedula);

    Optional<Responsable> findByCorreo(String correo);

    boolean existsByCedula(String cedula);
}
