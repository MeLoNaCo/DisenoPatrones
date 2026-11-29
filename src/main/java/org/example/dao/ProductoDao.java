package org.example.dao;

import org.example.ComboBuilder.Combo;
import org.example.ComboBuilder.ComboBuilder;
import org.example.ComboBuilder.ComboDetalle;
import org.example.Repository.ConexionDB;
import org.example.Repository.ICrudDao;
import org.example.entity.Categoria;
import org.example.entity.Producto;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class ProductoDao implements ICrudDao<Producto> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Producto o) throws Exception {
        long idProducto = 0;
        sql = "{call sp_producto_insertar(?, ?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            cs = cn.prepareCall(sql);
            cs.setString(1, o.getNombre());
            cs.setLong(2, o.getCategoria().getId());
            cs.setBigDecimal(3, o.getPrecio());
            cs.setInt(4, o instanceof Combo ? 1 : 0);
            cs.registerOutParameter(5, Types.BIGINT);
            cs.execute();
            idProducto = cs.getLong(5);
            cs.close();
            if (o instanceof Combo) {
                for (ComboDetalle d : ((Combo) o).getItems()) {
                    insertarItem(idProducto, d);
                }
            }
            cn.commit();
            o.setId(idProducto);
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(true);
            cn.close();
        }
    }

    @Override
    public void update(Producto o) throws Exception {
        sql = "{call sp_producto_actualizar(?, ?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setLong(3, o.getCategoria().getId());
            cs.setBigDecimal(4, o.getPrecio());
            cs.setInt(5, o instanceof Combo ? 1 : 0);
            cs.execute();
            cs.close();
            if (o instanceof Combo) {
                for (ComboDetalle d : ((Combo) o).getItems()) {
                    insertarItem(o.getId(), d);
                }
            }
            cn.commit();
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(true);
            cn.close();
        }
    }

    @Override
    public void delete(Producto o) throws Exception {
        sql = "{call sp_producto_eliminar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cn.setAutoCommit(false);
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.execute();
            cs.close();
            cn.commit();
        } catch (SQLException e) {
            cn.rollback();
            throw e;
        } finally {
            cn.setAutoCommit(true);
            cn.close();
        }
    }

    @Override
    public Producto find(Object o) throws Exception {
        Producto producto = null;
        Long id = (Long) o;
        sql = "{call sp_producto_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                producto = armarProducto(rs.getLong("id"), rs.getString("nombre"),
                        new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                        rs.getBigDecimal("precio"), rs.getInt("es_combo"));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return producto;
    }

    @Override
    public List<Producto> readAll() throws Exception {
        List<Producto> lista = new ArrayList<>();
        sql = "{call sp_producto_listar()}";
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

    private List<Producto> cargaLista(ResultSet rs) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(armarProducto(rs.getLong("id"), rs.getString("nombre"),
                    new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                    rs.getBigDecimal("precio"), rs.getInt("es_combo")));
        }
        return lista;
    }

    private Producto armarProducto(Long id, String nombre, Categoria categoria, BigDecimal precio, int esCombo)
            throws SQLException {
        if (esCombo == 1) {
            return armarCombo(id, nombre, categoria, precio);
        }
        return new Producto(id, nombre, categoria, precio);
    }

    private Combo armarCombo(Long id, String nombre, Categoria categoria, BigDecimal precio) throws SQLException {
        ComboBuilder builder = new ComboBuilder().id(id).nombre(nombre).categoria(categoria).precio(precio);
        CallableStatement csDetalle = cn.prepareCall("{call sp_combo_detalle_listar(?)}");
        csDetalle.setLong(1, id);
        ResultSet rsDetalle = csDetalle.executeQuery();
        while (rsDetalle.next()) {
            Producto producto = new Producto(rsDetalle.getLong("id"), rsDetalle.getString("nombre"),
                    new Categoria(rsDetalle.getLong("idcategoria"), rsDetalle.getString("categoria"), rsDetalle.getBoolean("activa")),
                    rsDetalle.getBigDecimal("precio"));
            int cantidad = rsDetalle.getInt("cantidad");
            switch (producto.getCategoria().getNombre().trim().toLowerCase()) {
                case "entrada":
                    builder.agregarEntrada(producto, cantidad);
                    break;
                case "acompañamiento":
                    builder.agregarAcompanamiento(producto, cantidad);
                    break;
                case "bebida":
                    builder.agregarBebida(producto, cantidad);
                    break;
                case "postre":
                    builder.agregarPostre(producto, cantidad);
                    break;
                default:
                    builder.agregarPrincipal(producto, cantidad);
            }
        }
        rsDetalle.close();
        csDetalle.close();
        return builder.build();
    }

    private void insertarItem(long idCombo, ComboDetalle d) throws SQLException {
        cs = cn.prepareCall("{call sp_combo_detalle_insertar(?, ?, ?)}");
        cs.setLong(1, idCombo);
        cs.setLong(2, d.getProducto().getId());
        cs.setInt(3, d.getCantidad());
        cs.execute();
        cs.close();
    }
}
