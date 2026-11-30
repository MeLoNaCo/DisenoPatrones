package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.Cliente;
import java.util.List;

public class ClienteController {
    public void ClienteAdicionar(Cliente x) throws Exception { DaoFactory.getActiva().crearClienteDao().create(x); }
    public void ClienteActualizar(Cliente x) throws Exception { DaoFactory.getActiva().crearClienteDao().update(x); }
    public void ClienteEliminar(Cliente x) throws Exception { DaoFactory.getActiva().crearClienteDao().delete(x); }
    public List<Cliente> ClienteListar() throws Exception { return DaoFactory.getActiva().crearClienteDao().readAll(); }
    public Cliente ClienteBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearClienteDao().find(x); }
}
