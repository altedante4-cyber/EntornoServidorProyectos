package org.example.d4ud3;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

/**
 * Demostracion academica del problema de concurrencia "comprobar y descontar"
 * sin sincronizacion frente a la solucion atomica utilizada en RepositorioStock.
 */
class DemostracionCondicionCarreraTest {

    @Test
    void sinSincronizarElStockPuedeQuedarNegativo() throws Exception {
        int stockInicial = 3;
        int compradores = 5;
        AtomicInteger stock = new AtomicInteger(stockInicial);
        AtomicInteger exitos = new AtomicInteger(0);
        CyclicBarrier barrera = new CyclicBarrier(compradores);
        ExecutorService pool = Executors.newFixedThreadPool(compradores);
        List<Future<?>> tareas = new ArrayList<>();

        for (int i = 0; i < compradores; i++) {
            tareas.add(pool.submit(() -> {
                try {
                    if (stock.get() > 0) {          // 1) comprobar
                        barrera.await();            // ventana de carrera
                        stock.decrementAndGet();    // 2) descontar
                        exitos.incrementAndGet();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        for (Future<?> tarea : tareas) {
            tarea.get();
        }
        pool.shutdown();

        System.out.println("[SIN sincronizar] stock inicial=" + stockInicial
                + ", compradores=" + compradores + ", compras aceptadas=" + exitos.get()
                + ", stock final=" + stock.get());
        assertTrue(stock.get() < 0, "Sin sincronizacion el stock deberia quedar negativo");
        assertEquals(compradores, exitos.get());
    }

    @Test
    void conSincronizacionElStockNuncaQuedaNegativo() throws Exception {
        int stockInicial = 3;
        int compradores = 5;
        RepositorioAtomico repo = new RepositorioAtomico(stockInicial);
        AtomicInteger exitos = new AtomicInteger(0);
        CountDownLatch salida = new CountDownLatch(1);
        ExecutorService pool = Executors.newFixedThreadPool(compradores);
        List<Future<?>> tareas = new ArrayList<>();

        for (int i = 0; i < compradores; i++) {
            tareas.add(pool.submit(() -> {
                try {
                    salida.await();
                    if (repo.comprar()) {
                        exitos.incrementAndGet();
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        salida.countDown();
        for (Future<?> tarea : tareas) {
            tarea.get();
        }
        pool.shutdown();

        System.out.println("[CON sincronizacion] stock inicial=" + stockInicial
                + ", compradores=" + compradores + ", compras aceptadas=" + exitos.get()
                + ", stock final=" + repo.stock);
        assertEquals(0, repo.stock, "El stock nunca debe quedar negativo");
        assertEquals(stockInicial, exitos.get(), "Solo deben aceptarse las compras con stock");
    }

    private static class RepositorioAtomico {
        private final Object candado = new Object();
        private int stock;

        RepositorioAtomico(int stock) {
            this.stock = stock;
        }

        boolean comprar() {
            synchronized (candado) {
                if (stock > 0) {
                    stock--;
                    return true;
                }
                return false;
            }
        }
    }
}
