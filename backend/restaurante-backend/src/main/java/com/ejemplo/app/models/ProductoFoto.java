package com.ejemplo.app.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "producto_fotos")
@Getter
@NoArgsConstructor
public class ProductoFoto {
    @Id
    @Column(name = "producto_id")
    private Long productoId;
    @Column(nullable = false, length = 36)
    private String version;
    @Lob
    @Column(nullable = false, columnDefinition = "MEDIUMBLOB")
    private byte[] contenido;

    public ProductoFoto(Long productoId, String version, byte[] contenido) {
        this.productoId = productoId;
        this.version = version;
        this.contenido = contenido;
    }
}
