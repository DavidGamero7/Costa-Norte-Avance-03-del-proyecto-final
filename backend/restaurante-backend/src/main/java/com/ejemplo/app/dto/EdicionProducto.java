package com.ejemplo.app.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record EdicionProducto(@NotNull @Valid Valores original, @NotNull @Valid Valores nuevo,
                              @Size(max = 255) String fotoOriginal) {
    public record Valores(@NotNull @PositiveOrZero @Digits(integer = 8, fraction = 2) BigDecimal precio,
                          @NotNull @PositiveOrZero @Max(Integer.MAX_VALUE) @Digits(integer = 10, fraction = 0) BigDecimal stock,
                          @Size(max = 500) String descripcion) {}
}
