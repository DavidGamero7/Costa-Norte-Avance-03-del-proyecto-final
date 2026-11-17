package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Producto> findWithLockById(Long id);

    List<Producto> findByCategoriaId(Long categoriaId);
    List<Producto> findByDisponibleTrue();
    List<Producto> findByNombreContainingIgnoreCase(String termino);
    boolean existsByNombreIgnoreCase(String nombre);
}
