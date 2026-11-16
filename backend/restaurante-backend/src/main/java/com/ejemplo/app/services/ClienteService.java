package com.ejemplo.app.services;

import com.ejemplo.app.models.Cliente;
import com.ejemplo.app.repositories.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorId(Long id) {
        return clienteRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public Optional<Cliente> buscarPorDocumento(String documento) {
        return clienteRepository.findByNumeroDocumento(documento);
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscarPorNombre(String nombre) {
        return clienteRepository.findByNombreContainingIgnoreCase(nombre);
    }

    @Transactional
    public Cliente guardar(Cliente cliente, String usuario) {
        boolean esNuevo = (cliente.getId() == null);
        Cliente guardado = clienteRepository.save(cliente);

        auditoriaService.registrar(
                usuario != null ? usuario : "SISTEMA",
                esNuevo ? "CREAR" : "ACTUALIZAR",
                "CLIENTES",
                "Cliente: " + guardado.getNombre() + " (" + guardado.getTipoDocumento() + ": " + guardado.getNumeroDocumento() + ")"
        );
        return guardado;
    }

    @Transactional
    public boolean eliminar(Long id, String usuario) {
        return clienteRepository.findById(id).map(c -> {
            clienteRepository.delete(c);
            auditoriaService.registrar(
                    usuario != null ? usuario : "SISTEMA",
                    "ELIMINAR",
                    "CLIENTES",
                    "Eliminado cliente: " + c.getNombre() + " (ID: " + id + ")"
            );
            return true;
        }).orElse(false);
    }
}