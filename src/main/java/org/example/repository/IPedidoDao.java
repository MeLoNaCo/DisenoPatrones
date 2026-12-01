package org.example.repository;

import org.example.entity.Pedido;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public interface IPedidoDao extends ICrudDao<Pedido>, IProceso<Pedido> {
    List<Pedido> readByEstado(String estado) throws Exception;
    void cambiarEstado(Pedido o) throws Exception;

    default List<Pedido> listarActivosPorSucursal(long idSucursal) throws Exception {
        List<Pedido> activos = new ArrayList<>();
        for (Pedido p : readAll()) {
            if (Objects.equals(p.getIdSucursal(), idSucursal)
                    && !"Entregado".equalsIgnoreCase(p.getNombreEstado())) {
                activos.add(p);
            }
        }
        return activos;
    }
}
