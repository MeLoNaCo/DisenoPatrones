package org.example.dao;

import org.example.empleadoFactoryMethod.Cargo;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CargoDao implements ICrudDao<Cargo> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Cargo o) throws Exception {
        sql = "{call sp_cargo_insertar(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, o.getNombre());
            cs.setDouble(2, o.getSalarioBase());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void update(Cargo o) throws Exception {
        sql = "{call sp_cargo_actualizar(?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setDouble(3, o.getSalarioBase());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Cargo o) throws Exception {
        sql = "{call sp_cargo_eliminar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public Cargo find(Object o) throws Exception {
        Cargo cargo = null;
        Long id = (Long) o;
        sql = "{call sp_cargo_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                cargo = new Cargo(rs.getLong("id"), rs.getString("nombre"), rs.getDouble("salario_base"));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return cargo;
    }

    @Override
    public List<Cargo> readAll() throws Exception {
        List<Cargo> lista = new ArrayList<>();
        sql = "{call sp_cargo_listar()}";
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

    private List<Cargo> cargaLista(ResultSet rs) throws SQLException {
        List<Cargo> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(new Cargo(rs.getLong("id"), rs.getString("nombre"), rs.getDouble("salario_base")));
        }
        return lista;
    }
}
