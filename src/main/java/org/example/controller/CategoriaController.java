package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.Categoria;
import java.util.List;

public class CategoriaController {
    public void CategoriaAdicionar(Categoria x) throws Exception { DaoFactory.getActiva().crearCategoriaDao().create(x); }
    public void CategoriaActualizar(Categoria x) throws Exception { DaoFactory.getActiva().crearCategoriaDao().update(x); }
    public void CategoriaEliminar(Categoria x) throws Exception { DaoFactory.getActiva().crearCategoriaDao().delete(x); }
    public List<Categoria> CategoriaListar() throws Exception { return DaoFactory.getActiva().crearCategoriaDao().readAll(); }
    public Categoria CategoriaBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearCategoriaDao().find(x); }
    public void CategoriaProcesar(Categoria x) throws Exception { DaoFactory.getActiva().crearCategoriaDao().Procesar(x); }
}
