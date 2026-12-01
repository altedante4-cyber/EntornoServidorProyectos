package org.example.d4ud3;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class RegistroCompras {

    private static final Path FICHERO = Path.of("compras.log");
    private final Object candado = new Object();

    public void registrar(String usuario, Map<String, Integer> cantidades, double total) {
        synchronized (candado) {
            StringBuilder linea = new StringBuilder();
            linea.append(LocalDateTime.now())
                    .append(" | usuario=").append(usuario);
            for (Map.Entry<String, Integer> entrada : cantidades.entrySet()) {
                linea.append(" | ").append(entrada.getKey()).append("=").append(entrada.getValue());
            }
            linea.append(" | total=").append(String.format("%.2f", total)).append(System.lineSeparator());
            try {
                Files.writeString(FICHERO, linea.toString(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("ERROR GUARDANDO LOG DE COMPRAS: " + e.getMessage());
            }
        }
    }
}
