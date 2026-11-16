package com.ejemplo.app.services;

import com.ejemplo.app.models.Mesa;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.Producto;
import com.ejemplo.app.repositories.MesaRepository;
import com.ejemplo.app.repositories.PedidoRepository;
import com.ejemplo.app.repositories.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final MesaRepository mesaRepository;
    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;

    @Transactional(readOnly = true)
    public List<Pedido> listarTodos() {
        return pedidoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Pedido> buscarPorId(Long id) {
        return pedidoRepository.findById(id);
    }

    @Transactional(readOnly = true)
    public List<Pedido> listarPorEstado(Pedido.EstadoPedido estado) {
        return pedidoRepository.findByEstado(estado);
    }

    @Transactional
    public Pedido crearPedido(Pedido pedido, String usuario) {
        if (pedido.getNumeroPedido() == null || pedido.getNumeroPedido().isBlank()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmss"));
            pedido.setNumeroPedido("PED-" + timestamp);
        }

        // Vincular detalles y calcular subtotales
        if (pedido.getDetalles() != null) {
            pedido.getDetalles().forEach(detalle -> {
                detalle.setPedido(pedido);
                if (detalle.getProducto() != null && detalle.getProducto().getId() != null) {
                    Producto prod = productoRepository.findById(detalle.getProducto().getId())
                            .orElseThrow(() -> new RuntimeException("Producto no encontrado"));
                    detalle.setPrecioUnitario(prod.getPrecio());
                    detalle.setSubtotal(prod.getPrecio().multiply(BigDecimal.valueOf(detalle.getCantidad())));
                }
            });
        }

        pedido.recalcularTotal();

        // Si es de comedor y tiene mesa, actualizar estado a OCUPADA
        if (pedido.getMesa() != null && pedido.getMesa().getId() != null) {
            mesaRepository.findById(pedido.getMesa().getId()).ifPresent(m -> {
                m.setEstado(Mesa.EstadoMesa.OCUPADA);
                mesaRepository.save(m);
            });
        }

        Pedido guardado = pedidoRepository.save(pedido);

        auditoriaService.registrar(
                usuario != null ? usuario : "MOZO",
                "CREAR",
                "PEDIDOS",
                "Nuevo Pedido: " + guardado.getNumeroPedido() + " - Total: S/ " + guardado.getTotal()
        );

        return guardado;
    }

    @Transactional
    public Pedido cambiarEstado(Long id, Pedido.EstadoPedido nuevoEstado, String metodoPago, String usuario) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con ID: " + id));

        pedido.setEstado(nuevoEstado);
        if (metodoPago != null) {
            pedido.setMetodoPago(metodoPago);
        }

        // Si fue cobrado o cancelado, liberar la mesa
        if ((nuevoEstado == Pedido.EstadoPedido.COBRADO || nuevoEstado == Pedido.EstadoPedido.CANCELADO) 
                && pedido.getMesa() != null) {
            mesaRepository.findById(pedido.getMesa().getId()).ifPresent(m -> {
                m.setEstado(Mesa.EstadoMesa.LIBRE);
                mesaRepository.save(m);
            });
        }

        Pedido actualizado = pedidoRepository.save(pedido);

        auditoriaService.registrar(
                usuario != null ? usuario : "CAJERO",
                nuevoEstado == Pedido.EstadoPedido.COBRADO ? "COBRO" : "ACTUALIZAR",
                "PEDIDOS",
                "Pedido " + pedido.getNumeroPedido() + " cambió a estado " + nuevoEstado
        );

        return actualizado;
    }

    @Transactional
    public boolean eliminar(Long id, String usuario) {
        return pedidoRepository.findById(id).map(p -> {
            pedidoRepository.delete(p);
            auditoriaService.registrar(
                    usuario != null ? usuario : "ADMIN",
                    "ELIMINAR",
                    "PEDIDOS",
                    "Eliminado pedido #" + p.getNumeroPedido()
            );
            return true;
        }).orElse(false);
    }
}