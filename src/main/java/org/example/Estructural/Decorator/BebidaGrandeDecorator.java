package org.example.Estructural.Decorator;

import java.math.BigDecimal;

/**
 * Decorador concreto para agrandar el tamaño de una bebida o acompañamiento.
 */
public class BebidaGrandeDecorator extends ItemPedidoDecorator {

    public static final BigDecimal COSTO_EXTRA = new BigDecimal("2.50");

    public BebidaGrandeDecorator(ItemPedido item) {
        super(item);
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion() + " (Tamaño grande)";
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario().add(COSTO_EXTRA);
    }
}
