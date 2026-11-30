package org.example.repository;

import org.example.entity.Pedido;
import java.util.List;

public interface IPedidoDao extends ICrudDao<Pedido>, IProceso<Pedido> {
    List<Pedido> readByEstado(String estado) throws Exception;
    void cambiarEstado(Pedido o) throws Exception;
}
