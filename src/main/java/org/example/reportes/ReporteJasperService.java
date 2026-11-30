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

    public JasperPrint generarReporteVentas(Long idSucursal, String nombreSede, ResumenReporte.Periodo periodo) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_SUCURSAL", idSucursal);
        params.put("P_NOMBRE_SUCURSAL", nombreSede != null ? nombreSede : "Todas las sucursales");
        params.put("P_PERIODO", periodo != null ? periodo.name() : "TODO");
        params.put("P_MOTOR_BD", ConexionDB.getInstancia().getMotorActivo().getEtiqueta());

        return llenarReporte(RUTA_VENTAS_BASE, params);
    }

    public JasperPrint generarReporteTopProductos(Long idSucursal, String nombreSede) throws Exception {
        Map<String, Object> params = new HashMap<>();
        params.put("P_ID_SUCURSAL", idSucursal);
        params.put("P_NOMBRE_SUCURSAL", nombreSede != null ? nombreSede : "Todas las sucursales");
        params.put("P_MOTOR_BD", ConexionDB.getInstancia().getMotorActivo().getEtiqueta());

        return llenarReporte(RUTA_TOP_PRODUCTOS_BASE, params);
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
        Connection cn = ConexionDB.getConnection();
        return JasperFillManager.fillReport(report, params, cn);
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
