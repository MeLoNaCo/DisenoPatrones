package org.example.controller;

import org.example.dao.MesaDao;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.Mesa;
import java.util.List;

public class MesaController {
    MesaDao dao;

    public MesaController() {
        dao = new MesaDao();
    }

    public void MesaAdicionar(Mesa x) throws Exception { dao.create(x); }
    public void MesaActualizar(Mesa x) throws Exception { dao.update(x); }
    public void MesaEliminar(Mesa x) throws Exception { dao.delete(x); }
    public List<Mesa> MesaListar() throws Exception { return dao.readAll(); }
    public Mesa MesaBuscar(Object x) throws Exception { return dao.find(x); }
    public Mesa MesaCrear(int capacidad) throws Exception { return dao.crearOReactivar(capacidad); }
    public void MesaDesactivar(Mesa x) throws Exception { dao.desactivar(x); }
    public void MesaAsignarMesero(Mesa x, Empleado e) throws Exception { dao.asignarMesero(x, e); }
    public List<Mesa> MesaListarActivas() throws Exception { return dao.readAllActivas(); }
}
