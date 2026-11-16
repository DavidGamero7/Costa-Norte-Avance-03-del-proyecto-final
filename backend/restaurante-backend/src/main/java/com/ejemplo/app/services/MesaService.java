package com.ejemplo.app.services;

import com.ejemplo.app.exceptions.BusinessRuleException;
import com.ejemplo.app.models.Mesa;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.repositories.MesaRepository;
import com.ejemplo.app.repositories.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MesaService {

    private final MesaRepository mesaRepository;
    private final PedidoRepository pedidoRepository;

    @Transactional(readOnly = true)
    public List<Mesa> listarTodas() {
        return mesaRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Mesa> buscarPorId(Long id) {
        return mesaRepository.findById(id);
    }

    @Transactional
    public Mesa guardar(Mesa mesa) {
        return mesaRepository.save(mesa);
    }

    @Transactional
    public Mesa cambiarEstado(Long id, Mesa.EstadoMesa nuevoEstado) {
        Mesa mesa = mesaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Mesa no encontrada con ID: " + id));
        if (nuevoEstado == Mesa.EstadoMesa.LIBRE && pedidoRepository.findByMesaId(id).stream()
                .anyMatch(pedido -> pedido.getEstado() != Pedido.EstadoPedido.COBRADO
                        && pedido.getEstado() != Pedido.EstadoPedido.CANCELADO)) {
            throw new BusinessRuleException("No se puede liberar una mesa con pedidos activos.");
        }
        mesa.setEstado(nuevoEstado);
        return mesaRepository.save(mesa);
    }

    @Transactional
    public boolean eliminar(Long id) {
        return mesaRepository.findById(id).map(m -> {
            mesaRepository.delete(m);
            return true;
        }).orElse(false);
    }
}
