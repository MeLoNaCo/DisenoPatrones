package org.example.Estructural.Decorator;

import java.math.BigDecimal;

/**
 * Decorador concreto que añade una porción adicional de papas al ítem.
 */
public class PapasExtraDecorator extends ItemPedidoDecorator {

    public static final BigDecimal COSTO_EXTRA = new BigDecimal("4.00");

    public PapasExtraDecorator(ItemPedido item) {
        super(item);
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion() + " + Papas extra";
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario().add(COSTO_EXTRA);
    }
}
