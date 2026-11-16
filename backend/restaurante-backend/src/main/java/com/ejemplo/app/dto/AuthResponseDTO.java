package com.ejemplo.app.dto;

import lombok.*;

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
}
