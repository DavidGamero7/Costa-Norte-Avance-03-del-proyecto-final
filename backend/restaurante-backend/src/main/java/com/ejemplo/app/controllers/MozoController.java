package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Mozo;
import com.ejemplo.app.services.MozoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mozos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Mozos", description = "Endpoints para el CRUD de mozos y personal")
public class MozoController {

    private final MozoService mozoService;

    public record MozoActivo(Long id, String nombre) {}

    @GetMapping("/activos")
    public List<MozoActivo> activosParaComanda() {
        return mozoService.listarActivos().stream()
                .map(m -> new MozoActivo(m.getId(), (m.getNombre().strip() + " " + m.getApellido()).strip()))
                .toList();
    }

    @GetMapping
    @Operation(summary = "Listar mozos (por defecto solo activos)")
    public ResponseEntity<List<Mozo>> listar(@RequestParam(required = false, defaultValue = "false") boolean todos) {
        return ResponseEntity.ok(todos ? mozoService.listarTodos() : mozoService.listarActivos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar mozo por ID")
    public ResponseEntity<Mozo> buscarPorId(@PathVariable Long id) {
        return mozoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Registrar nuevo mozo")
    public ResponseEntity<Mozo> crear(@Valid @RequestBody Mozo mozo) {
        mozo.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(mozoService.guardar(mozo));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar datos de mozo")
    public ResponseEntity<Mozo> actualizar(@PathVariable Long id, @Valid @RequestBody Mozo mozo) {
        return mozoService.buscarPorId(id).map(existente -> {
            mozo.setId(id);
            return ResponseEntity.ok(mozoService.guardar(mozo));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar mozo")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (mozoService.eliminar(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
