package com.ejemplo.app.repositories;

import com.ejemplo.app.models.CierreCaja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CierreCajaRepository extends JpaRepository<CierreCaja, Long> {
    Optional<CierreCaja> findFirstByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre estado);
}
