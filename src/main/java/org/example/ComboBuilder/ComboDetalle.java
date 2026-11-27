package org.example.ComboBuilder;

import org.example.Clases.Producto;

public class ComboDetalle {
    private final Producto producto;
    private final int cantidad;

    public ComboDetalle (Producto producto, int cantidad) {
        if (producto == null) throw new IllegalArgumentException("Producto requerido");
        if (cantidad <= 0) throw new IllegalArgumentException("Cantidad debe ser mayor a 0");
        this.producto = producto;
        this.cantidad = cantidad;
    }

    public Producto getProducto() {
        return producto;
    }

    public int getCantidad() {
        return cantidad;
    }
}
