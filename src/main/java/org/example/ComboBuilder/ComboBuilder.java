package org.example.ComboBuilder;

import org.example.Clases.Categoria;
import org.example.Clases.Producto;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ComboBuilder {
    private Long id;
    private String nombre;
    private Categoria categoria;   // la categoría del combo en sí (ej: "combo")
    private BigDecimal precio;     // precio propio, lo fija quien crea el combo
    private final List<ComboDetalle> items = new ArrayList<>();

    public ComboBuilder id(Long id) {
        this.id = id;
        return this;
    }

    public ComboBuilder nombre(String nombre) {
        this.nombre = nombre;
        return this;
    }

    public ComboBuilder categoria(Categoria categoria) {
        this.categoria = categoria;
        return this;
    }

    public ComboBuilder precio(BigDecimal precio) {
        this.precio = precio;
        return this;
    }

    // Un método por categoría. Todos opcionales y repetibles.
    public ComboBuilder agregarEntrada(Producto p, int cantidad) {
        return agregar("entrada", p, cantidad);
    }

    public ComboBuilder agregarPrincipal(Producto p, int cantidad) {
        return agregar("principal", p, cantidad);
    }

    public ComboBuilder agregarAcompanamiento(Producto p, int cantidad) {
        return agregar("acompañamiento", p, cantidad);
    }

    public ComboBuilder agregarBebida(Producto p, int cantidad) {
        return agregar("bebida", p, cantidad);
    }

    public ComboBuilder agregarPostre(Producto p, int cantidad) {
        return agregar("postre", p, cantidad);
    }

    // Aquí vive la regla: el producto debe ser de la categoría del "slot"
    private ComboBuilder agregar(String categoriaEsperada, Producto p, int cantidad) {
        if (p == null) {
            throw new IllegalArgumentException("Producto requerido");
        }
        if (!categoriaEsperada.equalsIgnoreCase(p.getCategoria().getNombre())) {
            throw new IllegalArgumentException(
                    p.getNombre() + " no pertenece a la categoría " + categoriaEsperada);
        }
        items.add(new ComboDetalle(p, cantidad));
        return this;
    }

    // Lo obligatorio es esto, no las categorías
    public Combo build() {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalStateException("El combo necesita nombre");
        }
        if (categoria == null) {
            throw new IllegalStateException("El combo necesita categoría");
        }
        if (precio == null || precio.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException("El combo necesita un precio mayor a 0");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("El combo necesita al menos un producto");
        }
        return new Combo(id, nombre, categoria, precio, items);
    }
}