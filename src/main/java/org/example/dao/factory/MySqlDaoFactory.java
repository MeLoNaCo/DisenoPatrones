package org.example.dao.factory;

import org.example.dao.CargoDao;
import org.example.dao.CategoriaDao;
import org.example.dao.ClienteDao;
import org.example.dao.EmpleadoDao;
import org.example.dao.MesaDao;
import org.example.dao.MySqlInventarioDao;
import org.example.dao.PedidoDao;
import org.example.dao.ProductoDao;
import org.example.dao.ReporteDao;
import org.example.dao.SucursalDao;
import org.example.dao.UsuarioDao;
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
 * Familia concreta de DAOs para MySQL Local (XAMPP) usando Stored Procedures.
 */
public class MySqlDaoFactory implements DaoFactory {

    @Override
    public ICategoriaDao crearCategoriaDao() {
        return new CategoriaDao();
    }

    @Override
    public ICrudDao<Producto> crearProductoDao() {
        return new ProductoDao();
    }

    @Override
    public ICrudDao<Cargo> crearCargoDao() {
        return new CargoDao();
    }

    @Override
    public ICrudDao<Cliente> crearClienteDao() {
        return new ClienteDao();
    }

    @Override
    public ICrudDao<Empleado> crearEmpleadoDao() {
        return new EmpleadoDao();
    }

    @Override
    public IMesaDao crearMesaDao() {
        return new MesaDao();
    }

    @Override
    public IPedidoDao crearPedidoDao() {
        return new PedidoDao();
    }

    @Override
    public ISucursalDao crearSucursalDao() {
        return new SucursalDao();
    }

    @Override
    public IReporteDao crearReporteDao() {
        return new ReporteDao();
    }

    @Override
    public IInventarioDao crearInventarioDao() {
        return new MySqlInventarioDao();
    }

    @Override
    public IUsuarioDao crearUsuarioDao() {
        return new UsuarioDao();
    }
}
