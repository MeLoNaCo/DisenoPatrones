package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.Pedido;
import java.util.List;

public class PedidoController {
    public void PedidoAdicionar(Pedido x) throws Exception { DaoFactory.getActiva().crearPedidoDao().create(x); }
    public void PedidoActualizar(Pedido x) throws Exception { DaoFactory.getActiva().crearPedidoDao().update(x); }
    public void PedidoEliminar(Pedido x) throws Exception { DaoFactory.getActiva().crearPedidoDao().delete(x); }
    public List<Pedido> PedidoListar() throws Exception { return DaoFactory.getActiva().crearPedidoDao().readAll(); }
    public List<Pedido> PedidoListarActivosPorSucursal(long idSucursal) throws Exception { return DaoFactory.getActiva().crearPedidoDao().listarActivosPorSucursal(idSucursal); }
    public List<Pedido> PedidoListarPorEstado(String estado) throws Exception { return DaoFactory.getActiva().crearPedidoDao().readByEstado(estado); }
    public void PedidoCambiarEstado(Pedido x) throws Exception { DaoFactory.getActiva().crearPedidoDao().cambiarEstado(x); }
    public Pedido PedidoBuscar(Object x) throws Exception { return DaoFactory.getActiva().crearPedidoDao().find(x); }
    public void PedidoProcesar(Pedido x) throws Exception { DaoFactory.getActiva().crearPedidoDao().Procesar(x); }
}
