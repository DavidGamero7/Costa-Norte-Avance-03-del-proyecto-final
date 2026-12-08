package com.ejemplo.app.repositories;

import com.ejemplo.app.models.ProductoFoto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ProductoFotoRepository extends JpaRepository<ProductoFoto, Long> {
    Optional<ProductoFoto> findByProductoIdAndVersion(Long productoId, String version);
}
