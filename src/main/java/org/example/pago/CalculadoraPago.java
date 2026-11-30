package org.example.pago;

import org.example.entity.DetallePedido;
import org.example.entity.Pedido;

import java.math.BigDecimal;


public class CalculadoraPago {

    public BigDecimal calcularTotal(Pedido pedido) {
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido detalle : pedido.getDetallePedido()) {
            total = total.add(detalle.getSubtotal());
        }
        return total;
    }

    public BigDecimal calcularFinal(Pedido pedido) {
        BigDecimal total = calcularTotal(pedido);
        BigDecimal descuento = BigDecimal.valueOf(pedido.getDescuento().descuento());
        BigDecimal precioFinal = total.subtract(total.multiply(descuento));
        return precioFinal;
    }
}
