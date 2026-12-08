package com.ejemplo.app.services;

import com.ejemplo.app.repositories.ProductoRepository;
import com.ejemplo.app.security.JwtUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.Map;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:h2:mem:edicion;MODE=MySQL;DB_CLOSE_DELAY=-1",
    "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
    "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
    "jwt.secret=clave-de-prueba-aislada-para-edicion-de-carta-del-restaurante-costa-norte"
})
@AutoConfigureMockMvc
class EdicionCartaIntegrationTest {
    @Autowired MockMvc http;
    @Autowired JwtUtils jwt;
    @Autowired ObjectMapper json;
    @Autowired ProductoRepository productos;

    @Test
    void editaLaFichaYFotoSinPerderStockDelTurno() throws Exception {
        var producto = productos.findAll().getFirst();
        var id = producto.getId();
        var ruta = "/api/productos/" + id + "/edicion";
        var antes = Map.of("precio", producto.getPrecio(), "stock", producto.getStock(), "descripcion", producto.getDescripcion());
        var despues = Map.of("precio", 49.90, "stock", 21, "descripcion", "Porción de prueba");
        var datos = new java.util.HashMap<String,Object>(Map.of("original", antes, "nuevo", despues));
        datos.put("fotoOriginal", producto.getImagenUrl());
        var cambios = parte(datos);
        var admin = jwt.getJWTToken("admin@prueba.local", List.of("ROLE_ADMIN"));
        for (String rol : List.of("ROLE_MOZO", "ROLE_CAJA")) {
            http.perform(multipart(HttpMethod.PUT, ruta).file(cambios).header("Authorization", jwt.getJWTToken("personal", List.of(rol))))
                    .andExpect(status().isForbidden());
        }
        var png = new ByteArrayOutputStream();
        ImageIO.write(new BufferedImage(3, 2, BufferedImage.TYPE_INT_RGB), "png", png);
        var archivo = new MockMultipartFile("foto", "plato.png", "image/png", png.toByteArray());
        var respuesta = http.perform(multipart(HttpMethod.PUT, ruta).file(cambios).file(archivo).header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.precio").value(49.90))
                .andExpect(jsonPath("$.stock").value(21)).andExpect(jsonPath("$.descripcion").value("Porción de prueba"))
                .andReturn().getResponse();
        var url = json.readTree(respuesta.getContentAsByteArray()).get("imagenUrl").asText();
        var imagen = http.perform(get(url)).andExpect(status().isOk()).andExpect(content().contentType("image/jpeg"))
                .andReturn().getResponse().getContentAsByteArray();
        assertThat(ImageIO.read(new java.io.ByteArrayInputStream(imagen)).getWidth()).isEqualTo(3);

        var vendido = productos.findById(id).orElseThrow();
        vendido.setStock(20);
        productos.saveAndFlush(vendido);
        var soloTexto = Map.of("precio", 49.90, "stock", 21, "descripcion", "Con ají");
        var texto = parte(Map.of("original", despues, "nuevo", soloTexto, "fotoOriginal", url));
        http.perform(multipart(HttpMethod.PUT, ruta).file(texto).header("Authorization", admin))
                .andExpect(status().isOk()).andExpect(jsonPath("$.stock").value(20)).andExpect(jsonPath("$.imagenUrl").value(url));
        var stockViejo = parte(Map.of("original", soloTexto, "nuevo", Map.of("precio", 50, "stock", 30, "descripcion", "Con ají")));
        http.perform(multipart(HttpMethod.PUT, ruta).file(stockViejo).header("Authorization", admin)).andExpect(status().isConflict());
        http.perform(multipart(HttpMethod.PUT, ruta).file(texto).file(new MockMultipartFile("foto", "invalida.png", "image/png", new byte[]{1,2}))
                .header("Authorization", admin)).andExpect(status().isBadRequest());
        http.perform(get("/api/productos/" + id).header("Authorization", admin)).andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(20)).andExpect(jsonPath("$.precio").value(49.90))
                .andExpect(jsonPath("$.imagenUrl").value(url));
    }

    private MockMultipartFile parte(Map<String, ?> datos) throws Exception {
        return new MockMultipartFile("cambios", "", "application/json", json.writeValueAsBytes(datos));
    }
}
