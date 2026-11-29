
package org.example.Estructural.Composite;

import java.math.BigDecimal;
import org.example.Clases.Producto;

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
        return BigDecimal.valueOf(producto.getPrecio());
    }
}
