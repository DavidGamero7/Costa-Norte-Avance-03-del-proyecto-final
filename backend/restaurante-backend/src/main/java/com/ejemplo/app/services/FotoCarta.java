package com.ejemplo.app.services;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

public final class FotoCarta {
    private FotoCarta() {}

    public static byte[] preparar(MultipartFile archivo) {
        if (archivo == null) return null;
        if (archivo.getSize() > 5L * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "La foto supera los 5 MB.");
        }
        try (var datos = archivo.getInputStream(); var entrada = ImageIO.createImageInputStream(datos)) {
            var lectores = ImageIO.getImageReaders(entrada);
            if (!lectores.hasNext()) throw invalida();
            var lector = lectores.next();
            try {
                String formato = lector.getFormatName();
                if (!("jpeg".equalsIgnoreCase(formato) || "png".equalsIgnoreCase(formato))) throw invalida();
                lector.setInput(entrada, true, true);
                int ancho = lector.getWidth(0), alto = lector.getHeight(0);
                if (ancho < 1 || alto < 1 || (long) ancho * alto > 24_000_000) throw invalida();
                int salto = Math.max(1, Math.max(ancho, alto) / 1280);
                var opciones = lector.getDefaultReadParam();
                opciones.setSourceSubsampling(salto, salto, 0, 0);
                var original = lector.read(0, opciones);
                double escala = Math.min(1.0, 1280.0 / Math.max(original.getWidth(), original.getHeight()));
                var foto = new BufferedImage(Math.max(1, (int)(original.getWidth() * escala)),
                        Math.max(1, (int)(original.getHeight() * escala)), BufferedImage.TYPE_INT_RGB);
                var lienzo = foto.createGraphics();
                try {
                    lienzo.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                    lienzo.drawImage(original, 0, 0, foto.getWidth(), foto.getHeight(), Color.WHITE, null);
                } finally {
                    lienzo.dispose();
                }
                var salida = new ByteArrayOutputStream();
                ImageIO.write(foto, "jpeg", salida);
                return salida.toByteArray();
            } finally {
                lector.dispose();
            }
        } catch (IOException e) {
            throw invalida();
        }
    }

    private static ResponseStatusException invalida() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige una foto JPG o PNG válida de hasta 24 megapíxeles.");
    }
}
