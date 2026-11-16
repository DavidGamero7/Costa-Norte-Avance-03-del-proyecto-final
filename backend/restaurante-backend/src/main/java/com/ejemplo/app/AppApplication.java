package com.ejemplo.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AppApplication {

    public static void main(String[] args) {
        SpringApplication.run(AppApplication.class, args);
        System.out.println("==================================================");
        System.out.println("🚀 RESTAURANTE POS BACKEND INICIADO CON ÉXITO");
        System.out.println("📍 URL Base: http://localhost:8080");
        System.out.println("📑 Swagger UI: http://localhost:8080/swagger-ui/index.html");
        System.out.println("💾 Consola H2: http://localhost:8080/h2-console");
        System.out.println("⚡ Listo para recibir peticiones en Thunder Client");
        System.out.println("==================================================");
    }
}