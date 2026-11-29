package org.example.dao;

import org.example.Repository.ConexionDB;
import org.example.Repository.ICrudDao;
import org.example.entity.Cliente;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDao implements ICrudDao<Cliente> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Cliente o) throws Exception {
        sql = "{call sp_cliente_insertar(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, o.getNombre());
            cs.setString(2, o.getTelefono());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void update(Cliente o) throws Exception {
        sql = "{call sp_cliente_actualizar(?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setString(3, o.getTelefono());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Cliente o) throws Exception {
        sql = "{call sp_cliente_eliminar(?)}";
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
    public Cliente find(Object o) throws Exception {
        Cliente cliente = null;
        int id = (Integer) o;
        sql = "{call sp_cliente_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                cliente = new Cliente(rs.getString("nombre"), rs.getInt("id"), rs.getString("telefono"));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return cliente;
    }

    @Override
    public List<Cliente> readAll() throws Exception {
        List<Cliente> lista = new ArrayList<>();
        sql = "{call sp_cliente_listar()}";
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

    private List<Cliente> cargaLista(ResultSet rs) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(new Cliente(rs.getString("nombre"), rs.getInt("id"), rs.getString("telefono")));
        }
        return lista;
    }
}
