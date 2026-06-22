package org.prog2.entities;

import org.prog2.enums.Estado;
import org.prog2.enums.FormaPago;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pedido extends Base implements Calculable {
    private LocalDate fecha;
    private Estado estado;
    private Double total;
    private FormaPago formaPago;
    private Usuario usuario; // Relación N:1 con Usuario [cite: 73, 126]
    private List<DetallePedido> detalles; // Composición 1:N

    public Pedido() {
        super();
        this.fecha = LocalDate.now();
        this.estado = Estado.PENDIENTE;
        this.total = 0.0;
        this.detalles = new ArrayList<>();
    }

    // HU-PED-02: Método obligatorio según el UML para añadir detalles
    public void addDetallePedido(int cantidad, Double precioUnitario, Producto producto) {
        // Regla de negocio: cantidad mayor a 0
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }

        DetallePedido detalle = new DetallePedido(cantidad, producto);
        detalle.setSubtotal(cantidad * precioUnitario);
        this.detalles.add(detalle);

        // Cada vez que agregamos, recalculamos el total automáticamente
        calcularTotal();
    }

    // Implementación obligatoria de la interfaz Calculable
    @Override
    public void calcularTotal() {
        this.total = 0.0;
        for (DetallePedido de : detalles) {
            this.total += de.getSubtotal();
        }
    }

    // Getters y Setters
    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public Estado getEstado() { return estado; }
    public void setEstado(Estado estado) { this.estado = estado; }

    public Double getTotal() { return total; }
    public void setTotal(Double total) { this.total = total; }

    public FormaPago getFormaPago() { return formaPago; }
    public void setFormaPago(FormaPago formaPago) { this.formaPago = formaPago; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public List<DetallePedido> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedido> detalles) { this.detalles = detalles; }

    @Override
    public String toString() {
        return "[Pedido ID: " + getId() + "] Fecha: " + fecha + " | Cliente: " + usuario.getNombre() + " | Estado: " + estado + " | Total: $" + total;
    }
}