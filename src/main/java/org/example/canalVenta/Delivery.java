package org.example.canalVenta;

public class Delivery implements CanalVenta{
    @Override
    public String canal(){
        return "Delivery";
    }
}
