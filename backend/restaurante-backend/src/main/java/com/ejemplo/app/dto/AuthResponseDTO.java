package com.ejemplo.app.dto;

import lombok.*;

/**
 * Objeto de respuesta para el login visto en el curso (Slide 13, 21).
 * Devuelve el nombre del usuario y el token de acceso JWT.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponseDTO {
    private String user;
    private String pwd;
    private String token;
}