package org.example.repository;

import org.example.entity.Sucursal;
import java.util.List;

public interface ISucursalDao extends ICrudDao<Sucursal> {
    List<Sucursal> readAllActivas() throws Exception;
}
