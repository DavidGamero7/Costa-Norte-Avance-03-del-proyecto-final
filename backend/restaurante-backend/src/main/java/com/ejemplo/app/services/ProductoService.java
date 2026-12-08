package com.ejemplo.app.services;

import com.ejemplo.app.models.Producto;
import com.ejemplo.app.models.ProductoFoto;
import com.ejemplo.app.dto.EdicionProducto;
import com.ejemplo.app.exceptions.BusinessRuleException;
import com.ejemplo.app.exceptions.ResourceNotFoundException;
import com.ejemplo.app.repositories.ProductoFotoRepository;
import java.util.Objects;
import java.util.UUID;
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
    private final ProductoFotoRepository fotos;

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
    public Producto editar(Long id, EdicionProducto edicion, byte[] imagen, String usuario) {
        var producto = productoRepository.findWithLockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Producto no encontrado."));
        var original = edicion.original();
        var nuevo = edicion.nuevo();
        if (nuevo.precio().compareTo(original.precio()) != 0) {
            comprobar(producto.getPrecio().compareTo(original.precio()) == 0);
            producto.setPrecio(nuevo.precio());
        }
        if (nuevo.stock().compareTo(original.stock()) != 0) {
            comprobar(producto.getStock() == original.stock().intValueExact());
            producto.setStock(nuevo.stock().intValueExact());
        }
        if (!Objects.equals(texto(nuevo.descripcion()), texto(original.descripcion()))) {
            comprobar(Objects.equals(texto(producto.getDescripcion()), texto(original.descripcion())));
            producto.setDescripcion(texto(nuevo.descripcion()));
        }
        if (imagen != null) {
            comprobar(Objects.equals(producto.getImagenUrl(), edicion.fotoOriginal()));
            String version = UUID.randomUUID().toString();
            fotos.save(new ProductoFoto(id, version, imagen));
            producto.setImagenUrl("/images/productos/" + id + "/" + version + ".jpg");
        }
        return guardar(producto, usuario);
    }

    private static String texto(String valor) {
        return valor == null ? "" : valor.strip();
    }

    private static void comprobar(boolean coincide) {
        if (!coincide) throw new BusinessRuleException("Este campo cambió desde que abriste la ficha. Carga los valores actuales y revisa tu edición.");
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