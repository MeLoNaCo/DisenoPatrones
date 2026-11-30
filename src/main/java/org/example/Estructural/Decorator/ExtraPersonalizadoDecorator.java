package org.example.Estructural.Decorator;

import java.math.BigDecimal;

/**
 * Decorador concreto parametrizable para agregar cualquier extra con recargo personalizado.
 */
public class ExtraPersonalizadoDecorator extends ItemPedidoDecorator {

    private final String nombreExtra;
    private final BigDecimal recargo;

    public ExtraPersonalizadoDecorator(ItemPedido item, String nombreExtra, BigDecimal recargo) {
        super(item);
        if (nombreExtra == null || nombreExtra.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del extra es obligatorio.");
        }
        if (recargo == null || recargo.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El recargo no puede ser negativo.");
        }
        this.nombreExtra = nombreExtra.trim();
        this.recargo = recargo;
    }

    @Override
    public String getDescripcion() {
        return item.getDescripcion() + " + " + nombreExtra;
    }

    @Override
    public BigDecimal getPrecioUnitario() {
        return item.getPrecioUnitario().add(recargo);
    }
}
