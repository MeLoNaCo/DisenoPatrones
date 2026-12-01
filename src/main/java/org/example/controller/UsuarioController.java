package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.RolSistema;
import org.example.entity.Usuario;
import org.example.repository.PasswordHasher;

import java.util.List;

/**
 * Controlador de usuarios y autenticación desacoplado mediante Abstract Factory (DaoFactory).
 */
public class UsuarioController {

    public Usuario autenticar(String username, String rawPassword) throws Exception {
        if (username == null || username.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return null;
        }
        Usuario usuario = DaoFactory.getActiva().crearUsuarioDao().buscarPorUsername(username.trim());
        if (usuario == null || !usuario.isActivo()) {
            return null;
        }
        if (!PasswordHasher.verify(rawPassword, usuario.getPasswordHash())) {
            return null;
        }
        return usuario;
    }

    public List<Usuario> listarUsuarios() throws Exception {
        return DaoFactory.getActiva().crearUsuarioDao().listarTodos();
    }

    public void crearUsuario(String username, String rawPassword, String nombreMostrar,
                             RolSistema rol, Long idSucursal, Integer idEmpleado) throws Exception {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (rawPassword == null || rawPassword.length() < 4) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 4 caracteres.");
        }
        if (nombreMostrar == null || nombreMostrar.isBlank()) {
            throw new IllegalArgumentException("El nombre visible es obligatorio.");
        }
        String hash = PasswordHasher.hash(rawPassword);
        Usuario nuevo = new Usuario(null, username.trim().toLowerCase(), hash,
                nombreMostrar.trim(), rol, idSucursal, idEmpleado, true);
        DaoFactory.getActiva().crearUsuarioDao().crear(nuevo);
    }

    public void cambiarEstado(long idUsuario, boolean activo) throws Exception {
        DaoFactory.getActiva().crearUsuarioDao().actualizarEstado(idUsuario, activo);
    }
}
