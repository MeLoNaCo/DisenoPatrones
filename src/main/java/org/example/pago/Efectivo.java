package org.example.pago;

public class Efectivo implements MetodoPago{
    @Override
    public String metodo(){
        return "Efectivo";
    }
}
