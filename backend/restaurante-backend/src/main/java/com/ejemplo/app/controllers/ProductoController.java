package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Producto;
import com.ejemplo.app.dto.EdicionProducto;
import com.ejemplo.app.services.FotoCarta;
import org.springframework.http.MediaType;
import org.springframework.web.multipart.MultipartFile;
import com.ejemplo.app.services.ProductoService;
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
@RequestMapping("/api/productos")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Productos", description = "Endpoints para el CRUD de productos del restaurante")
public class ProductoController {

    private final ProductoService productoService;
    private final UsuarioActual usuarioActual;

    @GetMapping
    @Operation(summary = "Listar todos los productos")
    public ResponseEntity<List<Producto>> listar(@RequestParam(required = false) Long categoriaId) {
        if (categoriaId != null) {
            return ResponseEntity.ok(productoService.buscarPorCategoria(categoriaId));
        }
        return ResponseEntity.ok(productoService.listarTodos());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar producto por ID")
    public ResponseEntity<Producto> buscarPorId(@PathVariable Long id) {
        return productoService.buscarPorId(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    @Operation(summary = "Crear nuevo producto")
    public ResponseEntity<Producto> crear(
            @Valid @RequestBody Producto producto
    ) {
        producto.setId(null);
        Producto nuevo = productoService.guardar(producto, usuarioActual.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(nuevo);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar producto existente")
    public ResponseEntity<Producto> actualizar(
            @PathVariable Long id,
            @Valid @RequestBody Producto producto
    ) {
        return productoService.buscarPorId(id).map(existente -> {
            producto.setId(id);
            Producto actualizado = productoService.guardar(producto, usuarioActual.email());
            return ResponseEntity.ok(actualizado);
        }).orElse(ResponseEntity.notFound().build());
    }

    @PutMapping(value = "/{id}/edicion", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Producto editar(@PathVariable Long id, @Valid @RequestPart("cambios") EdicionProducto cambios,
                          @RequestPart(value = "foto", required = false) MultipartFile foto) {
        return productoService.editar(id, cambios, FotoCarta.preparar(foto), usuarioActual.email());
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar producto por ID")
    public ResponseEntity<Void> eliminar(
            @PathVariable Long id
    ) {
        if (productoService.eliminar(id, usuarioActual.email())) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
