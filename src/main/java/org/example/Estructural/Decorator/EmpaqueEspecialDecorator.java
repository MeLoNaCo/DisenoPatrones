package org.example.Estructural.Decorator;

import java.math.BigDecimal;

/**
 * Decorador concreto que añade empaque térmico/especial para llevar o delivery.
 */
public class EmpaqueEspecialDecorator extends ItemPedidoDecorator {

    public static final BigDecimal COSTO_EXTRA = new BigDecimal("2.00");

    public EmpaqueEspecialDecorator(ItemPedido item) {
        super(item);
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion() + " + Empaque especial";
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario().add(COSTO_EXTRA);
    }
}
