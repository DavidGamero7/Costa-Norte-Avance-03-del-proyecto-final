package com.ejemplo.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record AperturaCajaRequestDTO(
        @NotNull(message = "El monto inicial es obligatorio")
        @PositiveOrZero(message = "El monto inicial no puede ser negativo")
        BigDecimal montoInicial,
        @Size(max = 500, message = "Las observaciones no pueden superar 500 caracteres")
        String observaciones
) {
}
