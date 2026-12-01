package org.example.dao.factory;

import org.example.dao.postgres.PostgresCargoDao;
import org.example.dao.postgres.PostgresCategoriaDao;
import org.example.dao.postgres.PostgresClienteDao;
import org.example.dao.postgres.PostgresEmpleadoDao;
import org.example.dao.postgres.PostgresInventarioDao;
import org.example.dao.postgres.PostgresMesaDao;
import org.example.dao.postgres.PostgresPedidoDao;
import org.example.dao.postgres.PostgresProductoDao;
import org.example.dao.postgres.PostgresReporteDao;
import org.example.dao.postgres.PostgresSucursalDao;
import org.example.dao.postgres.PostgresUsuarioDao;
import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.Cliente;
import org.example.entity.Producto;
import org.example.repository.ICategoriaDao;
import org.example.repository.ICrudDao;
import org.example.repository.IInventarioDao;
import org.example.repository.IMesaDao;
import org.example.repository.IPedidoDao;
import org.example.repository.IReporteDao;
import org.example.repository.ISucursalDao;
import org.example.repository.IUsuarioDao;

/**
 * Familia concreta de DAOs para PostgreSQL en la nube (Supabase).
 */
public class PostgresDaoFactory implements DaoFactory {

    @Override
    public ICategoriaDao crearCategoriaDao() {
        return new PostgresCategoriaDao();
    }

    @Override
    public ICrudDao<Producto> crearProductoDao() {
        return new PostgresProductoDao();
    }

    @Override
    public ICrudDao<Cargo> crearCargoDao() {
        return new PostgresCargoDao();
    }

    @Override
    public ICrudDao<Cliente> crearClienteDao() {
        return new PostgresClienteDao();
    }

    @Override
    public ICrudDao<Empleado> crearEmpleadoDao() {
        return new PostgresEmpleadoDao();
    }

    @Override
    public IMesaDao crearMesaDao() {
        return new PostgresMesaDao();
    }

    @Override
    public IPedidoDao crearPedidoDao() {
        return new PostgresPedidoDao();
    }

    @Override
    public ISucursalDao crearSucursalDao() {
        return new PostgresSucursalDao();
    }

    @Override
    public IReporteDao crearReporteDao() {
        return new PostgresReporteDao();
    }

    @Override
    public IInventarioDao crearInventarioDao() {
        return new PostgresInventarioDao();
    }

    @Override
    public IUsuarioDao crearUsuarioDao() {
        return new PostgresUsuarioDao();
    }
}
