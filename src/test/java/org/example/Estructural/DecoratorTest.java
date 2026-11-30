package org.example.Estructural;

import org.example.Estructural.Decorator.*;
import org.example.canalVenta.Local;
import org.example.descuento.SinDescuento;
import org.example.entity.Categoria;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.CalculadoraPago;
import org.example.pago.Efectivo;

import java.math.BigDecimal;
import java.util.List;

/**
 * Verificación funcional del patrón Decorator sobre ítems y detalles de pedido.
 */
public class DecoratorTest {

    public static void main(String[] args) {
        Categoria principal = new Categoria(1L, "principal", true);
        Categoria bebida = new Categoria(2L, "bebida", true);

        Producto lomo = new Producto(1L, "Lomo saltado", principal, new BigDecimal("25.00"));
        Producto chicha = new Producto(2L, "Chicha morada", bebida, new BigDecimal("8.00"));

        // 1. Decoradores encadenados sobre ItemPedido
        ItemPedido item = new DetallePedidoBase(lomo, 2);
        item = new QuesoExtraDecorator(item);
        item = new PapasExtraDecorator(item);

        assertEquals("Lomo saltado + Queso extra + Papas extra", item.getDescripcion(), "Descripción decorada");
        assertBigDecimal("32.50", item.getPrecioUnitario(), "Precio unitario decorado");
        assertBigDecimal("65.00", item.getSubtotal(), "Subtotal decorado x2");

        // 2. Bebida tamaño grande + empaque especial
        ItemPedido bebidaGrande = new EmpaqueEspecialDecorator(
                new BebidaGrandeDecorator(new DetallePedidoBase(chicha, 1))
        );
        assertEquals("Chicha morada (Tamaño grande) + Empaque especial", bebidaGrande.getDescripcion(), "Bebida decorada");
        assertBigDecimal("12.50", bebidaGrande.getSubtotal(), "Subtotal bebida decorada");

        // 3. Integración con DetallePedido, clone() y CalculadoraPago
        DetallePedido detalle = new DetallePedido(lomo, 2);
        detalle.aplicarExtra(QuesoExtraDecorator::new);
        detalle.aplicarExtra(d -> new ExtraPersonalizadoDecorator(d, "Huevo frito", new BigDecimal("3.00")));

        DetallePedido clon = detalle.clone();
        assertEquals(detalle.getDescripcion(), clon.getDescripcion(), "Clon conserva extras");
        assertBigDecimal("63.00", clon.getSubtotal(), "Subtotal en clon (25 + 3.50 + 3.00) * 2");

        Pedido pedido = new Pedido(1, List.of(clon), new Local(), new SinDescuento(), new Efectivo());
        BigDecimal total = new CalculadoraPago().calcularFinal(pedido);
        assertBigDecimal("63.00", total, "CalculadoraPago considera extras");

        // 4. Quitar extras vuelve al precio base
        detalle.limpiarExtras();
        assertEquals("Lomo saltado", detalle.getDescripcion(), "Descripción sin extras");
        assertBigDecimal("50.00", detalle.getSubtotal(), "Subtotal base x2");

        System.out.println("DecoratorTest: TODAS LAS PRUEBAS PASARON.");
    }

    private static void assertEquals(String expected, String actual, String msg) {
        if (!expected.equals(actual)) {
            throw new AssertionError(msg + " -> esperado: [" + expected + "], actual: [" + actual + "]");
        }
    }

    private static void assertBigDecimal(String expected, BigDecimal actual, String msg) {
        if (new BigDecimal(expected).compareTo(actual) != 0) {
            throw new AssertionError(msg + " -> esperado: " + expected + ", actual: " + actual);
        }
    }
}
