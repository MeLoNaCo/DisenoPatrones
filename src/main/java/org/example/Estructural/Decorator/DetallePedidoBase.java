package org.example.Estructural.Decorator;

import org.example.entity.Producto;

import java.math.BigDecimal;

/**
 * Componente concreto del patrón Decorator: representa un producto base
 * con su cantidad antes de aplicar extras o recargos adicionales.
 */
public class DetallePedidoBase implements ItemPedido {

    private final Producto producto;
    private final int cantidad;

    public DetallePedidoBase(Producto producto, int cantidad) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto base es obligatorio.");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
        }
        this.producto = producto;
        this.cantidad = cantidad;
    }

    @Override
    public String getDescripcion() {
        return producto.getNombre();
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return producto.getPrecio() != null ? producto.getPrecio() : BigDecimal.ZERO;
    }

    @Override
    public int getCantidad() {
        return cantidad;
    }

    @Override
    public BigDecimal getSubtotal() {
        return getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));
    }

    @Override
    public Producto getProductoBase() {
        return producto;
    }
}
