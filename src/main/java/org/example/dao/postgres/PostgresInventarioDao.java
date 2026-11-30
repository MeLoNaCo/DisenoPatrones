package org.example.dao.postgres;

import org.example.entity.ItemInventario;
import org.example.repository.ConexionDB;
import org.example.repository.IInventarioDao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresInventarioDao implements IInventarioDao {

    @Override
    public List<ItemInventario> listarPorSucursal(long idSucursal) {
        List<ItemInventario> lista = new ArrayList<>();
        String sql = "SELECT i.id, i.idsucursal, i.idproducto, p.nombre, COALESCE(c.nombre, 'General') AS categoria, "
                   + "       i.stock_actual, i.stock_minimo, i.disponible, p.precio "
                   + "FROM inventario i "
                   + "JOIN producto p ON i.idproducto = p.id "
                   + "LEFT JOIN categoria c ON p.idcategoria = c.id "
                   + "WHERE i.idsucursal = ? "
                   + "ORDER BY p.nombre ASC";

        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idSucursal);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ItemInventario item = new ItemInventario(
                            rs.getLong("id"),
                            rs.getLong("idsucursal"),
                            rs.getLong("idproducto"),
                            rs.getString("nombre"),
                            rs.getString("categoria"),
                            rs.getInt("stock_actual"),
                            rs.getInt("stock_minimo"),
                            rs.getBoolean("disponible"),
                            rs.getBigDecimal("precio")
                    );
                    lista.add(item);
                }
            }
        } catch (Exception ex) {
            System.err.println("Error al listar inventario PostgreSQL: " + ex.getMessage());
        }
        return lista;
    }

    @Override
    public boolean ajustarStock(long idSucursal, long idProducto, int nuevoStock) {
        String sql = "UPDATE inventario SET stock_actual = ?, disponible = (? > 0) WHERE idsucursal = ? AND idproducto = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(0, nuevoStock));
            ps.setInt(2, nuevoStock);
            ps.setLong(3, idSucursal);
            ps.setLong(4, idProducto);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            System.err.println("Error al ajustar stock PostgreSQL: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean descontarStock(long idSucursal, long idProducto, int cantidad) {
        String sql = "UPDATE inventario SET stock_actual = GREATEST(0, stock_actual - ?), "
                   + "       disponible = (stock_actual - ? > 0) "
                   + "WHERE idsucursal = ? AND idproducto = ? AND stock_actual >= ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, cantidad);
            ps.setLong(3, idSucursal);
            ps.setLong(4, idProducto);
            ps.setInt(5, cantidad);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            System.err.println("Error al descontar stock PostgreSQL: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public boolean agregarStock(long idSucursal, long idProducto, int cantidad) {
        String sql = "UPDATE inventario SET stock_actual = stock_actual + ?, disponible = TRUE WHERE idsucursal = ? AND idproducto = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, Math.max(0, cantidad));
            ps.setLong(2, idSucursal);
            ps.setLong(3, idProducto);
            return ps.executeUpdate() > 0;
        } catch (Exception ex) {
            System.err.println("Error al agregar stock PostgreSQL: " + ex.getMessage());
            return false;
        }
    }

    @Override
    public int obtenerStock(long idSucursal, long idProducto) {
        String sql = "SELECT stock_actual FROM inventario WHERE idsucursal = ? AND idproducto = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, idSucursal);
            ps.setLong(2, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception ex) {
            System.err.println("Error al obtener stock PostgreSQL: " + ex.getMessage());
        }
        return 30; // fallback por defecto si no está registrado
    }
}
