package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import org.example.adapter.ImpresoraAdapter;
import org.example.adapter.ImpresoraAntigua;
import org.example.imprimir.Documento;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ReportesPanel extends JPanel {
    public ReportesPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        // Cabecera con selector temporal
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(AppTheme.BG_MAIN);

        JLabel title = new JLabel("Reportes y Estadísticas");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);
        top.add(title, BorderLayout.WEST);

        JPanel timeFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        timeFilter.setBackground(AppTheme.BG_MAIN);

        JButton bHoy = new JButton("Hoy");
        JButton bSem = new JButton("Esta semana");
        JButton bMes = new JButton("Este mes");

        bHoy.setFont(AppTheme.FONT_BOLD);
        bHoy.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");

        bSem.setFont(AppTheme.FONT_REGULAR);
        bSem.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");

        bMes.setFont(AppTheme.FONT_REGULAR);
        bMes.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");

        timeFilter.add(bHoy);
        timeFilter.add(bSem);
        timeFilter.add(bMes);
        top.add(timeFilter, BorderLayout.EAST);

        // Tarjetas KPI (4 métricas)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        kpiGrid.setBackground(AppTheme.BG_MAIN);

        kpiGrid.add(crearCardKPI("Ventas del día", "$1,428.50"));
        kpiGrid.add(crearCardKPI("Pedidos completados", "48"));
        kpiGrid.add(crearCardKPI("Ticket promedio", "$29.76"));
        kpiGrid.add(crearCardKPI("Mesas atendidas", "34"));

        JPanel northWrapper = new JPanel(new BorderLayout(0, 14));
        northWrapper.setBackground(AppTheme.BG_MAIN);
        northWrapper.add(top, BorderLayout.NORTH);
        northWrapper.add(kpiGrid, BorderLayout.SOUTH);
        add(northWrapper, BorderLayout.NORTH);

        // Centro: 2 columnas
        JPanel centerGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        centerGrid.setBackground(AppTheme.BG_MAIN);

        // Columna 1: Más vendidos
        JPanel pnlVendidos = new JPanel(new BorderLayout(0, 10));
        pnlVendidos.setBackground(Color.WHITE);
        pnlVendidos.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        pnlVendidos.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel tVend = new JLabel("Productos Más Vendidos");
        tVend.setFont(AppTheme.FONT_SUBTITLE);
        pnlVendidos.add(tVend, BorderLayout.NORTH);

        String[] colsV = {"Producto", "Cant.", "Total"};
        Object[][] dataV = {
            {"Hamburguesa Clásica", "24 uds", "$300.00"},
            {"Limonada Menta", "19 uds", "$79.80"},
            {"Pizza Margarita", "14 uds", "$231.00"},
            {"Tacos al Pastor x3", "11 uds", "$137.50"},
            {"Tiramisú", "9 uds", "$58.50"}
        };
        JTable tblVendidos = new JTable(new DefaultTableModel(dataV, colsV) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        });
        tblVendidos.setRowHeight(34);
        tblVendidos.setFont(AppTheme.FONT_REGULAR);
        JScrollPane scrV = new JScrollPane(tblVendidos);
        scrV.setBorder(BorderFactory.createEmptyBorder());
        pnlVendidos.add(scrV, BorderLayout.CENTER);
        centerGrid.add(pnlVendidos);

        // Columna 2: Resumen por canal
        JPanel pnlCanal = new JPanel(new BorderLayout(0, 10));
        pnlCanal.setBackground(Color.WHITE);
        pnlCanal.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        pnlCanal.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel tCan = new JLabel("Ventas por Tipo de Pedido");
        tCan.setFont(AppTheme.FONT_SUBTITLE);
        pnlCanal.add(tCan, BorderLayout.NORTH);

        JPanel canList = new JPanel();
        canList.setLayout(new BoxLayout(canList, BoxLayout.Y_AXIS));
        canList.setBackground(Color.WHITE);

        canList.add(crearFilaCanal("Salón (Mesas)", "68% del total", "$971.38"));
        canList.add(Box.createVerticalStrut(14));
        canList.add(crearFilaCanal("Para llevar", "21% del total", "$300.00"));
        canList.add(Box.createVerticalStrut(14));
        canList.add(crearFilaCanal("Delivery", "11% del total", "$157.12"));

        pnlCanal.add(canList, BorderLayout.CENTER);
        centerGrid.add(pnlCanal);

        add(centerGrid, BorderLayout.CENTER);

        // Prueba del patron Adapter: el sistema utiliza Imprimir,
        // mientras que la impresora antigua recibe una cadena de texto.
        JPanel panelImpresion = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelImpresion.setBackground(AppTheme.BG_MAIN);
        JButton btnImprimir = new JButton("Imprimir reporte (Adapter)");
        btnImprimir.setFont(AppTheme.FONT_BOLD);
        btnImprimir.addActionListener(e -> {
            Documento documento = new Documento(
                    "Reporte de ventas",
                    "Resumen de ventas y estadisticas del restaurante"
            );
            ImpresoraAdapter adapter = new ImpresoraAdapter(
                    documento, new ImpresoraAntigua()
            );
            adapter.imprimir();
            JOptionPane.showMessageDialog(this,
                    "El reporte se envio a la impresora mediante Adapter.",
                    "Impresion", JOptionPane.INFORMATION_MESSAGE);
        });
        panelImpresion.add(btnImprimir);
        add(panelImpresion, BorderLayout.SOUTH);
    }

    private JPanel crearCardKPI(String label, String valor) {
        JPanel c = new JPanel(new GridLayout(2, 1, 0, 4));
        c.setBackground(Color.WHITE);
        c.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,10");
        c.setBorder(new EmptyBorder(12, 14, 12, 14));

        JLabel l = new JLabel(label);
        l.setFont(AppTheme.FONT_SMALL);
        l.setForeground(AppTheme.TEXT_MUTED);

        JLabel v = new JLabel(valor);
        v.setFont(AppTheme.FONT_TITLE);
        v.setForeground(AppTheme.TEXT_MAIN);

        c.add(l);
        c.add(v);
        return c;
    }

    private JPanel crearFilaCanal(String canal, String sub, String monto) {
        JPanel r = new JPanel(new BorderLayout());
        r.setBackground(Color.WHITE);
        r.setMaximumSize(new Dimension(600, 36));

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
