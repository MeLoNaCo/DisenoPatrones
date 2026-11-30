package org.example.dao.postgres;

import org.example.entity.Cliente;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PostgresClienteDao implements ICrudDao<Cliente> {

    @Override
    public void create(Cliente o) throws Exception {
        String sql = "INSERT INTO cliente (nombre, telefono) VALUES (?, ?) RETURNING id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTelefono());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    o.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Cliente o) throws Exception {
        String sql = "UPDATE cliente SET nombre = ?, telefono = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTelefono());
            ps.setInt(3, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Cliente o) throws Exception {
        String sql = "DELETE FROM cliente WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Cliente find(Object o) throws Exception {
        int id = o instanceof Number ? ((Number) o).intValue() : Integer.parseInt(String.valueOf(o));
        String sql = "SELECT id, nombre, telefono FROM cliente WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cliente(rs.getString("nombre"), rs.getInt("id"), rs.getString("telefono"));
                }
            }
        }
        return null;
    }

    @Override
    public List<Cliente> readAll() throws Exception {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, telefono FROM cliente ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(rs.getString("nombre"), rs.getInt("id"), rs.getString("telefono")));
            }
        }
        return lista;
    }
}
