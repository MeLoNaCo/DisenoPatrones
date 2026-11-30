package org.example.command;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Invocador del Patron Command: ejecuta comandos sobre pedidos reales y guarda bitacora.
 */
public class ControladorComandos {
    private final List<String> bitacora = new ArrayList<>();

    public void ejecutar(Comando comando) throws Exception {
        if (comando == null) {
            throw new IllegalArgumentException("El comando no puede ser nulo.");
        }
        comando.ejecutar();
        bitacora.add(comando.descripcion());
    }

    public List<String> getBitacora() {
        return Collections.unmodifiableList(bitacora);
    }
}
