package org.example.Estructural.Decorator;

import org.example.entity.Producto;

import java.math.BigDecimal;

/**
 * Decorador abstracto que envuelve un {@link ItemPedido} y delega su comportamiento
 * base para que los decoradores concretos agreguen extras y recargos en tiempo de ejecución.
 */
public abstract class ItemPedidoDecorator implements ItemPedido {

    protected final ItemPedido item;

    protected ItemPedidoDecorator(ItemPedido item) {
        if (item == null) {
            throw new IllegalArgumentException("El ítem a decorar no puede ser nulo.");
        }
        this.item = item;
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion();
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario();
    }

    @Override
    public int getCantidad() {
        return item.getCantidad();
    }

    @Override
    public BigDecimal getSubtotal() {
        return getPrecioUnitario().multiply(BigDecimal.valueOf(getCantidad()));
    }

    @Override
    public Producto getProductoBase() {
        return item.getProductoBase();
    }
}
