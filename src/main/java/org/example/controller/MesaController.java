package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.Mesa;
import java.util.List;

public class MesaController {
    public void MesaAdicionar(Mesa x) throws Exception { DaoFactory.getActiva().crearMesaDao().create(x); }
    public void MesaActualizar(Mesa x) throws Exception { DaoFactory.getActiva().crearMesaDao().update(x); }
    public void MesaEliminar(Mesa x) throws Exception { DaoFactory.getActiva().crearMesaDao().delete(x); }
    public List<Mesa> MesaListar() throws Exception { return DaoFactory.getActiva().crearMesaDao().readAll(); }
    public Mesa MesaBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearMesaDao().find(x); }
    public Mesa MesaCrear(int capacidad) throws Exception { return DaoFactory.getActiva().crearMesaDao().crearOReactivar(capacidad); }
    public void MesaDesactivar(Mesa x) throws Exception { DaoFactory.getActiva().crearMesaDao().desactivar(x); }
    public void MesaAsignarMesero(Mesa x, Empleado e) throws Exception { DaoFactory.getActiva().crearMesaDao().asignarMesero(x, e); }
    public List<Mesa> MesaListarActivas() throws Exception { return DaoFactory.getActiva().crearMesaDao().readAllActivas(); }
}
