package com.ejemplo.app.repositories;

import com.ejemplo.app.models.MovimientoCaja;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.ejemplo.app.dto.ApunteCaja;

import java.util.List;

public interface MovimientoCajaRepository extends JpaRepository<MovimientoCaja, Long> {
    String MOVIMIENTOS = """
            select new com.ejemplo.app.dto.ApunteCaja(m.id, m.cierreCaja.id, m.tipoMovimiento, m.motivo,
                   m.metodoPago, m.monto, m.fechaHora, m.usuarioResponsable) from MovimientoCaja m
            """;

    @Query(MOVIMIENTOS + " where m.cierreCaja.id = :turno")
    List<ApunteCaja> apuntesDelTurno(Long turno);

    @Query(MOVIMIENTOS + " where m.fechaHora >= :inicio and m.fechaHora < :fin")
    List<ApunteCaja> apuntesDelDia(java.time.LocalDateTime inicio, java.time.LocalDateTime fin);

    List<MovimientoCaja> findByCierreCajaId(Long cierreCajaId);
    List<MovimientoCaja> findByTipoMovimiento(MovimientoCaja.TipoMovimiento tipo);
}