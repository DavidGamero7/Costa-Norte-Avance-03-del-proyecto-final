package com.ejemplo.app.services;

import com.ejemplo.app.exceptions.BusinessRuleException;
import com.ejemplo.app.models.DetallePedido;
import com.ejemplo.app.models.Mesa;
import com.ejemplo.app.models.Mozo;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.Producto;
import com.ejemplo.app.repositories.MesaRepository;
import com.ejemplo.app.repositories.MozoRepository;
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
    private final MozoRepository mozoRepository;
    private final ProductoRepository productoRepository;
    private final AuditoriaService auditoriaService;
    private final CierreCajaService cierreCajaService;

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
        validarPedido(pedido);
        if (pedido.getNumeroPedido() == null || pedido.getNumeroPedido().isBlank()) {
            String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyMMddHHmmssSSS"));
            pedido.setNumeroPedido("PED-" + timestamp);
        }

        Mozo mozo = mozoRepository.findById(pedido.getMozo().getId())
                .filter(Mozo::getActivo)
                .orElseThrow(() -> new BusinessRuleException("El mozo seleccionado no existe o no está activo."));
        pedido.setMozo(mozo);

        prepararDetallesYDescontarStock(pedido);

        pedido.recalcularTotal();

        ocuparMesaSiCorresponde(pedido);

        Pedido guardado = pedidoRepository.save(pedido);

        auditoriaService.registrar(
                usuario,
                "CREAR",
                "PEDIDOS",
                "Nuevo Pedido: " + guardado.getNumeroPedido() + " - Total: S/ " + guardado.getTotal()
        );

        return guardado;
    }

    @Transactional
    public Pedido cambiarEstado(Long id, Pedido.EstadoPedido nuevoEstado, String metodoPago, String usuario) {
        Pedido pedido = pedidoRepository.findLockedById(id)
                .orElseThrow(() -> new BusinessRuleException("Pedido no encontrado con ID: " + id));
        if (pedido.getEstado() == nuevoEstado) {
            if (nuevoEstado == Pedido.EstadoPedido.COBRADO
                    && (metodoPago == null || !metodoPago.trim().equalsIgnoreCase(pedido.getMetodoPago()))) {
                throw new BusinessRuleException("Este pedido ya fue cobrado con " + pedido.getMetodoPago() + ".");
            }
            return pedido;
        }
        validarTransicion(pedido.getEstado(), nuevoEstado);

        pedido.setEstado(nuevoEstado);
        if (nuevoEstado == Pedido.EstadoPedido.COBRADO) {
            cierreCajaService.registrarCobro(pedido, metodoPago, usuario);
        }

        if (nuevoEstado == Pedido.EstadoPedido.CANCELADO) {
            reponerStock(pedido);
        }

        // Si fue cobrado o cancelado, liberar la mesa.
        if ((nuevoEstado == Pedido.EstadoPedido.COBRADO || nuevoEstado == Pedido.EstadoPedido.CANCELADO) 
                && pedido.getMesa() != null) {
            mesaRepository.findById(pedido.getMesa().getId()).ifPresent(m -> {
                m.setEstado(Mesa.EstadoMesa.LIBRE);
                mesaRepository.save(m);
            });
        }

        Pedido actualizado = pedidoRepository.save(pedido);

        auditoriaService.registrar(
                usuario,
                nuevoEstado == Pedido.EstadoPedido.COBRADO ? "COBRO" : "ACTUALIZAR",
                "PEDIDOS",
                "Pedido " + pedido.getNumeroPedido() + " cambió a estado " + nuevoEstado
        );

        return actualizado;
    }

    @Transactional
    public boolean eliminar(Long id, String usuario) {
        return pedidoRepository.findLockedById(id).map(p -> {
            if (p.getEstado() != Pedido.EstadoPedido.PENDIENTE && p.getEstado() != Pedido.EstadoPedido.CANCELADO) {
                throw new BusinessRuleException("Solo se puede eliminar un pedido pendiente o cancelado.");
            }
            if (p.getEstado() == Pedido.EstadoPedido.PENDIENTE) {
                reponerStock(p);
                liberarMesa(p);
            }
            pedidoRepository.delete(p);
            auditoriaService.registrar(
                    usuario,
                    "ELIMINAR",
                    "PEDIDOS",
                    "Eliminado pedido #" + p.getNumeroPedido()
            );
            return true;
        }).orElse(false);
    }

    private void validarPedido(Pedido pedido) {
        if (pedido.getTipoPedido() == null) {
            throw new BusinessRuleException("El tipo de pedido es obligatorio.");
        }
        if (pedido.getMozo() == null || pedido.getMozo().getId() == null) {
            throw new BusinessRuleException("Debe seleccionar un mozo activo.");
        }
        if (pedido.getDetalles() == null || pedido.getDetalles().isEmpty()) {
            throw new BusinessRuleException("El pedido debe incluir al menos un producto.");
        }
        if (pedido.getTipoPedido() == Pedido.TipoPedido.COMEDOR
                && (pedido.getMesa() == null || pedido.getMesa().getId() == null)) {
            throw new BusinessRuleException("Los pedidos de salón requieren una mesa.");
        }
    }

    private void prepararDetallesYDescontarStock(Pedido pedido) {
        for (DetallePedido detalle : pedido.getDetalles()) {
            if (detalle.getProducto() == null || detalle.getProducto().getId() == null
                    || detalle.getCantidad() == null || detalle.getCantidad() <= 0) {
                throw new BusinessRuleException("Cada detalle debe indicar un producto y una cantidad válida.");
            }
            Producto producto = productoRepository.findWithLockById(detalle.getProducto().getId())
                    .orElseThrow(() -> new BusinessRuleException("Producto no encontrado."));
            if (!Boolean.TRUE.equals(producto.getDisponible())) {
                throw new BusinessRuleException("El producto " + producto.getNombre() + " no está disponible.");
            }
            if (producto.getStock() < detalle.getCantidad()) {
                throw new BusinessRuleException("Stock insuficiente para " + producto.getNombre() + ".");
            }
            producto.setStock(producto.getStock() - detalle.getCantidad());
            detalle.setProducto(producto);
            detalle.setPrecioUnitario(producto.getPrecio());
            detalle.setSubtotal(producto.getPrecio().multiply(BigDecimal.valueOf(detalle.getCantidad())));
            detalle.setPedido(pedido);
        }
    }

    private void ocuparMesaSiCorresponde(Pedido pedido) {
        if (pedido.getTipoPedido() != Pedido.TipoPedido.COMEDOR) {
            pedido.setMesa(null);
            return;
        }
        Mesa mesa = mesaRepository.findById(pedido.getMesa().getId())
                .orElseThrow(() -> new BusinessRuleException("Mesa no encontrada."));
        if (mesa.getEstado() != Mesa.EstadoMesa.LIBRE) {
            throw new BusinessRuleException("La mesa seleccionada no está libre.");
        }
        mesa.setEstado(Mesa.EstadoMesa.OCUPADA);
        pedido.setMesa(mesa);
    }

    private void reponerStock(Pedido pedido) {
        for (DetallePedido detalle : pedido.getDetalles()) {
            Producto producto = productoRepository.findWithLockById(detalle.getProducto().getId())
                    .orElseThrow(() -> new BusinessRuleException("Producto no encontrado al reponer stock."));
            producto.setStock(producto.getStock() + detalle.getCantidad());
        }
    }

    private void liberarMesa(Pedido pedido) {
        if (pedido.getMesa() != null) {
            mesaRepository.findById(pedido.getMesa().getId()).ifPresent(mesa -> mesa.setEstado(Mesa.EstadoMesa.LIBRE));
        }
    }

    private void validarTransicion(Pedido.EstadoPedido actual, Pedido.EstadoPedido nuevo) {
        boolean permitida = switch (actual) {
            case PENDIENTE -> nuevo == Pedido.EstadoPedido.EN_PREPARACION || nuevo == Pedido.EstadoPedido.CANCELADO;
            case EN_PREPARACION -> nuevo == Pedido.EstadoPedido.SERVIDO || nuevo == Pedido.EstadoPedido.CANCELADO;
            case SERVIDO -> nuevo == Pedido.EstadoPedido.COBRADO;
            case COBRADO, CANCELADO -> false;
        };
        if (!permitida) {
            throw new BusinessRuleException("Transición de pedido no permitida: " + actual + " a " + nuevo + ".");
        }
    }
}
