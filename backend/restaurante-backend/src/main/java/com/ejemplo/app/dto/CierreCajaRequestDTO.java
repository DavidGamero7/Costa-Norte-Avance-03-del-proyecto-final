package com.ejemplo.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record CierreCajaRequestDTO(
        @NotNull(message = "El monto final es obligatorio")
        @PositiveOrZero(message = "El monto final no puede ser negativo")
        BigDecimal montoFinal,
        @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
        String observaciones
) {
}
