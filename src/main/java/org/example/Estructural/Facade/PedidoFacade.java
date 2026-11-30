package org.example.Estructural.Facade;

import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Local;
import org.example.controller.PedidoController;
import org.example.descuento.Descuento;
import org.example.descuento.SinDescuento;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.imprimir.Imprimir;
import org.example.imprimir.PDF;
import org.example.observer.PedidoObserver;
import org.example.observer.PedidoSubject;
import org.example.pago.CalculadoraPago;
import org.example.pago.Efectivo;
import org.example.pago.MetodoPago;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Fachada (patrón Facade) para centralizar en una sola interfaz simple la creación,
 * validación, cálculo de pago, persistencia, notificación e impresión de un pedido,
 * evitando que la vista o el cliente dependan directamente de múltiples subsistemas.
 */
public class PedidoFacade {

    private static final AtomicInteger SECUENCIA_LOCAL = new AtomicInteger(1);

    private final PedidoController pedidoController;
    private final CalculadoraPago calculadoraPago;
    private final PedidoSubject pedidoSubject;
    private final Imprimir impresora;
    private final boolean persistirEnBD;

    /** Crea la fachada en modo completo (con persistencia en base de datos). */
    public PedidoFacade() {
        this(true);
    }

    /**
     * Crea la fachada indicando si debe persistir en MySQL o operar en modo memoria
     * (útil para demostraciones en consola y pruebas unitarias sin conexión a BD).
     */
    public PedidoFacade(boolean persistirEnBD) {
        this(new PedidoController(), new CalculadoraPago(), new PedidoSubject(), new PDF(), persistirEnBD);
    }

    public PedidoFacade(PedidoController pedidoController,
                        CalculadoraPago calculadoraPago,
                        PedidoSubject pedidoSubject,
                        Imprimir impresora,
                        boolean persistirEnBD) {
        this.pedidoController = pedidoController;
        this.calculadoraPago = calculadoraPago;
        this.pedidoSubject = pedidoSubject;
        this.impresora = impresora;
        this.persistirEnBD = persistirEnBD;
    }

    public void suscribirObservador(PedidoObserver observer) {
        pedidoSubject.suscribir(observer);
    }

    public PedidoSubject getPedidoSubject() {
        return pedidoSubject;
    }

    /**
     * Orquesta de forma unificada todos los pasos internos para crear un pedido:
     * clonar detalles, construir y validar el pedido, calcular totales, persistir,
     * notificar a cocina/observadores e imprimir el comprobante.
     */
    public ResultadoPedido crearPedido(List<DetallePedido> detalles,
                                       CanalVenta canal,
                                       Mesa mesa,
                                       Descuento descuento,
                                       MetodoPago metodoPago) throws Exception {
        Pedido pedido = construirPedido(detalles, canal, mesa, descuento, metodoPago);
        return procesarPedido(pedido);
    }

    /**
     * Construye y valida un objeto {@link Pedido} sin persistirlo todavía.
     */
    public Pedido construirPedido(List<DetallePedido> detalles,
                                  CanalVenta canal,
                                  Mesa mesa,
                                  Descuento descuento,
                                  MetodoPago metodoPago) {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalStateException("El pedido debe contener al menos un producto.");
        }

        List<DetallePedido> copia = new ArrayList<>();
        for (DetallePedido d : detalles) {
            copia.add(d.clone());
        }

        Descuento descuentoFinal = descuento != null ? descuento : new SinDescuento();
        MetodoPago pagoFinal = metodoPago != null ? metodoPago : new Efectivo();
        Pedido pedido = new Pedido(0, copia, canal, descuentoFinal, pagoFinal);

        if (canal instanceof Local) {
            pedido.setMesa(mesa);
        }

        pedido.validar();
        return pedido;
    }

    /**
     * Ejecuta el flujo completo sobre un {@link Pedido} ya construido.
     */
    public ResultadoPedido procesarPedido(Pedido pedido) throws Exception {
        if (pedido == null) {
            throw new IllegalArgumentException("El pedido no puede ser nulo.");
        }
        if (pedido.getDetallePedido() == null || pedido.getDetallePedido().isEmpty()) {
            throw new IllegalStateException("El pedido debe contener al menos un producto.");
        }

        pedido.validar();

        BigDecimal subtotal = calculadoraPago.calcularTotal(pedido);
        BigDecimal totalFinal = calculadoraPago.calcularFinal(pedido);

        if (persistirEnBD) {
            pedidoController.PedidoProcesar(pedido);
        } else if (pedido.getId() <= 0) {
            pedido.setId(SECUENCIA_LOCAL.getAndIncrement());
        }

        pedidoSubject.notificarPedidoCreado(pedido);

        String comprobante = generarComprobante(pedido, subtotal, totalFinal);
        if (impresora != null) {
            impresora.imprimir();
        }

        return new ResultadoPedido(pedido, subtotal, totalFinal, comprobante, persistirEnBD);
    }

    public BigDecimal calcularSubtotal(Pedido pedido) {
        return calculadoraPago.calcularTotal(pedido);
    }

    public BigDecimal calcularTotalFinal(Pedido pedido) {
        return calculadoraPago.calcularFinal(pedido);
    }

    private String generarComprobante(Pedido pedido, BigDecimal subtotal, BigDecimal totalFinal) {
        String destino = pedido.getMesa() != null
                ? "Mesa " + pedido.getMesa().getNumero()
                : pedido.getCanalVenta().canal();

        return "Pedido #" + pedido.getId()
                + " | Canal: " + destino
                + " | Pago: " + pedido.getMetodoPago().metodo()
                + " | Descuento: " + pedido.getDescuento().tipoDescuento()
                + " | Subtotal: $" + subtotal
                + " | Total: $" + totalFinal;
    }
}
