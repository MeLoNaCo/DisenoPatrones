package org.example.proxy;

import org.example.entity.Pedido;
import org.example.repository.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoRepositoryMemoria implements Repository<Pedido> {
    private final Map<Integer, Pedido> datos = new HashMap<>();
    private int secuenciaId = 1;

    @Override
    public void guardar(Pedido objeto) {
        if (objeto.getId() <= 0) {
            objeto.setId(secuenciaId++);
        } else if (objeto.getId() >= secuenciaId) {
            secuenciaId = objeto.getId() + 1;
        }
        datos.put(objeto.getId(), objeto);
    }

    @Override
    public Pedido buscarPorId(int id) {
        return datos.get(id);
    }

    @Override
    public List<Pedido> listar() {
        return new ArrayList<>(datos.values());
    }

    @Override
    public void actualizar(Pedido objeto) {
        if (objeto.getId() > 0 && datos.containsKey(objeto.getId())) {
            datos.put(objeto.getId(), objeto);
        }
    }

    @Override
    public void eliminar(int id) {
        datos.remove(id);
    }
}