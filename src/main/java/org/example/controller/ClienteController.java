package org.example.controller;

import org.example.dao.ClienteDao;
import org.example.entity.Cliente;
import java.util.List;

public class ClienteController {
    ClienteDao dao;

    public ClienteController() {
        dao = new ClienteDao();
    }

    public void ClienteAdicionar(Cliente x) throws Exception { dao.create(x); }
    public void ClienteActualizar(Cliente x) throws Exception { dao.update(x); }
    public void ClienteEliminar(Cliente x) throws Exception { dao.delete(x); }
    public List<Cliente> ClienteListar() throws Exception { return dao.readAll(); }
    public Cliente ClienteBuscar(Object x) throws Exception { return dao.find(x); }
}
