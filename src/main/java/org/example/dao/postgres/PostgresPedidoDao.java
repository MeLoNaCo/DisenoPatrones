package org.example.dao.postgres;

import org.example.dao.PedidoDao;
import org.example.entity.DetallePedido;
import org.example.entity.EstadoMesa;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.repository.ConexionDB;
import org.example.repository.IPedidoDao;

import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PostgresPedidoDao implements IPedidoDao {

    private static final String SELECT_PEDIDO =
            "SELECT p.id, p.idsucursal, p.idmesa, " +
                    "m.numero AS mesa_numero, m.capacidad AS mesa_capacidad, m.activa AS mesa_activa, m.estado AS mesa_estado, " +
                    "p.canal, p.descuento, p.metodo_pago, p.estado, p.fecha_estado, p.total, p.fecha_creacion " +
                    "FROM pedido p LEFT JOIN mesa m ON p.idmesa = m.id";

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
        List<Pedido> res = cargarPedidosEnLote(SELECT_PEDIDO + " WHERE p.id = ?", id);
        return res.isEmpty() ? null : res.get(0);
    }

    @Override
    public List<Pedido> readAll() throws Exception {
        return cargarPedidosEnLote(SELECT_PEDIDO + " ORDER BY p.id");
    }

    @Override
    public List<Pedido> listarActivosPorSucursal(long idSucursal) throws Exception {
        return cargarPedidosEnLote(
                SELECT_PEDIDO + " WHERE p.idsucursal = ? AND LOWER(p.estado) <> 'entregado' ORDER BY p.id",
                idSucursal
        );
    }

    @Override
    public List<Pedido> readByEstado(String estado) throws Exception {
        return cargarPedidosEnLote(SELECT_PEDIDO + " WHERE LOWER(p.estado) = LOWER(?) ORDER BY p.id", estado);
    }

    private List<Pedido> cargarPedidosEnLote(String sqlPedidos, Object... params) throws Exception {
        List<Pedido> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sqlPedidos)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            List<RowPedido> filas = new ArrayList<>();
            List<Integer> ids = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RowPedido fila = leerFilaPedido(rs);
                    filas.add(fila);
                    ids.add(fila.id);
                }
            }

            if (filas.isEmpty()) {
                return lista;
            }

            Map<Integer, List<DetallePedido>> detallesPorPedido = cargarDetallesEnLote(cn, ids);
            for (RowPedido f : filas) {
                Pedido pedido = new Pedido(
                        f.id,
                        detallesPorPedido.getOrDefault(f.id, new ArrayList<>()),
                        PedidoDao.crearCanal(f.canal),
                        PedidoDao.crearDescuento(f.descuento),
                        PedidoDao.crearMetodoPago(f.metodoPago)
                );
                pedido.setMesa(f.mesa);
                pedido.setEstado(PedidoDao.crearEstado(f.estado));
                if (f.fechaEstado != null) {
                    pedido.setFechaEstado(f.fechaEstado);
                }
                if (f.idSucursal != null) {
                    pedido.setIdSucursal(f.idSucursal);
                }
                if (f.total != null && f.total.compareTo(BigDecimal.ZERO) > 0) {
                    pedido.setTotal(f.total);
                }
                if (f.fechaCreacion != null) {
                    pedido.setFechaCreacion(f.fechaCreacion);
                }
                lista.add(pedido);
            }
        }
        return lista;
    }

    private RowPedido leerFilaPedido(ResultSet rs) throws SQLException {
        RowPedido f = new RowPedido();
        f.id = rs.getInt("id");
        long idSuc = rs.getLong("idsucursal");
        f.idSucursal = rs.wasNull() ? null : idSuc;

        long idMesa = rs.getLong("idmesa");
        if (!rs.wasNull()) {
            int numero = rs.getInt("mesa_numero");
            int capacidad = Math.max(1, rs.getInt("mesa_capacidad"));
            Mesa mesa = new Mesa(idMesa, numero, capacidad);
            mesa.setActiva(rs.getBoolean("mesa_activa"));
            String estMesa = rs.getString("mesa_estado");
            if (estMesa != null) {
                try {
                    mesa.setEstado(EstadoMesa.valueOf(estMesa.trim().toUpperCase()));
                } catch (IllegalArgumentException ignored) {
                }
            }
            f.mesa = mesa;
        }

        f.canal = rs.getString("canal");
        f.descuento = rs.getString("descuento");
        f.metodoPago = rs.getString("metodo_pago");
        f.estado = rs.getString("estado");
        Timestamp tsEstado = rs.getTimestamp("fecha_estado");
        f.fechaEstado = tsEstado != null ? tsEstado.toLocalDateTime() : null;
        f.total = rs.getBigDecimal("total");
        Timestamp tsCreacion = rs.getTimestamp("fecha_creacion");
        f.fechaCreacion = tsCreacion != null ? tsCreacion.toLocalDateTime() : null;
        return f;
    }

    private Map<Integer, List<DetallePedido>> cargarDetallesEnLote(Connection cn, List<Integer> ids) throws SQLException {
        Map<Integer, List<DetallePedido>> mapa = new LinkedHashMap<>();
        String sql = "SELECT d.idpedido, p.id, p.nombre, p.precio AS precio_base, " +
                "COALESCE(d.precio_unitario, p.precio) AS precio, " +
                "COALESCE(d.costo_extra, 0) AS costo_extra, d.modificaciones, " +
                "c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad " +
                "FROM detalle_pedido d " +
                "INNER JOIN producto p ON d.idproducto = p.id " +
                "INNER JOIN categoria c ON p.idcategoria = c.id " +
                "WHERE d.idpedido = ANY(?) " +
                "ORDER BY d.idpedido, d.id";
        Array idArray = cn.createArrayOf("integer", ids.toArray(new Integer[0]));
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setArray(1, idArray);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int idPedido = rs.getInt("idpedido");
                    mapa.computeIfAbsent(idPedido, k -> new ArrayList<>())
                            .add(PedidoDao.construirDetalleDesdeRow(rs));
                }
            }
        } finally {
            idArray.free();
        }
        return mapa;
    }

    private static final class RowPedido {
        int id;
        Long idSucursal;
        Mesa mesa;
        String canal;
        String descuento;
        String metodoPago;
        String estado;
        LocalDateTime fechaEstado;
        BigDecimal total;
        LocalDateTime fechaCreacion;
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
}
