package org.example.dao;

import org.example.Repository.ConexionDB;
import org.example.Repository.ICrudDao;
import org.example.Repository.IProceso;
import org.example.entity.Categoria;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDao implements ICrudDao<Categoria>, IProceso<Categoria> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Categoria o) throws Exception {
        sql = "{call sp_categoria_insertar(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setString(1, o.getNombre());
            cs.setBoolean(2, o.isActiva());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void update(Categoria o) throws Exception {
        sql = "{call sp_categoria_actualizar(?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setBoolean(3, o.isActiva());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Categoria o) throws Exception {
        sql = "{call sp_categoria_eliminar(?)}";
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
    public Categoria find(Object o) throws Exception {
        Categoria categoria = null;
        Long id = (Long) o;
        sql = "{call sp_categoria_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                categoria = new Categoria(rs.getLong("id"), rs.getString("nombre"), rs.getBoolean("activa"));
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        return categoria;
    }

    @Override
    public List<Categoria> readAll() throws Exception {
        List<Categoria> lista = new ArrayList<>();
        sql = "{call sp_categoria_listar()}";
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

    @Override
    public void Procesar(Categoria o) throws Exception {
        update(o);
    }

    private List<Categoria> cargaLista(ResultSet rs) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        while (rs.next()) {
            lista.add(new Categoria(rs.getLong("id"), rs.getString("nombre"), rs.getBoolean("activa")));
        }
        return lista;
    }
}