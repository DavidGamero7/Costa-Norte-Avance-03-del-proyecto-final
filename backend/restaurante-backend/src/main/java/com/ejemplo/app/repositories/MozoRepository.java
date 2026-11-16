package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Mozo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MozoRepository extends JpaRepository<Mozo, Long> {
    List<Mozo> findByActivoTrue();
    Optional<Mozo> findByCodigo(String codigo);
}