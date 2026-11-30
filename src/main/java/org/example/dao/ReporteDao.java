package org.example.dao;

import org.example.entity.ResumenReporte;
import org.example.repository.ConexionDB;
import org.example.repository.IReporteDao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de Reportes para MySQL: agrega metricas reales por sucursal y rango de fechas.
 */
public class ReporteDao implements IReporteDao {

    @Override
    public ResumenReporte obtenerResumen(Long idSucursal, ResumenReporte.Periodo periodo) throws Exception {
        return consultarAgregados(idSucursal, periodo);
    }

    public static ResumenReporte consultarAgregados(Long idSucursal, ResumenReporte.Periodo periodo) throws Exception {
        ResumenReporte reporte = new ResumenReporte();
        Timestamp desde = calcularFechaDesde(periodo);

        StringBuilder filtro = new StringBuilder(" WHERE 1=1 ");
        List<Object> params = new ArrayList<>();
        if (idSucursal != null && idSucursal > 0) {
            filtro.append(" AND p.idsucursal = ? ");
            params.add(idSucursal);
        }
        if (desde != null) {
            filtro.append(" AND p.fecha_creacion >= ? ");
            params.add(desde);
        }

        // Expresion SQL compatible tanto con MySQL como con PostgreSQL para total historico
        String exprMontoPedido = "COALESCE(NULLIF(p.total, 0), (" +
                "SELECT COALESCE(SUM(d2.cantidad * COALESCE(d2.precio_unitario, pr2.precio)), 0) " +
                "FROM detalle_pedido d2 INNER JOIN producto pr2 ON pr2.id = d2.idproducto " +
                "WHERE d2.idpedido = p.id))";

        try (Connection cn = ConexionDB.getConnection()) {
            // 1. KPIs globales
            String sqlKpi = "SELECT COUNT(p.id) AS total_pedidos, " +
                    "COALESCE(SUM(" + exprMontoPedido + "), 0) AS ventas_totales, " +
                    "COUNT(p.idmesa) AS mesas_atendidas " +
                    "FROM pedido p" + filtro;

            try (PreparedStatement ps = cn.prepareStatement(sqlKpi)) {
                asignarParametros(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int cant = rs.getInt("total_pedidos");
                        BigDecimal ventas = rs.getBigDecimal("ventas_totales");
                        if (ventas == null) {
                            ventas = BigDecimal.ZERO;
                        }
                        reporte.setTotalPedidos(cant);
                        reporte.setVentasTotales(ventas);
                        reporte.setMesasAtendidas(rs.getInt("mesas_atendidas"));
                        if (cant > 0) {
                            reporte.setTicketPromedio(ventas.divide(BigDecimal.valueOf(cant), 2, RoundingMode.HALF_UP));
                        }
                    }
                }
            }

            // 2. Top productos mas vendidos
            String sqlTop = "SELECT pr.nombre, SUM(d.cantidad) AS cant, " +
                    "SUM(d.cantidad * COALESCE(d.precio_unitario, pr.precio)) AS subtotal " +
                    "FROM detalle_pedido d " +
                    "INNER JOIN pedido p ON p.id = d.idpedido " +
                    "INNER JOIN producto pr ON pr.id = d.idproducto " +
                    filtro +
                    " GROUP BY pr.id, pr.nombre " +
                    " ORDER BY cant DESC, subtotal DESC " +
                    " LIMIT 8";

            List<ResumenReporte.ItemProductoVendido> topList = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(sqlTop)) {
                asignarParametros(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        topList.add(new ResumenReporte.ItemProductoVendido(
                                rs.getString("nombre"),
                                rs.getInt("cant"),
                                rs.getBigDecimal("subtotal")
                        ));
                    }
                }
            }
            reporte.setProductosMasVendidos(topList);

            // 3. Ventas por canal de pedido
            String sqlCanales = "SELECT p.canal, COUNT(p.id) AS pedidos, " +
                    "COALESCE(SUM(" + exprMontoPedido + "), 0) AS monto " +
                    "FROM pedido p " +
                    filtro +
                    " GROUP BY p.canal " +
                    " ORDER BY monto DESC";

            List<ResumenReporte.ItemVentaCanal> canalesList = new ArrayList<>();
            try (PreparedStatement ps = cn.prepareStatement(sqlCanales)) {
                asignarParametros(ps, params);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        canalesList.add(new ResumenReporte.ItemVentaCanal(
                                rs.getString("canal"),
                                rs.getInt("pedidos"),
                                rs.getBigDecimal("monto")
                        ));
                    }
                }
            }
            reporte.setVentasPorCanal(canalesList);
        }

        return reporte;
    }

    private static Timestamp calcularFechaDesde(ResumenReporte.Periodo periodo) {
        if (periodo == null || periodo == ResumenReporte.Periodo.TODO) {
            return null;
        }
        LocalDate hoy = LocalDate.now();
        LocalDateTime inicio;
        switch (periodo) {
            case HOY:
                inicio = hoy.atStartOfDay();
                break;
            case SEMANA:
                inicio = hoy.minusDays(7).atStartOfDay();
                break;
            case MES:
                inicio = hoy.minusDays(30).atStartOfDay();
                break;
            default:
                return null;
        }
        return Timestamp.valueOf(inicio);
    }

    private static void asignarParametros(PreparedStatement ps, List<Object> params) throws Exception {
        for (int i = 0; i < params.size(); i++) {
            Object val = params.get(i);
            if (val instanceof Long) {
                ps.setLong(i + 1, (Long) val);
            } else if (val instanceof Timestamp) {
                ps.setTimestamp(i + 1, (Timestamp) val);
            } else {
                ps.setObject(i + 1, val);
            }
        }
    }
}
