
package org.example.Estructural.Composite;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MenuCompuesto implements ComponenteMenu {

    private final String nombre;
    private final List<ComponenteMenu> componentes;

    public MenuCompuesto(String nombre) {
        this.nombre = nombre;
        this.componentes = new ArrayList<>();
    }

    public void agregar(ComponenteMenu componente) {
        if (componente == null) {
            throw new IllegalArgumentException("Componente requerido");
        }
        componentes.add(componente);
    }

    public void eliminar(ComponenteMenu componente) {
        componentes.remove(componente);
    }

    @Override
    public String getNombre() {
        return nombre;
    }

    @Override
    public BigDecimal calcularPrecio() {
        BigDecimal total = BigDecimal.ZERO;

        for (ComponenteMenu componente : componentes) {
            total = total.add(componente.calcularPrecio());
        }

        return total;
    }

    public List<ComponenteMenu> getComponentes() {
        return List.copyOf(componentes);
    }
}
