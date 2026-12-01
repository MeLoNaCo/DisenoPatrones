package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.ReporteController;
import org.example.controller.SucursalController;
import org.example.entity.ResumenReporte;
import org.example.entity.Sucursal;
import org.example.reportes.ReporteJasperService;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * Panel de Reportes y Estadisticas reales filtradas por Sucursal y Periodo desde BD,
 * integrando ademas impresion por Patron Adapter.
 */
public class ReportesPanel extends JPanel {

    private static class OpcionSucursal {
        final Long id;
        final String etiqueta;

        OpcionSucursal(Long id, String etiqueta) {
            this.id = id;
            this.etiqueta = etiqueta;
        }

        @Override
        public String toString() {
            return etiqueta;
        }
    }

    private JComboBox<OpcionSucursal> cbSucursal;
    private JButton bHoy, bSem, bMes, bTodo;
    private JLabel valVentas, valPedidos, valTicket, valMesas, lblSubEstado;
    private DefaultTableModel modeloVendidos;
    private JPanel canList;

    private ResumenReporte.Periodo periodoActivo = ResumenReporte.Periodo.HOY;
    private boolean actualizandoCombo = false;

    public ReportesPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
        AppTheme.styleComboBoxes(this);

        SesionSucursal.getInstancia().suscribirCambio(nueva -> seleccionarSucursalEnCombo(nueva.getId()));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                recargarSucursalesYDatos();
            }
        });
    }

    private void initUI() {
        JPanel top = new JPanel(new BorderLayout(12, 0));
        top.setBackground(AppTheme.BG_MAIN);

        JPanel titleBox = new JPanel();
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setBackground(AppTheme.BG_MAIN);

        JLabel title = new JLabel("Reportes y Estadísticas por Sucursal");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);

        lblSubEstado = new JLabel("Seleccione sede y rango temporal para consultar ventas reales");
        lblSubEstado.setFont(AppTheme.FONT_SMALL);
        lblSubEstado.setForeground(AppTheme.TEXT_MUTED);

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(lblSubEstado);
        top.add(titleBox, BorderLayout.WEST);

        JPanel controlsRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        controlsRight.setBackground(AppTheme.BG_MAIN);

        cbSucursal = new JComboBox<>();
        cbSucursal.setPreferredSize(new Dimension(240, 34));
        cbSucursal.addItem(new OpcionSucursal(null, "Todas las sucursales"));
        cbSucursal.addActionListener(e -> {
            if (!actualizandoCombo) {
                cargarMetricasDesdeBD();
            }
        });

        bHoy = crearBotonPeriodo("Hoy", ResumenReporte.Periodo.HOY);
        bSem = crearBotonPeriodo("7 días", ResumenReporte.Periodo.SEMANA);
        bMes = crearBotonPeriodo("30 días", ResumenReporte.Periodo.MES);
        bTodo = crearBotonPeriodo("Histórico", ResumenReporte.Periodo.TODO);

        JButton btnRefrescar = new JButton("↻");
        btnRefrescar.setToolTipText("Actualizar reportes");
        btnRefrescar.setFont(AppTheme.FONT_BOLD);
        btnRefrescar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        btnRefrescar.addActionListener(e -> recargarSucursalesYDatos());

        controlsRight.add(new JLabel("Sede:"));
        controlsRight.add(cbSucursal);
        controlsRight.add(bHoy);
        controlsRight.add(bSem);
        controlsRight.add(bMes);
        controlsRight.add(bTodo);
        controlsRight.add(btnRefrescar);
        top.add(controlsRight, BorderLayout.EAST);

        actualizarEstiloBotonesPeriodo();

        // Tarjetas KPI
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setBackground(AppTheme.BG_MAIN);

        valVentas = new JLabel("S/ 0.00");
        valPedidos = new JLabel("0");
        valTicket = new JLabel("S/ 0.00");
        valMesas = new JLabel("0");

        kpiGrid.add(crearCardKPI("Ventas registradas", valVentas));
        kpiGrid.add(crearCardKPI("Pedidos realizados", valPedidos));
        kpiGrid.add(crearCardKPI("Ticket promedio", valTicket));
        kpiGrid.add(crearCardKPI("Pedidos en mesa", valMesas));

        JPanel northWrapper = new JPanel(new BorderLayout(0, 14));
        northWrapper.setBackground(AppTheme.BG_MAIN);
        northWrapper.add(top, BorderLayout.NORTH);
        northWrapper.add(kpiGrid, BorderLayout.SOUTH);
        add(northWrapper, BorderLayout.NORTH);

        // Centro: 2 columnas
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        centerGrid.setBackground(AppTheme.BG_MAIN);

        JPanel pnlVendidos = new JPanel(new BorderLayout(0, 10));
        pnlVendidos.setBackground(Color.WHITE);
        pnlVendidos.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        pnlVendidos.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel tVend = new JLabel("Productos y Combos Más Vendidos");
        tVend.setFont(AppTheme.FONT_SUBTITLE);
        pnlVendidos.add(tVend, BorderLayout.NORTH);

        String[] colsV = {"Producto", "Cant.", "Total"};
        modeloVendidos = new DefaultTableModel(new Object[0][3], colsV) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable tblVendidos = new JTable(modeloVendidos);
        tblVendidos.setRowHeight(34);
        tblVendidos.setFont(AppTheme.FONT_REGULAR);
        JScrollPane scrV = new JScrollPane(tblVendidos);
        scrV.setBorder(BorderFactory.createEmptyBorder());
        pnlVendidos.add(scrV, BorderLayout.CENTER);
        centerGrid.add(pnlVendidos);

        JPanel pnlCanal = new JPanel(new BorderLayout(0, 10));
        pnlCanal.setBackground(Color.WHITE);
        pnlCanal.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        pnlCanal.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel tCan = new JLabel("Ventas por Canal de Atención");
        tCan.setFont(AppTheme.FONT_SUBTITLE);
        pnlCanal.add(tCan, BorderLayout.NORTH);

        canList = new JPanel();
        canList.setLayout(new BoxLayout(canList, BoxLayout.Y_AXIS));
        canList.setBackground(Color.WHITE);

        JScrollPane scrCanal = new JScrollPane(canList);
        scrCanal.setBorder(BorderFactory.createEmptyBorder());
        scrCanal.getViewport().setBackground(Color.WHITE);
        pnlCanal.add(scrCanal, BorderLayout.CENTER);
        centerGrid.add(pnlCanal);

        add(centerGrid, BorderLayout.CENTER);

        // Pie: Generación de los 3 Reportes Ejecutivos con JasperReports
        JPanel panelReportes = new JPanel(new BorderLayout(8, 0));
        panelReportes.setBackground(AppTheme.BG_MAIN);
        panelReportes.setBorder(new EmptyBorder(8, 0, 0, 0));

        JLabel lblReportesInfo = new JLabel("Generar Reportes con JasperReports:");
        lblReportesInfo.setFont(AppTheme.FONT_BOLD);
        lblReportesInfo.setForeground(AppTheme.TEXT_MAIN);
        panelReportes.add(lblReportesInfo, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnGroup.setBackground(AppTheme.BG_MAIN);

        JButton btnVentas = new JButton("📊 Ventas por Sede");
        btnVentas.setFont(AppTheme.FONT_BOLD);
        btnVentas.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnVentas.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnVentas.addActionListener(e -> generarReporte(1));

        JButton btnTop = new JButton("🏆 Top Productos");
        btnTop.setFont(AppTheme.FONT_BOLD);
        btnTop.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTop.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #0f172a; foreground: #ffffff; hoverBackground: #1e293b; borderWidth: 0;");
        btnTop.addActionListener(e -> generarReporte(2));

        JButton btnInventario = new JButton("📦 Stock e Inventario");
        btnInventario.setFont(AppTheme.FONT_BOLD);
        btnInventario.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnInventario.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #b91c1c; foreground: #ffffff; hoverBackground: #991b1b; borderWidth: 0;");
        btnInventario.addActionListener(e -> generarReporte(3));

        JButton btnEstadistico = new JButton("📈 Estadístico");
        btnEstadistico.setFont(AppTheme.FONT_BOLD);
        btnEstadistico.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEstadistico.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #7c3aed; foreground: #ffffff; hoverBackground: #6d28d9; borderWidth: 0;");
        btnEstadistico.addActionListener(e -> generarReporte(4));

        btnGroup.add(btnVentas);
        btnGroup.add(btnTop);
        btnGroup.add(btnInventario);
        btnGroup.add(btnEstadistico);
        panelReportes.add(btnGroup, BorderLayout.EAST);
        add(panelReportes, BorderLayout.SOUTH);
    }

    private void generarReporte(int tipo) {
        OpcionSucursal sel = (OpcionSucursal) cbSucursal.getSelectedItem();
        String sedeTxt = sel != null ? sel.etiqueta : "Todas las sucursales";
        Long idSuc = sel != null ? sel.id : null;
        ReporteJasperService service = new ReporteJasperService();

        setCursor(new Cursor(Cursor.WAIT_CURSOR));
        new SwingWorker<net.sf.jasperreports.engine.JasperPrint, Void>() {
            @Override
            protected net.sf.jasperreports.engine.JasperPrint doInBackground() throws Exception {
                switch (tipo) {
                    case 1:
                        return service.generarReporteVentas(idSuc, sedeTxt, periodoActivo);
                    case 2:
                        return service.generarReporteTopProductos(idSuc, sedeTxt, periodoActivo);
                    case 3:
                        return service.generarReporteInventario(idSuc, sedeTxt);
                    case 4:
                        return service.generarReporteEstadistico(idSuc, sedeTxt, periodoActivo);
                    default:
                        throw new IllegalArgumentException("Tipo de reporte no soportado: " + tipo);
                }
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    net.sf.jasperreports.engine.JasperPrint print = get();
                    String titulo = (tipo == 1 ? "Ventas por Sede" : tipo == 2 ? "Top Productos" : tipo == 3 ? "Stock e Inventario" : "Dashboard Estadístico")
                            + " - " + sedeTxt + (tipo == 3 ? "" : " (" + periodoActivo + ")");
                    service.visualizarReporte(print, titulo);
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(ReportesPanel.this,
                            "Error al generar reporte Jasper: " + cause.getMessage(),
                            "Error de Reporte", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private JButton crearBotonPeriodo(String texto, ResumenReporte.Periodo periodo) {
        JButton btn = new JButton(texto);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.addActionListener(e -> {
            this.periodoActivo = periodo;
            actualizarEstiloBotonesPeriodo();
            cargarMetricasDesdeBD();
        });
        return btn;
    }

    private void actualizarEstiloBotonesPeriodo() {
        estilizarBotonPeriodo(bHoy, periodoActivo == ResumenReporte.Periodo.HOY);
        estilizarBotonPeriodo(bSem, periodoActivo == ResumenReporte.Periodo.SEMANA);
        estilizarBotonPeriodo(bMes, periodoActivo == ResumenReporte.Periodo.MES);
        estilizarBotonPeriodo(bTodo, periodoActivo == ResumenReporte.Periodo.TODO);
    }

    private void estilizarBotonPeriodo(JButton btn, boolean activo) {
        if (btn == null) {
            return;
        }
        btn.setFont(activo ? AppTheme.FONT_BOLD : AppTheme.FONT_REGULAR);
        if (activo) {
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        } else {
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        }
    }

    public void recargarSucursalesYDatos() {
        new SwingWorker<List<Sucursal>, Void>() {
            @Override
            protected List<Sucursal> doInBackground() throws Exception {
                return new SucursalController().SucursalListarActivas();
            }

            @Override
            protected void done() {
                actualizandoCombo = true;
                try {
                    OpcionSucursal previa = (OpcionSucursal) cbSucursal.getSelectedItem();
                    Long idPreferido = previa != null ? previa.id : SesionSucursal.getInstancia().getIdSucursalActiva();

                    cbSucursal.removeAllItems();
                    cbSucursal.addItem(new OpcionSucursal(null, "Todas las sucursales"));
                    List<Sucursal> sedes = get();
                    int idxSeleccion = 0;
                    for (int i = 0; i < sedes.size(); i++) {
                        Sucursal s = sedes.get(i);
                        cbSucursal.addItem(new OpcionSucursal(s.getId(), s.getNombre()));
                        if (idPreferido != null && idPreferido.equals(s.getId())) {
                            idxSeleccion = i + 1;
                        }
                    }
                    cbSucursal.setSelectedIndex(idxSeleccion);
                } catch (Exception ignored) {
                } finally {
                    actualizandoCombo = false;
                }
                cargarMetricasDesdeBD();
            }
        }.execute();
    }

    private void seleccionarSucursalEnCombo(Long idSucursal) {
        if (cbSucursal == null || idSucursal == null) {
            return;
        }
        actualizandoCombo = true;
        try {
            for (int i = 0; i < cbSucursal.getItemCount(); i++) {
                OpcionSucursal item = cbSucursal.getItemAt(i);
                if (idSucursal.equals(item.id)) {
                    cbSucursal.setSelectedIndex(i);
                    break;
                }
            }
        } finally {
            actualizandoCombo = false;
        }
    }

    private void cargarMetricasDesdeBD() {
        OpcionSucursal sel = (OpcionSucursal) cbSucursal.getSelectedItem();
        final Long idSucursal = sel != null ? sel.id : null;
        final String nombreFiltro = sel != null ? sel.etiqueta : "Todas las sucursales";
        final ResumenReporte.Periodo periodo = this.periodoActivo;

        lblSubEstado.setText("Consultando ventas de " + nombreFiltro + "...");
        lblSubEstado.setForeground(AppTheme.TEXT_MUTED);

        new SwingWorker<ResumenReporte, Void>() {
            @Override
            protected ResumenReporte doInBackground() throws Exception {
                return new ReporteController().obtenerResumen(idSucursal, periodo);
            }

            @Override
            protected void done() {
                try {
                    ResumenReporte rep = get();
                    pintarResumen(rep, nombreFiltro);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    lblSubEstado.setText("Error consultando BD: " + causa.getMessage());
                    lblSubEstado.setForeground(AppTheme.STATUS_CRIT);
                }
            }
        }.execute();
    }

    private void pintarResumen(ResumenReporte rep, String nombreFiltro) {
        valVentas.setText(formatearMoneda(rep.getVentasTotales()));
        valPedidos.setText(String.valueOf(rep.getTotalPedidos()));
        valTicket.setText(formatearMoneda(rep.getTicketPromedio()));
        valMesas.setText(String.valueOf(rep.getMesasAtendidas()));

        modeloVendidos.setRowCount(0);
        for (ResumenReporte.ItemProductoVendido item : rep.getProductosMasVendidos()) {
            modeloVendidos.addRow(new Object[]{
                    item.getNombreProducto(),
                    item.getCantidadVendida() + " uds",
                    formatearMoneda(item.getMontoTotal())
            });
        }

        canList.removeAll();
        BigDecimal totalVentas = rep.getVentasTotales();
        if (rep.getVentasPorCanal().isEmpty()) {
            JLabel vacio = new JLabel("Sin ventas registradas para este filtro.");
            vacio.setFont(AppTheme.FONT_REGULAR);
            vacio.setForeground(AppTheme.TEXT_MUTED);
            canList.add(vacio);
        } else {
            for (ResumenReporte.ItemVentaCanal canal : rep.getVentasPorCanal()) {
                BigDecimal pct = BigDecimal.ZERO;
                if (totalVentas.compareTo(BigDecimal.ZERO) > 0) {
                    pct = canal.getMontoTotal()
                            .multiply(BigDecimal.valueOf(100))
                            .divide(totalVentas, 1, RoundingMode.HALF_UP);
                }
                String sub = canal.getCantidadPedidos() + " pedidos  •  " + pct + "% del total";
                canList.add(crearFilaCanal(etiquetaCanal(canal.getCanal()), sub, formatearMoneda(canal.getMontoTotal())));
                canList.add(Box.createVerticalStrut(14));
            }
        }
        canList.revalidate();
        canList.repaint();

        lblSubEstado.setText("Mostrando datos reales en vivo  •  " + nombreFiltro);
        lblSubEstado.setForeground(AppTheme.STATUS_OPTIMO);
    }

    private String etiquetaCanal(String raw) {
        if (raw == null) {
            return "Otro";
        }
        if (raw.equalsIgnoreCase("local") || raw.equalsIgnoreCase("salon") || raw.equalsIgnoreCase("salón")) {
            return "Salón (Mesas)";
        }
        return raw;
    }

    private String formatearMoneda(BigDecimal valor) {
        BigDecimal v = valor != null ? valor : BigDecimal.ZERO;
        return String.format("S/ %.2f", v.doubleValue());
    }

    private JPanel crearCardKPI(String label, JLabel valorLabel) {
        JPanel c = new JPanel(new GridLayout(2, 1, 0, 4));
        c.setBackground(Color.WHITE);
        c.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,10");
        c.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel l = new JLabel(label);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);

        valorLabel.setFont(AppTheme.FONT_TITLE);
        valorLabel.setForeground(AppTheme.TEXT_MAIN);

        c.add(l);
        c.add(valorLabel);
        return c;
    }

    private JPanel crearFilaCanal(String canal, String sub, String monto) {
        JPanel r = new JPanel(new BorderLayout());
        r.setBackground(Color.WHITE);
        r.setMaximumSize(new Dimension(600, 40));

        JPanel left = new JPanel(new GridLayout(2, 1, 0, 2));
        left.setBackground(Color.WHITE);
        JLabel cLbl = new JLabel(canal);
        cLbl.setFont(AppTheme.FONT_BOLD);
        cLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel sLbl = new JLabel(sub);
        sLbl.setFont(AppTheme.FONT_SMALL);
        sLbl.setForeground(AppTheme.TEXT_MUTED);
        left.add(cLbl);
        left.add(sLbl);

        JLabel mLbl = new JLabel(monto);
        mLbl.setFont(AppTheme.FONT_TITLE);
        mLbl.setForeground(AppTheme.PRIMARY);

        r.add(left, BorderLayout.WEST);
        r.add(mLbl, BorderLayout.EAST);
        return r;
    }
}
