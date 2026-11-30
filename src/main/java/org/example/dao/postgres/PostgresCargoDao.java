package org.example.dao.postgres;

import org.example.empleadoFactoryMethod.Cargo;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PostgresCargoDao implements ICrudDao<Cargo> {

    @Override
    public void create(Cargo o) throws Exception {
        String sql = "INSERT INTO cargo (nombre, salario_base) VALUES (?, ?)";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setDouble(2, o.getSalarioBase());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Cargo o) throws Exception {
        String sql = "UPDATE cargo SET nombre = ?, salario_base = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setDouble(2, o.getSalarioBase());
            ps.setLong(3, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Cargo o) throws Exception {
        String sql = "DELETE FROM cargo WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Cargo find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        String sql = "SELECT id, nombre, salario_base FROM cargo WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Cargo(rs.getLong("id"), rs.getString("nombre"), rs.getDouble("salario_base"));
                }
            }
        }
        return null;
    }

    @Override
    public List<Cargo> readAll() throws Exception {
        List<Cargo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, salario_base FROM cargo ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cargo(rs.getLong("id"), rs.getString("nombre"), rs.getDouble("salario_base")));
            }
        }
        return lista;
    }
}
