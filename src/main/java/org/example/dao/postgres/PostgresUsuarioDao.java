package org.example.dao.postgres;

import org.example.entity.Usuario;
import org.example.repository.ConexionDB;
import org.example.repository.IUsuarioDao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Usuario para PostgreSQL en la nube (Supabase).
 */
public class PostgresUsuarioDao implements IUsuarioDao {

    @Override
    public Usuario buscarPorUsername(String username) throws Exception {
        String sql = "SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo "
                + "FROM usuario WHERE LOWER(TRIM(username)) = LOWER(TRIM(?))";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return IUsuarioDao.mapearResultSet(rs);
                }
            }
        }
        return null;
    }

    @Override
    public List<Usuario> listarTodos() throws Exception {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT id, username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo "
                + "FROM usuario ORDER BY id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(IUsuarioDao.mapearResultSet(rs));
            }
        }
        return lista;
    }

    @Override
    public void crear(Usuario usuario) throws Exception {
        String sql = "INSERT INTO usuario (username, password_hash, nombre_mostrar, rol, idsucursal, idempleado, activo) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, usuario.getUsername().trim().toLowerCase());
            ps.setString(2, usuario.getPasswordHash());
            ps.setString(3, usuario.getNombreMostrar().trim());
            ps.setString(4, usuario.getRol().name());
            if (usuario.getIdSucursal() != null) {
                ps.setLong(5, usuario.getIdSucursal());
            } else {
                ps.setNull(5, Types.BIGINT);
            }
            if (usuario.getIdEmpleado() != null) {
                ps.setInt(6, usuario.getIdEmpleado());
            } else {
                ps.setNull(6, Types.INTEGER);
            }
            ps.setBoolean(7, usuario.isActivo());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    usuario.setId(rs.getLong(1));
                }
            }
        }
    }

    @Override
    public void actualizarEstado(long idUsuario, boolean activo) throws Exception {
        String sql = "UPDATE usuario SET activo = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setBoolean(1, activo);
            ps.setLong(2, idUsuario);
            ps.executeUpdate();
        }
    }
}
