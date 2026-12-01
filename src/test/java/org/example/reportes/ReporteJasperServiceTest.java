package org.example.reportes;

import net.sf.jasperreports.engine.JasperPrint;
import org.example.entity.ResumenReporte;

public class ReporteJasperServiceTest {

    public static void main(String[] args) {
        System.out.println("Iniciando prueba de generación de los 3 reportes JasperReports...");
        ReporteJasperService service = new ReporteJasperService();

        try {
            // 1. Reporte de Ventas por Sucursal
            JasperPrint printVentas = service.generarReporteVentas(null, "Todas las sucursales", ResumenReporte.Periodo.TODO);
            if (printVentas == null || printVentas.getPages().isEmpty()) {
                throw new AssertionError("El reporte de ventas debe generar al menos 1 página.");
            }
            System.out.println("-> Reporte 1 (Ventas por Sede): OK (" + printVentas.getPages().size() + " página(s))");

            // 2. Reporte de Top Productos Más Vendidos
            JasperPrint printTop = service.generarReporteTopProductos(null, "Todas las sucursales");
            if (printTop == null || printTop.getPages().isEmpty()) {
                throw new AssertionError("El reporte de top productos debe generar al menos 1 página.");
            }
            System.out.println("-> Reporte 2 (Top Productos): OK (" + printTop.getPages().size() + " página(s))");

            // 3. Reporte de Estado de Inventario y Stock Crítico
            JasperPrint printInventario = service.generarReporteInventario(null, "Todas las sucursales");
            if (printInventario == null || printInventario.getPages().isEmpty()) {
                throw new AssertionError("El reporte de inventario debe generar al menos 1 página.");
            }
            System.out.println("-> Reporte 3 (Inventario y Stock Crítico): OK (" + printInventario.getPages().size() + " página(s))");

            // 4. Dashboard estadístico con gráficos (pastel + barras)
            JasperPrint printEstadistico = service.generarReporteEstadistico(null, "Todas las sucursales");
            if (printEstadistico == null || printEstadistico.getPages().isEmpty()) {
                throw new AssertionError("El reporte estadístico debe generar al menos 1 página.");
            }
            System.out.println("-> Reporte 4 (Dashboard Estadístico): OK (" + printEstadistico.getPages().size() + " página(s))");

            // 5. Filtro por periodo: los 3 reportes con fecha deben generarse en HOY/SEMANA/MES/TODO
            for (ResumenReporte.Periodo per : ResumenReporte.Periodo.values()) {
                if (service.generarReporteVentas(null, "Todas", per) == null
                        || service.generarReporteTopProductos(null, "Todas", per) == null
                        || service.generarReporteEstadistico(null, "Todas", per) == null) {
                    throw new AssertionError("Fallo el reporte con periodo " + per);
                }
                System.out.println("-> Periodo " + per + ": OK");
            }

            System.out.println("ReporteJasperServiceTest: LOS 3 REPORTES SE GENERARON CON EXITO.");
        } catch (Exception ex) {
            System.err.println("Error en ReporteJasperServiceTest: " + ex.getMessage());
            ex.printStackTrace();
            System.exit(1);
        }
    }
}
