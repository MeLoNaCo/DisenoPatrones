package org.example.controller;

import org.example.dao.ProductoDao;
import org.example.entity.Producto;
import java.util.List;

public class ProductoController {
    ProductoDao dao;

    public ProductoController() {
        dao = new ProductoDao();
    }

    public void ProductoAdicionar(Producto x) throws Exception { dao.create(x); }
    public void ProductoActualizar(Producto x) throws Exception { dao.update(x); }
    public void ProductoEliminar(Producto x) throws Exception { dao.delete(x); }
    public List<Producto> ProductoListar() throws Exception { return dao.readAll(); }
    public Producto ProductoBuscar(Object x) throws Exception { return dao.find(x); }
}
