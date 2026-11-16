package com.ejemplo.app.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditorias")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String usuario;

    @Column(nullable = false, length = 50)
    private String accion; // CREAR, ACTUALIZAR, ELIMINAR, COBRO, CIERRE_CAJA

    @Column(nullable = false, length = 50)
    private String modulo; // PRODUCTOS, PEDIDOS, CAJA, CATEGORIAS, MESAS

    @Column(nullable = false, columnDefinition = "TEXT")
    private String detalles;

    @Column(name = "fecha_hora", nullable = false)
    @Builder.Default
    private LocalDateTime fechaHora = LocalDateTime.now();

    @Column(name = "ip_address", length = 50)
    @Builder.Default
    private String ipAddress = "127.0.0.1";
}