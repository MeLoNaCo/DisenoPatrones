package org.example.dao;

import org.example.Comportamiento.State.EstadoPedido;
import org.example.Comportamiento.State.PedidoEnPreparación;
import org.example.Comportamiento.State.PedidoEntregado;
import org.example.Comportamiento.State.PedidoListo;
import org.example.Comportamiento.State.PedidoPendiente;
import org.example.Estructural.Decorator.DetallePedidoBase;
import org.example.Estructural.Decorator.ExtraPersonalizadoDecorator;
import org.example.Estructural.Decorator.ItemPedido;
import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Delivery;
import org.example.canalVenta.Local;
import org.example.canalVenta.ParaLlevar;
import org.example.descuento.Cupon;
import org.example.descuento.Descuento;
import org.example.descuento.Estudiante;
import org.example.descuento.PrimeraCompra;
import org.example.descuento.SinDescuento;
import org.example.entity.Categoria;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.Efectivo;
import org.example.pago.MetodoPago;
import org.example.pago.Tarjeta;
import org.example.pago.Yape;
import org.example.repository.ConexionDB;
import org.example.repository.IPedidoDao;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PedidoDao implements IPedidoDao {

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
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            try {
                sql = "{call sp_pedido_actualizar(?, ?, ?, ?, ?, ?, ?)}";
                cs = cn.prepareCall(sql);
                cs.setInt(1, o.getId());
                cs.setLong(2, o.getIdSucursal());
                setMesaParam(cs, 3, o.getMesa());
                cs.setString(4, o.getCanalVenta().canal());
                cs.setString(5, o.getDescuento().tipoDescuento());
                cs.setString(6, o.getMetodoPago().metodo());
                cs.setBigDecimal(7, o.getTotal());
                cs.execute();
                cs.close();
            } catch (SQLException fallbackEx) {
                if (cs != null) {
                    cs.close();
                }
                sql = "{call sp_pedido_actualizar(?, ?, ?, ?, ?)}";
                cs = cn.prepareCall(sql);
                cs.setInt(1, o.getId());
                setMesaParam(cs, 2, o.getMesa());
                cs.setString(3, o.getCanalVenta().canal());
                cs.setString(4, o.getDescuento().tipoDescuento());
                cs.setString(5, o.getMetodoPago().metodo());
                cs.execute();
                cs.close();
            }
            for (DetallePedido d : o.getDetallePedido()) {
                insertarDetalle(o.getId(), d);
            }
            cn.commit();
        } catch (SQLException e) {
            if (cn != null) {
                cn.rollback();
            }
            throw e;
        } finally {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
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
        } finally {
            if (cn != null) {
                cn.close();
            }
        }
    }

    @Override
    public Pedido find(Object o) throws Exception {
        Pedido pedido = null;
        int id = o instanceof Number ? ((Number) o).intValue() : Integer.parseInt(String.valueOf(o));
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
        } finally {
            if (cn != null) {
                cn.close();
            }
        }
        return pedido;
    }

    @Override
    public List<Pedido> readAll() throws Exception {
        List<Pedido> lista;
        sql = "{call sp_pedido_listar()}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            rs = cs.executeQuery();
            lista = cargaLista(rs);
            rs.close();
            cs.close();
        } finally {
            if (cn != null) {
                cn.close();
            }
        }
        return lista;
    }

    @Override
    public List<Pedido> readByEstado(String estado) throws Exception {
        List<Pedido> lista;
        sql = "{call sp_pedido_listar_por_estado(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, estado);
            rs = cs.executeQuery();
            lista = cargaLista(rs);
            rs.close();
            cs.close();
        } finally {
            if (cn != null) {
                cn.close();
            }
        }
        return lista;
    }

    @Override
    public void cambiarEstado(Pedido o) throws Exception {
        sql = "{call sp_pedido_cambiar_estado(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.setString(2, o.getEstado().getNombre());
            cs.execute();
            cs.close();
            o.setFechaEstado(LocalDateTime.now());
        } finally {
            if (cn != null) {
                cn.close();
            }
        }
    }

    @Override
    public void Procesar(Pedido o) throws Exception {
        o.validar();
        int idPedido;
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            try {
                sql = "{call sp_pedido_insertar(?, ?, ?, ?, ?, ?, ?, ?)}";
                cs = cn.prepareCall(sql);
                cs.setLong(1, o.getIdSucursal());
                setMesaParam(cs, 2, o.getMesa());
                cs.setString(3, o.getCanalVenta().canal());
                cs.setString(4, o.getDescuento().tipoDescuento());
                cs.setString(5, o.getMetodoPago().metodo());
                cs.setString(6, o.getNombreEstado());
                cs.setBigDecimal(7, o.getTotal());
                cs.registerOutParameter(8, Types.INTEGER);
                cs.execute();
                idPedido = cs.getInt(8);
                cs.close();
            } catch (SQLException fallbackEx) {
                if (cs != null) {
                    cs.close();
                }
                sql = "{call sp_pedido_insertar(?, ?, ?, ?, ?)}";
                cs = cn.prepareCall(sql);
                setMesaParam(cs, 1, o.getMesa());
                cs.setString(2, o.getCanalVenta().canal());
                cs.setString(3, o.getDescuento().tipoDescuento());
                cs.setString(4, o.getMetodoPago().metodo());
                cs.registerOutParameter(5, Types.INTEGER);
                cs.execute();
                idPedido = cs.getInt(5);
                cs.close();
            }

            for (DetallePedido d : o.getDetallePedido()) {
                insertarDetalle(idPedido, d);
            }
            cn.commit();
            o.setId(idPedido);
        } catch (SQLException e) {
            if (cn != null) {
                cn.rollback();
            }
            throw e;
        } finally {
            if (cn != null) {
                cn.setAutoCommit(true);
                cn.close();
            }
        }
    }

    private void insertarDetalle(int idPedido, DetallePedido d) throws SQLException {
        BigDecimal unitario = d.getPrecioUnitario();
        BigDecimal costoExtra = extraerCostoExtra(d);
        String modificaciones = extraerModificaciones(d);
        try {
            cs = cn.prepareCall("{call sp_pedido_detalle_insertar(?, ?, ?, ?, ?, ?)}");
            cs.setInt(1, idPedido);
            cs.setLong(2, d.getProducto().getId());
            cs.setInt(3, d.getCantidad());
            cs.setBigDecimal(4, unitario);
            cs.setBigDecimal(5, costoExtra);
            cs.setString(6, modificaciones);
            cs.execute();
            cs.close();
        } catch (SQLException fallbackEx) {
            if (cs != null) {
                cs.close();
            }
            cs = cn.prepareCall("{call sp_pedido_detalle_insertar(?, ?, ?)}");
            cs.setInt(1, idPedido);
            cs.setLong(2, d.getProducto().getId());
            cs.setInt(3, d.getCantidad());
            cs.execute();
            cs.close();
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

        String descStr = tieneColumna(rs, "descuento") ? rs.getString("descuento") : "Sin descuento";
        String pagoStr = tieneColumna(rs, "metodo_pago") ? rs.getString("metodo_pago") : "Efectivo";

        Pedido pedido = new Pedido(
                id,
                cargaDetalles(id),
                crearCanal(rs.getString("canal")),
                crearDescuento(descStr),
                crearMetodoPago(pagoStr)
        );
        pedido.setMesa(mesa);

        if (tieneColumna(rs, "estado")) {
            pedido.setEstado(crearEstado(rs.getString("estado")));
        }
        if (tieneColumna(rs, "fecha_estado")) {
            Timestamp fechaEstado = rs.getTimestamp("fecha_estado");
            if (fechaEstado != null) {
                pedido.setFechaEstado(fechaEstado.toLocalDateTime());
            }
        }
        if (tieneColumna(rs, "idsucursal")) {
            long idSuc = rs.getLong("idsucursal");
            if (!rs.wasNull()) {
                pedido.setIdSucursal(idSuc);
            }
        }
        if (tieneColumna(rs, "total")) {
            BigDecimal tot = rs.getBigDecimal("total");
            if (tot != null && tot.compareTo(BigDecimal.ZERO) > 0) {
                pedido.setTotal(tot);
            }
        }
        if (tieneColumna(rs, "fecha_creacion")) {
            Timestamp ts = rs.getTimestamp("fecha_creacion");
            if (ts != null) {
                pedido.setFechaCreacion(ts.toLocalDateTime());
            }
        }
        return pedido;
    }

    public static boolean tieneColumna(ResultSet rs, String col) throws SQLException {
        ResultSetMetaData meta = rs.getMetaData();
        int count = meta.getColumnCount();
        for (int i = 1; i <= count; i++) {
            if (col.equalsIgnoreCase(meta.getColumnLabel(i)) || col.equalsIgnoreCase(meta.getColumnName(i))) {
                return true;
            }
        }
        return false;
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
            detalles.add(construirDetalleDesdeRow(rsDetalle));
        }
        rsDetalle.close();
        csDetalle.close();
        return detalles;
    }

    public static DetallePedido construirDetalleDesdeRow(ResultSet rs) throws SQLException {
        BigDecimal precioBase = tieneColumna(rs, "precio_base")
                ? rs.getBigDecimal("precio_base")
                : rs.getBigDecimal("precio");
        Producto producto = new Producto(
                rs.getLong("id"),
                rs.getString("nombre"),
                new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                precioBase
        );
        int cantidad = rs.getInt("cantidad");
        String modificaciones = tieneColumna(rs, "modificaciones") ? rs.getString("modificaciones") : null;
        BigDecimal costoExtra = tieneColumna(rs, "costo_extra") ? rs.getBigDecimal("costo_extra") : BigDecimal.ZERO;
        if (costoExtra == null) {
            costoExtra = BigDecimal.ZERO;
        }

        if (modificaciones != null && !modificaciones.isBlank()) {
            ItemPedido base = new DetallePedidoBase(producto, Math.max(cantidad, 1));
            ItemPedido decorado = new ExtraPersonalizadoDecorator(base, modificaciones, costoExtra);
            return new DetallePedido(decorado);
        }
        return new DetallePedido(producto, cantidad);
    }

    public static BigDecimal extraerCostoExtra(DetallePedido d) {
        if (d == null || d.getProducto() == null || d.getProducto().getPrecio() == null) {
            return BigDecimal.ZERO;
        }
        BigDecimal diff = d.getPrecioUnitario().subtract(d.getProducto().getPrecio());
        return diff.max(BigDecimal.ZERO);
    }

    public static String extraerModificaciones(DetallePedido d) {
        if (d == null || !d.tieneExtras() || d.getProducto() == null) {
            return null;
        }
        String desc = d.getDescripcion();
        String nombreBase = d.getProducto().getNombre();
        if (desc != null && nombreBase != null && desc.startsWith(nombreBase)) {
            String resto = desc.substring(nombreBase.length()).replaceFirst("^[\\s+]+", "").trim();
            return resto.isEmpty() ? null : resto;
        }
        return desc;
    }

    public static EstadoPedido crearEstado(String estado) {
        if (estado == null) {
            return new PedidoPendiente();
        }
        String clave = Normalizer.normalize(estado, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();
        switch (clave) {
            case "en preparacion":
            case "en_preparacion":
            case "preparacion":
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

    public static CanalVenta crearCanal(String canal) {
        if (canal == null) {
            return new Local();
        }
        String valor = canal.trim();
        if (valor.equalsIgnoreCase("delivery")) {
            return new Delivery();
        }
        if (valor.equalsIgnoreCase("para llevar") || valor.equalsIgnoreCase("para_llevar")) {
            return new ParaLlevar();
        }
        if (valor.equalsIgnoreCase("local") || valor.equalsIgnoreCase("salón") || valor.equalsIgnoreCase("salon")) {
            return new Local();
        }
        return () -> valor;
    }

    public static Descuento crearDescuento(String descuento) {
        if (descuento == null) {
            return new SinDescuento();
        }
        switch (descuento) {
            case "Primera compra":
                return new PrimeraCompra();
            case "Cupon":
                return new Cupon();
            case "Estudiante":
                return new Estudiante();
            default:
                return new SinDescuento();
        }
    }

    public static MetodoPago crearMetodoPago(String metodoPago) {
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
