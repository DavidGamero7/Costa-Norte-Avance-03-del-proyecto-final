package com.ejemplo.app.services;

import com.ejemplo.app.dto.ArqueoCajaDTO;
import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.models.MovimientoCaja;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.repositories.CierreCajaRepository;
import com.ejemplo.app.repositories.MovimientoCajaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CierreCajaServiceTest {

    @Mock private CierreCajaRepository cierreCajaRepository;
    @Mock private MovimientoCajaRepository movimientoCajaRepository;
    @Mock private AuditoriaService auditoriaService;
    @InjectMocks private CierreCajaService sut;

    @Test
    void registrarCobro_asociaPedidoYActualizaTotalPorMedioPago() {
        CierreCaja caja = caja();
        Pedido pedido = Pedido.builder().numeroPedido("PED-10").total(new BigDecimal("50.00")).build();
        when(cierreCajaRepository.findFirstLockedByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre.ABIERTA))
                .thenReturn(Optional.of(caja));

        sut.registrarCobro(pedido, "EFECTIVO", "admin@costanorte.pe");

        assertEquals(caja, pedido.getCierreCaja());
        assertEquals("EFECTIVO", pedido.getMetodoPago());
        assertEquals(new BigDecimal("50.00"), caja.getTotalVentas());
        assertEquals(new BigDecimal("50.00"), caja.getTotalEfectivo());
    }

    @Test
    void obtenerArqueo_calculaEsperadoYDiferenciaConMovimientosDeEfectivo() {
        CierreCaja caja = caja();
        caja.setTotalEfectivo(new BigDecimal("50.00"));
        MovimientoCaja ingreso = MovimientoCaja.builder().tipoMovimiento(MovimientoCaja.TipoMovimiento.INGRESO)
                .monto(new BigDecimal("20.00")).metodoPago("EFECTIVO").build();
        MovimientoCaja egreso = MovimientoCaja.builder().tipoMovimiento(MovimientoCaja.TipoMovimiento.EGRESO)
                .monto(new BigDecimal("10.00")).metodoPago("EFECTIVO").build();
        when(cierreCajaRepository.findById(1L)).thenReturn(Optional.of(caja));
        when(movimientoCajaRepository.findByCierreCajaId(1L)).thenReturn(List.of(ingreso, egreso));

        ArqueoCajaDTO arqueo = sut.obtenerArqueo(1L);

        assertEquals(new BigDecimal("160.00"), arqueo.getMontoEsperado());
        assertEquals(null, arqueo.getDiferencia());
    }

    private CierreCaja caja() {
        return CierreCaja.builder().id(1L).montoInicial(new BigDecimal("100.00"))
                .totalVentas(BigDecimal.ZERO).totalEfectivo(BigDecimal.ZERO).totalTarjeta(BigDecimal.ZERO)
                .totalOtros(BigDecimal.ZERO).estado(CierreCaja.EstadoCierre.ABIERTA).usuarioResponsable("admin@costanorte.pe")
                .build();
    }
}
