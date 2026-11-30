package org.example.controller;

import org.example.comboBuilder.Combo;
import org.example.comboBuilder.ComboDetalle;
import org.example.entity.Producto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ComboController {
    ProductoController productoController;
    private final Map<Long, List<ComboDetalle>> cache = new HashMap<>();

    public ComboController() {
        productoController = new ProductoController();
    }

    /**
     * Precarga una sola vez los ítems de todos los combos de la lista.
     * Se apoya en sp_combo_detalle_listar a través de ProductoBuscar (ProductoDao.find).
     */
    public void ComboPrecargarDetalles(List<Producto> productos) {
        for (Producto p : productos) {
            if (p instanceof Combo && p.getId() != null && !cache.containsKey(p.getId())) {
                try {
                    Combo combo = (Combo) productoController.ProductoBuscar(p.getId());
                    cache.put(p.getId(), combo != null ? combo.getItems() : List.of());
                } catch (Exception ex) {
                    cache.put(p.getId(), List.of());
                }
            }
        }
    }

    /** Ítems ya precargados del combo. No consulta la BD (seguro para repintados). */
    public List<ComboDetalle> ComboDetalles(Long idCombo) {
        if (idCombo == null) {
            return List.of();
        }
        List<ComboDetalle> items = cache.get(idCombo);
        return items != null ? items : List.of();
    }

    public void ComboLimpiarCache() {
        cache.clear();
    }
}
