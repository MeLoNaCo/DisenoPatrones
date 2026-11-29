package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.ComboBuilder.ComboBuilder;
import org.example.EmpleadoFactoryMethod.Cargo;
import org.example.EmpleadoFactoryMethod.Empleado;
import org.example.EmpleadoFactoryMethod.EmpleadoFactory;
import org.example.dao.CargoDao;
import org.example.dao.CategoriaDao;
import org.example.dao.EmpleadoDao;
import org.example.dao.ProductoDao;
import org.example.entity.Categoria;
import org.example.entity.Producto;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class MantenimientoPanel extends JPanel {
    private JPanel subMenu;
    private JButton btnAccion;
    private JButton btnCombo;
    private JLabel lblEstado;
    private CardLayout bottomLayout;
    private JPanel bottomPanel;
    private JPanel formContainer;
    private JScrollPane tableScroll;

    private String tabActiva = "Productos";

    private List<Producto> productos = new ArrayList<>();
    private List<Empleado> empleados = new ArrayList<>();
    private List<Categoria> categorias = new ArrayList<>();
    private List<Cargo> cargos = new ArrayList<>();
    private final List<String[]> mesas = new ArrayList<>();
    private final List<String[]> inventario = new ArrayList<>();

    public MantenimientoPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        cargarMesasDemo();
        cargarInventarioDemo();
        initUI();
        cargarDatosDesdeBD();
    }

    private void initUI() {
        // Cabecera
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

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setBackground(AppTheme.BG_MAIN);

        btnCombo = new JButton("+ Nuevo Combo");
        btnCombo.setFont(AppTheme.FONT_BOLD);
        btnCombo.setFocusPainted(false);
        btnCombo.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCombo.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #ea580c; borderColor: #ea580c; hoverBackground: #fff7ed;");
        btnCombo.addActionListener(e -> mostrarFormulario("Combo"));
        acciones.add(btnCombo);

        btnAccion = new JButton("+ Nuevo Producto");
        btnAccion.setFont(AppTheme.FONT_BOLD);
        btnAccion.setFocusPainted(false);
        btnAccion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAccion.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnAccion.addActionListener(e -> mostrarFormulario(null));
        acciones.add(btnAccion);

        header.add(acciones, BorderLayout.EAST);

        // Submenú entidades + estado
        subMenu = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        subMenu.setBackground(AppTheme.BG_MAIN);

        lblEstado = new JLabel(" ");
        lblEstado.setFont(AppTheme.FONT_SMALL);
        lblEstado.setForeground(AppTheme.TEXT_MUTED);

        JPanel north = new JPanel(new BorderLayout(0, 8));
        north.setBackground(AppTheme.BG_MAIN);
        north.add(header, BorderLayout.NORTH);
        JPanel subWrap = new JPanel(new BorderLayout());
        subWrap.setBackground(AppTheme.BG_MAIN);
        subWrap.add(subMenu, BorderLayout.NORTH);
        subWrap.add(lblEstado, BorderLayout.SOUTH);
        north.add(subWrap, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        // Zona inferior: tabla o formulario
        bottomLayout = new CardLayout();
        bottomPanel = new JPanel(bottomLayout);
        bottomPanel.setBackground(AppTheme.BG_MAIN);

        tableScroll = new JScrollPane();
        tableScroll.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderColor: #e2e8f0; borderWidth: 1;");
        tableScroll.getViewport().setBackground(Color.WHITE);

        formContainer = new JPanel(new BorderLayout());
        formContainer.setBackground(AppTheme.BG_MAIN);

        bottomPanel.add(tableScroll, "tabla");
        bottomPanel.add(formContainer, "form");
        add(bottomPanel, BorderLayout.CENTER);

        mostrarTab("Productos");
    }

    // ------------------------------------------------------------------
    // Carga de datos
    // ------------------------------------------------------------------
    private void cargarDatosDesdeBD() {
        new SwingWorker<Void, Void>() {
            private Exception error;

            @Override
            protected Void doInBackground() {
                try {
                    productos = new ProductoDao().readAll();
                    categorias = new CategoriaDao().readAll();
                    empleados = new EmpleadoDao().readAll();
                    cargos = new CargoDao().readAll();
                } catch (Exception ex) {
                    error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    lblEstado.setText("No se pudieron cargar los datos de la base de datos.");
                    lblEstado.setForeground(AppTheme.STATUS_CRIT);
                    error.printStackTrace();
                } else {
                    lblEstado.setText(" ");
                }
                mostrarTab(tabActiva);
            }
        }.execute();
    }

    private void cargarMesasDemo() {
        mesas.clear();
        mesas.add(new String[]{"Mesa 01", "4", "Libre"});
        mesas.add(new String[]{"Mesa 02", "4", "Ocupada"});
        mesas.add(new String[]{"Mesa 03", "2", "Libre"});
        mesas.add(new String[]{"Mesa 04", "4", "Ocupada"});
        mesas.add(new String[]{"Mesa 05", "6", "Libre"});
        mesas.add(new String[]{"Mesa 06", "4", "Ocupada"});
        mesas.add(new String[]{"Mesa 07", "4", "Libre"});
        mesas.add(new String[]{"Mesa 08", "2", "Libre"});
        mesas.add(new String[]{"Mesa 09", "8", "Ocupada"});
        mesas.add(new String[]{"Mesa 10", "4", "Libre"});
        mesas.add(new String[]{"Mesa 11", "4", "Libre"});
        mesas.add(new String[]{"Mesa 12", "6", "Libre"});
    }

    private void cargarInventarioDemo() {
        inventario.clear();
        inventario.add(new String[]{"#INV-101", "Pan de Hamburguesa", "Panadería", "85", "30", "Unidades", "Óptimo"});
        inventario.add(new String[]{"#INV-102", "Carne de Res Molida 150g", "Carnes", "12", "10", "Kilogramos", "Óptimo"});
        inventario.add(new String[]{"#INV-103", "Queso Cheddar rebanado", "Lácteos", "40", "20", "Rebanadas", "Óptimo"});
        inventario.add(new String[]{"#INV-104", "Papa Blanca", "Verduras", "8", "15", "Kilogramos", "Bajo"});
        inventario.add(new String[]{"#INV-105", "Pechuga de Pollo", "Aves", "15", "8", "Kilogramos", "Óptimo"});
        inventario.add(new String[]{"#INV-106", "Limón sutil", "Verduras", "3", "5", "Kilogramos", "Crítico"});
        inventario.add(new String[]{"#INV-107", "Cerveza Artesanal 330ml", "Bebidas", "24", "12", "Botellas", "Óptimo"});
        inventario.add(new String[]{"#INV-108", "Café en Grano", "Bebidas", "4", "6", "Kilogramos", "Bajo"});
    }

    // ------------------------------------------------------------------
    // Pestañas y tabla
    // ------------------------------------------------------------------
    private void mostrarTab(String tab) {
        tabActiva = tab;
        actualizarSubmenu();
        actualizarBotonAccion();
        tableScroll.setViewportView(crearTabla(tab));
        bottomLayout.show(bottomPanel, "tabla");
    }

    private void actualizarSubmenu() {
        subMenu.removeAll();
        String[] tabs = {"Productos", "Mesas", "Inventario", "Empleados"};
        for (String tab : tabs) {
            JButton b = new JButton(tab + " (" + contar(tab) + ")");
            b.setFont(AppTheme.FONT_BOLD);
            b.setFocusPainted(false);
            b.setCursor(new Cursor(Cursor.HAND_CURSOR));
            if (tab.equals(tabActiva)) {
                b.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 8; background: #ffffff; foreground: #ea580c; borderColor: #ea580c;");
            } else {
                b.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 8; background: #ffffff; foreground: #64748b; borderColor: #e2e8f0;");
            }
            b.addActionListener(e -> mostrarTab(tab));
            subMenu.add(b);
        }
        subMenu.revalidate();
        subMenu.repaint();
    }

    private int contar(String tab) {
        switch (tab) {
            case "Productos":
                return productos.size();
            case "Mesas":
                return mesas.size();
            case "Inventario":
                return inventario.size();
            case "Empleados":
                return empleados.size();
            default:
                return 0;
        }
    }

    private void actualizarBotonAccion() {
        boolean esProductos = "Productos".equals(tabActiva);
        btnCombo.setVisible(esProductos);
        switch (tabActiva) {
            case "Productos":
                btnAccion.setText("+ Nuevo Producto");
                break;
            case "Mesas":
                btnAccion.setText("+ Nueva Mesa");
                break;
            case "Inventario":
                btnAccion.setText("+ Nuevo Insumo");
                break;
            case "Empleados":
                btnAccion.setText("+ Nuevo Empleado");
                break;
        }
    }

    private JTable crearTabla(String tab) {
        DefaultTableModel model;
        switch (tab) {
            case "Productos":
                model = modeloProductos();
                break;
            case "Mesas":
                model = new DefaultTableModel(new Object[]{"Mesa", "Capacidad", "Estado"}, 0) {
                    @Override
                    public boolean isCellEditable(int r, int c) { return false; }
                };
                for (String[] m : mesas) {
                    model.addRow(m);
                }
                break;
            case "Inventario":
                model = new DefaultTableModel(new Object[]{"Código", "Artículo / Ingrediente", "Categoría", "Stock", "Mínimo", "Unidad", "Estado"}, 0) {
                    @Override
                    public boolean isCellEditable(int r, int c) { return false; }
                };
                for (String[] i : inventario) {
                    model.addRow(i);
                }
                break;
            default:
                model = modeloEmpleados();
                break;
        }

        JTable table = new JTable(model);
        table.setRowHeight(38);
        table.setFont(AppTheme.FONT_REGULAR);
        table.getTableHeader().setFont(AppTheme.FONT_BOLD);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.setFillsViewportHeight(true);
        return table;
    }

    private DefaultTableModel modeloProductos() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Categoría", "Precio", "Tipo"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Producto p : productos) {
            String cat = p.getCategoria() != null ? p.getCategoria().getNombre() : "";
            String tipo = p instanceof org.example.ComboBuilder.Combo ? "Combo" : "Producto";
            model.addRow(new Object[]{
                    "#PRD-" + String.format("%03d", p.getId()),
                    p.getNombre(),
                    cat,
                    String.format("$%.2f", p.getPrecio()),
                    tipo
            });
        }
        return model;
    }

    private DefaultTableModel modeloEmpleados() {
        DefaultTableModel model = new DefaultTableModel(new Object[]{"ID", "Nombre", "Teléfono", "Cargo", "Sueldo"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Empleado e : empleados) {
            model.addRow(new Object[]{
                    "#EMP-" + String.format("%03d", e.getId()),
                    e.getNombre(),
                    e.getTelefono(),
                    e.getCargo() != null ? e.getCargo().getNombre() : "",
                    e.getCargo() != null ? String.format("$%.2f", e.getCargo().getSalarioBase()) : ""
            });
        }
        return model;
    }

    // ------------------------------------------------------------------
    // Formularios
    // ------------------------------------------------------------------
    private void mostrarFormulario(String tipo) {
        formContainer.removeAll();
        String titulo;
        JPanel form;
        if ("Combo".equals(tipo)) {
            titulo = "Registrar Combo";
            form = formularioCombo();
        } else if ("Mesas".equals(tabActiva)) {
            titulo = "Registrar Mesa";
            form = formularioMesa();
        } else if ("Inventario".equals(tabActiva)) {
            titulo = "Registrar Insumo";
            form = formularioInventario();
        } else if ("Empleados".equals(tabActiva)) {
            titulo = "Registrar Empleado";
            form = formularioEmpleado();
        } else {
            titulo = "Registrar Producto";
            form = formularioProducto();
        }

        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(AppTheme.FONT_SUBTITLE);
        lblTitulo.setForeground(AppTheme.TEXT_MAIN);
        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);

        formContainer.add(card, BorderLayout.NORTH);
        formContainer.revalidate();
        formContainer.repaint();
        bottomLayout.show(bottomPanel, "form");
    }

    private JPanel formularioProducto() {
        JTextField txtNombre = campo();
        JComboBox<Categoria> cbCategoria = comboBoxCategorias();
        JTextField txtPrecio = campo();

        JPanel form = formularioBase();
        form.add(fila("Nombre", txtNombre));
        form.add(fila("Categoría", cbCategoria));
        form.add(fila("Precio", txtPrecio));
        form.add(botonesFormulario(() -> {
            try {
                String nombre = txtNombre.getText().trim();
                Categoria cat = (Categoria) cbCategoria.getSelectedItem();
                BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
                if (nombre.isEmpty() || cat == null) {
                    throw new IllegalArgumentException("Complete nombre y categoría.");
                }
                new ProductoDao().create(new Producto(null, nombre, cat, precio));
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el producto: " + ex.getMessage());
            }
        }));
        return form;
    }

    private JPanel formularioCombo() {
        JTextField txtNombre = campo();
        JComboBox<Categoria> cbCategoria = comboBoxCategorias();
        JTextField txtPrecio = campo();

        DefaultListModel<Producto> modelo = new DefaultListModel<>();
        for (Producto p : productos) {
            if (!(p instanceof org.example.ComboBuilder.Combo)) {
                modelo.addElement(p);
            }
        }
        JList<Producto> lista = new JList<>(modelo);
        lista.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        lista.setVisibleRowCount(6);
        lista.setFont(AppTheme.FONT_REGULAR);
        lista.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Producto) {
                    Producto p = (Producto) value;
                    setText(p.getNombre() + "  ·  " + String.format("$%.2f", p.getPrecio()));
                }
                return this;
            }
        });
        JScrollPane scrollLista = new JScrollPane(lista);
        scrollLista.setPreferredSize(new Dimension(300, 140));

        JPanel form = formularioBase();
        form.add(fila("Nombre", txtNombre));
        form.add(fila("Categoría", cbCategoria));
        form.add(fila("Precio", txtPrecio));
        form.add(fila("Incluye", scrollLista));
        form.add(botonesFormulario(() -> {
            try {
                String nombre = txtNombre.getText().trim();
                Categoria cat = (Categoria) cbCategoria.getSelectedItem();
                BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
                List<Producto> seleccion = lista.getSelectedValuesList();
                if (nombre.isEmpty() || cat == null) {
                    throw new IllegalArgumentException("Complete nombre y categoría.");
                }
                if (seleccion.isEmpty()) {
                    throw new IllegalArgumentException("Seleccione al menos un producto para el combo.");
                }
                ComboBuilder builder = new ComboBuilder().nombre(nombre).categoria(cat).precio(precio);
                for (Producto p : seleccion) {
                    String c = p.getCategoria().getNombre().trim().toLowerCase();
                    switch (c) {
                        case "entrada":
                            builder.agregarEntrada(p, 1);
                            break;
                        case "acompañamiento":
                            builder.agregarAcompanamiento(p, 1);
                            break;
                        case "bebida":
                            builder.agregarBebida(p, 1);
                            break;
                        case "postre":
                            builder.agregarPostre(p, 1);
                            break;
                        default:
                            builder.agregarPrincipal(p, 1);
                            break;
                    }
                }
                new ProductoDao().create(builder.build());
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el combo: " + ex.getMessage());
            }
        }));
        return form;
    }

    private JPanel formularioEmpleado() {
        JTextField txtNombre = campo();
        JTextField txtTelefono = campo();
        JComboBox<Cargo> cbCargo = new JComboBox<>(cargos.toArray(new Cargo[0]));
        cbCargo.setPreferredSize(new Dimension(300, 30));
        cbCargo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Cargo) {
                    setText(((Cargo) value).getNombre());
                }
                return this;
            }
        });

        JPanel form = formularioBase();
        form.add(fila("Nombre", txtNombre));
        form.add(fila("Teléfono", txtTelefono));
        form.add(fila("Cargo", cbCargo));
        form.add(botonesFormulario(() -> {
            try {
                String nombre = txtNombre.getText().trim();
                String telefono = txtTelefono.getText().trim();
                Cargo cargo = (Cargo) cbCargo.getSelectedItem();
                if (nombre.isEmpty() || telefono.isEmpty() || cargo == null) {
                    throw new IllegalArgumentException("Complete nombre, teléfono y cargo.");
                }
                new EmpleadoDao().create(EmpleadoFactory.crearEmpleado(0, nombre, telefono, cargo));
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el empleado: " + ex.getMessage());
            }
        }));
        return form;
    }

    private JPanel formularioMesa() {
        JTextField txtNombre = campo();
        JTextField txtCapacidad = campo();
        JComboBox<String> cbEstado = new JComboBox<>(new String[]{"Libre", "Ocupada"});
        cbEstado.setPreferredSize(new Dimension(300, 30));

        JPanel form = formularioBase();
        form.add(fila("Mesa", txtNombre));
        form.add(fila("Capacidad", txtCapacidad));
        form.add(fila("Estado", cbEstado));
        form.add(fila("Aviso", etiqueta("Sin DAO/tabla de mesas: se agrega solo en memoria.")));
        form.add(botonesFormulario(() -> {
            String nombre = txtNombre.getText().trim();
            String capacidad = txtCapacidad.getText().trim();
            if (nombre.isEmpty() || capacidad.isEmpty()) {
                error("Complete el nombre y la capacidad de la mesa.");
                return;
            }
            mesas.add(new String[]{nombre, capacidad, (String) cbEstado.getSelectedItem()});
            mostrarTab("Mesas");
        }));
        return form;
    }

    private JPanel formularioInventario() {
        JTextField txtCodigo = campo();
        JTextField txtArticulo = campo();
        JTextField txtCategoria = campo();
        JTextField txtStock = campo();
        JTextField txtMinimo = campo();
        JTextField txtUnidad = campo();

        JPanel form = formularioBase();
        form.add(fila("Código", txtCodigo));
        form.add(fila("Artículo", txtArticulo));
        form.add(fila("Categoría", txtCategoria));
        form.add(fila("Stock", txtStock));
        form.add(fila("Stock mínimo", txtMinimo));
        form.add(fila("Unidad", txtUnidad));
        form.add(fila("Aviso", etiqueta("Sin DAO/tabla de inventario: se agrega solo en memoria.")));
        form.add(botonesFormulario(() -> {
            try {
                String codigo = txtCodigo.getText().trim();
                String articulo = txtArticulo.getText().trim();
                String categoria = txtCategoria.getText().trim();
                int stock = Integer.parseInt(txtStock.getText().trim());
                int minimo = Integer.parseInt(txtMinimo.getText().trim());
                String unidad = txtUnidad.getText().trim();
                if (codigo.isEmpty() || articulo.isEmpty() || unidad.isEmpty()) {
                    throw new IllegalArgumentException("Complete código, artículo y unidad.");
                }
                String estado = stock >= minimo ? "Óptimo" : "Bajo";
                inventario.add(new String[]{codigo, articulo, categoria,
                        String.valueOf(stock), String.valueOf(minimo), unidad, estado});
                mostrarTab("Inventario");
            } catch (NumberFormatException ex) {
                error("Stock y stock mínimo deben ser números enteros.");
            } catch (IllegalArgumentException ex) {
                error(ex.getMessage());
            }
        }));
        return form;
    }

    // ------------------------------------------------------------------
    // Helpers de UI
    // ------------------------------------------------------------------
    private JPanel formularioBase() {
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(Color.WHITE);
        form.setBorder(new EmptyBorder(4, 0, 0, 0));
        return form;
    }

    private JPanel fila(String etiqueta, JComponent componente) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(AppTheme.FONT_BOLD);
        lbl.setForeground(AppTheme.TEXT_MAIN);
        lbl.setPreferredSize(new Dimension(110, 22));
        row.add(lbl);
        row.add(componente);
        return row;
    }

    private JTextField campo() {
        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(300, 30));
        txt.setFont(AppTheme.FONT_REGULAR);
        return txt;
    }

    private JLabel etiqueta(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(AppTheme.FONT_SMALL);
        lbl.setForeground(AppTheme.TEXT_MUTED);
        return lbl;
    }

    private JComboBox<Categoria> comboBoxCategorias() {
        JComboBox<Categoria> cb = new JComboBox<>(categorias.toArray(new Categoria[0]));
        cb.setPreferredSize(new Dimension(300, 30));
        cb.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Categoria) {
                    setText(((Categoria) value).getNombre());
                }
                return this;
            }
        });
        return cb;
    }

    private JPanel botonesFormulario(Runnable guardar) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setFont(AppTheme.FONT_BOLD);
        btnGuardar.setPreferredSize(new Dimension(120, 36));
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnGuardar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnGuardar.addActionListener(e -> guardar.run());

        JButton btnCancelar = new JButton("Cancelar");
        btnCancelar.setFont(AppTheme.FONT_BOLD);
        btnCancelar.setPreferredSize(new Dimension(120, 36));
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCancelar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        btnCancelar.addActionListener(e -> mostrarTab(tabActiva));

        row.add(btnGuardar);
        row.add(btnCancelar);
        return row;
    }

    private void error(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Mantenimiento", JOptionPane.ERROR_MESSAGE);
    }
}
