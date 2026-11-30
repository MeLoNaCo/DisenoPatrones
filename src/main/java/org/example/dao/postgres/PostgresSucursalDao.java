package org.example.dao.postgres;

import org.example.entity.Sucursal;
import org.example.repository.ConexionDB;
import org.example.repository.ISucursalDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PostgresSucursalDao implements ISucursalDao {

    @Override
    public void create(Sucursal o) throws Exception {
        String sql = "INSERT INTO sucursal (nombre, ciudad, direccion, terminal, activa) VALUES (?, ?, ?, ?, ?) RETURNING id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getCiudad());
            ps.setString(3, o.getDireccion());
            ps.setString(4, o.getTerminal());
            ps.setBoolean(5, o.isActiva());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    o.setId(rs.getLong(1));
                }
            }
        }
    }

    @Override
    public void update(Sucursal o) throws Exception {
        String sql = "UPDATE sucursal SET nombre = ?, ciudad = ?, direccion = ?, terminal = ?, activa = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getCiudad());
            ps.setString(3, o.getDireccion());
            ps.setString(4, o.getTerminal());
            ps.setBoolean(5, o.isActiva());
            ps.setLong(6, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Sucursal o) throws Exception {
        String sql = "UPDATE sucursal SET activa = FALSE WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Sucursal find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        String sql = "SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Sucursal> readAll() throws Exception {
        List<Sucursal> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    @Override
    public List<Sucursal> readAllActivas() throws Exception {
        List<Sucursal> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal WHERE activa = TRUE ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Sucursal mapear(ResultSet rs) throws SQLException {
        return new Sucursal(
                rs.getLong("id"),
                rs.getString("nombre"),
                rs.getString("ciudad"),
                rs.getString("direccion"),
                rs.getString("terminal"),
                rs.getBoolean("activa")
        );
    }
}
