package org.example.adapter;

import org.example.canalVenta.Delivery;
import org.example.entity.Categoria;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.Tarjeta;

import java.math.BigDecimal;
import java.util.List;

public class PedidoExternoAdapterTest {

    public static void main(String[] args) {
        Categoria cat = new Categoria(1L, "Platos", true);
        Producto hamburguesa = new Producto(10L, "Hamburguesa Clásica", cat, new BigDecimal("18.00"));
        List<Producto> catalogo = List.of(hamburguesa);

        // Simulamos un DTO entrante de Rappi
        OrdenExternaApp ordenRappi = new OrdenExternaApp(
                "Rappi", "RAPPI-9941", "Juan Pérez", "TARJETA_ONLINE"
        );
        ordenRappi.agregarItem("Hamburguesa Clásica", 2, "Sin mayonesa");

        // Adaptamos con PedidoExternoAdapter
        ImportadorPedidoExterno adapter = new PedidoExternoAdapter(ordenRappi);
        Pedido pedidoInterno = adapter.convertirAPedido(catalogo);

        // Verificaciones
        if (!(pedidoInterno.getCanalVenta() instanceof Delivery)) {
            throw new AssertionError("El canal adaptado debe ser Delivery.");
        }
        if (!(pedidoInterno.getMetodoPago() instanceof Tarjeta)) {
            throw new AssertionError("La pasarela TARJETA_ONLINE debe traducirse a Tarjeta.");
        }
        if (pedidoInterno.getDetallePedido().size() != 1) {
            throw new AssertionError("Debe haber 1 detalle de pedido.");
        }

        DetallePedido detalle = pedidoInterno.getDetallePedido().get(0);
        if (detalle.getCantidad() != 2) {
            throw new AssertionError("La cantidad debe ser 2.");
        }
        if (!detalle.tieneExtras()) {
            throw new AssertionError("Todo pedido externo adaptado debe tener decorador de empaque especial.");
        }

        System.out.println("PedidoExternoAdapterTest: TODAS LAS PRUEBAS PASARON.");
    }
}
