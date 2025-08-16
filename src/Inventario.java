import java.util.*;
import java.util.function.*;
import java.util.stream.*;
import java.time.*;

public class Inventario {
    private List<Producto> productos = new ArrayList<>();
    private List<Venta> ventas = new ArrayList<>();

    // Registrar venta usando interfaz funcional
    public void registrarVenta(Venta venta) {
        InventarioOperaciones<Venta, Void> operacion = v -> {
            ventas.add(v);
            productos.stream()
                .filter(p -> p.getId() == v.getProductoId())
                .findFirst()
                .ifPresent(p -> p.setCantidad(p.getCantidad() - v.getCantidad()));
            return null;
        };
        operacion.aplicar(venta);
    }

    // Cargar nuevo producto usando interfaz funcional
    public void cargarProducto(Producto producto) {
        InventarioOperaciones<Producto, Void> operacion = p -> {
            productos.add(p);
            return null;
        };
        operacion.aplicar(producto);
    }

    // Actualizar producto existente usando interfaz funcional
    public void actualizarProducto(int id, InventarioOperaciones<Producto, Void> actualizador) {
        productos.stream()
            .filter(p -> p.getId() == id)
            .findFirst()
            .ifPresent(actualizador::aplicar);
    }

    // Consultar información general de productos
    public List<Producto> consultarProductos() {
        return productos;
    }

    // Consultar información específica de un producto
    public Optional<Producto> consultarProducto(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst();
    }

    // Consultar registros de ventas
    public List<Venta> consultarVentas() {
        return ventas;
    }

    // Mostrar valor total de la compra
    public double valorTotalCompra() {
        return ventas.stream()
            .mapToDouble(v -> {
                Optional<Producto> prod = consultarProducto(v.getProductoId());
                return prod.map(p -> p.getPrecio() * v.getCantidad()).orElse(0.0);
            }).sum();
    }

    // Mostrar promedio de ventas por semana, mes y año usando función de agrupamiento
    public double promedioVentasPorPeriodo(InventarioOperaciones<Venta, Object> agrupador) {
        Map<Object, Double> ventasPorPeriodo = ventas.stream()
            .collect(Collectors.groupingBy(
                v -> agrupador.aplicar(v),
                Collectors.summingDouble(v -> {
                    Optional<Producto> prod = consultarProducto(v.getProductoId());
                    return prod.map(p -> p.getPrecio() * v.getCantidad()).orElse(0.0);
                })
            ));
        return ventasPorPeriodo.values().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    // Producto más vendido
    public Optional<Producto> productoMasVendido() {
        Map<Integer, Integer> ventasPorProducto = ventas.stream()
            .collect(Collectors.groupingBy(Venta::getProductoId, Collectors.summingInt(Venta::getCantidad)));
        return productos.stream()
            .max(Comparator.comparingInt(p -> ventasPorProducto.getOrDefault(p.getId(), 0)));
    }

    // Producto menos vendido
    public Optional<Producto> productoMenosVendido() {
        Map<Integer, Integer> ventasPorProducto = ventas.stream()
            .collect(Collectors.groupingBy(Venta::getProductoId, Collectors.summingInt(Venta::getCantidad)));
        return productos.stream()
            .min(Comparator.comparingInt(p -> ventasPorProducto.getOrDefault(p.getId(), 0)));
    }

    // Productos sin stock
    public List<Producto> productosSinStock() {
        return productos.stream().filter(p -> p.getCantidad() <= 0).collect(Collectors.toList());
    }
}
