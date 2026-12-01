package org.example.d4ud3;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DatosInicialesConfig {

    private static final int[] STOCK_INICIAL = {50, 30, 20, 15, 10};

    @Bean
    CommandLineRunner initStock(final RepositorioStock repo, final Catalogo catalogo) {
        return new CommandLineRunner() {
            @Override
            public void run(String... args) {
                int i = 0;
                int anadidos = 0;
                for (Producto producto : catalogo.getProductos()) {
                    if (repo.getOne(producto.getId()) == null) {
                        repo.addIfAbsent(producto.getId(), STOCK_INICIAL[i]);
                        anadidos++;
                    }
                    i++;
                }
                if (anadidos > 0) {
                    System.out.println("Stock inicial completado: " + anadidos + " productos nuevos.");
                } else {
                    System.out.println("Stock ya existente, no se reinicia.");
                }
            }
        };
    }
}
