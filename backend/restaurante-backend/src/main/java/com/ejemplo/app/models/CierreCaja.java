package com.ejemplo.app.models;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cierres_caja")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CierreCaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "fecha_apertura", nullable = false)
    @Builder.Default
    private LocalDateTime fechaApertura = LocalDateTime.now();

    @Column(name = "fecha_cierre")
    private LocalDateTime fechaCierre;

    @NotNull(message = "El monto inicial de caja es requerido")
    @Column(name = "monto_inicial", nullable = false, precision = 10, scale = 2)
    private BigDecimal montoInicial;

    @Column(name = "monto_final", precision = 10, scale = 2)
    private BigDecimal montoFinal;

    @Column(name = "total_ventas", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalVentas = BigDecimal.ZERO;

    @Column(name = "total_efectivo", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalEfectivo = BigDecimal.ZERO;

    @Column(name = "total_tarjeta", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalTarjeta = BigDecimal.ZERO;

    @Column(name = "total_otros", nullable = false, precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal totalOtros = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private EstadoCierre estado = EstadoCierre.ABIERTA;

    @Column(name = "usuario_responsable", nullable = false, length = 100)
    private String usuarioResponsable;

    @Column(length = 500)
    private String observaciones;

    public enum EstadoCierre {
        ABIERTA,
        CERRADA
    }
}