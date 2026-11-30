package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.empleadoFactoryMethod.Empleado;
import java.util.List;

public class EmpleadoController {
    public void EmpleadoAdicionar(Empleado x) throws Exception { DaoFactory.getActiva().crearEmpleadoDao().create(x); }
    public void EmpleadoActualizar(Empleado x) throws Exception { DaoFactory.getActiva().crearEmpleadoDao().update(x); }
    public void EmpleadoEliminar(Empleado x) throws Exception { DaoFactory.getActiva().crearEmpleadoDao().delete(x); }
    public List<Empleado> EmpleadoListar() throws Exception { return DaoFactory.getActiva().crearEmpleadoDao().readAll(); }
    public Empleado EmpleadoBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearEmpleadoDao().find(x); }
}
