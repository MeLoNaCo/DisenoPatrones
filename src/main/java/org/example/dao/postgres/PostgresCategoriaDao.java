package org.example.dao.postgres;

import org.example.entity.Categoria;
import org.example.repository.ConexionDB;
import org.example.repository.ICategoriaDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PostgresCategoriaDao implements ICategoriaDao {

    @Override
    public void create(Categoria o) throws Exception {
        String sql = "INSERT INTO categoria (nombre, activa) VALUES (?, ?)";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setBoolean(2, o.isActiva());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Categoria o) throws Exception {
        String sql = "UPDATE categoria SET nombre = ?, activa = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setBoolean(2, o.isActiva());
            ps.setLong(3, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Categoria o) throws Exception {
        String sql = "UPDATE categoria SET activa = FALSE WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Categoria find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        String sql = "SELECT id, nombre, activa FROM categoria WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Categoria(rs.getLong("id"), rs.getString("nombre"), rs.getBoolean("activa"));
                }
            }
        }
        return null;
    }

    @Override
    public List<Categoria> readAll() throws Exception {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, activa FROM categoria ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(rs.getLong("id"), rs.getString("nombre"), rs.getBoolean("activa")));
            }
        }
        return lista;
    }

    @Override
    public void Procesar(Categoria o) throws Exception {
        update(o);
    }
}
