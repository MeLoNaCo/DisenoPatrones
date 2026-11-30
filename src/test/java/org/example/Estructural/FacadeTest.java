package org.example.Estructural;

import org.example.Estructural.Facade.PedidoFacade;
import org.example.Estructural.Facade.ResultadoPedido;
import org.example.canalVenta.Delivery;
import org.example.canalVenta.Local;
import org.example.descuento.Cupon;
import org.example.entity.Categoria;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.observer.PedidoObserver;
import org.example.pago.Yape;

import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Verificación funcional del patrón Facade mediante {@link PedidoFacade}.
 */
public class FacadeTest {

    public static void main(String[] args) throws Exception {
        Categoria principal = new Categoria(1L, "principal", true);
        Producto arroz = new Producto(1L, "Arroz con pollo", principal, new BigDecimal("20.00"));
        DetallePedido detalle = new DetallePedido(arroz, 2); // subtotal = 40.00

        PedidoFacade facade = new PedidoFacade(false);
        AtomicBoolean notificado = new AtomicBoolean(false);
        facade.suscribirObservador(new PedidoObserver() {
            @Override
            public void onPedidoCreado(Pedido pedido) {
                notificado.set(pedido.getId() > 0);
            }
        });

        // 1. Creación exitosa en salón con mesa activa y cupón (30% de descuento)
        Mesa mesaActiva = new Mesa(1L, 5, 4);
        ResultadoPedido resultado = facade.crearPedido(
                List.of(detalle),
                new Local(),
                mesaActiva,
                new Cupon(),
                new Yape()
        );

        if (!notificado.get()) {
            throw new AssertionError("El observer debió ser notificado por la fachada.");
        }
        if (resultado.getPedido().getId() <= 0) {
            throw new AssertionError("La fachada debió asignar un ID al pedido.");
        }
        if (new BigDecimal("40.00").compareTo(resultado.getSubtotal()) != 0) {
            throw new AssertionError("Subtotal esperado 40.00, obtenido " + resultado.getSubtotal());
        }
        if (new BigDecimal("28.00").compareTo(resultado.getTotalFinal()) != 0) {
            throw new AssertionError("Total esperado 28.00, obtenido " + resultado.getTotalFinal());
        }

        // 2. Creación en Delivery sin mesa
        ResultadoPedido delivery = facade.crearPedido(
                List.of(detalle),
                new Delivery(),
                null,
                null,
                null
        );
        if (delivery.getPedido().getMesa() != null) {
            throw new AssertionError("Un pedido delivery no debe llevar mesa.");
        }

        // 3. Validación de negocio delegada por la fachada (salón sin mesa falla)
        boolean falloEsperado = false;
        try {
            facade.crearPedido(List.of(detalle), new Local(), null, null, null);
        } catch (IllegalStateException ex) {
            falloEsperado = true;
        }
        if (!falloEsperado) {
            throw new AssertionError("Salón sin mesa debió lanzar IllegalStateException.");
        }

        System.out.println("FacadeTest: TODAS LAS PRUEBAS PASARON -> " + resultado.getResumenComprobante());
    }
}
