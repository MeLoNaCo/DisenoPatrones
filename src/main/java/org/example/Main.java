package org.example;

import org.example.Estructural.Decorator.BebidaGrandeDecorator;
import org.example.Estructural.Decorator.DetallePedidoBase;
import org.example.Estructural.Decorator.ItemPedido;
import org.example.Estructural.Decorator.QuesoExtraDecorator;
import org.example.Estructural.Facade.PedidoFacade;
import org.example.Estructural.Facade.ResultadoPedido;
import org.example.canalVenta.Local;
import org.example.descuento.Cupon;
import org.example.entity.*;
import org.example.comboBuilder.Combo;
import org.example.comboBuilder.ComboBuilder;
import org.example.comboBuilder.ComboDetalle;
import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.empleadoFactoryMethod.EmpleadoFactory;
import org.example.observer.RegistroPedidoObserver;
import org.example.pago.Yape;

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

        // Demostración Decorator: extras dinámicos sobre ítems del pedido
        ItemPedido lomoConQueso = new QuesoExtraDecorator(new DetallePedidoBase(lomoSaltado, 2));
        ItemPedido chichaGrande = new BebidaGrandeDecorator(new DetallePedidoBase(chichaMorada, 1));
        System.out.println("=== Decorator ===");
        System.out.println(lomoConQueso.getCantidad() + "x " + lomoConQueso.getDescripcion() + " = S/ " + lomoConQueso.getSubtotal());
        System.out.println(chichaGrande.getCantidad() + "x " + chichaGrande.getDescripcion() + " = S/ " + chichaGrande.getSubtotal());

        // Demostración Facade: creación unificada de pedido en memoria (sin BD)
        PedidoFacade facade = new PedidoFacade(false);
        facade.suscribirObservador(new RegistroPedidoObserver());
        try {
            ResultadoPedido resultado = facade.crearPedido(
                    List.of(new DetallePedido(lomoConQueso), new DetallePedido(chichaGrande)),
                    new Local(),
                    new Mesa(1L, 3, 4),
                    new Cupon(),
                    new Yape()
            );
            System.out.println("=== Facade ===");
            System.out.println(resultado.getResumenComprobante());
        } catch (Exception ex) {
            System.err.println("Error al procesar pedido con PedidoFacade: " + ex.getMessage());
        }
    }
}