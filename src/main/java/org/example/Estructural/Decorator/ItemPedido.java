package org.example.Estructural.Decorator;

import org.example.entity.Producto;

import java.math.BigDecimal;

/**
 * Componente base del patrón Decorator para ítems de un pedido.
 * Permite envolver dinámicamente un producto base con extras o personalizaciones
 * sin alterar la entidad Producto ni crear subclases por cada combinación.
 */
public interface ItemPedido {

    String getDescripcion();

    BigDecimal getPrecioUnitario();

    int getCantidad();

    BigDecimal getSubtotal();

    Producto getProductoBase();
}
