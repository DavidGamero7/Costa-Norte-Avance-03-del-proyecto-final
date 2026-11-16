package com.ejemplo.app.controllers;

import com.ejemplo.app.models.MovimientoCaja;
import com.ejemplo.app.services.MovimientoCajaService;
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
@RequestMapping("/api/movimientos-caja")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Movimientos de Caja", description = "Endpoints para ingresos y egresos de dinero en caja")
public class MovimientoCajaController {

    private final MovimientoCajaService movimientoService;
    private final UsuarioActual usuarioActual;

    @GetMapping
    @Operation(summary = "Listar todos los movimientos de caja")
    public ResponseEntity<List<MovimientoCaja>> listar() {
        return ResponseEntity.ok(movimientoService.listarTodos());
    }

    @GetMapping("/cierre/{cierreId}")
    @Operation(summary = "Listar movimientos de un turno de caja específico")
    public ResponseEntity<List<MovimientoCaja>> listarPorCierre(@PathVariable Long cierreId) {
        return ResponseEntity.ok(movimientoService.listarPorCierre(cierreId));
    }

    @PostMapping
    @Operation(summary = "Registrar ingreso o egreso de caja")
    public ResponseEntity<MovimientoCaja> registrar(
            @Valid @RequestBody MovimientoCaja mov
    ) {
        MovimientoCaja guardado = movimientoService.registrarMovimiento(mov, usuarioActual.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }
}
