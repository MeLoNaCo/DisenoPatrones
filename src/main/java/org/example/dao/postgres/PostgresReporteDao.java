package org.example.dao.postgres;

import org.example.dao.ReporteDao;
import org.example.entity.ResumenReporte;
import org.example.repository.IReporteDao;

/**
 * DAO de Reportes para PostgreSQL (Supabase): reutiliza el agregador ANSI SQL estandar.
 */
public class PostgresReporteDao implements IReporteDao {

    @Override
    public ResumenReporte obtenerResumen(Long idSucursal, ResumenReporte.Periodo periodo) throws Exception {
        return ReporteDao.consultarAgregados(idSucursal, periodo);
    }
}
