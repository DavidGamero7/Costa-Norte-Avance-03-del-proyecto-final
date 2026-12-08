package com.ejemplo.app.dto;

import lombok.*;

import java.util.List;

/**
 * Respuesta pública de autenticación.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String user;
    private String token;
    private List<String> roles;
    private String sesionId;
}
