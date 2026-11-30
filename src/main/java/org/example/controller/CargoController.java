package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.empleadoFactoryMethod.Cargo;
import java.util.List;

public class CargoController {
    public void CargoAdicionar(Cargo x) throws Exception { DaoFactory.getActiva().crearCargoDao().create(x); }
    public void CargoActualizar(Cargo x) throws Exception { DaoFactory.getActiva().crearCargoDao().update(x); }
    public void CargoEliminar(Cargo x) throws Exception { DaoFactory.getActiva().crearCargoDao().delete(x); }
    public List<Cargo> CargoListar() throws Exception { return DaoFactory.getActiva().crearCargoDao().readAll(); }
    public Cargo CargoBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearCargoDao().find(x); }
}
