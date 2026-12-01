package org.example.d4ud3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

@Controller
public class ControladorTienda {

    private static final String ATRIBUTO_USUARIO = "usuario";
    private static final String ATRIBUTO_CARRITO = "carrito";
    private static final String ATRIBUTO_ULTIMA_COMPRA = "ultimaCompra";

    private final RepositorioStock repositorio;
    private final Catalogo catalogo;
    private final RegistroCompras registroCompras;

    public ControladorTienda(RepositorioStock repositorio, Catalogo catalogo, RegistroCompras registroCompras) {
        this.repositorio = repositorio;
        this.catalogo = catalogo;
        this.registroCompras = registroCompras;
    }

    @GetMapping("/")
    public String bienvenida(HttpSession sesion) {
        if (sesion.getAttribute(ATRIBUTO_USUARIO) != null) {
            return "redirect:/tienda";
        }
        return "bienvenida";
    }

    @PostMapping("/entrar")
    public String entrar(@RequestParam(name = "nombre", required = false) String nombre,
                         HttpSession sesion,
                         Model model) {
        if (nombre == null || nombre.isBlank()) {
            model.addAttribute("error", "Debes indicar tu nombre para entrar.");
            return "bienvenida";
        }
        sesion.setAttribute(ATRIBUTO_USUARIO, nombre.trim());
        if (sesion.getAttribute(ATRIBUTO_CARRITO) == null) {
            sesion.setAttribute(ATRIBUTO_CARRITO, new LinkedHashMap<String, Integer>());
        }
        return "redirect:/tienda";
    }

    @GetMapping("/tienda")
    public String tienda(HttpSession sesion, Model model) {
        if (sesion.getAttribute(ATRIBUTO_USUARIO) == null) {
            return "redirect:/";
        }
        cargarDatosTienda(sesion, model);
        return "tienda";
    }

    @PostMapping("/carrito/actualizar")
    public String actualizarCarrito(@RequestParam Map<String, String> parametros,
                                    HttpSession sesion,
                                    Model model) {
        if (sesion.getAttribute(ATRIBUTO_USUARIO) == null) {
            return "redirect:/";
        }
        Map<String, Integer> carrito = getCarrito(sesion);
        List<String> avisos = new ArrayList<>();

        for (Producto producto : catalogo.getProductos()) {
            String valor = parametros.get("cantidad_" + producto.getId());
            int cantidad = parsearCantidad(valor);
            Integer stockActual = repositorio.getOne(producto.getId());
            int disponible = stockActual == null ? 0 : stockActual;

            if (cantidad > disponible) {
                cantidad = disponible;
                avisos.add("Solo quedan " + disponible + " unidades de " + producto.getNombre()
                        + ". Se ha ajustado el carrito al maximo disponible.");
            }
            if (cantidad > 0) {
                carrito.put(producto.getId(), cantidad);
            } else {
                carrito.remove(producto.getId());
            }
        }

        sesion.setAttribute(ATRIBUTO_CARRITO, carrito);
        if (!avisos.isEmpty()) {
            model.addAttribute("avisos", avisos);
        }
        cargarDatosTienda(sesion, model);
        return "tienda";
    }

    @PostMapping("/carrito/finalizar")
    public String finalizarCompra(HttpSession sesion, Model model) {
        String usuario = (String) sesion.getAttribute(ATRIBUTO_USUARIO);
        if (usuario == null) {
            return "redirect:/";
        }
        Map<String, Integer> carrito = getCarrito(sesion);
        if (carrito.isEmpty()) {
            model.addAttribute("error", "El carrito esta vacio. Anade algun producto antes de finalizar.");
            cargarDatosTienda(sesion, model);
            return "tienda";
        }

        double total = calcularTotal(carrito);
        boolean compraRealizada = repositorio.comprar(carrito);

        if (!compraRealizada) {
            List<String> errores = new ArrayList<>();
            errores.add("No se ha podido finalizar la compra: otro usuario ha comprado antes y ya no hay stock suficiente.");
            Map<String, Integer> stockActual = repositorio.getAll();
            for (Map.Entry<String, Integer> linea : carrito.entrySet()) {
                Integer stockProducto = stockActual.get(linea.getKey());
                int disponible = stockProducto == null ? 0 : stockProducto;
                if (linea.getValue() > disponible) {
                    errores.add(catalogo.getNombre(linea.getKey()) + ": pediste " + linea.getValue()
                            + " y solo quedan " + disponible + ".");
                }
            }
            errores.add("Revisa las cantidades y vuelve a intentarlo.");
            model.addAttribute("errores", errores);
            cargarDatosTienda(sesion, model);
            return "tienda";
        }

        Map<String, Integer> resumen = new LinkedHashMap<>(carrito);
        registroCompras.registrar(usuario, resumen, total);

        List<String> lineas = new ArrayList<>();
        for (Map.Entry<String, Integer> linea : resumen.entrySet()) {
            lineas.add(linea.getValue() + " x " + catalogo.getNombre(linea.getKey()));
        }
        Map<String, Object> ultimaCompra = new HashMap<>();
        ultimaCompra.put("lineas", lineas);
        ultimaCompra.put("total", total);
        sesion.setAttribute(ATRIBUTO_ULTIMA_COMPRA, ultimaCompra);
        sesion.setAttribute(ATRIBUTO_CARRITO, new LinkedHashMap<String, Integer>());

        return "redirect:/compra";
    }

    @GetMapping("/compra")
    public String compra(HttpSession sesion, Model model) {
        String usuario = (String) sesion.getAttribute(ATRIBUTO_USUARIO);
        if (usuario == null) {
            return "redirect:/";
        }
        model.addAttribute("usuario", usuario);
        @SuppressWarnings("unchecked")
        Map<String, Object> ultimaCompra = (Map<String, Object>) sesion.getAttribute(ATRIBUTO_ULTIMA_COMPRA);
        if (ultimaCompra != null) {
            model.addAttribute("lineas", ultimaCompra.get("lineas"));
            model.addAttribute("total", ultimaCompra.get("total"));
        }
        return "compra";
    }

    @GetMapping("/reponedor")
    public String reponedor(HttpSession sesion, Model model) {
        cargarDatosReponedor(sesion, model);
        return "reponedor";
    }

    @PostMapping("/reponedor")
    public String actualizarStock(@RequestParam Map<String, String> parametros,
                                  HttpSession sesion,
                                  Model model) {
        List<String> avisos = new ArrayList<>();
        for (Producto producto : catalogo.getProductos()) {
            String valor = parametros.get("stock_" + producto.getId());
            if (valor == null || valor.isBlank()) {
                continue;
            }
            int nuevoStock = parsearCantidad(valor);
            repositorio.modify(producto.getId(), nuevoStock);
            avisos.add(producto.getNombre() + ": stock actualizado a " + nuevoStock + " unidades.");
        }
        model.addAttribute("avisos", avisos);
        cargarDatosReponedor(sesion, model);
        return "reponedor";
    }

    private void cargarDatosTienda(HttpSession sesion, Model model) {
        Map<String, Integer> carrito = getCarrito(sesion);
        model.addAttribute("usuario", sesion.getAttribute(ATRIBUTO_USUARIO));
        model.addAttribute("productos", catalogo.getProductos());
        model.addAttribute("catalogo", catalogo);
        model.addAttribute("stock", repositorio.getAll());
        model.addAttribute("carrito", carrito);
        model.addAttribute("total", calcularTotal(carrito));
    }

    private void cargarDatosReponedor(HttpSession sesion, Model model) {
        model.addAttribute("usuario", sesion.getAttribute(ATRIBUTO_USUARIO));
        model.addAttribute("productos", catalogo.getProductos());
        model.addAttribute("stock", repositorio.getAll());
    }

    @SuppressWarnings("unchecked")
    private Map<String, Integer> getCarrito(HttpSession sesion) {
        Object carrito = sesion.getAttribute(ATRIBUTO_CARRITO);
        if (carrito instanceof Map) {
            Map<?, ?> mapa = (Map<?, ?>) carrito;
            Map<String, Integer> res = new LinkedHashMap<>();
            for (Map.Entry<?, ?> e : mapa.entrySet()) {
                if (e.getKey() instanceof String && e.getValue() instanceof Integer) {
                    res.put((String) e.getKey(), (Integer) e.getValue());
                }
            }
            sesion.setAttribute(ATRIBUTO_CARRITO, res);
            return res;
        }
        Map<String, Integer> nuevo = new LinkedHashMap<>();
        sesion.setAttribute(ATRIBUTO_CARRITO, nuevo);
        return nuevo;
    }

    private int parsearCantidad(String valor) {
        if (valor == null || valor.isBlank()) {
            return 0;
        }
        try {
            int cantidad = Integer.parseInt(valor.trim());
            return Math.max(cantidad, 0);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private double calcularTotal(Map<String, Integer> carrito) {
        double total = 0.0;
        for (Map.Entry<String, Integer> linea : carrito.entrySet()) {
            total += catalogo.getPrecio(linea.getKey()) * linea.getValue();
        }
        return total;
    }
}
