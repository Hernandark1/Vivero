import java.util.Scanner;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public class Menu {
    private Inventario inventario;
    private Scanner scanner = new Scanner(System.in);

    public Menu(Inventario inventario) {
        this.inventario = inventario;
    }

    public void mostrarMenu() {
    System.out.println("Antes de realizar ventas, cargar productos al inventario");
    mostrarMenuRecursivo();
    }

    private void mostrarMenuRecursivo() {
        System.out.println("\n--- Menú Vivero ---");
        System.out.println("1. Registrar venta");
        System.out.println("2. Cargar nuevo producto");
        System.out.println("3. Actualizar producto existente");
        System.out.println("4. Consultar productos");
        System.out.println("5. Consultar producto específico");
        System.out.println("6. Consultar ventas");
        System.out.println("7. Mostrar valor total de la compra");
        System.out.println("8. Promedio de ventas por semana");
        System.out.println("9. Promedio de ventas por mes");
        System.out.println("10. Promedio de ventas por año");
        System.out.println("11. Producto más vendido");
        System.out.println("12. Producto menos vendido");
        System.out.println("13. Productos sin stock");
        System.out.println("0. Salir");
        System.out.print("Seleccione una opción: ");
        int opcion = Integer.parseInt(scanner.nextLine());
        switch (opcion) {
            case 1: registrarVenta(); break;
            case 2: cargarProducto(); break;
            case 3: actualizarProducto(); break;
            case 4: consultarProductos(); break;
            case 5: consultarProducto(); break;
            case 6: consultarVentas(); break;
            case 7: mostrarValorTotalCompra(); break;
            case 8: mostrarPromedioVentasPorSemana(); break;
            case 9: mostrarPromedioVentasPorMes(); break;
            case 10: mostrarPromedioVentasPorAnio(); break;
            case 11: mostrarProductoMasVendido(); break;
            case 12: mostrarProductoMenosVendido(); break;
            case 13: mostrarProductosSinStock(); break;
            case 0: System.out.println("Saliendo..."); return;
            default: System.out.println("Opción inválida");
        }
        mostrarMenuRecursivo();
    }

    private void registrarVenta() {
        System.out.print("Código de venta: ");
        int codigo = Integer.parseInt(scanner.nextLine());
        System.out.print("ID de producto: ");
        int productoId = Integer.parseInt(scanner.nextLine());
        if (!inventario.consultarProducto(productoId).isPresent()) {
            System.out.println("El producto no existe, agregar productos al inventario.");
            return;
        }
        System.out.print("Cantidad: ");
        int cantidad = Integer.parseInt(scanner.nextLine());
        LocalDate fecha = null;
        boolean fechaValida = false;
        while (!fechaValida) {
            System.out.print("Fecha (YYYY-MM-DD): ");
            String fechaStr = scanner.nextLine();
            try {
                fecha = LocalDate.parse(fechaStr);
                fechaValida = true;
            } catch (Exception e) {
                System.out.println("Formato de fecha inválido. Intente nuevamente.");
            }
        }
        inventario.registrarVenta(new Venta(codigo, productoId, fecha, cantidad));
        System.out.println("Venta registrada.");
    }

    private void cargarProducto() {
        System.out.print("ID: ");
        int id = Integer.parseInt(scanner.nextLine());
        System.out.print("Nombre: ");
        String nombre = scanner.nextLine();
        System.out.print("Precio: ");
        double precio = Double.parseDouble(scanner.nextLine());
        System.out.print("Descripción: ");
        String descripcion = scanner.nextLine();
        System.out.print("Cantidad: ");
        int cantidad = Integer.parseInt(scanner.nextLine());
        inventario.cargarProducto(new Producto(id, nombre, precio, descripcion, cantidad));
        System.out.println("Producto cargado.");
    }

    private void actualizarProducto() {
        System.out.print("ID de producto a actualizar: ");
        int id = Integer.parseInt(scanner.nextLine());
        inventario.actualizarProducto(id, p -> {
            System.out.print("Nuevo nombre (actual: " + p.getNombre() + "): ");
            p.setNombre(scanner.nextLine());
            System.out.print("Nuevo precio (actual: " + p.getPrecio() + "): ");
            p.setPrecio(Double.parseDouble(scanner.nextLine()));
            System.out.print("Nueva descripción (actual: " + p.getDescripcion() + "): ");
            p.setDescripcion(scanner.nextLine());
            System.out.print("Nueva cantidad (actual: " + p.getCantidad() + "): ");
            p.setCantidad(Integer.parseInt(scanner.nextLine()));
            return null;
        });
        System.out.println("Producto actualizado.");
    }

    private void consultarProductos() {
        inventario.consultarProductos().forEach(p ->
            System.out.println("ID: " + p.getId() + ", Nombre: " + p.getNombre() + ", Cantidad: " + p.getCantidad())
        );
    }

    private void consultarProducto() {
        System.out.print("ID de producto: ");
        int id = Integer.parseInt(scanner.nextLine());
        inventario.consultarProducto(id).ifPresentOrElse(
            p -> System.out.println("Nombre: " + p.getNombre() + ", ID: " + p.getId() + ", Precio: " + p.getPrecio() + ", Descripción: " + p.getDescripcion()),
            () -> System.out.println("Producto no encontrado.")
        );
    }

    private void consultarVentas() {
        inventario.consultarVentas().forEach(v ->
            System.out.println("Código: " + v.getCodigo() + ", Producto ID: " + v.getProductoId() + ", Fecha: " + v.getFecha() + ", Cantidad: " + v.getCantidad())
        );
    }

    private void mostrarValorTotalCompra() {
        System.out.println("Valor total de la compra: " + inventario.valorTotalCompra());
    }

    private void mostrarPromedioVentasPorSemana() {
        double promedio = inventario.promedioVentasPorPeriodo(v -> {
            LocalDate fecha = v.getFecha();
            return fecha.with(java.time.DayOfWeek.MONDAY);
        });
        System.out.println("Promedio de ventas por semana: " + promedio);
    }

    private void mostrarPromedioVentasPorMes() {
        double promedio = inventario.promedioVentasPorPeriodo(v -> {
            LocalDate fecha = v.getFecha();
            return fecha.withDayOfMonth(1);
        });
        System.out.println("Promedio de ventas por mes: " + promedio);
    }

    private void mostrarPromedioVentasPorAnio() {
        double promedio = inventario.promedioVentasPorPeriodo(v -> {
            LocalDate fecha = v.getFecha();
            return fecha.withDayOfYear(1);
        });
        System.out.println("Promedio de ventas por año: " + promedio);
    }

    private void mostrarProductoMasVendido() {
        inventario.productoMasVendido().ifPresentOrElse(
            p -> System.out.println("Más vendido: " + p.getNombre() + ", Precio: " + p.getPrecio()),
            () -> System.out.println("No hay ventas registradas.")
        );
    }

    private void mostrarProductoMenosVendido() {
        inventario.productoMenosVendido().ifPresentOrElse(
            p -> System.out.println("Menos vendido: " + p.getNombre() + ", Precio: " + p.getPrecio()),
            () -> System.out.println("No hay ventas registradas.")
        );
    }

    private void mostrarProductosSinStock() {
        inventario.productosSinStock().forEach(p ->
            System.out.println("Sin stock: " + p.getNombre() + ", Cantidad: " + p.getCantidad())
        );
    }
}
