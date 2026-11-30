package org.example.dao.postgres;

import org.example.comboBuilder.Combo;
import org.example.comboBuilder.ComboBuilder;
import org.example.comboBuilder.ComboDetalle;
import org.example.entity.Categoria;
import org.example.entity.Producto;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresProductoDao implements ICrudDao<Producto> {

    @Override
    public void create(Producto o) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                long idProducto;
                String sql = "INSERT INTO producto (nombre, idcategoria, precio, es_combo) VALUES (?, ?, ?, ?) RETURNING id";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, o.getNombre());
                    ps.setLong(2, o.getCategoria().getId());
                    ps.setBigDecimal(3, o.getPrecio());
                    ps.setInt(4, o instanceof Combo ? 1 : 0);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        idProducto = rs.getLong(1);
                    }
                }
                if (o instanceof Combo) {
                    for (ComboDetalle d : ((Combo) o).getItems()) {
                        insertarDetalleCombo(cn, idProducto, d);
                    }
                }
                cn.commit();
                o.setId(idProducto);
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void update(Producto o) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = cn.prepareStatement(
                        "UPDATE producto SET nombre = ?, idcategoria = ?, precio = ?, es_combo = ? WHERE id = ?")) {
                    ps.setString(1, o.getNombre());
                    ps.setLong(2, o.getCategoria().getId());
                    ps.setBigDecimal(3, o.getPrecio());
                    ps.setInt(4, o instanceof Combo ? 1 : 0);
                    ps.setLong(5, o.getId());
                    ps.executeUpdate();
                }
                try (PreparedStatement psDel = cn.prepareStatement("DELETE FROM combo_detalle WHERE idcombo = ?")) {
                    psDel.setLong(1, o.getId());
                    psDel.executeUpdate();
                }
                if (o instanceof Combo) {
                    for (ComboDetalle d : ((Combo) o).getItems()) {
                        insertarDetalleCombo(cn, o.getId(), d);
                    }
                }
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
    public void delete(Producto o) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                try (PreparedStatement psDelCombo = cn.prepareStatement("DELETE FROM combo_detalle WHERE idcombo = ?")) {
                    psDelCombo.setLong(1, o.getId());
                    psDelCombo.executeUpdate();
                }
                try (PreparedStatement psDelProd = cn.prepareStatement("DELETE FROM producto WHERE id = ?")) {
                    psDelProd.setLong(1, o.getId());
                    psDelProd.executeUpdate();
                }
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
    public Producto find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        String sql = "SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, p.es_combo " +
                "FROM producto p INNER JOIN categoria c ON p.idcategoria = c.id WHERE p.id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return armarProducto(
                            cn,
                            rs.getLong("id"),
                            rs.getString("nombre"),
                            new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                            rs.getBigDecimal("precio"),
                            rs.getInt("es_combo")
                    );
                }
            }
        }
        return null;
    }

    @Override
    public List<Producto> readAll() throws Exception {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, p.es_combo " +
                "FROM producto p INNER JOIN categoria c ON p.idcategoria = c.id ORDER BY p.id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(armarProducto(
                        cn,
                        rs.getLong("id"),
                        rs.getString("nombre"),
                        new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                        rs.getBigDecimal("precio"),
                        rs.getInt("es_combo")
                ));
            }
        }
        return lista;
    }

    private Producto armarProducto(Connection cn, Long id, String nombre, Categoria categoria, BigDecimal precio, int esCombo)
            throws SQLException {
        if (esCombo == 1) {
            return armarCombo(cn, id, nombre, categoria, precio);
        }
        return new Producto(id, nombre, categoria, precio);
    }

    private Combo armarCombo(Connection cn, Long id, String nombre, Categoria categoria, BigDecimal precio) throws SQLException {
        ComboBuilder builder = new ComboBuilder().id(id).nombre(nombre).categoria(categoria).precio(precio);
        String sql = "SELECT p.id, p.nombre, p.precio, c.id AS idcategoria, c.nombre AS categoria, c.activa, d.cantidad " +
                "FROM combo_detalle d " +
                "INNER JOIN producto p ON d.idproducto = p.id " +
                "INNER JOIN categoria c ON p.idcategoria = c.id " +
                "WHERE d.idcombo = ? ORDER BY p.id";
        try (PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Producto prod = new Producto(
                            rs.getLong("id"),
                            rs.getString("nombre"),
                            new Categoria(rs.getLong("idcategoria"), rs.getString("categoria"), rs.getBoolean("activa")),
                            rs.getBigDecimal("precio")
                    );
                    int cant = rs.getInt("cantidad");
                    switch (prod.getCategoria().getNombre().trim().toLowerCase()) {
                        case "entrada":
                            builder.agregarEntrada(prod, cant);
                            break;
                        case "acompañamiento":
                            builder.agregarAcompanamiento(prod, cant);
                            break;
                        case "bebida":
                            builder.agregarBebida(prod, cant);
                            break;
                        case "postre":
                            builder.agregarPostre(prod, cant);
                            break;
                        default:
                            builder.agregarPrincipal(prod, cant);
                            break;
                    }
                }
            }
        }
        return builder.build();
    }

    private void insertarDetalleCombo(Connection cn, long idCombo, ComboDetalle d) throws SQLException {
        try (PreparedStatement ps = cn.prepareStatement(
                "INSERT INTO combo_detalle (idcombo, idproducto, cantidad) VALUES (?, ?, ?)")) {
            ps.setLong(1, idCombo);
            ps.setLong(2, d.getProducto().getId());
            ps.setInt(3, d.getCantidad());
            ps.executeUpdate();
        }
    }
}
