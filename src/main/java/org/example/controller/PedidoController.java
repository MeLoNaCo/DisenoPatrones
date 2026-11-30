package org.example.controller;

import org.example.dao.PedidoDao;
import org.example.entity.Pedido;
import java.util.List;

public class PedidoController {
    PedidoDao dao;

    public PedidoController() {
        dao = new PedidoDao();
    }

    public void PedidoAdicionar(Pedido x) throws Exception { dao.create(x); }
    public void PedidoActualizar(Pedido x) throws Exception { dao.update(x); }
    public void PedidoEliminar(Pedido x) throws Exception { dao.delete(x); }
    public List<Pedido> PedidoListar() throws Exception { return dao.readAll(); }
    public List<Pedido> PedidoListarPorEstado(String estado) throws Exception { return dao.readByEstado(estado); }
    public void PedidoCambiarEstado(Pedido x) throws Exception { dao.cambiarEstado(x); }
    public Pedido PedidoBuscar(Object x) throws Exception { return dao.find(x); }
    public void PedidoProcesar(Pedido x) throws Exception { dao.Procesar(x); }
}
