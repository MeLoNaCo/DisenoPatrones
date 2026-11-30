package org.example.dao;

import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Delivery;
import org.example.canalVenta.Local;
import org.example.Comportamiento.State.EstadoPedido;
import org.example.Comportamiento.State.PedidoEntregado;
import org.example.Comportamiento.State.PedidoEnPreparación;
import org.example.Comportamiento.State.PedidoListo;
import org.example.Comportamiento.State.PedidoPendiente;
import org.example.descuento.Cupon;
import org.example.descuento.Descuento;
import org.example.descuento.PrimeraCompra;
import org.example.descuento.SinDescuento;
import org.example.pago.Efectivo;
import org.example.pago.MetodoPago;
import org.example.pago.Tarjeta;
import org.example.pago.Yape;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;
import org.example.repository.IProceso;
import org.example.entity.Categoria;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Producto;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.Normalizer;
import java.time.LocalDateTime;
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
        o.validar();
        sql = "{call sp_pedido_actualizar(?, ?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            setMesaParam(cs, 2, o.getMesa());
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
                pedido = leerPedido(rs);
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

    /** Pedidos cuyo estado coincide con el nombre del State indicado. */
    public List<Pedido> readByEstado(String estado) throws Exception {
        List<Pedido> lista = new ArrayList<>();
        sql = "{call sp_pedido_listar_por_estado(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, estado);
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

    /** Persiste el estado actual del pedido (clave: getNombre() del State). */
    public void cambiarEstado(Pedido o) throws Exception {
        sql = "{call sp_pedido_cambiar_estado(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.setString(2, o.getEstado().getNombre());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void Procesar(Pedido o) throws Exception {
        o.validar();
        int idPedido = 0;
        sql = "{call sp_pedido_insertar(?, ?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            cs = cn.prepareCall(sql);
            setMesaParam(cs, 1, o.getMesa());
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

    private List<Pedido> cargaLista(ResultSet rs) throws Exception {
        List<Pedido> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(leerPedido(rs));
        }
        return lista;
    }

    private Pedido leerPedido(ResultSet rs) throws Exception {
        int id = rs.getInt("id");
        long idMesa = rs.getLong("idmesa");
        Mesa mesa = null;
        if (!rs.wasNull()) {
            mesa = new MesaDao().find(idMesa);
        }
        Pedido pedido = new Pedido(id, cargaDetalles(id),
                crearCanal(rs.getString("canal")), crearDescuento(rs.getString("descuento")),
                crearMetodoPago(rs.getString("metodo_pago")));
        pedido.setMesa(mesa);
        pedido.setEstado(crearEstado(rs.getString("estado")));
        Timestamp fechaEstado = rs.getTimestamp("fecha_estado");
        if (fechaEstado != null) {
            pedido.setFechaEstado(fechaEstado.toLocalDateTime());
        }
        return pedido;
    }

    /** Convierte el texto guardado en la BD al State correspondiente (clave: getNombre()). */
    private EstadoPedido crearEstado(String estado) {
        if (estado == null) {
            return new PedidoPendiente();
        }
        String clave = Normalizer.normalize(estado, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();
        switch (clave) {
            case "en preparacion":
                return new PedidoEnPreparación();
            case "listo":
            case "listo para entrega":
                return new PedidoListo();
            case "entregado":
                return new PedidoEntregado();
            default:
                return new PedidoPendiente();
        }
    }

    private void setMesaParam(CallableStatement cs, int index, Mesa mesa) throws SQLException {
        if (mesa != null) {
            cs.setLong(index, mesa.getId());
        } else {
            cs.setNull(index, Types.BIGINT);
        }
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
        if (canal == null) {
            return new Local();
        }
        String valor = canal.trim();
        if (valor.equalsIgnoreCase("delivery")) {
            return new Delivery();
        }
        if (valor.equalsIgnoreCase("local") || valor.equalsIgnoreCase("salón") || valor.equalsIgnoreCase("salon")) {
            return new Local();
        }
        return () -> valor;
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
