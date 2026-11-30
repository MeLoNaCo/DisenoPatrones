package org.example.dao;

import org.example.entity.Sucursal;
import org.example.repository.ConexionDB;
import org.example.repository.ISucursalDao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Sucursal para MySQL (usa Stored Procedures y fallback SQL directo).
 */
public class SucursalDao implements ISucursalDao {

    @Override
    public void create(Sucursal o) throws Exception {
        try (Connection cn = ConexionDB.getConnection();
             CallableStatement cs = cn.prepareCall("{call sp_sucursal_insertar(?, ?, ?, ?, ?)}")) {
            cs.setString(1, o.getNombre());
            cs.setString(2, o.getCiudad());
            cs.setString(3, o.getDireccion());
            cs.setString(4, o.getTerminal());
            cs.setInt(5, o.isActiva() ? 1 : 0);
            cs.execute();
        }
    }

    @Override
    public void update(Sucursal o) throws Exception {
        try (Connection cn = ConexionDB.getConnection();
             CallableStatement cs = cn.prepareCall("{call sp_sucursal_actualizar(?, ?, ?, ?, ?, ?)}")) {
            cs.setLong(1, o.getId());
            cs.setString(2, o.getNombre());
            cs.setString(3, o.getCiudad());
            cs.setString(4, o.getDireccion());
            cs.setString(5, o.getTerminal());
            cs.setInt(6, o.isActiva() ? 1 : 0);
            cs.execute();
        }
    }

    @Override
    public void delete(Sucursal o) throws Exception {
        try (Connection cn = ConexionDB.getConnection();
             CallableStatement cs = cn.prepareCall("{call sp_sucursal_eliminar(?)}")) {
            cs.setLong(1, o.getId());
            cs.execute();
        }
    }

    @Override
    public Sucursal find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        try (Connection cn = ConexionDB.getConnection();
             CallableStatement cs = cn.prepareCall("{call sp_sucursal_buscar(?)}")) {
            cs.setLong(1, id);
            try (ResultSet rs = cs.executeQuery()) {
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
        try (Connection cn = ConexionDB.getConnection()) {
            try (CallableStatement cs = cn.prepareCall("{call sp_sucursal_listar()}");
                 ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            } catch (SQLException fallbackEx) {
                try (PreparedStatement ps = cn.prepareStatement(
                        "SELECT id, nombre, ciudad, direccion, terminal, activa FROM sucursal ORDER BY id");
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(mapear(rs));
                    }
                }
            }
        }
        return lista;
    }

    @Override
    public List<Sucursal> readAllActivas() throws Exception {
        List<Sucursal> activas = new ArrayList<>();
        for (Sucursal s : readAll()) {
            if (s.isActiva()) {
                activas.add(s);
            }
        }
        return activas;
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
