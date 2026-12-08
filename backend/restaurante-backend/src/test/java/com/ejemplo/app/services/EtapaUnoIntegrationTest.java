package com.ejemplo.app.services;

import com.ejemplo.app.models.Mozo;
import com.ejemplo.app.models.Pedido;
import com.ejemplo.app.repositories.AuditoriaRepository;
import com.ejemplo.app.repositories.CierreCajaRepository;
import com.ejemplo.app.repositories.MozoRepository;
import com.ejemplo.app.repositories.PedidoRepository;
import com.ejemplo.app.security.JwtUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:etapauno;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
        "jwt.secret=clave-exclusiva-de-prueba-en-memoria-para-dos-terminales-de-caja-aisladas"
})
@AutoConfigureMockMvc
class EtapaUnoIntegrationTest {
    @Autowired MockMvc http;
    @Autowired JwtUtils jwt;
    @Autowired PedidoRepository pedidos;
    @Autowired MozoRepository mozos;
    @Autowired CierreCajaRepository cajas;
    @Autowired AuditoriaRepository auditoria;

    @Test
    void dosTerminalesObtienenElMismoCobroYElTurnoCuadra() throws Exception {
        String caja = jwt.getJWTToken("caja@prueba.local", List.of("ROLE_CAJA"));
        String mozo = jwt.getJWTToken("mozo@prueba.local", List.of("ROLE_MOZO"));
        Mozo responsable = mozos.saveAndFlush(Mozo.builder().nombre("Mozo").apellido("Prueba").codigo("TEST01").build());
        Long pedidoId = pedidos.saveAndFlush(Pedido.builder().numeroPedido("TEST-COBRO").mozo(responsable)
                .tipoPedido(Pedido.TipoPedido.LLEVAR).estado(Pedido.EstadoPedido.SERVIDO)
                .total(new BigDecimal("50.00")).build()).getId();

        http.perform(get("/api/mozos/activos").header("Authorization", mozo)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").isString()).andExpect(jsonPath("$[0].telefono").doesNotExist());
        http.perform(get("/api/mozos").header("Authorization", mozo)).andExpect(status().isForbidden());
        http.perform(get("/api/cierre-caja/estado").header("Authorization", mozo)).andExpect(content().string("false"));
        http.perform(patch("/api/pedidos/{id}/estado", pedidoId).param("estado", "COBRADO")
                .param("metodoPago", "YAPE").header("Authorization", caja)).andExpect(status().isConflict());
        http.perform(patch("/api/pedidos/{id}/estado", pedidoId).param("estado", "COBRADO")
                .param("metodoPago", "YAPE").header("Authorization", mozo)).andExpect(status().isForbidden());
        http.perform(post("/api/cierre-caja/abrir").header("Authorization", caja)
                .contentType(MediaType.APPLICATION_JSON).content("{\"montoInicial\":100}")).andExpect(status().isCreated());

        var listos = new CountDownLatch(2);
        var inicio = new CountDownLatch(1);
        Callable<Void> cobrar = () -> {
            listos.countDown();
            assertThat(inicio.await(10, TimeUnit.SECONDS)).isTrue();
            http.perform(patch("/api/pedidos/{id}/estado", pedidoId).param("estado", "COBRADO")
                    .param("metodoPago", "YAPE").header("Authorization", caja))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.estado").value("COBRADO"))
                    .andExpect(jsonPath("$.metodoPago").value("YAPE"));
            return null;
        };
        var terminales = Executors.newFixedThreadPool(2);
        try {
            var primera = terminales.submit(cobrar);
            var segunda = terminales.submit(cobrar);
            assertThat(listos.await(10, TimeUnit.SECONDS)).isTrue();
            inicio.countDown();
            primera.get(20, TimeUnit.SECONDS);
            segunda.get(20, TimeUnit.SECONDS);
        } finally {
            inicio.countDown();
            terminales.shutdownNow();
        }

        var turno = cajas.findAll().getFirst();
        var fecha = pedidos.findById(pedidoId).orElseThrow().getFechaCobro().toLocalDate();
        http.perform(get("/api/cierre-caja/{id}/movimientos", turno.getId()).header("Authorization", caja))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].tipo").value("VENTA")).andExpect(jsonPath("$[0].medio").value("YAPE"));
        http.perform(get("/api/cierre-caja/reporte").param("fecha", fecha.toString()).header("Authorization", caja))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].monto").value(50.0));
        http.perform(get("/api/cierre-caja/reporte").param("fecha", fecha.minusDays(1).toString()).header("Authorization", caja))
                .andExpect(status().isOk()).andExpect(jsonPath("$.length()").value(0));
        http.perform(get("/api/cierre-caja/reporte").param("fecha", fecha.toString()).header("Authorization", mozo))
                .andExpect(status().isForbidden());
        assertThat(turno.getTotalVentas()).isEqualByComparingTo("50.00");
        assertThat(turno.getTotalOtros()).isEqualByComparingTo("50.00");
        assertThat(auditoria.findByModuloOrderByFechaHoraDesc("CAJA"))
                .filteredOn(a -> a.getAccion().equals("COBRO")).hasSize(1);
        http.perform(get("/api/cierre-caja/{id}/arqueo", turno.getId()).header("Authorization", caja))
                .andExpect(jsonPath("$.montoEsperado").value(100.0));
        http.perform(post("/api/cierre-caja/{id}/cerrar", turno.getId()).header("Authorization", caja)
                .contentType(MediaType.APPLICATION_JSON).content("{\"montoFinal\":100}")).andExpect(status().isOk());
        http.perform(get("/api/cierre-caja/{id}/arqueo", turno.getId()).header("Authorization", caja))
                .andExpect(jsonPath("$.diferencia").value(0.0));
    }
}
