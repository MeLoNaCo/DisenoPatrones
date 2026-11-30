package org.example.dao.postgres;

import org.example.dao.PedidoDao;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.repository.ConexionDB;
import org.example.repository.IPedidoDao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PostgresPedidoDao implements IPedidoDao {

    private static final String SELECT_PEDIDO =
            "SELECT id, idsucursal, idmesa, canal, descuento, metodo_pago, estado, fecha_estado, total, fecha_creacion FROM pedido";

    @Override
    public void create(Pedido o) throws Exception {
        Procesar(o);
    }

    @Override
    public void Procesar(Pedido o) throws Exception {
        o.validar();
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                validarMesaActiva(cn, o.getMesa());
                int idPedido;
                String sql = "INSERT INTO pedido (idsucursal, idmesa, canal, descuento, metodo_pago, estado, fecha_estado, total) " +
                        "VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?) RETURNING id";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setLong(1, o.getIdSucursal());
                    if (o.getMesa() != null) {
                        ps.setLong(2, o.getMesa().getId());
                    } else {
                        ps.setNull(2, Types.BIGINT);
                    }
                    ps.setString(3, o.getCanalVenta().canal());
                    ps.setString(4, o.getDescuento().tipoDescuento());
                    ps.setString(5, o.getMetodoPago().metodo());
                    ps.setString(6, o.getNombreEstado());
                    ps.setBigDecimal(7, o.getTotal());
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idPedido = rs.getInt(1);
                    }
                }

                insertarDetalles(cn, idPedido, o.getDetallePedido());
                registrarHistorial(cn, idPedido, o.getNombreEstado(), "POS");
                cn.commit();
                o.setId(idPedido);
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void update(Pedido o) throws Exception {
        o.validar();
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                validarMesaActiva(cn, o.getMesa());
                String sql = "UPDATE pedido SET idsucursal = ?, idmesa = ?, canal = ?, descuento = ?, metodo_pago = ?, total = ? WHERE id = ?";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setLong(1, o.getIdSucursal());
                    if (o.getMesa() != null) {
                        ps.setLong(2, o.getMesa().getId());
                    } else {
                        ps.setNull(2, Types.BIGINT);
                    }
                    ps.setString(3, o.getCanalVenta().canal());
                    ps.setString(4, o.getDescuento().tipoDescuento());
                    ps.setString(5, o.getMetodoPago().metodo());
                    ps.setBigDecimal(6, o.getTotal());
                    ps.setInt(7, o.getId());
                    ps.executeUpdate();
                }

                try (PreparedStatement psDel = cn.prepareStatement("DELETE FROM detalle_pedido WHERE idpedido = ?")) {
                    psDel.setInt(1, o.getId());
                    psDel.executeUpdate();
                }
                insertarDetalles(cn, o.getId(), o.getDetallePedido());
                cn.commit();
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void cambiarEstado(Pedido o) throws Exception {
        String nuevoEstado = o.getEstado().getNombre();
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE pedido SET estado = ?, fecha_estado = CURRENT_TIMESTAMP WHERE id = ?")) {
                    ps.setString(1, nuevoEstado);
                    ps.setInt(2, o.getId());
                    ps.executeUpdate();
                }
                registrarHistorial(cn, o.getId(), nuevoEstado, "SISTEMA");
                cn.commit();
                o.setFechaEstado(LocalDateTime.now());
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void delete(Pedido o) throws Exception {
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement("DELETE FROM pedido WHERE id = ?")) {
            ps.setInt(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Pedido find(Object o) throws Exception {
        int id = o instanceof Number ? ((Number) o).intValue() : Integer.parseInt(String.valueOf(o));
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_PEDIDO + " WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerPedido(cn, rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Pedido> readAll() throws Exception {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_PEDIDO + " ORDER BY id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(leerPedido(cn, rs));
            }
        }
        return lista;
    }

    @Override
    public List<Pedido> readByEstado(String estado) throws Exception {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(SELECT_PEDIDO + " WHERE LOWER(estado) = LOWER(?) ORDER BY id")) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerPedido(cn, rs));
                }
            }
        }
        return lista;
    }

    private void validarMesaActiva(Connection cn, Mesa mesa) throws SQLException {
        if (mesa == null) {
            return;
        }
        try (PreparedStatement ps = cn.prepareStatement("SELECT activa FROM mesa WHERE id = ?")) {
            ps.setLong(1, mesa.getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !rs.getBoolean("activa")) {
                    throw new SQLException("La mesa indicada no existe o está inactiva.");
                }
            }
        }
    }

    private void insertarDetalles(Connection cn, int idPedido, List<DetallePedido> detalles) throws SQLException {
        String sql = "INSERT INTO detalle_pedido (idpedido, idproducto, cantidad, precio_unitario, costo_extra, modificaciones) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            for (DetallePedido d : detalles) {
                ps.setInt(1, idPedido);
                ps.setLong(2, d.getProducto().getId());
                ps.setInt(3, d.getCantidad());
                ps.setBigDecimal(4, d.getPrecioUnitario());
                ps.setBigDecimal(5, PedidoDao.extraerCostoExtra(d));
                ps.setString(6, PedidoDao.extraerModificaciones(d));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void registrarHistorial(Connection cn, int idPedido, String estado, String area) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO historial_estado (idpedido, estado, area) VALUES (?, ?, ?)")) {
            ps.setInt(1, idPedido);
            ps.setString(2, estado);
            ps.setString(3, area);
            ps.executeUpdate();
        }
    }

    private Pedido leerPedido(Connection cn, ResultSet rs) throws Exception {
        int id = rs.getInt("id");
        long idMesa = rs.getLong("idmesa");
        Mesa mesa = null;
        if (!rs.wasNull()) {
            mesa = new PostgresMesaDao().find(idMesa);
        }

        Pedido pedido = new Pedido(
                id,
                cargarDetalles(cn, id),
                PedidoDao.crearCanal(rs.getString("canal")),
                PedidoDao.crearDescuento(rs.getString("descuento")),
                PedidoDao.crearMetodoPago(rs.getString("metodo_pago"))
        );
        pedido.setMesa(mesa);
        pedido.setEstado(PedidoDao.crearEstado(rs.getString("estado")));

        Timestamp tsEstado = rs.getTimestamp("fecha_estado");
        if (tsEstado != null) {
            pedido.setFechaEstado(tsEstado.toLocalDateTime());
        }
        long idSuc = rs.getLong("idsucursal");
        if (!rs.wasNull()) {
            pedido.setIdSucursal(idSuc);
        }
        BigDecimal total = rs.getBigDecimal("total");
        if (total != null && total.compareTo(BigDecimal.ZERO) > 0) {
            pedido.setTotal(total);
        }
        Timestamp tsCreacion = rs.getTimestamp("fecha_creacion");
        if (tsCreacion != null) {
            pedido.setFechaCreacion(tsCreacion.toLocalDateTime());
        }
        return pedido;
    }

    private List<DetallePedido> cargarDetalles(Connection cn, int idPedido) throws SQLException {
        List<DetallePedido> detalles = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, p.precio AS precio_base, " +
                "COALESCE(d.precio_unitario, p.precio) AS precio, " +
                "COALESCE(d.costo_extra, 0) AS costo_extra, d.modificaciones, " +
                "c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad " +
                "FROM detalle_pedido d " +
                "INNER JOIN producto p ON d.idproducto = p.id " +
                "INNER JOIN categoria c ON p.idcategoria = c.id " +
                "WHERE d.idpedido = ? ORDER BY d.id";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(PedidoDao.construirDetalleDesdeRow(rs));
                }
            }
        }
        return detalles;
    }
}
