package com.ejemplo.app.dto;

import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;

@Value
@Builder
public class ArqueoCajaDTO {
    Long cierreCajaId;
    BigDecimal montoInicial;
    BigDecimal ventasEfectivo;
    BigDecimal ventasTarjeta;
    BigDecimal ventasOtros;
    BigDecimal ingresosEfectivo;
    BigDecimal egresosEfectivo;
    BigDecimal montoEsperado;
    BigDecimal montoContado;
    BigDecimal diferencia;
}
