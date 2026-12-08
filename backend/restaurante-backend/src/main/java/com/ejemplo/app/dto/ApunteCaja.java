package com.ejemplo.app.dto;

import com.ejemplo.app.models.MovimientoCaja;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ApunteCaja(Long id, Long turno, String tipo, String concepto, String medio,
                         BigDecimal monto, LocalDateTime fechaHora, String responsable) {
    public ApunteCaja(Long id, Long turno, MovimientoCaja.TipoMovimiento tipo, String concepto, String medio,
                      BigDecimal monto, LocalDateTime fechaHora, String responsable) {
        this(id, turno, tipo.name(), concepto, medio, monto, fechaHora, responsable);
    }
}
