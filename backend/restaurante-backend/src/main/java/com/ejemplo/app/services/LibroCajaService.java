package com.ejemplo.app.services;

import com.ejemplo.app.dto.ApunteCaja;
import com.ejemplo.app.repositories.MovimientoCajaRepository;
import com.ejemplo.app.repositories.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LibroCajaService {
    private final PedidoRepository pedidos;
    private final MovimientoCajaRepository movimientos;

    public List<ApunteCaja> turno(Long turno) {
        return ordenar(pedidos.cobrosDelTurno(turno), movimientos.apuntesDelTurno(turno));
    }

    public List<ApunteCaja> dia(LocalDate fecha) {
        var inicio = fecha.atStartOfDay();
        var fin = fecha.plusDays(1).atStartOfDay();
        return ordenar(pedidos.cobrosDelDia(inicio, fin), movimientos.apuntesDelDia(inicio, fin));
    }

    private List<ApunteCaja> ordenar(List<ApunteCaja> ventas, List<ApunteCaja> manuales) {
        return Stream.concat(ventas.stream(), manuales.stream())
                .sorted(Comparator.comparing(ApunteCaja::fechaHora, Comparator.nullsLast(Comparator.reverseOrder()))
                        .thenComparing(ApunteCaja::tipo).thenComparing(ApunteCaja::id))
                .toList();
    }
}
