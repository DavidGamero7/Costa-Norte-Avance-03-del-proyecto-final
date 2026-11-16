package com.ejemplo.app.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LoginRequestDTO {
    @NotBlank(message = "El usuario es obligatorio")
    @JsonAlias({"user", "email"})
    private String username;

    @NotBlank(message = "La contraseña es obligatoria")
    private String password;
}
