package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Cliente;
import com.ejemplo.app.services.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clientes")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Clientes", description = "Endpoints para el CRUD de clientes del restaurante")
public class ClienteController {

    private final ClienteService clienteService;

    @GetMapping
    @Operation(summary = "Listar clientes o buscar por documento/nombre")
    public ResponseEntity<List<Cliente>> listar(
            @RequestParam(required = false) String buscar
    ) {
        if (buscar != null && !buscar.isBlank()) {
            return ResponseEntity.ok(clienteService.buscarPorNombre(buscar));
        }
        return ResponseEntity.ok(clienteService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar cliente por ID")
    public ResponseEntity<Cliente> buscarPorId(@PathVariable Long id) {
        return clienteService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/documento/{doc}")
    @Operation(summary = "Buscar cliente por número de documento (DNI/RUC)")
    public ResponseEntity<Cliente> buscarPorDocumento(@PathVariable String doc) {
        return clienteService.buscarPorDocumento(doc)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo cliente")
    public ResponseEntity<Cliente> crear(
            @Valid @RequestBody Cliente cliente,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        cliente.setId(null);
        Cliente guardado = clienteService.guardar(cliente, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar cliente existente")
    public ResponseEntity<Cliente> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Cliente cliente,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        return clienteService.buscarPorId(id).map(existente -> {
            cliente.setId(id);
            return ResponseEntity.ok(clienteService.guardar(cliente, usuario));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar cliente")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        if (clienteService.eliminar(id, usuario)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}