package org.example.controller;

import org.example.dao.factory.DaoFactory;
import org.example.entity.ResumenReporte;

public class ReporteController {
    public ResumenReporte obtenerResumen(Long idSucursal, ResumenReporte.Periodo periodo) throws Exception {
        return DaoFactory.getActiva().crearReporteDao().obtenerResumen(idSucursal, periodo);
    }
}
