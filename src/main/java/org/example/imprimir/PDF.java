package org.example.imprimir;

public class PDF implements Imprimir{
    @Override
    public void imprimir(){
        System.out.println("Imprimiendo en PDF");
    }
}
