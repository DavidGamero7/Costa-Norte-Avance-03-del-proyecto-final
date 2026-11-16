package com.ejemplo.app.controllers;

import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.services.CierreCajaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cierre-caja")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Cierre de Caja", description = "Endpoints para apertura, arqueo y cierre de turnos POS")
public class CierreCajaController {

    private final CierreCajaService cierreCajaService;

    @GetMapping
    @Operation(summary = "Listar histórico de cierres de caja")
    public ResponseEntity<List<CierreCaja>> listar() {
        return ResponseEntity.ok(cierreCajaService.listarTodos());
    }

    @GetMapping("/actual")
    @Operation(summary = "Consultar estado de la caja actualmente abierta")
    public ResponseEntity<CierreCaja> obtenerCajaAbierta() {
        return cierreCajaService.obtenerCajaAbierta()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/abrir")
    @Operation(summary = "Abrir turno de caja con monto inicial")
    public ResponseEntity<?> abrirCaja(@RequestBody Map<String, Object> request) {
        try {
            BigDecimal montoInicial = new BigDecimal(request.get("montoInicial").toString());
            String usuario = (String) request.getOrDefault("usuario", "ADMIN_CAJA");
            String observaciones = (String) request.getOrDefault("observaciones", "Apertura turno regular");

            CierreCaja abierta = cierreCajaService.abrirCaja(montoInicial, usuario, observaciones);
            return ResponseEntity.status(HttpStatus.CREATED).body(abierta);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar turno de caja y generar arqueo")
    public ResponseEntity<?> cerrarCaja(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        try {
            BigDecimal montoFinal = new BigDecimal(request.get("montoFinal").toString());
            String usuario = (String) request.getOrDefault("usuario", "ADMIN_CAJA");
            String observaciones = (String) request.getOrDefault("observaciones", "Cierre conforme");

            CierreCaja cerrada = cierreCajaService.cerrarCaja(id, montoFinal, usuario, observaciones);
            return ResponseEntity.ok(cerrada);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}