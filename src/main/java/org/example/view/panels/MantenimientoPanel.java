package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class MantenimientoPanel extends JPanel {
    public MantenimientoPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_MAIN);

        JPanel titleArea = new JPanel(new GridLayout(2, 1, 0, 3));
        titleArea.setBackground(AppTheme.BG_MAIN);
        JLabel title = new JLabel("Mantenimiento de Catálogos");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);

        JLabel desc = new JLabel("Administración, alta, modificación y estado de entidades del sistema");
        desc.setFont(AppTheme.FONT_SMALL);
        desc.setForeground(AppTheme.TEXT_MUTED);
        titleArea.add(title);
        titleArea.add(desc);
        header.add(titleArea, BorderLayout.WEST);

        JButton btnNuevo = new JButton("+ Nuevo Producto");
        btnNuevo.setFont(AppTheme.FONT_BOLD);
        btnNuevo.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        header.add(btnNuevo, BorderLayout.EAST);

        // Submenú entidades
        JPanel subMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        subMenu.setBackground(AppTheme.BG_MAIN);
        String[] subs = {"Productos (6)", "Mesas (12)", "Inventario (24)"};
        for (int i = 0; i < subs.length; i++) {
            JButton sBtn = new JButton(subs[i]);
            sBtn.setFont(AppTheme.FONT_BOLD);
            if (i == 0) {
                sBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #ea580c; borderColor: #ea580c;");
            } else {
                sBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #64748b; borderColor: #e2e8f0;");
            }
            subMenu.add(sBtn);
        }

        JPanel north = new JPanel(new BorderLayout(0, 10));
        north.setBackground(AppTheme.BG_MAIN);
        north.add(header, BorderLayout.NORTH);
        north.add(subMenu, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // Tabla con columnas exactas
        String[] cols = {"ID", "Nombre", "Categoría", "Precio", "Stock", "Estado", "Acciones"};
        Object[][] rowData = {
            {"#PRD-001", "Hamburguesa Clásica", "Platos Fuertes", "$12.50", "45", "Activo", "Editar | Desactivar"},
            {"#PRD-002", "Pizza Margarita", "Pizzas", "$14.00", "28", "Activo", "Editar | Desactivar"},
            {"#PRD-003", "Ensalada César", "Entradas", "$9.50", "18", "Activo", "Editar | Desactivar"},
            {"#PRD-004", "Limonada Natural", "Bebidas", "$3.75", "60", "Activo", "Editar | Desactivar"},
            {"#PRD-005", "Tacos al Pastor (3 pzas)", "Platos Fuertes", "$10.25", "0", "Agotado", "Editar | Reactivar"},
            {"#PRD-006", "Pastel de Chocolate", "Postres", "$6.00", "12", "Activo", "Editar | Desactivar"}
        };

        DefaultTableModel m = new DefaultTableModel(rowData, cols) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        JTable table = new JTable(m);
        table.setRowHeight(42);
        table.setFont(AppTheme.FONT_REGULAR);
        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        // Renderizador con anchos fijos para alineación exacta
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            private final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            private final JLabel lblEdit = new JLabel("Editar");
            private final JLabel lblSep = new JLabel("|");
            private final JLabel lblAction = new JLabel();

            {
                panel.setOpaque(true);
                lblEdit.setFont(AppTheme.FONT_BOLD);
                lblEdit.setForeground(AppTheme.PRIMARY);
                lblEdit.setPreferredSize(new Dimension(46, 20));

                lblSep.setForeground(AppTheme.BORDER);

                lblAction.setFont(AppTheme.FONT_BOLD);
                lblAction.setPreferredSize(new Dimension(75, 20));

                panel.add(lblEdit);
                panel.add(lblSep);
                panel.add(lblAction);
            }

            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                panel.setBackground(isSelected ? tbl.getSelectionBackground() : Color.WHITE);
                String val = (String) value;
                if (val.contains("Reactivar")) {
                    lblAction.setText("Reactivar");
                    lblAction.setForeground(AppTheme.PRIMARY);
                } else {
                    lblAction.setText("Desactivar");
                    lblAction.setForeground(AppTheme.STATUS_CRIT);
                }
                return panel;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #e2e8f0; borderWidth: 1;");
        scroll.getViewport().setBackground(Color.WHITE);
        add(scroll, BorderLayout.CENTER);
    }
}
