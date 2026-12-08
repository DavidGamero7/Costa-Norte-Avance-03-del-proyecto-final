package com.ejemplo.app.services;

import com.ejemplo.app.exceptions.BusinessRuleException;
import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.models.MovimientoCaja;
import com.ejemplo.app.repositories.CierreCajaRepository;
import com.ejemplo.app.repositories.MovimientoCajaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MovimientoCajaService {

    private final MovimientoCajaRepository movimientoRepository;
    private final CierreCajaRepository cierreCajaRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<MovimientoCaja> listarTodos() {
        return movimientoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<MovimientoCaja> listarPorCierre(Long cierreId) {
        return movimientoRepository.findByCierreCajaId(cierreId);
    }

    @Transactional
    public MovimientoCaja registrarMovimiento(MovimientoCaja mov, String usuario) {
        CierreCaja cajaAbierta = cierreCajaRepository.findFirstLockedByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre.ABIERTA)
                .orElseThrow(() -> new BusinessRuleException("No existe una caja abierta para registrar el movimiento."));
        if (mov.getCierreCaja() != null && mov.getCierreCaja().getId() != null
                && !mov.getCierreCaja().getId().equals(cajaAbierta.getId())) {
            throw new BusinessRuleException("Los movimientos solo pueden registrarse en la caja actualmente abierta.");
        }
        mov.setCierreCaja(cajaAbierta);

        mov.setUsuarioResponsable(usuario);
        MovimientoCaja guardado = movimientoRepository.save(mov);

        auditoriaService.registrar(
                usuario != null ? usuario : "CAJERO",
                "MOVIMIENTO_CAJA",
                "CAJA",
                "[" + guardado.getTipoMovimiento() + "] Monto: S/ " + guardado.getMonto() + " - Motivo: " + guardado.getMotivo()
        );

        return guardado;
    }
}
