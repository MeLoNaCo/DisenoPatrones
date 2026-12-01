package org.example.dao;

import org.example.entity.Usuario;
import org.example.repository.ConexionDB;
import org.example.repository.IUsuarioDao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Usuario para MySQL Local (XAMPP) usando Stored Procedures con fallback SQL directo.
 */
public class UsuarioDao implements IUsuarioDao {

    @Override
    public Usuario buscarPorUsername(String username) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            try (CallableStatement cs = cn.prepareCall("{call sp_usuario_buscar_por_username(?)}")) {
                cs.setString(1, username);
                try (ResultSet rs = cs.executeQuery()) {
                    if (rs.next()) {
                        return IUsuarioDao.mapearResultSet(rs);
                    }
                    return null;
                }
            } catch (SQLException fallbackEx) {
                String sql = "SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo "
                        + "FROM usuario WHERE LOWER(TRIM(username)) = LOWER(TRIM(?))";
                try (PreparedStatement ps = cn.prepareStatement(sql)) {
                    ps.setString(1, username);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            return IUsuarioDao.mapearResultSet(rs);
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override
    public List<Usuario> listarTodos() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        try (Connection cn = ConexionDB.getConnection()) {
            try (CallableStatement cs = cn.prepareCall("{call sp_usuario_listar()}");
                 ResultSet rs = cs.executeQuery()) {
                while (rs.next()) {
                    lista.add(IUsuarioDao.mapearResultSet(rs));
                }
            } catch (SQLException fallbackEx) {
                String sql = "SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo "
                        + "FROM usuario ORDER BY id";
                try (PreparedStatement ps = cn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        lista.add(IUsuarioDao.mapearResultSet(rs));
                    }
                }
            }
        }
        return lista;
    }

    @Override
    public void crear(Usuario usuario) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            try (CallableStatement cs = cn.prepareCall("{call sp_usuario_insertar(?, ?, ?, ?, ?, ?, ?)}")) {
                cs.setString(1, usuario.getUsername().trim().toLowerCase());
                cs.setString(2, usuario.getPasswordHash());
                cs.setString(3, usuario.getNombreMostrar().trim());
                cs.setString(4, usuario.getRol().name());
                setNullableLong(cs, 5, usuario.getIdSucursal());
                setNullableInt(cs, 6, usuario.getIdEmpleado());
                cs.setInt(7, usuario.isActivo() ? 1 : 0);
                cs.execute();
            } catch (SQLException fallbackEx) {
                String sql = "INSERT INTO usuario (username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
                try (PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, usuario.getUsername().trim().toLowerCase());
                    ps.setString(2, usuario.getPasswordHash());
                    ps.setString(3, usuario.getNombreMostrar().trim());
                    ps.setString(4, usuario.getRol().name());
                    setNullableLong(ps, 5, usuario.getIdSucursal());
                    setNullableInt(ps, 6, usuario.getIdEmpleado());
                    ps.setInt(7, usuario.isActivo() ? 1 : 0);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            usuario.setId(keys.getLong(1));
                        }
                    }
                }
            }
        }
    }

    @Override
    public void actualizarEstado(long idUsuario, boolean activo) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            try (CallableStatement cs = cn.prepareCall("{call sp_usuario_actualizar_estado(?, ?)}")) {
                cs.setLong(1, idUsuario);
                cs.setInt(2, activo ? 1 : 0);
                cs.execute();
            } catch (SQLException fallbackEx) {
                try (PreparedStatement ps = cn.prepareStatement("UPDATE usuario SET activo = ? WHERE id = ?")) {
                    ps.setInt(1, activo ? 1 : 0);
                    ps.setLong(2, idUsuario);
                    ps.executeUpdate();
                }
            }
        }
    }

    private void setNullableLong(PreparedStatement ps, int index, Long value) throws SQLException {
        if (value != null) {
            ps.setLong(index, value);
        } else {
            ps.setNull(index, Types.BIGINT);
        }
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value != null) {
            ps.setInt(index, value);
        } else {
            ps.setNull(index, Types.INTEGER);
        }
    }
}
