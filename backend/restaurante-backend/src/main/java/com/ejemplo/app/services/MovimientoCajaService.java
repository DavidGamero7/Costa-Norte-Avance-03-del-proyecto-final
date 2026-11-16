package com.ejemplo.app.services;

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
        // Asociar a caja abierta actual si no tiene ID explícito
        if (mov.getCierreCaja() == null) {
            cierreCajaRepository.findFirstByEstadoOrderByFechaAperturaDesc(CierreCaja.EstadoCierre.ABIERTA)
                    .ifPresent(mov::setCierreCaja);
        }

        mov.setUsuarioResponsable(usuario != null ? usuario : "CAJERO");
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