package org.example.dao.factory;

import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.entity.Cliente;
import org.example.entity.Producto;
import org.example.repository.ConexionDB;
import org.example.repository.ICategoriaDao;
import org.example.repository.ICrudDao;
import org.example.repository.IInventarioDao;
import org.example.repository.IMesaDao;
import org.example.repository.IPedidoDao;
import org.example.repository.IReporteDao;
import org.example.repository.ISucursalDao;
import org.example.repository.IUsuarioDao;
import org.example.repository.MotorBD;

/**
 * Patron Creacional: ABSTRACT FACTORY + Principio DIP (SOLID).
 * Provee familias completas de DAOs segun el motor de base de datos activo:
 * - MySqlDaoFactory: usa los Stored Procedures de MySQL/XAMPP.
 * - PostgresDaoFactory: usa SQL estandar sobre PostgreSQL/Supabase Cloud.
 */
public interface DaoFactory {

    ICategoriaDao crearCategoriaDao();
    ICrudDao<Producto> crearProductoDao();
    ICrudDao<Cargo> crearCargoDao();
    ICrudDao<Cliente> crearClienteDao();
    ICrudDao<Empleado> crearEmpleadoDao();
    IMesaDao crearMesaDao();
    IPedidoDao crearPedidoDao();
    ISucursalDao crearSucursalDao();
    IReporteDao crearReporteDao();
    IInventarioDao crearInventarioDao();
    IUsuarioDao crearUsuarioDao();

    static DaoFactory getActiva() {
        MotorBD motor = ConexionDB.getInstancia().getMotorActivo();
        if (motor == MotorBD.POSTGRESQL) {
            return new PostgresDaoFactory();
        }
        return new MySqlDaoFactory();
    }
}
