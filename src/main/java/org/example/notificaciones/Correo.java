package org.example.notificaciones;

public class Correo implements Notificacion {
    @Override
    public void enviar(String destino, String mensaje) {
        System.out.println("[Correo -> " + destino + "]: " + mensaje);
    }
}