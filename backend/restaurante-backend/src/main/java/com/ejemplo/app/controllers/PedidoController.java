package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.services.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Pedidos", description = "Endpoints para toma de órdenes, estados y cobro")
public class PedidoController {

    private final PedidoService pedidoService;

    @GetMapping
    @Operation(summary = "Listar pedidos con filtro opcional por estado")
    public ResponseEntity<List<Pedido>> listar(@RequestParam(required = false) Pedido.EstadoPedido estado) {
        if (estado != null) {
            return ResponseEntity.ok(pedidoService.listarPorEstado(estado));
        }
        return ResponseEntity.ok(pedidoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    public ResponseEntity<Pedido> buscarPorId(@PathVariable Long id) {
        return pedidoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nuevo pedido")
    public ResponseEntity<Pedido> crear(
            @RequestBody Pedido pedido,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "MOZO_1") String usuario
    ) {
        Pedido creado = pedidoService.crearPedido(pedido, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(creado);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado del pedido (PENDIENTE, EN_PREPARACION, SERVIDO, COBRADO, CANCELADO)")
    public ResponseEntity<Pedido> cambiarEstado(
            @PathVariable Long id,
            @RequestParam Pedido.EstadoPedido estado,
            @RequestParam(required = false) String metodoPago,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "CAJERO") String usuario
    ) {
        try {
            Pedido actualizado = pedidoService.cambiarEstado(id, estado, metodoPago, usuario);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar o cancelar pedido")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        if (pedidoService.eliminar(id, usuario)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}