package org.example.Estructural.Facade;

import org.example.entity.Pedido;

import java.math.BigDecimal;

/**
 * Resultado consolidado devuelto por {@link PedidoFacade} tras crear y procesar un pedido.
 */
public class ResultadoPedido {

    private final Pedido pedido;
    private final BigDecimal subtotal;
    private final BigDecimal totalFinal;
    private final String resumenComprobante;
    private final boolean persistidoEnBD;

    public ResultadoPedido(Pedido pedido, BigDecimal subtotal, BigDecimal totalFinal,
                           String resumenComprobante, boolean persistidoEnBD) {
        this.pedido = pedido;
        this.subtotal = subtotal;
        this.totalFinal = totalFinal;
        this.resumenComprobante = resumenComprobante;
        this.persistidoEnBD = persistidoEnBD;
    }

    public Pedido getPedido() {
        return pedido;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTotalFinal() {
        return totalFinal;
    }

    public String getResumenComprobante() {
        return resumenComprobante;
    }

    public boolean isPersistidoEnBD() {
        return persistidoEnBD;
    }
}
