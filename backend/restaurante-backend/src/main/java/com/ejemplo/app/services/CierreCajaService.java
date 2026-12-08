package com.ejemplo.app.services;

import com.ejemplo.app.dto.ArqueoCajaDTO;
import com.ejemplo.app.exceptions.BusinessRuleException;
import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.models.MovimientoCaja;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.repositories.CierreCajaRepository;
import com.ejemplo.app.repositories.MovimientoCajaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CierreCajaService {

    private final CierreCajaRepository cierreCajaRepository;
    private final MovimientoCajaRepository movimientoCajaRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<CierreCaja> listarTodos() {
        return cierreCajaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<CierreCaja> obtenerCajaAbierta() {
        return cierreCajaRepository.findFirstByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre.ABIERTA);
    }

    @Transactional
    public synchronized CierreCaja abrirCaja(BigDecimal montoInicial, String usuario, String observaciones) {
        if (montoInicial == null || montoInicial.signum() < 0) {
            throw new BusinessRuleException("El monto inicial no puede ser negativo.");
        }
        obtenerCajaAbierta().ifPresent(c -> {
            throw new BusinessRuleException("Ya existe una caja abierta (ID: " + c.getId() + ").");
        });

        CierreCaja caja = CierreCaja.builder()
                .montoInicial(montoInicial)
                .usuarioResponsable(usuario)
                .observaciones(observaciones)
                .fechaApertura(LocalDateTime.now())
                .estado(CierreCaja.EstadoCierre.ABIERTA)
                .totalVentas(BigDecimal.ZERO)
                .totalEfectivo(BigDecimal.ZERO)
                .totalTarjeta(BigDecimal.ZERO)
                .totalOtros(BigDecimal.ZERO)
                .build();

        CierreCaja guardada = cierreCajaRepository.save(caja);

        auditoriaService.registrar(
                usuario,
                "CREAR",
                "CAJA",
                "Apertura de Caja ID: " + guardada.getId() + " con Monto Inicial S/ " + montoInicial
        );

        return guardada;
    }

    @Transactional
    public CierreCaja cerrarCaja(Long id, BigDecimal montoFinal, String usuario, String observaciones) {
        CierreCaja caja = cierreCajaRepository.findLockedById(id)
                .orElseThrow(() -> new BusinessRuleException("Caja no encontrada."));

        if (caja.getEstado() == CierreCaja.EstadoCierre.CERRADA) {
            throw new BusinessRuleException("Esta caja ya se encuentra cerrada.");
        }
        if (montoFinal == null || montoFinal.signum() < 0) {
            throw new BusinessRuleException("El monto final no puede ser negativo.");
        }

        ArqueoCajaDTO arqueo = calcularArqueo(caja, montoFinal);

        caja.setFechaCierre(LocalDateTime.now());
        caja.setMontoFinal(montoFinal);
        caja.setEstado(CierreCaja.EstadoCierre.CERRADA);
        if (observaciones != null) {
            caja.setObservaciones(observaciones);
        }

        CierreCaja cerrada = cierreCajaRepository.save(caja);

        auditoriaService.registrar(
                usuario,
                "CIERRE_CAJA",
                "CAJA",
                "Cierre de caja ID: " + id + " - Esperado: S/ " + arqueo.getMontoEsperado()
                        + ", Contado: S/ " + montoFinal + ", Diferencia: S/ " + arqueo.getDiferencia()
        );

        return cerrada;
    }

    @Transactional
    public void registrarCobro(Pedido pedido, String metodoPago, String usuario) {
        CierreCaja caja = cierreCajaRepository.findFirstLockedByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre.ABIERTA)
                .orElseThrow(() -> new BusinessRuleException("No existe una caja abierta para registrar el cobro."));
        if (pedido.getCierreCaja() != null) {
            throw new BusinessRuleException("El pedido ya está asociado a una caja.");
        }

        String medio = normalizarMedioPago(metodoPago);
        BigDecimal total = pedido.getTotal();
        caja.setTotalVentas(caja.getTotalVentas().add(total));
        switch (medio) {
            case "EFECTIVO" -> caja.setTotalEfectivo(caja.getTotalEfectivo().add(total));
            case "TARJETA" -> caja.setTotalTarjeta(caja.getTotalTarjeta().add(total));
            default -> caja.setTotalOtros(caja.getTotalOtros().add(total));
        }
        pedido.setFechaCobro(LocalDateTime.now());
        pedido.setCobradoPor(usuario);
        pedido.setMetodoPago(medio);
        pedido.setCierreCaja(caja);

        auditoriaService.registrar(usuario, "COBRO", "CAJA",
                "Pedido " + pedido.getNumeroPedido() + " cobrado en caja " + caja.getId()
                        + " por S/ " + total + " mediante " + medio);
    }

    @Transactional(readOnly = true)
    public ArqueoCajaDTO obtenerArqueo(Long id) {
        CierreCaja caja = cierreCajaRepository.findById(id)
                .orElseThrow(() -> new BusinessRuleException("Caja no encontrada."));
        return calcularArqueo(caja, caja.getMontoFinal());
    }

    private ArqueoCajaDTO calcularArqueo(CierreCaja caja, BigDecimal montoContado) {
        BigDecimal ingresos = BigDecimal.ZERO;
        BigDecimal egresos = BigDecimal.ZERO;
        for (MovimientoCaja movimiento : movimientoCajaRepository.findByCierreCajaId(caja.getId())) {
            if (!"EFECTIVO".equalsIgnoreCase(movimiento.getMetodoPago())) continue;
            if (movimiento.getTipoMovimiento() == MovimientoCaja.TipoMovimiento.INGRESO) {
                ingresos = ingresos.add(movimiento.getMonto());
            } else {
                egresos = egresos.add(movimiento.getMonto());
            }
        }
        BigDecimal esperado = caja.getMontoInicial().add(caja.getTotalEfectivo()).add(ingresos).subtract(egresos);
        return ArqueoCajaDTO.builder()
                .cierreCajaId(caja.getId())
                .montoInicial(caja.getMontoInicial())
                .ventasEfectivo(caja.getTotalEfectivo())
                .ventasTarjeta(caja.getTotalTarjeta())
                .ventasOtros(caja.getTotalOtros())
                .ingresosEfectivo(ingresos)
                .egresosEfectivo(egresos)
                .montoEsperado(esperado)
                .montoContado(montoContado)
                .diferencia(montoContado == null ? null : montoContado.subtract(esperado))
                .build();
    }

    private String normalizarMedioPago(String metodoPago) {
        if (metodoPago == null || metodoPago.isBlank()) {
            throw new BusinessRuleException("El método de pago es obligatorio al cobrar.");
        }
        String medio = metodoPago.trim().toUpperCase();
        if (!List.of("EFECTIVO", "TARJETA", "YAPE", "PLIN", "TRANSFERENCIA", "OTRO").contains(medio)) {
            throw new BusinessRuleException("Método de pago no válido.");
        }
        return medio;
    }
}
