package com.ejemplo.app.services;

import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.repositories.CierreCajaRepository;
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
    public CierreCaja abrirCaja(BigDecimal montoInicial, String usuario, String observaciones) {
        obtenerCajaAbierta().ifPresent(c -> {
            throw new IllegalStateException("Ya existe una caja abierta (ID: " + c.getId() + ")");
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
        CierreCaja caja = cierreCajaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Caja no encontrada"));

        if (caja.getEstado() == CierreCaja.EstadoCierre.CERRADA) {
            throw new IllegalStateException("Esta caja ya se encuentra cerrada");
        }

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
                "Cierre de caja ID: " + id + " - Total Ventas: S/ " + caja.getTotalVentas() + ", Monto Final: S/ " + montoFinal
        );

        return cerrada;
    }
}