package com.ejemplo.app.services;

import com.ejemplo.app.models.Categoria;
import com.ejemplo.app.repositories.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Categoria> buscarPorId(Long id) {
        return categoriaRepository.findById(id);
    }

    @Transactional
    public Categoria guardar(Categoria categoria, String usuario) {
        boolean esNuevo = (categoria.getId() == null);
        Categoria guardada = categoriaRepository.save(categoria);
        auditoriaService.registrar(
                usuario != null ? usuario : "SISTEMA",
                esNuevo ? "CREAR" : "ACTUALIZAR",
                "CATEGORIAS",
                "Categoría: " + guardada.getNombre() + " (ID: " + guardada.getId() + ")"
        );
        return guardada;
    }

    @Transactional
    public boolean eliminar(Long id, String usuario) {
        return categoriaRepository.findById(id).map(c -> {
            categoriaRepository.delete(c);
            auditoriaService.registrar(
                    usuario != null ? usuario : "SISTEMA",
                    "ELIMINAR",
                    "CATEGORIAS",
                    "Eliminada categoría: " + c.getNombre() + " (ID: " + id + ")"
            );
            return true;
        }).orElse(false);
    }
}