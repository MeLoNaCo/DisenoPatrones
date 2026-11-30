package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.InventarioController;
import org.example.entity.ItemInventario;
import org.example.entity.Sucursal;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

public class InventarioPanel extends JPanel {

    private final InventarioController inventarioController = new InventarioController();
    private final List<ItemInventario> itemsActuales = new ArrayList<>();

    private JLabel title;
    private DefaultTableModel tableModel;
    private JTable table;
    private String filtroActivo = "Todos";
    private JButton btnFiltroTodos, btnFiltroBajo, btnFiltroAgotado;

    public InventarioPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();

        SesionSucursal.getInstancia().suscribirCambio(s -> cargarInventarioDesdeBD());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarInventarioDesdeBD();
            }
        });
    }

    private void initUI() {
        // Cabecera
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setBackground(AppTheme.BG_MAIN);

        title = new JLabel("Control de Inventario");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);
        topHeader.add(title, BorderLayout.WEST);

        JPanel btnActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnActions.setBackground(AppTheme.BG_MAIN);

        JButton btnAjuste = new JButton("Ajuste de Stock");
        btnAjuste.setFont(AppTheme.FONT_BOLD);
        btnAjuste.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAjuste.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        btnAjuste.addActionListener(e -> realizarAjusteStock());

        JButton btnReg = new JButton("+ Registrar Entrada");
        btnReg.setFont(AppTheme.FONT_BOLD);
        btnReg.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnReg.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnReg.addActionListener(e -> registrarEntradaStock());

        btnActions.add(btnAjuste);
        btnActions.add(btnReg);
        topHeader.add(btnActions, BorderLayout.EAST);

        // Filtros
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        filterBar.setBackground(AppTheme.BG_MAIN);

        btnFiltroTodos = crearBotonFiltro("Todos", true);
        btnFiltroBajo = crearBotonFiltro("Stock Bajo", false);
        btnFiltroAgotado = crearBotonFiltro("Agotados", false);

        btnFiltroTodos.addActionListener(e -> aplicarFiltro("Todos"));
        btnFiltroBajo.addActionListener(e -> aplicarFiltro("Stock Bajo"));
        btnFiltroAgotado.addActionListener(e -> aplicarFiltro("Agotados"));

        filterBar.add(btnFiltroTodos);
        filterBar.add(btnFiltroBajo);
        filterBar.add(btnFiltroAgotado);

        JPanel northContainer = new JPanel(new BorderLayout());
        northContainer.setBackground(AppTheme.BG_MAIN);
        northContainer.add(topHeader, BorderLayout.NORTH);
        northContainer.add(filterBar, BorderLayout.SOUTH);
        add(northContainer, BorderLayout.NORTH);

        // Tabla
        String[] columns = {"ID", "Producto / Ítem", "Categoría", "Stock Actual", "Stock Mínimo", "Precio", "Estado", "Disponibilidad"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(40);
        table.setFont(AppTheme.FONT_REGULAR);
        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));

        // Renderizador Estado (columna 6)
        table.getColumnModel().getColumn(6).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                String val = String.valueOf(value);
                if ("Óptimo".equalsIgnoreCase(val)) {
                    lbl.setForeground(AppTheme.STATUS_OPTIMO);
                } else if ("Bajo".equalsIgnoreCase(val)) {
                    lbl.setForeground(AppTheme.STATUS_BAJO);
                } else {
                    lbl.setForeground(AppTheme.STATUS_CRIT);
                }
                lbl.setFont(AppTheme.FONT_BOLD);
                return lbl;
            }
        });

        // Renderizador Disponibilidad (columna 7)
        table.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                String val = String.valueOf(value);
                if ("Disponible".equalsIgnoreCase(val)) {
                    lbl.setForeground(AppTheme.STATUS_OPTIMO);
                } else {
                    lbl.setForeground(AppTheme.STATUS_CRIT);
                }
                lbl.setFont(AppTheme.FONT_BOLD);
                return lbl;
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #e2e8f0; borderWidth: 1;");
        scrollPane.getViewport().setBackground(Color.WHITE);
        add(scrollPane, BorderLayout.CENTER);
    }

    private JButton crearBotonFiltro(String texto, boolean activo) {
        JButton btn = new JButton(texto);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        actualizarEstiloBoton(btn, activo);
        return btn;
    }

    private void actualizarEstiloBoton(JButton btn, boolean activo) {
        if (activo) {
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        } else {
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        }
    }

    private void aplicarFiltro(String filtro) {
        this.filtroActivo = filtro;
        actualizarEstiloBoton(btnFiltroTodos, "Todos".equals(filtro));
        actualizarEstiloBoton(btnFiltroBajo, "Stock Bajo".equals(filtro));
        actualizarEstiloBoton(btnFiltroAgotado, "Agotados".equals(filtro));
        mostrarItemsEnTabla();
    }

    public void cargarInventarioDesdeBD() {
        Sucursal suc = SesionSucursal.getInstancia().getSucursalActiva();
        long idSuc = suc != null ? suc.getId() : 1L;
        title.setText("Control de Inventario - " + (suc != null ? suc.getNombre() : "Sede Principal"));

        new SwingWorker<List<ItemInventario>, Void>() {
            @Override
            protected List<ItemInventario> doInBackground() {
                return inventarioController.listarPorSucursal(idSuc);
            }

            @Override
            protected void done() {
                try {
                    itemsActuales.clear();
                    itemsActuales.addAll(get());
                    mostrarItemsEnTabla();
                } catch (Exception ex) {
                    System.err.println("Error al cargar inventario: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private void mostrarItemsEnTabla() {
        tableModel.setRowCount(0);
        int total = itemsActuales.size();
        int bajos = 0;
        int agotados = 0;

        for (ItemInventario item : itemsActuales) {
            if (item.getStockActual() <= 0) {
                agotados++;
            } else if (item.getStockActual() <= item.getStockMinimo()) {
                bajos++;
            }

            boolean pasaFiltro = false;
            if ("Todos".equals(filtroActivo)) {
                pasaFiltro = true;
            } else if ("Stock Bajo".equals(filtroActivo)) {
                pasaFiltro = item.getStockActual() > 0 && item.getStockActual() <= item.getStockMinimo();
            } else if ("Agotados".equals(filtroActivo)) {
                pasaFiltro = item.getStockActual() <= 0;
            }

            if (pasaFiltro) {
                tableModel.addRow(new Object[]{
                        "#" + item.getIdProducto(),
                        item.getNombreProducto(),
                        item.getCategoria(),
                        item.getStockActual() + " uds",
                        item.getStockMinimo() + " uds",
                        String.format("S/ %.2f", item.getPrecio() != null ? item.getPrecio().doubleValue() : 0.0),
                        item.getEstadoStock(),
                        item.isDisponible() ? "Disponible" : "Agotado"
                });
            }
        }

        btnFiltroTodos.setText("Todos (" + total + ")");
        btnFiltroBajo.setText("Stock Bajo (" + bajos + ")");
        btnFiltroAgotado.setText("Agotados (" + agotados + ")");
    }

    private ItemInventario obtenerItemSeleccionado() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Por favor seleccione un producto de la tabla.", "Selección requerida", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        Object idProdObj = table.getValueAt(row, 0);
        long idProd = Long.parseLong(String.valueOf(idProdObj).replace("#", "").trim());
        for (ItemInventario item : itemsActuales) {
            if (item.getIdProducto() == idProd) {
                return item;
            }
        }
        return null;
    }

    private void registrarEntradaStock() {
        ItemInventario item = obtenerItemSeleccionado();
        if (item == null) return;

        String input = JOptionPane.showInputDialog(this,
                "Registrar entrada para: " + item.getNombreProducto() + "\nStock actual: " + item.getStockActual() + " uds\n\n¿Cuántas unidades ingresan?",
                "Registrar Entrada", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.isBlank()) return;

        try {
            int cantidad = Integer.parseInt(input.trim());
            if (cantidad <= 0) {
                JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long idSuc = SesionSucursal.getInstancia().getIdSucursalActiva();
            boolean ok = inventarioController.agregarStock(idSuc, item.getIdProducto(), cantidad);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Stock actualizado exitosamente (+ " + cantidad + " uds).", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarInventarioDesdeBD();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo actualizar el stock en BD.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void realizarAjusteStock() {
        ItemInventario item = obtenerItemSeleccionado();
        if (item == null) return;

        String input = JOptionPane.showInputDialog(this,
                "Ajustar stock de: " + item.getNombreProducto() + "\nStock actual: " + item.getStockActual() + " uds\n\nIngrese el nuevo stock exacto:",
                "Ajuste de Stock", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.isBlank()) return;

        try {
            int nuevoStock = Integer.parseInt(input.trim());
            if (nuevoStock < 0) {
                JOptionPane.showMessageDialog(this, "El stock no puede ser negativo.", "Valor inválido", JOptionPane.WARNING_MESSAGE);
                return;
            }
            long idSuc = SesionSucursal.getInstancia().getIdSucursalActiva();
            boolean ok = inventarioController.ajustarStock(idSuc, item.getIdProducto(), nuevoStock);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Ajuste aplicado. Nuevo stock: " + nuevoStock + " uds.", "Éxito", JOptionPane.INFORMATION_MESSAGE);
                cargarInventarioDesdeBD();
            } else {
                JOptionPane.showMessageDialog(this, "No se pudo ajustar el stock en BD.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Ingrese un número entero válido.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
