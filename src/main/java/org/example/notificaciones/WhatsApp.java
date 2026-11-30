package org.example.notificaciones;

public class WhatsApp implements Notificacion {
    @Override
    public void enviar(String destino, String mensaje) {
        System.out.println("[WhatsApp -> " + destino + "]: " + mensaje);
    }
}