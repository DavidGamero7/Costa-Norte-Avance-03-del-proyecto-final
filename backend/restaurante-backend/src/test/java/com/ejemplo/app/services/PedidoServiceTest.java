package com.ejemplo.app.services;

import com.ejemplo.app.models.DetallePedido;
import com.ejemplo.app.models.Mesa;
import com.ejemplo.app.models.Mozo;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.models.Producto;
import com.ejemplo.app.repositories.MesaRepository;
import com.ejemplo.app.repositories.MozoRepository;
import com.ejemplo.app.repositories.PedidoRepository;
import com.ejemplo.app.repositories.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock private PedidoRepository pedidoRepository;
    @Mock private MesaRepository mesaRepository;
    @Mock private MozoRepository mozoRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private AuditoriaService auditoriaService;
    @InjectMocks private PedidoService sut;

    private Producto producto;
    private Mesa mesa;

    @BeforeEach
    void setUp() {
        producto = Producto.builder().id(10L).nombre("Lomo").precio(new BigDecimal("38.50"))
                .stock(10).disponible(true).build();
        mesa = Mesa.builder().id(4L).numero("MESA-04").capacidad(4).estado(Mesa.EstadoMesa.LIBRE).build();
    }

    @Test
    void crearPedido_descuentaStockYOcupaMesa() {
        Pedido pedido = pedidoConDetalle(Pedido.EstadoPedido.PENDIENTE);
        when(mozoRepository.findById(2L)).thenReturn(Optional.of(Mozo.builder().id(2L).activo(true).build()));
        when(productoRepository.findWithLockById(10L)).thenReturn(Optional.of(producto));
        when(mesaRepository.findById(4L)).thenReturn(Optional.of(mesa));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(call -> call.getArgument(0));

        Pedido creado = sut.crearPedido(pedido, "mozo@costanorte.pe");

        assertEquals(8, producto.getStock());
        assertEquals(Mesa.EstadoMesa.OCUPADA, mesa.getEstado());
        assertEquals(new BigDecimal("77.00"), creado.getTotal());
    }

    @Test
    void cancelarPedido_reponeStockYLiberaMesa() {
        Pedido pedido = pedidoConDetalle(Pedido.EstadoPedido.PENDIENTE);
        mesa.setEstado(Mesa.EstadoMesa.OCUPADA);
        producto.setStock(8);
        when(pedidoRepository.findLockedById(1L)).thenReturn(Optional.of(pedido));
        when(productoRepository.findWithLockById(10L)).thenReturn(Optional.of(producto));
        when(mesaRepository.findById(4L)).thenReturn(Optional.of(mesa));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(call -> call.getArgument(0));

        Pedido cancelado = sut.cambiarEstado(1L, Pedido.EstadoPedido.CANCELADO, null, "admin@costanorte.pe");

        assertEquals(Pedido.EstadoPedido.CANCELADO, cancelado.getEstado());
        assertEquals(10, producto.getStock());
        assertEquals(Mesa.EstadoMesa.LIBRE, mesa.getEstado());
    }

    private Pedido pedidoConDetalle(Pedido.EstadoPedido estado) {
        DetallePedido detalle = DetallePedido.builder().producto(producto).cantidad(2)
                .precioUnitario(producto.getPrecio()).subtotal(new BigDecimal("77.00")).build();
        Pedido pedido = Pedido.builder().id(1L).numeroPedido("PED-01").mesa(mesa)
                .mozo(Mozo.builder().id(2L).build()).tipoPedido(Pedido.TipoPedido.COMEDOR)
                .estado(estado).detalles(List.of(detalle)).build();
        detalle.setPedido(pedido);
        return pedido;
    }
}
