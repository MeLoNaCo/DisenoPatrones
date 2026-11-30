package org.example.pago;

public class Tarjeta implements MetodoPago{
    @Override
    public String metodo(){
        return "Tarjeta";
    }
}
