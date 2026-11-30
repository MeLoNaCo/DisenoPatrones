package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class InventarioPanel extends JPanel {
    public InventarioPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        // Cabecera
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(AppTheme.BG_MAIN);

        JLabel title = new JLabel("Control de Inventario");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);
        topHeader.add(title, BorderLayout.WEST);

        JPanel btnActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnActions.setBackground(AppTheme.BG_MAIN);

        JButton btnAjuste = new JButton("+ Ajuste de Stock");
        btnAjuste.setFont(AppTheme.FONT_BOLD);
        btnAjuste.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");

        JButton btnReg = new JButton("+ Registrar Entrada");
        btnReg.setFont(AppTheme.FONT_BOLD);
        btnReg.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");

        btnActions.add(btnAjuste);
        btnActions.add(btnReg);
        topHeader.add(btnActions, BorderLayout.EAST);

        // Filtros
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        filterBar.setBackground(AppTheme.BG_MAIN);
        String[] filters = {"Todos (24)", "Stock Bajo (4)", "Por Agotarse (2)", "Insumos", "Bebidas"};
        for (int i = 0; i < filters.length; i++) {
            JButton fBtn = new JButton(filters[i]);
            fBtn.setFont(AppTheme.FONT_BOLD);
            if (i == 0) {
                fBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
            } else {
                fBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            }
            filterBar.add(fBtn);
        }

        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.setBackground(AppTheme.BG_MAIN);
        northContainer.add(topHeader, BorderLayout.NORTH);
        northContainer.add(filterBar, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // JTable
        String[] columns = {"Código", "Artículo / Ingrediente", "Categoría", "Stock Actual", "Stock Mínimo", "Unidad", "Estado", "Acciones"};
        Object[][] data = {
            {"#INV-101", "Pan de Hamburguesa", "Panadería", "85 uds", "30 uds", "Unidades", "Óptimo", "Ajustar  |  Historial"},
            {"#INV-102", "Carne de Res Molida 150g", "Carnes", "12 kg", "10 kg", "Kilogramos", "Óptimo", "Ajustar  |  Historial"},
            {"#INV-103", "Queso Cheddar rebanado", "Lácteos", "40 rebanadas", "20 rebanadas", "Rebanadas", "Óptimo", "Ajustar  |  Historial"},
            {"#INV-104", "Papa Blanca", "Verduras", "8 kg", "15 kg", "Kilogramos", "Bajo", "Ajustar  |  Historial"},
            {"#INV-105", "Pechuga de Pollo", "Aves", "15 kg", "8 kg", "Kilogramos", "Óptimo", "Ajustar  |  Historial"},
            {"#INV-106", "Limón sutil", "Verduras", "3 kg", "5 kg", "Kilogramos", "Crítico", "Ajustar  |  Historial"},
            {"#INV-107", "Cerveza Artesanal 330ml", "Bebidas", "24 botellas", "12 botellas", "Botellas", "Óptimo", "Ajustar  |  Historial"},
            {"#INV-108", "Café en Grano", "Bebidas", "4 kg", "6 kg", "Kilogramos", "Bajo", "Ajustar  |  Historial"}
        };

        DefaultTableModel model = new DefaultTableModel(data, columns) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        JTable table = new JTable(model);
        table.setRowHeight(42);
        table.setFont(AppTheme.FONT_REGULAR);
        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        // Renderizador Estado
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                String val = (String) value;
                if ("Óptimo".equals(val)) {
                    lbl.setForeground(AppTheme.STATUS_OPTIMO);
                } else if ("Bajo".equals(val)) {
                    lbl.setForeground(AppTheme.STATUS_BAJO);
                } else {
                    lbl.setForeground(AppTheme.STATUS_CRIT);
                }
                lbl.setFont(AppTheme.FONT_BOLD);
                return lbl;
            }
        });

        // Renderizador Acciones
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                lbl.setForeground(AppTheme.PRIMARY);
                lbl.setFont(AppTheme.FONT_BOLD);
                return lbl;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #e2e8f0; borderWidth: 1;");
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }
}
