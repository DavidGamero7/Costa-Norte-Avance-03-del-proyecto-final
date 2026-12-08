package com.ejemplo.app.repositories;

import com.ejemplo.app.models.Pedido;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import com.ejemplo.app.dto.ApunteCaja;
import org.springframework.data.jpa.repository.Lock;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    String COBROS = """
            select new com.ejemplo.app.dto.ApunteCaja(p.id, c.id, 'VENTA', p.numeroPedido,
                   p.metodoPago, p.total, p.fechaCobro, p.cobradoPor)
              from Pedido p join p.cierreCaja c where p.estado = COBRADO
            """;

    @Query(COBROS + " and c.id = :turno")
    List<ApunteCaja> cobrosDelTurno(Long turno);

    @Query(COBROS + " and p.fechaCobro >= :inicio and p.fechaCobro < :fin")
    List<ApunteCaja> cobrosDelDia(LocalDateTime inicio, LocalDateTime fin);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Pedido> findLockedById(Long id);

    Optional<Pedido> findByNumeroPedido(String numeroPedido);
    List<Pedido> findByEstado(Pedido.EstadoPedido estado);
    List<Pedido> findByMesaId(Long mesaId);
    List<Pedido> findByFechaHoraBetween(LocalDateTime inicio, LocalDateTime fin);
}
