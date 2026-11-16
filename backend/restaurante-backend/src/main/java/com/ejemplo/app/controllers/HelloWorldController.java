package com.ejemplo.app.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controlador REST para el endpoint /hello.
 * Si se invoca sin cabecera 'Authorization: Bearer <token>', devuelve 403 Forbidden (Slide 20).
 * Si se incluye el token JWT válido, responde 200 OK con el saludo (Slide 22).
 * Ref: Diapositiva 11, 12, 20 y 22 del curso UTP (Victor Hugo Tapia).
 */
@RestController
public class HelloWorldController {

    @RequestMapping("hello")
    public String helloWorld(@RequestParam(value = "name", defaultValue = "World") String name) {
        return "Hello " + name + "!!";
    }
}