package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Mesa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MesaRepository extends JpaRepository<Mesa, Long> {
    Optional<Mesa> findByNumero(String numero);
    List<Mesa> findByEstado(Mesa.EstadoMesa estado);
}