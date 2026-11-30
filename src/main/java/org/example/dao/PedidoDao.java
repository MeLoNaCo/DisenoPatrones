package org.example.dao;

import org.example.CanalVenta.CanalVenta;
import org.example.CanalVenta.Delivery;
import org.example.CanalVenta.Local;
import org.example.Descuento.Cupon;
import org.example.Descuento.Descuento;
import org.example.Descuento.PrimeraCompra;
import org.example.Descuento.SinDescuento;
import org.example.Pago.Efectivo;
import org.example.Pago.MetodoPago;
import org.example.Pago.Tarjeta;
import org.example.Pago.Yape;
import org.example.Repository.ConexionDB;
import org.example.Repository.ICrudDao;
import org.example.Repository.IProceso;
import org.example.entity.Categoria;
import org.example.entity.Cliente;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.entity.Producto;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class PedidoDao implements ICrudDao<Pedido>, IProceso<Pedido> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Pedido o) throws Exception {
        Procesar(o);
    }

    @Override
    public void update(Pedido o) throws Exception {
        sql = "{call sp_pedido_actualizar(?, ?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.setInt(2, o.getCliente().getId());
            cs.setString(3, o.getCanalVenta().canal());
            cs.setString(4, o.getDescuento().tipoDescuento());
            cs.setString(5, o.getMetodoPago().metodo());
            cs.execute();
            cs.close();
            for (DetallePedido d : o.getDetallePedido()) {
                cs = cn.prepareCall("{call sp_pedido_detalle_insertar(?, ?, ?)}");
                cs.setInt(1, o.getId());
                cs.setLong(2, d.getProducto().getId());
                cs.setInt(3, d.getCantidad());
                cs.execute();
                cs.close();
            }
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Pedido o) throws Exception {
        sql = "{call sp_pedido_eliminar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public Pedido find(Object o) throws Exception {
        Pedido pedido = null;
        int id = (Integer) o;
        sql = "{call sp_pedido_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("cliente"), rs.getInt("idcliente"), rs.getString("telefono"));
                pedido = new Pedido(rs.getInt("id"), cliente, cargaDetalles(rs.getInt("id")),
                        crearCanal(rs.getString("canal")), crearDescuento(rs.getString("descuento")),
                        crearMetodoPago(rs.getString("metodo_pago")));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return pedido;
    }

    @Override
    public List<Pedido> readAll() throws Exception {
        List<Pedido> lista = new ArrayList<>();
        sql = "{call sp_pedido_listar()}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            rs = cs.executeQuery();
            lista = cargaLista(rs);
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return lista;
    }

    @Override
    public void Procesar(Pedido o) throws Exception {
        int idPedido = 0;
        sql = "{call sp_pedido_insertar(?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getCliente().getId());
            cs.setString(2, o.getCanalVenta().canal());
            cs.setString(3, o.getDescuento().tipoDescuento());
            cs.setString(4, o.getMetodoPago().metodo());
            cs.registerOutParameter(5, Types.INTEGER);
            cs.execute();
            idPedido = cs.getInt(5);
            cs.close();
            for (DetallePedido d : o.getDetallePedido()) {
                cs = cn.prepareCall("{call sp_pedido_detalle_insertar(?, ?, ?)}");
                cs.setInt(1, idPedido);
                cs.setLong(2, d.getProducto().getId());
                cs.setInt(3, d.getCantidad());
                cs.execute();
                cs.close();
            }
            cn.commit();
            o.setId(idPedido);
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(true);
            cn.close();
        }
    }

    private List<Pedido> cargaLista(ResultSet rs) throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        while (rs.next()) {
            Cliente cliente = new Cliente(rs.getString("cliente"), rs.getInt("idcliente"), rs.getString("telefono"));
            lista.add(new Pedido(rs.getInt("id"), cliente, cargaDetalles(rs.getInt("id")),
                    crearCanal(rs.getString("canal")), crearDescuento(rs.getString("descuento")),
                    crearMetodoPago(rs.getString("metodo_pago"))));
        }
        return lista;
    }

    private List<DetallePedido> cargaDetalles(int idPedido) throws SQLException {
        List<DetallePedido> detalles = new ArrayList<>();
        CallableStatement csDetalle = cn.prepareCall("{call sp_pedido_detalle_listar(?)}");
        csDetalle.setInt(1, idPedido);
        ResultSet rsDetalle = csDetalle.executeQuery();
        while (rsDetalle.next()) {
            Producto producto = new Producto(rsDetalle.getLong("id"), rsDetalle.getString("nombre"),
                    new Categoria(rsDetalle.getLong("idcategoria"), rsDetalle.getString("categoria"), rsDetalle.getBoolean("activa")),
                    rsDetalle.getBigDecimal("precio"));
            detalles.add(new DetallePedido(producto, rsDetalle.getInt("cantidad")));
        }
        rsDetalle.close();
        csDetalle.close();
        return detalles;
    }

    private CanalVenta crearCanal(String canal) {
        if (canal != null && canal.trim().equalsIgnoreCase("delivery")) {
            return new Delivery();
        }
        return new Local();
    }

    private Descuento crearDescuento(String descuento) {
        if (descuento == null) {
            return new SinDescuento();
        }
        switch (descuento) {
            case "Primera compra":
                return new PrimeraCompra();
            case "Cupon":
                return new Cupon();
            default:
                return new SinDescuento();
        }
    }

    private MetodoPago crearMetodoPago(String metodoPago) {
        if (metodoPago == null) {
            return new Efectivo();
        }
        switch (metodoPago) {
            case "Tarjeta":
                return new Tarjeta();
            case "Yape":
                return new Yape();
            default:
                return new Efectivo();
        }
    }
}
