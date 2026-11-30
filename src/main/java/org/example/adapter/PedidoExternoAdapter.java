package org.example.adapter;

import org.example.Estructural.Decorator.DetallePedidoBase;
import org.example.Estructural.Decorator.EmpaqueEspecialDecorator;
import org.example.Estructural.Decorator.ExtraPersonalizadoDecorator;
import org.example.Estructural.Decorator.ItemPedido;
import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Delivery;
import org.example.descuento.SinDescuento;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.Efectivo;
import org.example.pago.MetodoPago;
import org.example.pago.Tarjeta;
import org.example.pago.Yape;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Patron Estructural: ADAPTER.
 * Adapta una orden entrante de plataformas externas (Rappi / PedidosYa)
 * al modelo interno Pedido + DetallePedido del restaurante.
 */
public class PedidoExternoAdapter implements ImportadorPedidoExterno {

    private final OrdenExternaApp ordenExterna;

    public PedidoExternoAdapter(OrdenExternaApp ordenExterna) {
        if (ordenExterna == null) {
            throw new IllegalArgumentException("La orden externa es obligatoria.");
        }
        this.ordenExterna = ordenExterna;
    }

    @Override
    public Pedido convertirAPedido(List<Producto> catalogoGlobal) {
        if (catalogoGlobal == null || catalogoGlobal.isEmpty()) {
            throw new IllegalStateException("El catálogo debe estar cargado para homologar ítems externos.");
        }

        List<DetallePedido> detalles = new ArrayList<>();
        for (OrdenExternaApp.LineaExterna linea : ordenExterna.getItems()) {
            Producto encontrado = buscarProductoPorNombre(catalogoGlobal, linea.getSkuNombrePlato());
            int cant = Math.max(linea.getUnidades(), 1);
            ItemPedido item = new DetallePedidoBase(encontrado, cant);

            // Todo pedido de plataforma externa lleva empaque especial sellado + nota opcional
            item = new EmpaqueEspecialDecorator(item);
            if (linea.getNotaExtra() != null && !linea.getNotaExtra().isBlank()) {
                item = new ExtraPersonalizadoDecorator(item, linea.getNotaExtra().trim(), BigDecimal.ZERO);
            }
            detalles.add(new DetallePedido(item));
        }

        CanalVenta canal = new Delivery();
        MetodoPago pago = traducirPasarela(ordenExterna.getPasarelaPago());
        return new Pedido(0, detalles, canal, new SinDescuento(), pago);
    }

    private Producto buscarProductoPorNombre(List<Producto> catalogo, String nombreBuscado) {
        if (nombreBuscado != null) {
            String buscadoLower = nombreBuscado.trim().toLowerCase();
            for (Producto p : catalogo) {
                if (p.getNombre().toLowerCase().contains(buscadoLower)
                        || buscadoLower.contains(p.getNombre().toLowerCase())) {
                    return p;
                }
            }
        }
        return catalogo.get(0);
    }

    private MetodoPago traducirPasarela(String pasarela) {
        if (pasarela == null) {
            return new Tarjeta();
        }
        String p = pasarela.trim().toUpperCase();
        if (p.contains("YAPE") || p.contains("PLIN")) {
            return new Yape();
        }
        if (p.contains("EFECTIVO") || p.contains("CASH")) {
            return new Efectivo();
        }
        return new Tarjeta();
    }
}
