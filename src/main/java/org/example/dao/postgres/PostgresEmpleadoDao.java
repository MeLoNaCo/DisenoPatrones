package org.example.dao.postgres;

import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.empleadoFactoryMethod.EmpleadoFactory;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;
import org.example.repository.SesionSucursal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class PostgresEmpleadoDao implements ICrudDao<Empleado> {

    @Override
    public void create(Empleado o) throws Exception {
        String sql = "INSERT INTO empleado (idsucursal, nombre, telefono, idcargo) VALUES (?, ?, ?, ?) RETURNING id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, SesionSucursal.getInstancia().getIdSucursalActiva());
            ps.setString(2, o.getNombre());
            ps.setString(3, o.getTelefono());
            ps.setLong(4, o.getCargo().getId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    o.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void update(Empleado o) throws Exception {
        String sql = "UPDATE empleado SET nombre = ?, telefono = ?, idcargo = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, o.getNombre());
            ps.setString(2, o.getTelefono());
            ps.setLong(3, o.getCargo().getId());
            ps.setInt(4, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(Empleado o) throws Exception {
        String sql = "DELETE FROM empleado WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public Empleado find(Object o) throws Exception {
        int id = o instanceof Number ? ((Number) o).intValue() : Integer.parseInt(String.valueOf(o));
        String sql = "SELECT e.id, e.nombre, e.telefono, c.id AS idcargo, c.nombre AS cargo, c.salario_base " +
                "FROM empleado e INNER JOIN cargo c ON e.idcargo = c.id WHERE e.id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cargo cargo = new Cargo(rs.getLong("idcargo"), rs.getString("cargo"), rs.getDouble("salario_base"));
                    return EmpleadoFactory.crearEmpleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono"), cargo);
                }
            }
        }
        return null;
    }

    @Override
    public List<Empleado> readAll() throws Exception {
        List<Empleado> lista = new ArrayList<>();
        String sql = "SELECT e.id, e.nombre, e.telefono, c.id AS idcargo, c.nombre AS cargo, c.salario_base " +
                "FROM empleado e INNER JOIN cargo c ON e.idcargo = c.id ORDER BY e.id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cargo cargo = new Cargo(rs.getLong("idcargo"), rs.getString("cargo"), rs.getDouble("salario_base"));
                lista.add(EmpleadoFactory.crearEmpleado(rs.getInt("id"), rs.getString("nombre"), rs.getString("telefono"), cargo));
            }
        }
        return lista;
    }
}
