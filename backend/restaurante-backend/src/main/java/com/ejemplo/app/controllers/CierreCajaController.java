package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.ArqueoCajaDTO;
import com.ejemplo.app.dto.ApunteCaja;
import com.ejemplo.app.services.LibroCajaService;
import java.time.LocalDate;
import com.ejemplo.app.dto.AperturaCajaRequestDTO;
import com.ejemplo.app.dto.CierreCajaRequestDTO;
import com.ejemplo.app.models.CierreCaja;
import com.ejemplo.app.services.CierreCajaService;
import com.ejemplo.app.security.UsuarioActual;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cierre-caja")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Cierre de Caja", description = "Endpoints para apertura, arqueo y cierre de turnos POS")
public class CierreCajaController {

    private final CierreCajaService cierreCajaService;
    private final UsuarioActual usuarioActual;

    private final LibroCajaService libro;

    @GetMapping("/{id}/movimientos")
    public List<ApunteCaja> movimientos(@PathVariable Long id) {
        return libro.turno(id);
    }

    @GetMapping("/reporte")
    public List<ApunteCaja> reporte(@RequestParam LocalDate fecha) {
        return libro.dia(fecha);
    }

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

    @GetMapping("/estado")
    public boolean estaAbierta() {
        return cierreCajaService.obtenerCajaAbierta().isPresent();
    }

    @PostMapping("/abrir")
    @Operation(summary = "Abrir turno de caja con monto inicial")
    public ResponseEntity<CierreCaja> abrirCaja(@Valid @RequestBody AperturaCajaRequestDTO request) {
        String observaciones = request.observaciones() == null || request.observaciones().isBlank()
                ? "Apertura turno regular"
                : request.observaciones();
        CierreCaja abierta = cierreCajaService.abrirCaja(request.montoInicial(), usuarioActual.email(), observaciones);
        return ResponseEntity.status(HttpStatus.CREATED).body(abierta);
    }

    @PostMapping("/{id}/cerrar")
    @Operation(summary = "Cerrar turno de caja y generar arqueo")
    public ResponseEntity<?> cerrarCaja(
            @PathVariable Long id,
            @Valid @RequestBody CierreCajaRequestDTO request
    ) {
        String observaciones = request.observaciones() == null || request.observaciones().isBlank()
                ? "Cierre conforme"
                : request.observaciones();
        CierreCaja cerrada = cierreCajaService.cerrarCaja(id, request.montoFinal(), usuarioActual.email(), observaciones);
        return ResponseEntity.ok(cerrada);
    }

    @GetMapping("/{id}/arqueo")
    @Operation(summary = "Consultar el arqueo calculado de una caja")
    public ResponseEntity<ArqueoCajaDTO> obtenerArqueo(@PathVariable Long id) {
        return ResponseEntity.ok(cierreCajaService.obtenerArqueo(id));
    }
}
