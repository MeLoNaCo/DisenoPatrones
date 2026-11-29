package org.example.controller;

import org.example.dao.CategoriaDao;
import org.example.entity.Categoria;
import java.util.List;

public class CategoriaController {
    CategoriaDao dao;

    public CategoriaController() {
        dao = new CategoriaDao();
    }

    public void CategoriaAdicionar(Categoria x) throws Exception { dao.create(x); }
    public void CategoriaActualizar(Categoria x) throws Exception { dao.update(x); }
    public void CategoriaEliminar(Categoria x) throws Exception { dao.delete(x); }
    public List<Categoria> CategoriaListar() throws Exception { return dao.readAll(); }
    public Categoria CategoriaBuscar(Object x) throws Exception { return dao.find(x); }
    public void CategoriaProcesar(Categoria x) throws Exception { dao.Procesar(x); }
}
