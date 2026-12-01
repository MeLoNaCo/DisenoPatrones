package org.example.repository;

import org.example.entity.RolSistema;
import org.example.entity.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * Contrato DAO para usuarios y credenciales del sistema POS.
 */
public interface IUsuarioDao {
    Usuario buscarPorUsername(String username) throws Exception;

    List<Usuario> listarTodos() throws Exception;

    void crear(Usuario usuario) throws Exception;

    void actualizarEstado(long idUsuario, boolean activo) throws Exception;

    static Usuario mapearResultSet(ResultSet rs) throws SQLException {
        long sucVal = rs.getLong("idsucursal");
        Long idSucursal = rs.wasNull() ? null : sucVal;

        int empVal = rs.getInt("idempleado");
        Integer idEmpleado = rs.wasNull() ? null : empVal;

        return new Usuario(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nombre_mostrar"),
                RolSistema.fromString(rs.getString("rol")),
                idSucursal,
                idEmpleado,
                rs.getBoolean("activo")
        );
    }
}
