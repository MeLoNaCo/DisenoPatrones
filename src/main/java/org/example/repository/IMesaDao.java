package org.example.repository;

import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.Mesa;
import java.util.List;

public interface IMesaDao extends ICrudDao<Mesa> {
    Mesa crearOReactivar(int capacidad) throws Exception;
    void desactivar(Mesa o) throws Exception;
    void asignarMesero(Mesa o, Empleado e) throws Exception;
    List<Mesa> readAllActivas() throws Exception;
}
