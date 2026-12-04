package com.zenkai.pe.UniversidadPOO.repository;

import com.zenkai.pe.UniversidadPOO.Entity.Seccion;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

/**
 *
 * @author Oliver Cavsa
 */
public interface ISeccionRepository extends JpaRepository<Seccion, Integer>{
    
    Optional<Seccion> findByNumero(@Param("numero") String numero);
}
