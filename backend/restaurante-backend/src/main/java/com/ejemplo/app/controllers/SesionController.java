package com.ejemplo.app.controllers;

import com.ejemplo.app.dto.AuthResponseDTO;
import com.ejemplo.app.security.SesionTurno;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sesion")
@RequiredArgsConstructor
public class SesionController {
    private final SesionTurno sesiones;

    @PostMapping("/renovar")
    public ResponseEntity<AuthResponseDTO> renovar(HttpServletRequest request,
            @RequestHeader(value = "X-Costa-Norte-Sesion", required = false) String id) {
        return sesiones.renovar(request.getSession(false), id)
                .map(token -> ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(token))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED).cacheControl(CacheControl.noStore()).build());
    }

    @PostMapping("/salir")
    public ResponseEntity<Void> salir(HttpServletRequest request,
            @RequestHeader(value = "X-Costa-Norte-Sesion", required = false) String id) {
        sesiones.cerrar(request.getSession(false), id);
        return ResponseEntity.noContent().build();
    }
}
