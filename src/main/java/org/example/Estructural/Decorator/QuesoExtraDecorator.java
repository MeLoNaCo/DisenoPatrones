package org.example.Estructural.Decorator;

import java.math.BigDecimal;

/**
 * Decorador concreto que añade queso extra al ítem del pedido.
 */
public class QuesoExtraDecorator extends ItemPedidoDecorator {

    public static final BigDecimal COSTO_EXTRA = new BigDecimal("3.50");

    public QuesoExtraDecorator(ItemPedido item) {
        super(item);
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion() + " + Queso extra";
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario().add(COSTO_EXTRA);
    }
}
