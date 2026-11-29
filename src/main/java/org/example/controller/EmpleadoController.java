package org.example.controller;

import org.example.dao.EmpleadoDao;
import org.example.empleadoFactoryMethod.Empleado;
import java.util.List;

public class EmpleadoController {
    EmpleadoDao dao;

    public EmpleadoController() {
        dao = new EmpleadoDao();
    }

    public void EmpleadoAdicionar(Empleado x) throws Exception { dao.create(x); }
    public void EmpleadoActualizar(Empleado x) throws Exception { dao.update(x); }
    public void EmpleadoEliminar(Empleado x) throws Exception { dao.delete(x); }
    public List<Empleado> EmpleadoListar() throws Exception { return dao.readAll(); }
    public Empleado EmpleadoBuscar(Object x) throws Exception { return dao.find(x); }
}
