package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.ArqueoCajaDTO;
import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.services.CierreCajaService;
import com.ejemplo.app.security.UsuarioActual;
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
    private final UsuarioActual usuarioActual;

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
        BigDecimal montoInicial = new BigDecimal(request.get("montoInicial").toString());
        String observaciones = (String) request.getOrDefault("observaciones", "Apertura turno regular");
        CierreCaja abierta = cierreCajaService.abrirCaja(montoInicial, usuarioActual.email(), observaciones);
        return ResponseEntity.status(HttpStatus.CREATED).body(abierta);
    }

    @PostMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar turno de caja y generar arqueo")
    public ResponseEntity<?> cerrarCaja(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request
    ) {
        BigDecimal montoFinal = new BigDecimal(request.get("montoFinal").toString());
        String observaciones = (String) request.getOrDefault("observaciones", "Cierre conforme");
        CierreCaja cerrada = cierreCajaService.cerrarCaja(id, montoFinal, usuarioActual.email(), observaciones);
        return ResponseEntity.ok(cerrada);
    }

    @GetMapping("/{id}/arqueo")
    @Operation(summary = "Consultar el arqueo calculado de una caja")
    public ResponseEntity<ArqueoCajaDTO> obtenerArqueo(@PathVariable Long id) {
        return ResponseEntity.ok(cierreCajaService.obtenerArqueo(id));
    }
}
