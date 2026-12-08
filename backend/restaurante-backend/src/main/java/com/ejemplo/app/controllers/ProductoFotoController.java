package com.ejemplo.app.controllers;

import java.time.Duration;
import com.ejemplo.app.repositories.ProductoFotoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class ProductoFotoController {
    private final ProductoFotoRepository fotos;

    @GetMapping(value = "/images/productos/{id}/{version}.jpg", produces = MediaType.IMAGE_JPEG_VALUE)
    public ResponseEntity<byte[]> ver(@PathVariable Long id, @PathVariable String version) {
        return fotos.findByProductoIdAndVersion(id, version)
                .map(foto -> ResponseEntity.ok().cacheControl(CacheControl.maxAge(Duration.ofDays(30)).cachePublic().immutable())
                        .contentType(MediaType.IMAGE_JPEG).body(foto.getContenido()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
