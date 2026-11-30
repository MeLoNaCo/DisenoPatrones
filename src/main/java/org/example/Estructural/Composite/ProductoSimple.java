package org.example.Estructural.Composite;

import java.math.BigDecimal;
import org.example.entity.Producto;

public class ProductoSimple implements ComponenteMenu {

    private final Producto producto;

    public ProductoSimple(Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException("Producto requerido");
        }

        this.producto = producto;
    }

    @Override
    public String getNombre() {
        return producto.getNombre();
    }

    @Override
    public BigDecimal calcularPrecio() {
        return producto.getPrecio();
    }
}