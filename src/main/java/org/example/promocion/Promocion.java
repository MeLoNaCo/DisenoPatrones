package org.example.promocion;

import org.example.descuento.Descuento;

/**
 * Interface de Promoción que extiende Descuento para el negocio.
 * Permite validar vigencia o restricciones de canal (Delivery, Salón, etc.).
 */
public interface Promocion extends Descuento {
    String descripcion();
    boolean esAplicable(String canal);
}
