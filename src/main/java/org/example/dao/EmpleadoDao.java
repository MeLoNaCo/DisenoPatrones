package org.example.dao;

import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.empleadoFactoryMethod.EmpleadoFactory;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EmpleadoDao implements ICrudDao<Empleado> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Empleado o) throws Exception {
        sql = "{call sp_empleado_insertar(?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, o.getNombre());
            cs.setString(2, o.getTelefono());
            cs.setLong(3, o.getCargo().getId());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void update(Empleado o) throws Exception {
        sql = "{call sp_empleado_actualizar(?, ?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setString(3, o.getTelefono());
            cs.setLong(4, o.getCargo().getId());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Empleado o) throws Exception {
        sql = "{call sp_empleado_eliminar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public Empleado find(Object o) throws Exception {
        Empleado empleado = null;
        int id = (Integer) o;
        sql = "{call sp_empleado_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                empleado = EmpleadoFactory.crearEmpleado(rs.getInt("id"), rs.getString("nombre"),
                        rs.getString("telefono"),
                        new Cargo(rs.getLong("idcargo"), rs.getString("cargo"), rs.getDouble("salario_base")));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return empleado;
    }

    @Override
    public List<Empleado> readAll() throws Exception {
        List<Empleado> lista = new ArrayList<>();
        sql = "{call sp_empleado_listar()}";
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

    private List<Empleado> cargaLista(ResultSet rs) throws SQLException {
        List<Empleado> lista = new ArrayList<>();
        while (rs.next()) {
            Cargo cargo = new Cargo(rs.getLong("idcargo"), rs.getString("cargo"), rs.getDouble("salario_base"));
            lista.add(EmpleadoFactory.crearEmpleado(rs.getInt("id"), rs.getString("nombre"),
                    rs.getString("telefono"), cargo));
        }
        return lista;
    }
}
