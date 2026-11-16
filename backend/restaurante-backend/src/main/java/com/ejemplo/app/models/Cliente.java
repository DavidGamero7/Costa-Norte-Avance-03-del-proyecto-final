package com.ejemplo.app.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Table(name = "clientes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El nombre o razón social es obligatorio")
    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "tipo_documento", length = 20)
    @Builder.Default
    private String tipoDocumento = "DNI";

    @Column(name = "numero_documento", length = 20, unique = true)
    private String numeroDocumento;

    @Column(length = 30)
    private String telefono;

    @Column(length = 100)
    private String email;

    @Column(length = 200)
    private String direccion;
}