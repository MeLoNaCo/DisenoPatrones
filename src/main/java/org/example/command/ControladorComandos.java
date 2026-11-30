package org.example.command;

/** Invocador: recibe y ejecuta el comando solicitado por la interfaz. */
public class ControladorComandos {
    public void ejecutar(Comando comando) {
        if (comando == null) {
            throw new IllegalArgumentException("El comando no puede ser nulo.");
        }
        comando.ejecutar();
    }
}
