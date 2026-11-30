package org.example.controller;

import org.example.dao.CargoDao;
import org.example.empleadoFactoryMethod.Cargo;
import java.util.List;

public class CargoController {
    CargoDao dao;

    public CargoController() {
        dao = new CargoDao();
    }

    public void CargoAdicionar(Cargo x) throws Exception { dao.create(x); }
    public void CargoActualizar(Cargo x) throws Exception { dao.update(x); }
    public void CargoEliminar(Cargo x) throws Exception { dao.delete(x); }
    public List<Cargo> CargoListar() throws Exception { return dao.readAll(); }
    public Cargo CargoBuscar(Object x) throws Exception { return dao.find(x); }
}
