package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.Producto;
import java.util.List;

public class ProductoController {
    public void ProductoAdicionar(Producto x) throws Exception { DaoFactory.getActiva().crearProductoDao().create(x); }
    public void ProductoActualizar(Producto x) throws Exception { DaoFactory.getActiva().crearProductoDao().update(x); }
    public void ProductoEliminar(Producto x) throws Exception { DaoFactory.getActiva().crearProductoDao().delete(x); }
    public List<Producto> ProductoListar() throws Exception { return DaoFactory.getActiva().crearProductoDao().readAll(); }
    public Producto ProductoBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearProductoDao().find(x); }
}
