package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    Optional<Pedido> findByNumeroPedido(String numeroPedido);
    List<Pedido> findByEstado(Pedido.EstadoPedido estado);
    List<Pedido> findByMesaId(Long mesaId);
    List<Pedido> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
}