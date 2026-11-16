package com.ejemplo.app.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "mesas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mesa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "El número de mesa es obligatorio")
    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @NotNull(message = "La capacidad es obligatoria")
    @Column(nullable = false)
    private Integer capacidad;

    @Column(nullable = false, length = 50)
    @Builder.Default
    private String ubicacion = "SALON_PRINCIPAL";

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EstadoMesa estado = EstadoMesa.LIBRE;

    public enum EstadoMesa {
        LIBRE,
        OCUPADA,
        RESERVADA,
        MANTENIMIENTO
    }
}