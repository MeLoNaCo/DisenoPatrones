package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.ItemInventario;

import java.util.List;

public class InventarioController {

    public List<ItemInventario> listarPorSucursal(long idSucursal) {
        return DaoFactory.getActiva().crearInventarioDao().listarPorSucursal(idSucursal);
    }

    public boolean ajustarStock(long idSucursal, long idProducto, int nuevoStock) {
        return DaoFactory.getActiva().crearInventarioDao().ajustarStock(idSucursal, idProducto, nuevoStock);
    }

    public boolean descontarStock(long idSucursal, long idProducto, int cantidad) {
        return DaoFactory.getActiva().crearInventarioDao().descontarStock(idSucursal, idProducto, cantidad);
    }

    public boolean agregarStock(long idSucursal, long idProducto, int cantidad) {
        return DaoFactory.getActiva().crearInventarioDao().agregarStock(idSucursal, idProducto, cantidad);
    }

    public int obtenerStock(long idSucursal, long idProducto) {
        return DaoFactory.getActiva().crearInventarioDao().obtenerStock(idSucursal, idProducto);
    }
}
