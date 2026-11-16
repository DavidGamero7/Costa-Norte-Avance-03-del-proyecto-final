package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Categoria;
import com.ejemplo.app.services.CategoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categorias")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Categorias", description = "Endpoints para el CRUD de categorias de productos")
public class CategoriaController {

    private final CategoriaService categoriaService;

    @GetMapping("/hello")
    @Operation(summary = "Endpoint de saludo de prueba")
    public String sayHello() {
        return "Hello";
    }

    @GetMapping
    @Operation(summary = "Listar todas las categorías")
    public ResponseEntity<List<Categoria>> listar() {
        return ResponseEntity.ok(categoriaService.listarTodas());
    }

    @GetMapping("/all")
    @Operation(summary = "Obtener lista de categorías en formato ArrayList")
    public List<Categoria> getAllCategories() {
        return categoriaService.listarTodas();
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener categoría por ID")
    public ResponseEntity<Categoria> buscarPorId(@PathVariable Long id) {
        return categoriaService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nueva categoría")
    public ResponseEntity<Categoria> crear(
            @Valid @RequestBody Categoria categoria,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        categoria.setId(null);
        Categoria nueva = categoriaService.guardar(categoria, usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(nueva);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar categoría")
    public ResponseEntity<Categoria> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Categoria categoria,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        return categoriaService.buscarPorId(id).map(existente -> {
            categoria.setId(id);
            return ResponseEntity.ok(categoriaService.guardar(categoria, usuario));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar categoría")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id,
            @RequestHeader(value = "X-Usuario", required = false, defaultValue = "ADMIN") String usuario
    ) {
        if (categoriaService.eliminar(id, usuario)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}