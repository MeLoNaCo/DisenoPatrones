package org.example.reportes;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;
import org.example.entity.ResumenReporte;
import org.example.repository.ConexionDB;

import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/**
 * Servicio centralizado para la generación, visualización interactiva (JasperViewer)
 * y exportación a PDF de los 3 reportes ejecutivos del sistema RestoApp.
 */
public class ReporteJasperService {

    public static final String RUTA_VENTAS_BASE = "reportes/reporte_ventas_sucursal";
    public static final String RUTA_TOP_PRODUCTOS_BASE = "reportes/reporte_top_productos";
    public static final String RUTA_INVENTARIO_BASE = "reportes/reporte_inventario_critico";
    public static final String RUTA_ESTADISTICO_BASE = "reportes/reporte_estadistico_ventas";

    public JasperPrint generarReporteEstadistico(Long idSucursal, String nombreSede) throws Exception {
        return generarReporteEstadistico(idSucursal, nombreSede, ResumenReporte.Periodo.TODO);
    }

    public JasperPrint generarReporteEstadistico(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) throws Exception {
        return llenarReporte(RUTA_ESTADISTICO_BASE, parametrosBase(idSucursal, nombreSede, periodo));
    }

    public JasperPrint generarReporteVentas(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) throws Exception {
        return llenarReporte(RUTA_VENTAS_BASE, parametrosBase(idSucursal, nombreSede, periodo));
    }

    public JasperPrint generarReporteTopProductos(Long idSucursal, String nombreSede) throws Exception {
        return generarReporteTopProductos(idSucursal, nombreSede, ResumenReporte.Periodo.TODO);
    }

    public JasperPrint generarReporteTopProductos(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) throws Exception {
        return llenarReporte(RUTA_TOP_PRODUCTOS_BASE, parametrosBase(idSucursal, nombreSede, periodo));
    }

    /** Parametros comunes: sede, motor de BD, periodo y fecha de inicio (null = sin limite). */
    private Map<String, Object> parametrosBase(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_SUCURSAL", idSucursal);
        params.put("P_NOMBRE_SUCURSAL", nombreSede != null ? nombreSede : "Todas las sucursales");
        params.put("P_PERIODO", periodo != null ? periodo.name() : "TODO");
        Timestamp desde = calcularFechaDesde(periodo);
        // TODO = sin limite: fecha minima (evita parametros nulos, que PostgreSQL no tipa)
        params.put("P_FECHA_DESDE", desde != null ? desde : Timestamp.valueOf("1970-01-02 00:00:00"));
        params.put("P_MOTOR_BD", ConexionDB.getInstancia().getMotorActivo().getEtiqueta());
        return params;
    }

    /** Misma ventana que usan los KPIs de pantalla (ReporteDao): hoy, ultimos 7 y ultimos 30 dias. */
    static Timestamp calcularFechaDesde(ResumenReporte.Periodo periodo) {
        if (periodo == null || periodo == ResumenReporte.Periodo.TODO) {
            return null;
        }
        LocalDate hoy = LocalDate.now();
        switch (periodo) {
            case HOY:
                return Timestamp.valueOf(hoy.atStartOfDay());
            case SEMANA:
                return Timestamp.valueOf(hoy.minusDays(7).atStartOfDay());
            case MES:
                return Timestamp.valueOf(hoy.minusDays(30).atStartOfDay());
            default:
                return null;
        }
    }

    public JasperPrint generarReporteInventario(Long idSucursal, String nombreSede) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_SUCURSAL", idSucursal);
        params.put("P_NOMBRE_SUCURSAL", nombreSede != null ? nombreSede : "Todas las sucursales");
        params.put("P_MOTOR_BD", ConexionDB.getInstancia().getMotorActivo().getEtiqueta());

        return llenarReporte(RUTA_INVENTARIO_BASE, params);
    }

    private JasperPrint llenarReporte(String rutaBase, Map<String, Object> params) throws Exception {
        JasperReport report = cargarReporte(rutaBase);
        try (Connection cn = ConexionDB.getConnection()) {
            return JasperFillManager.fillReport(report, params, cn);
        }
    }

    private JasperReport cargarReporte(String rutaBase) throws Exception {
        // 1. Intentar cargar archivo ya compilado .jasper (máxima velocidad)
        String rutaJasper = "/" + rutaBase + ".jasper";
        InputStream inJasper = getClass().getResourceAsStream(rutaJasper);
        if (inJasper == null) {
            inJasper = getClass().getClassLoader().getResourceAsStream(rutaBase + ".jasper");
        }
        if (inJasper != null) {
            try {
                return (JasperReport) JRLoader.loadObject(inJasper);
            } finally {
                try { inJasper.close(); } catch (Exception ignored) {}
            }
        }

        // 2. Si no existe .jasper, compilar en caliente desde .jrxml
        String rutaJrxml = "/" + rutaBase + ".jrxml";
        InputStream inJrxml = getClass().getResourceAsStream(rutaJrxml);
        if (inJrxml == null) {
            inJrxml = getClass().getClassLoader().getResourceAsStream(rutaBase + ".jrxml");
        }
        if (inJrxml != null) {
            try {
                return JasperCompileManager.compileReport(inJrxml);
            } finally {
                try { inJrxml.close(); } catch (Exception ignored) {}
            }
        }

        throw new IllegalStateException("No se encontró la plantilla de reporte: " + rutaBase + " (.jasper o .jrxml)");
    }

    /**
     * Muestra el visor interactivo de JasperReports sin cerrar la app al salir.
     */
    public void visualizarReporte(JasperPrint print, String tituloVentana) {
        if (print == null) return;
        JasperViewer viewer = new JasperViewer(print, false);
        viewer.setTitle(tituloVentana != null ? tituloVentana : "Visor de Reportes - RestoApp");
        viewer.setSize(1000, 750);
        viewer.setLocationRelativeTo(null);
        viewer.setVisible(true);
    }

    /**
     * Exporta el reporte directamente a un archivo PDF en el sistema de archivos.
     */
    public void exportarAPdf(JasperPrint print, File archivoDestino) throws Exception {
        if (print == null || archivoDestino == null) {
            throw new IllegalArgumentException("Parámetros inválidos para exportar reporte.");
        }
        JasperExportManager.exportReportToPdfFile(print, archivoDestino.getAbsolutePath());
    }

    public Map<String, Object> construirParametros(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_SUCURSAL", idSucursal);
        params.put("P_NOMBRE_SUCURSAL", nombreSede);
        params.put("P_PERIODO", periodo != null ? periodo.name() : "TODO");
        params.put("P_MOTOR_BD", ConexionDB.getInstancia().getMotorActivo().getEtiqueta());
        return params;
    }

    public boolean existePlantillaCompilada() {
        InputStream in = getClass().getClassLoader().getResourceAsStream(RUTA_VENTAS_BASE + ".jasper");
        if (in != null) {
            try { in.close(); } catch (Exception ignored) {}
            return true;
        }
        return false;
    }

    public Connection obtenerConexionParaJasper() throws Exception {
        return ConexionDB.getConnection();
    }
}
