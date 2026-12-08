package com.ejemplo.app.repositories;

import com.ejemplo.app.models.CierreCaja;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CierreCajaRepository extends JpaRepository<CierreCaja, Long> {
    Optional<CierreCaja> findFirstByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CierreCaja> findFirstLockedByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre estado);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CierreCaja> findLockedById(Long id);
}
