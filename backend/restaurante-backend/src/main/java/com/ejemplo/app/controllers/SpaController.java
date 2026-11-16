package com.ejemplo.app.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Entrega las rutas internas de Angular desde Spring Boot. Las reglas de
 * autenticación de la interfaz siguen aplicándose mediante sus guards y la
 * API conserva la validación definitiva de permisos.
 */
@Controller
public class SpaController {

    @GetMapping({
            "/login",
            "/operacion/**",
            "/administracion/**",
            "/acceso-restringido"
    })
    public String index() {
        return "forward:/index.html";
    }
}
