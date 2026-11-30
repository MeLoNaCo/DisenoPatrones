package org.example.repository;

import org.example.entity.ResumenReporte;

public interface IReporteDao {
    /**
     * Calcula metricas reales de ventas filtrando por sucursal (null = todas las sedes)
     * y por periodo temporal (HOY, SEMANA, MES, TODO).
     */
    ResumenReporte obtenerResumen(Long idSucursal, ResumenReporte.Periodo periodo) throws Exception;
}
