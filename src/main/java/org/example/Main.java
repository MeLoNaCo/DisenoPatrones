package org.example;

import org.example.CanalVenta.CanalVenta;
import org.example.CanalVenta.Delivery;
import org.example.CanalVenta.Local;
import org.example.Clases.*;
import org.example.ComboBuilder.Combo;
import org.example.ComboBuilder.ComboBuilder;
import org.example.ComboBuilder.ComboDetalle;
import org.example.Descuento.Descuento;
import org.example.Descuento.PrimeraCompra;
import org.example.Descuento.SinDescuento;
import org.example.EmpleadoFactoryMethod.Cargo;
import org.example.EmpleadoFactoryMethod.Empleado;
import org.example.EmpleadoFactoryMethod.EmpleadoFactory;
import org.example.Pago.CalculadoraPago;
import org.example.Pago.Efectivo;
import org.example.Pago.MetodoPago;
import org.example.Pago.Yape;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        List<Categoria> categorias = new ArrayList<>();

        Categoria entrada = new Categoria(1L,"entrada",true);
        Categoria principal = new Categoria(1L,"principal",true);
        Categoria acompañamiento = new Categoria(1L,"acompañamiento",true);
        Categoria bebida = new Categoria(1L,"bebida",true);
        Categoria postre = new Categoria(1L,"postre",true);
        Categoria combos = new Categoria(1L,"Combo",true);

        categorias.add(entrada);
        categorias.add(principal);
        categorias.add(acompañamiento);
        categorias.add(bebida);
        categorias.add(postre);

        Producto lomoSaltado = new Producto(1L, "Lomo saltado", principal, BigDecimal.valueOf(15.0));
        Producto papasFritas = new Producto(1L, "PapasFritas", acompañamiento, BigDecimal.valueOf(15.0));
        Producto chichaMorada = new Producto(1L, "Chicha morada", bebida, BigDecimal.valueOf(15.0));
        Producto incaKola = new Producto(1L, "Inca Kola", bebida, BigDecimal.valueOf(15.0));

        for (Categoria categoria : categorias) {
            System.out.println(categoria.getNombre());
        }

        Combo combo = new ComboBuilder()
                .id(100L)
                .nombre("Combo Familiar")
                .categoria(combos)
                .precio(new BigDecimal("59.90"))
                .agregarPrincipal(lomoSaltado, 2)
                .agregarAcompanamiento(papasFritas, 2)
                .agregarBebida(chichaMorada, 1)
                .agregarBebida(incaKola, 1)
                .build();

        System.out.println("=== " + combo.getNombre() + " - S/ " + combo.getPrecio() + " ===");
        for (ComboDetalle d : combo.getItems()) {
            Producto p = d.getProducto();
            System.out.println(d.getCantidad() + " x " + p.getNombre() + " - S/ " + p.getPrecio());
        }

        Cargo cargoMesero = new Cargo(1L, "mesero", 1200.0);

        Empleado e = EmpleadoFactory.crearEmpleado(1, "Juan", "999111222", cargoMesero);
        System.out.println(e.getNombre() + ": " + e.getFuncion() + " - " + e.getSueldo());

        
    }
}