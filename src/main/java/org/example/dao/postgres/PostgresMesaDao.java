package org.example.dao.postgres;

import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.EstadoMesa;
import org.example.entity.Mesa;
import org.example.repository.ConexionDB;
import org.example.repository.IMesaDao;
import org.example.repository.SesionSucursal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PostgresMesaDao implements IMesaDao {

    @Override
    public void create(Mesa o) throws Exception {
        crearOReactivar(o.getCapacidad());
    }

    @Override
    public Mesa crearOReactivar(int capacidad) throws Exception {
        Mesa mesa = null;
        Long idEmpleado = null;
        try (Connection cn = ConexionDB.getConnection()) {
            cn.setAutoCommit(false);
            try {
                Long idExistente = null;
                try (PreparedStatement psInactiva = cn.prepareStatement(
                        "SELECT id FROM mesa WHERE activa = FALSE ORDER BY numero ASC LIMIT 1 FOR UPDATE");
                     ResultSet rsInac = psInactiva.executeQuery()) {
                    if (rsInac.next()) {
                        idExistente = rsInac.getLong("id");
                    }
                }

                Long idFinal;
                if (idExistente != null) {
                    try (PreparedStatement psUpd = cn.prepareStatement(
                            "UPDATE mesa SET activa = TRUE, idempleado = NULL, estado = 'LIBRE' WHERE id = ?")) {
                        psUpd.setLong(1, idExistente);
                        psUpd.executeUpdate();
                    }
                    idFinal = idExistente;
                } else {
                    int siguienteNumero = 1;
                    try (PreparedStatement psMax = cn.prepareStatement("SELECT COALESCE(MAX(numero), 0) + 1 FROM mesa");
                         ResultSet rsMax = psMax.executeQuery()) {
                        if (rsMax.next()) {
                            siguienteNumero = rsMax.getInt(1);
                        }
                    }
                    int capFinal = capacidad <= 0 ? 4 : capacidad;
                    try (PreparedStatement psIns = cn.prepareStatement(
                            "INSERT INTO mesa (idsucursal, numero, capacidad, idempleado, activa, estado) " +
                                    "VALUES (?, ?, ?, NULL, TRUE, 'LIBRE') RETURNING id")) {
                        psIns.setLong(1, SesionSucursal.getInstancia().getIdSucursalActiva());
                        psIns.setInt(2, siguienteNumero);
                        psIns.setInt(3, capFinal);
                        try (ResultSet rsIns = psIns.executeQuery()) {
                            rsIns.next();
                            idFinal = rsIns.getLong(1);
                        }
                    }
                }

                try (PreparedStatement psSel = cn.prepareStatement(
                        "SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa WHERE id = ?")) {
                    psSel.setLong(1, idFinal);
                    try (ResultSet rs = psSel.executeQuery()) {
                        if (rs.next()) {
                            mesa = crearMesa(rs);
                            long idEmp = rs.getLong("idempleado");
                            if (!rs.wasNull()) {
                                idEmpleado = idEmp;
                            }
                        }
                    }
                }
                cn.commit();
            } catch (Exception ex) {
                cn.rollback();
                throw ex;
            } finally {
                cn.setAutoCommit(true);
            }
        }
        asignarMeseroEnMemoria(mesa, idEmpleado);
        return mesa;
    }

    @Override
    public void update(Mesa o) throws Exception {
        String sql = "UPDATE mesa SET capacidad = ?, estado = ? WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, o.getCapacidad());
            ps.setString(2, o.getEstado().name());
            ps.setLong(3, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void desactivar(Mesa o) throws Exception {
        String sql = "UPDATE mesa SET activa = FALSE, idempleado = NULL, estado = 'LIBRE' WHERE id = ?";
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setLong(1, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void asignarMesero(Mesa o, Empleado e) throws Exception {
        try (Connection cn = ConexionDB.getConnection()) {
            try (PreparedStatement psMesa = cn.prepareStatement("SELECT activa FROM mesa WHERE id = ?")) {
                psMesa.setLong(1, o.getId());
                try (ResultSet rs = psMesa.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("La mesa no existe.");
                    }
                    if (!rs.getBoolean("activa")) {
                        throw new SQLException("La mesa está inactiva.");
                    }
                }
            }
            try (PreparedStatement psEmp = cn.prepareStatement(
                    "SELECT c.nombre FROM empleado emp INNER JOIN cargo c ON emp.idcargo = c.id WHERE emp.id = ?")) {
                psEmp.setInt(1, e.getId());
                try (ResultSet rs = psEmp.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("El empleado no existe.");
                    }
                    if (!"mesero".equalsIgnoreCase(rs.getString(1).trim())) {
                        throw new SQLException("El empleado no tiene cargo de mesero.");
                    }
                }
            }
            try (PreparedStatement psUpd = cn.prepareStatement("UPDATE mesa SET idempleado = ? WHERE id = ?")) {
                psUpd.setInt(1, e.getId());
                psUpd.setLong(2, o.getId());
                psUpd.executeUpdate();
            }
        }
    }

    @Override
    public void delete(Mesa o) throws Exception {
        desactivar(o);
    }

    @Override
    public Mesa find(Object o) throws Exception {
        Long id = o instanceof Number ? ((Number) o).longValue() : Long.parseLong(String.valueOf(o));
        Mesa mesa = null;
        Long idEmpleado = null;
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(
                     "SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa WHERE id = ?")) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    mesa = crearMesa(rs);
                    long idEmp = rs.getLong("idempleado");
                    if (!rs.wasNull()) {
                        idEmpleado = idEmp;
                    }
                }
            }
        }
        asignarMeseroEnMemoria(mesa, idEmpleado);
        return mesa;
    }

    @Override
    public List<Mesa> readAll() throws Exception {
        return listar("SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa ORDER BY numero");
    }

    @Override
    public List<Mesa> readAllActivas() throws Exception {
        return listar("SELECT id, numero, capacidad, idempleado, activa, estado FROM mesa WHERE activa = TRUE ORDER BY numero");
    }

    private List<Mesa> listar(String sql) throws Exception {
        List<Mesa> lista = new ArrayList<>();
        List<Long> idsMesero = new ArrayList<>();
        try (Connection cn = ConexionDB.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(crearMesa(rs));
                long idEmp = rs.getLong("idempleado");
                idsMesero.add(rs.wasNull() ? null : idEmp);
            }
        }
        asignarMeseros(lista, idsMesero);
        return lista;
    }

    private Mesa crearMesa(ResultSet rs) throws SQLException {
        Mesa mesa = new Mesa(rs.getLong("id"), rs.getInt("numero"), rs.getInt("capacidad"));
        mesa.setActiva(rs.getBoolean("activa"));
        mesa.setEstado(EstadoMesa.valueOf(rs.getString("estado")));
        return mesa;
    }

    private void asignarMeseroEnMemoria(Mesa mesa, Long idEmpleado) throws Exception {
        if (mesa == null || idEmpleado == null) {
            return;
        }
        for (Empleado e : new PostgresEmpleadoDao().readAll()) {
            if (String.valueOf(e.getId()).equals(String.valueOf(idEmpleado))) {
                mesa.setMesero(e);
                return;
            }
        }
    }

    private void asignarMeseros(List<Mesa> mesas, List<Long> idsMesero) throws Exception {
        if (mesas.isEmpty()) {
            return;
        }
        Map<String, Empleado> porId = new HashMap<>();
        for (Empleado e : new PostgresEmpleadoDao().readAll()) {
            porId.put(String.valueOf(e.getId()), e);
        }
        for (int i = 0; i < mesas.size(); i++) {
            Long idEmpleado = idsMesero.get(i);
            if (idEmpleado != null) {
                mesas.get(i).setMesero(porId.get(String.valueOf(idEmpleado)));
            }
        }
    }
}
