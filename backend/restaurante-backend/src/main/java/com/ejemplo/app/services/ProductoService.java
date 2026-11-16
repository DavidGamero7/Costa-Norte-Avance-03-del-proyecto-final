package com.ejemplo.app.services;

import com.ejemplo.app.models.Producto;
import com.ejemplo.app.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ProductoService {

    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<Producto> listarTodos() {
        return productoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Producto> buscarPorId(Long id) {
        return productoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Producto> buscarPorCategoria(Long categoriaId) {
        return productoRepository.findByCategoriaId(categoriaId);
    }

    @Transactional
    public Producto guardar(Producto producto, String usuario) {
        boolean esNuevo = (producto.getId() == null);
        Producto guardado = productoRepository.save(producto);
        
        auditoriaService.registrar(
                usuario != null ? usuario : "SISTEMA",
                esNuevo ? "CREAR" : "ACTUALIZAR",
                "PRODUCTOS",
                "Producto: " + guardado.getNombre() + " (ID: " + guardado.getId() + ", Precio: S/ " + guardado.getPrecio() + ")"
        );
        return guardado;
    }

    @Transactional
    public boolean eliminar(Long id, String usuario) {
        return productoRepository.findById(id).map(p -> {
            productoRepository.delete(p);
            auditoriaService.registrar(
                    usuario != null ? usuario : "SISTEMA",
                    "ELIMINAR",
                    "PRODUCTOS",
                    "Eliminado producto ID: " + id + " (" + p.getNombre() + ")"
            );
            return true;
        }).orElse(false);
    }
}