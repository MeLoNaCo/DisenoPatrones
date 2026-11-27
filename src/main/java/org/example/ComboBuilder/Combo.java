package org.example.ComboBuilder;

import org.example.Clases.Categoria;
import org.example.Clases.Producto;

import java.math.BigDecimal;
import java.util.List;

public class Combo extends Producto {
    private List<ComboDetalle> items;

    Combo (Long id, String nombre, Categoria categoria, BigDecimal precio, List<ComboDetalle> items){
        super(id, nombre, categoria, precio);
        this.items = List.copyOf(items);
    }

    public List<ComboDetalle> getItems() {
        return items;
    }
}
