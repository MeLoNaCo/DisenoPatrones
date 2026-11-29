package org.example.dao;

import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.EstadoMesa;
import org.example.entity.Mesa;
import org.example.repository.ConexionDB;
import org.example.repository.ICrudDao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MesaDao implements ICrudDao<Mesa> {

    Connection cn = null;
    CallableStatement cs = null;
    ResultSet rs = null;
    String sql = "";

    @Override
    public void create(Mesa o) throws Exception {
        crearOReactivar(o.getCapacidad());
    }

    public Mesa crearOReactivar(int capacidad) throws Exception {
        Mesa mesa = null;
        Long idEmpleado = null;
        sql = "{call sp_mesa_crear_o_reactivar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setInt(1, capacidad);
            rs = cs.executeQuery();
            if (rs.next()) {
                mesa = crearMesa(rs);
                long idEmp = rs.getLong("idempleado");
                if (!rs.wasNull()) {
                    idEmpleado = idEmp;
                }
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        asignarMesero(mesa, idEmpleado);
        return mesa;
    }

    @Override
    public void update(Mesa o) throws Exception {
        sql = "{call sp_mesa_actualizar(?, ?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.setInt(2, o.getCapacidad());
            cs.setString(3, o.getEstado().name());
            cs.execute();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
    }

    public void desactivar(Mesa o) throws Exception {
        sql = "{call sp_mesa_desactivar(?)}";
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

    public void asignarMesero(Mesa o, Empleado e) throws Exception {
        sql = "{call sp_mesa_asignar_mesero(?, ?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, o.getId());
            cs.setLong(2, e.getId());
            cs.execute();
            cs.close();
        } catch (SQLException ex) {
            throw ex;
        } finally {
            cn.close();
        }
    }

    @Override
    public void delete(Mesa o) throws Exception {
        desactivar(o);
    }

    @Override
    public Mesa find(Object o) throws Exception {
        Mesa mesa = null;
        Long idEmpleado = null;
        Long id = (Long) o;
        sql = "{call sp_mesa_buscar(?)}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            cs.setLong(1, id);
            rs = cs.executeQuery();
            if (rs.next()) {
                mesa = crearMesa(rs);
                long idEmp = rs.getLong("idempleado");
                if (!rs.wasNull()) {
                    idEmpleado = idEmp;
                }
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
        }
        asignarMesero(mesa, idEmpleado);
        return mesa;
    }

    @Override
    public List<Mesa> readAll() throws Exception {
        return listar("sp_mesa_listar");
    }

    public List<Mesa> readAllActivas() throws Exception {
        return listar("sp_mesa_listar_activas");
    }

    private List<Mesa> listar(String procedimiento) throws Exception {
        List<Mesa> lista = new ArrayList<>();
        List<Long> idsMesero = new ArrayList<>();
        sql = "{call " + procedimiento + "()}";
        try {
            cn = ConexionDB.getConnection();
            cs = cn.prepareCall(sql);
            rs = cs.executeQuery();
            while (rs.next()) {
                lista.add(crearMesa(rs));
                long idEmp = rs.getLong("idempleado");
                idsMesero.add(rs.wasNull() ? null : idEmp);
            }
            rs.close();
            cs.close();
        } catch (SQLException e) {
            throw e;
        } finally {
            cn.close();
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

    private void asignarMesero(Mesa mesa, Long idEmpleado) throws Exception {
        if (mesa == null || idEmpleado == null) {
            return;
        }
        for (Empleado e : new EmpleadoDao().readAll()) {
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
        for (Empleado e : new EmpleadoDao().readAll()) {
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
