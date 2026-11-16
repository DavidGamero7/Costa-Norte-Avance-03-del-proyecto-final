package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByDisponibleTrue();
    List<Producto> findByNombreContainingIgnoreCase(String termino);
}