package org.example.d4ud3;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

/**
 * Mantiene el stock de los productos en disco y lo carga al arrancar.
 * Solo existe una instancia (bean de Spring) durante toda la vida de la
 * aplicacion. Las operaciones que leen o modifican el stock se protegen con
 * un bloque synchronized sobre un objeto candado para que una compra sea una
 * operacion atomica.
 */
@Component
public class RepositorioStock {
    private final Object candado = new Object();
    protected Map<String, Integer> stock;
    protected final static String RUTA_FICHERO = "stock.data";

    public RepositorioStock() {
        super();
        stock = load();
    }

    public Map<String, Integer> load() {
        synchronized (candado) {
            File fichero = new File(RUTA_FICHERO);
            System.out.println("Stock en: " + fichero.getAbsolutePath());
            if (!fichero.exists() || fichero.length() == 0) {
                return new HashMap<>();
            }
            try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(fichero))) {
                Object leido = entrada.readObject();
                if (leido instanceof Map) {
                    Map<?, ?> mapa = (Map<?, ?>) leido;
                    Map<String, Integer> res = new HashMap<>();
                    for (Map.Entry<?, ?> e : mapa.entrySet()) {
                        if (e.getKey() instanceof String && e.getValue() instanceof Integer) {
                            res.put((String) e.getKey(), (Integer) e.getValue());
                        }
                    }
                    return res;
                }
                System.err.println("El archivo " + RUTA_FICHERO + " no contiene un mapa valido");
            } catch (ClassNotFoundException | IOException e) {
                System.err.println("Problema leyendo archivo " + RUTA_FICHERO + ": " + e.getMessage());
            }
            return new HashMap<>();
        }
    }

    public boolean save() {
        synchronized (candado) {
            File fichero = new File(RUTA_FICHERO);
            File directorio = fichero.getParentFile();
            if (directorio != null) {
                directorio.mkdirs();
            }
            try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(fichero))) {
                salida.writeObject(stock);
            } catch (IOException e1) {
                System.err.println("ERROR GUARDANDO STOCK: " + e1.getMessage());
                return false;
            }
            return true;
        }
    }

    /** Devuelve una copia para que nadie modifique el mapa interno por accidente. */
    public Map<String, Integer> getAll() {
        synchronized (candado) {
            return new HashMap<>(stock);
        }
    }

    public Integer getOne(String producto) {
        synchronized (candado) {
            return stock.get(producto);
        }
    }

    public void add(String producto, Integer cantidad) {
        synchronized (candado) {
            stock.put(producto, cantidad);
            save();
        }
    }

    /** Anade un producto solo si todavia no existe en el fichero. */
    public void addIfAbsent(String producto, Integer cantidad) {
        synchronized (candado) {
            if (!stock.containsKey(producto)) {
                stock.put(producto, cantidad);
                save();
            }
        }
    }

    public void del(String producto) {
        synchronized (candado) {
            stock.remove(producto);
            save();
        }
    }

    public void modify(String producto, Integer cantidad) {
        synchronized (candado) {
            stock.put(producto, cantidad);
            save();
        }
    }

    /**
     * Intenta descontar de una sola vez todas las cantidades de un pedido.
     * La comprobacion de stock y el descuento se hacen dentro del mismo bloque
     * synchronized, por lo que dos compras concurrentes no pueden dejar el
     * stock negativo.
     *
     * @return true si habia stock y se desconto; false si no habia suficiente
     *         (en ese caso no se modifica nada).
     */
    public boolean comprar(Map<String, Integer> pedido) {
        synchronized (candado) {
            for (Map.Entry<String, Integer> linea : pedido.entrySet()) {
                int cantidad = linea.getValue() == null ? 0 : linea.getValue();
                if (cantidad <= 0) {
                    continue;
                }
                Integer disponible = stock.get(linea.getKey());
                if (disponible == null || disponible < cantidad) {
                    return false;
                }
            }
            for (Map.Entry<String, Integer> linea : pedido.entrySet()) {
                int cantidad = linea.getValue() == null ? 0 : linea.getValue();
                if (cantidad > 0) {
                    stock.put(linea.getKey(), stock.get(linea.getKey()) - cantidad);
                }
            }
            save();
            return true;
        }
    }
}
