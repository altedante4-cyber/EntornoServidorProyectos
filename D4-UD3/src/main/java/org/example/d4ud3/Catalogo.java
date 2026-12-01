package org.example.d4ud3;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class Catalogo {

    private final List<Producto> productos;

    public Catalogo() {
        productos = new ArrayList<>();
        productos.add(new Producto("creatina", "Creatina Monohidrato",
                "Creatina micronizada de 300 g para fuerza y rendimiento.", 19.90));
        productos.add(new Producto("proteina", "Proteina Whey",
                "Proteina de suero de leche sabor chocolate, 1 kg.", 29.90));
        productos.add(new Producto("barrita", "Barrita Proteica",
                "Barrita de 60 g con 20 g de proteina, sabor cacao.", 2.50));
        productos.add(new Producto("preentreno", "Pre-Entreno",
                "Formula con cafeina y beta-alanina, 300 g.", 24.90));
        productos.add(new Producto("bcaa", "BCAA 2:1:1",
                "Aminoacidos ramificados para recuperacion muscular, 250 g.", 17.50));
    }

    public List<Producto> getProductos() {
        return productos;
    }

    public Producto getProducto(String id) {
        for (Producto producto : productos) {
            if (producto.getId().equals(id)) {
                return producto;
            }
        }
        return null;
    }

    public String getNombre(String id) {
        Producto producto = getProducto(id);
        if (producto != null) {
            return producto.getNombre();
        }
        return id;
    }

    public double getPrecio(String id) {
        Producto producto = getProducto(id);
        if (producto != null) {
            return producto.getPrecio();
        }
        return 0.0;
    }
}
