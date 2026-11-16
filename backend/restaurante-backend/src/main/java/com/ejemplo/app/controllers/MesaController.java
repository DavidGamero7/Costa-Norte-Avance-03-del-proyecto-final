package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Mesa;
import com.ejemplo.app.services.MesaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mesas")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Mesas", description = "Endpoints para el CRUD y control de estado de mesas")
public class MesaController {

    private final MesaService mesaService;

    @GetMapping
    @Operation(summary = "Listar todas las mesas")
    public ResponseEntity<List<Mesa>> listar() {
        return ResponseEntity.ok(mesaService.listarTodas());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar mesa por ID")
    public ResponseEntity<Mesa> buscarPorId(@PathVariable Long id) {
        return mesaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nueva mesa")
    public ResponseEntity<Mesa> crear(@Valid @RequestBody Mesa mesa) {
        mesa.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(mesaService.guardar(mesa));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de mesa")
    public ResponseEntity<Mesa> actualizar(@PathVariable Long id, @Valid @RequestBody Mesa mesa) {
        return mesaService.buscarPorId(id).map(existente -> {
            mesa.setId(id);
            return ResponseEntity.ok(mesaService.guardar(mesa));
        }).orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado de mesa (LIBRE, OCUPADA, RESERVADA, MANTENIMIENTO)")
    public ResponseEntity<Mesa> cambiarEstado(@PathVariable Long id, @RequestParam Mesa.EstadoMesa estado) {
        try {
            return ResponseEntity.ok(mesaService.cambiarEstado(id, estado));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mesa")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (mesaService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}