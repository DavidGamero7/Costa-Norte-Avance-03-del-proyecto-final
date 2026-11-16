package com.ejemplo.app.controllers;

import com.ejemplo.app.models.Auditoria;
import com.ejemplo.app.services.AuditoriaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
@Tag(name = "Auditoria", description = "Endpoints para trazabilidad y auditoría de eventos del sistema")
public class AuditoriaController {

    private final AuditoriaService auditoriaService;

    @GetMapping
    @Operation(summary = "Listar últimos registros de auditoría")
    public ResponseEntity<List<Auditoria>> listar(@RequestParam(required = false) String modulo) {
        if (modulo != null && !modulo.isBlank()) {
            return ResponseEntity.ok(auditoriaService.listarPorModulo(modulo.toUpperCase()));
        }
        return ResponseEntity.ok(auditoriaService.listarUltimosEventos());
    }
}