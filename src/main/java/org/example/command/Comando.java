package org.example.command;

/**
 * Patron de Comportamiento: COMMAND.
 * Encapsula una accion operativa sobre un Pedido real (Cocina / Entrega).
 */
public interface Comando {
    void ejecutar() throws Exception;
    String descripcion();
}
