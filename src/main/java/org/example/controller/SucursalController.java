package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.Sucursal;
import java.util.List;

public class SucursalController {
    public void SucursalAdicionar(Sucursal x) throws Exception { DaoFactory.getActiva().crearSucursalDao().create(x); }
    public void SucursalActualizar(Sucursal x) throws Exception { DaoFactory.getActiva().crearSucursalDao().update(x); }
    public void SucursalEliminar(Sucursal x) throws Exception { DaoFactory.getActiva().crearSucursalDao().delete(x); }
    public List<Sucursal> SucursalListar() throws Exception { return DaoFactory.getActiva().crearSucursalDao().readAll(); }
    public List<Sucursal> SucursalListarActivas() throws Exception { return DaoFactory.getActiva().crearSucursalDao().readAllActivas(); }
    public Sucursal SucursalBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearSucursalDao().find(x); }
}
