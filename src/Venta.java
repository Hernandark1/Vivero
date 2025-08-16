import java.time.LocalDate;

public class Venta {
    private int codigo;
    private int productoId;
    private LocalDate fecha;
    private int cantidad;

    public Venta(int codigo, int productoId, LocalDate fecha, int cantidad) {
        this.codigo = codigo;
        this.productoId = productoId;
        this.fecha = fecha;
        this.cantidad = cantidad;
    }

    public int getCodigo() { return codigo; }
    public void setCodigo(int codigo) { this.codigo = codigo; }
    public int getProductoId() { return productoId; }
    public void setProductoId(int productoId) { this.productoId = productoId; }
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
}
