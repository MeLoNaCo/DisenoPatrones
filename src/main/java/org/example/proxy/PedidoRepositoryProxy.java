package org.example.proxy;

import org.example.entity.Pedido;
import org.example.repository.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PedidoRepositoryProxy implements Repository<Pedido> {
    private final Repository<Pedido> repositorioReal;
    private final RolUsuario rolUsuario;
    private final Map<Integer, Pedido> cachePorId = new HashMap<>();
    private List<Pedido> cacheListado;

    public PedidoRepositoryProxy(Repository<Pedido> repositorioReal, RolUsuario rolUsuario) {
        if (repositorioReal == null) {
            throw new IllegalArgumentException("El repositorio real no puede ser nulo.");
        }
        this.repositorioReal = repositorioReal;
        this.rolUsuario = rolUsuario != null ? rolUsuario : RolUsuario.INVITADO;
    }

    private void verificarPermisoEscritura() {
        if (rolUsuario != RolUsuario.ADMIN && rolUsuario != RolUsuario.EMPLEADO) {
            throw new SecurityException("Acceso denegado: el rol " + rolUsuario + " no puede modificar pedidos.");
        }
    }

    private void invalidarCache() {
        cachePorId.clear();
        cacheListado = null;
    }

    @Override
    public void guardar(Pedido objeto) {
        verificarPermisoEscritura();
        if (objeto == null) {
            throw new IllegalArgumentException("No se puede guardar un pedido nulo.");
        }
        repositorioReal.guardar(objeto);
        invalidarCache();
    }

    @Override
    public Pedido buscarPorId(int id) {
        if (cachePorId.containsKey(id)) {
            System.out.println("[Proxy] Cache HIT para pedido #" + id);
            return cachePorId.get(id);
        }
        System.out.println("[Proxy] Cache MISS para pedido #" + id + " -> consultando repositorio...");
        Pedido encontrado = repositorioReal.buscarPorId(id);
        if (encontrado != null) {
            cachePorId.put(id, encontrado);
        }
        return encontrado;
    }

    @Override
    public List<Pedido> listar() {
        if (cacheListado != null) {
            System.out.println("[Proxy] Cache HIT para listar pedidos");
            return new ArrayList<>(cacheListado);
        }
        System.out.println("[Proxy] Cache MISS para listar pedidos -> consultando repositorio...");
        cacheListado = repositorioReal.listar();
        return new ArrayList<>(cacheListado);
    }

    @Override
    public void actualizar(Pedido objeto) {
        verificarPermisoEscritura();
        if (objeto == null) {
            throw new IllegalArgumentException("No se puede actualizar un pedido nulo.");
        }
        repositorioReal.actualizar(objeto);
        invalidarCache();
    }

    @Override
    public void eliminar(int id) {
        verificarPermisoEscritura();
        repositorioReal.eliminar(id);
        invalidarCache();
    }
}