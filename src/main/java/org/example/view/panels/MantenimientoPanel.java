package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.comboBuilder.ComboBuilder;
import org.example.comboBuilder.ComboDetalle;
import org.example.empleadoFactoryMethod.Cargo;
import org.example.empleadoFactoryMethod.Empleado;
import org.example.empleadoFactoryMethod.EmpleadoFactory;
import org.example.controller.CargoController;
import org.example.controller.CategoriaController;
import org.example.controller.EmpleadoController;
import org.example.controller.MesaController;
import org.example.controller.ProductoController;
import org.example.controller.SucursalController;
import org.example.controller.UsuarioController;
import org.example.entity.Categoria;
import org.example.entity.Mesa;
import org.example.entity.Producto;
import org.example.entity.RolSistema;
import org.example.entity.Sucursal;
import org.example.entity.Usuario;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.text.Normalizer;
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
    private List<Mesa> mesas = new ArrayList<>();
    private List<Usuario> usuarios = new ArrayList<>();
    private List<Sucursal> sucursales = new ArrayList<>();
    private final List<String[]> inventario = new ArrayList<>();
    private JButton btnDesactivarMesa;
    private JButton btnAsignarMesero;
    private JButton btnEstadoUsuario;
    private JComboBox<Empleado> cbEmpleadosMesero;

    public MantenimientoPanel() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        cargarInventarioDemo();
        initUI();
        AppTheme.styleComboBoxes(this);
        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                cargarDatosDesdeBD();
            }
        });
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
        btnAccion.addActionListener(e -> {
            if ("Mesas".equals(tabActiva)) {
                crearMesa();
            } else {
                mostrarFormulario(null);
            }
        });
        acciones.add(btnAccion);

        btnDesactivarMesa = botonSecundario("Desactivar");
        btnDesactivarMesa.addActionListener(e -> desactivarMesa());
        acciones.add(btnDesactivarMesa);

        cbEmpleadosMesero = new JComboBox<>();
        cbEmpleadosMesero.setPreferredSize(new Dimension(180, 34));
        cbEmpleadosMesero.setFont(AppTheme.FONT_REGULAR);
        cbEmpleadosMesero.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Empleado) {
                    setText(((Empleado) value).getNombre());
                }
                return this;
            }
        });
        acciones.add(cbEmpleadosMesero);

        btnAsignarMesero = botonSecundario("Asignar mesero");
        btnAsignarMesero.addActionListener(e -> asignarMesero());
        acciones.add(btnAsignarMesero);

        btnEstadoUsuario = botonSecundario("Activar / Desactivar");
        btnEstadoUsuario.addActionListener(e -> cambiarEstadoUsuario());
        acciones.add(btnEstadoUsuario);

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
                    productos = new ProductoController().ProductoListar();
                    categorias = new CategoriaController().CategoriaListar();
                    empleados = new EmpleadoController().EmpleadoListar();
                    cargos = new CargoController().CargoListar();
                    mesas = new MesaController().MesaListar();
                    sucursales = new SucursalController().SucursalListarActivas();
                    usuarios = cargarUsuariosSeguro();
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
                actualizarSelectorMeseros();
                mostrarTab(tabActiva);
            }
        }.execute();
    }

    private void actualizarSelectorMeseros() {
        DefaultComboBoxModel<Empleado> model = new DefaultComboBoxModel<>();
        for (Empleado e : empleados) {
            String cargo = e.getCargo() != null ? e.getCargo().getNombre() : null;
            if (cargo != null && "mesero".equalsIgnoreCase(cargo.trim())) {
                model.addElement(e);
            }
        }
        cbEmpleadosMesero.setModel(model);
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
        String[] tabs = {"Productos", "Mesas", "Inventario", "Empleados", "Usuarios"};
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
            case "Usuarios":
                return usuarios.size();
            default:
                return 0;
        }
    }

    private void actualizarBotonAccion() {
        boolean esProductos = "Productos".equals(tabActiva);
        boolean esMesas = "Mesas".equals(tabActiva);
        boolean esUsuarios = "Usuarios".equals(tabActiva);
        btnCombo.setVisible(esProductos);
        btnDesactivarMesa.setVisible(esMesas);
        cbEmpleadosMesero.setVisible(esMesas);
        btnAsignarMesero.setVisible(esMesas);
        btnEstadoUsuario.setVisible(esUsuarios);
        switch (tabActiva) {
            case "Productos":
                btnAccion.setText("+ Nuevo Producto");
                break;
            case "Mesas":
                btnAccion.setText("Crear Mesa");
                break;
            case "Inventario":
                btnAccion.setText("+ Nuevo Insumo");
                break;
            case "Empleados":
                btnAccion.setText("+ Nuevo Empleado");
                break;
            case "Usuarios":
                btnAccion.setText("+ Nuevo Usuario");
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
                model = new DefaultTableModel(new Object[]{"Nombre", "Estado", "Mesero asignado"}, 0) {
                    @Override
                    public boolean isCellEditable(int r, int c) { return false; }
                };
                for (Mesa m : mesas) {
                    model.addRow(new Object[]{
                            "Mesa " + m.getNumero(),
                            m.isActiva() ? "Activa" : "Inactiva",
                            m.getMesero() != null ? m.getMesero().getNombre() : ""
                    });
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
            case "Usuarios":
                model = modeloUsuarios();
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
            String tipo = p instanceof org.example.comboBuilder.Combo ? "Combo" : "Producto";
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

    private List<Usuario> cargarUsuariosSeguro() {
        try {
            return new UsuarioController().listarUsuarios();
        } catch (Exception ex) {
            return new ArrayList<>();
        }
    }

    private DefaultTableModel modeloUsuarios() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{"ID", "Usuario", "Nombre", "Rol", "Sede asignada", "Estado"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Usuario u : usuarios) {
            String nombreSede = "Todas (Multi-sede)";
            if (u.getIdSucursal() != null) {
                nombreSede = "Sede #" + u.getIdSucursal();
                for (Sucursal s : sucursales) {
                    if (s.getId() != null && s.getId().equals(u.getIdSucursal())) {
                        nombreSede = s.getNombre();
                        break;
                    }
                }
            }
            model.addRow(new Object[]{
                    "#USR-" + String.format("%03d", u.getId()),
                    u.getUsername(),
                    u.getNombreMostrar(),
                    u.getRol().getEtiqueta(),
                    nombreSede,
                    u.isActivo() ? "Activo" : "Inactivo"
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
        } else if ("Inventario".equals(tabActiva)) {
            titulo = "Registrar Insumo";
            form = formularioInventario();
        } else if ("Empleados".equals(tabActiva)) {
            titulo = "Registrar Empleado";
            form = formularioEmpleado();
        } else if ("Usuarios".equals(tabActiva)) {
            titulo = "Registrar Usuario de Acceso";
            form = formularioUsuario();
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
        AppTheme.styleComboBoxes(card);

        JScrollPane scrollForm = new JScrollPane(card);
        scrollForm.setBorder(BorderFactory.createEmptyBorder());
        scrollForm.getViewport().setBackground(AppTheme.BG_MAIN);
        scrollForm.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        formContainer.removeAll();
        formContainer.add(scrollForm, BorderLayout.CENTER);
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
                new ProductoController().ProductoAdicionar(new Producto(null, nombre, cat, precio));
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

        DefaultComboBoxModel<Producto> modeloDisponibles = new DefaultComboBoxModel<>();
        for (Producto p : productos) {
            if (!(p instanceof org.example.comboBuilder.Combo)) {
                modeloDisponibles.addElement(p);
            }
        }
        JComboBox<Producto> cbProducto = new JComboBox<>(modeloDisponibles);
        cbProducto.setPreferredSize(new Dimension(300, 34));
        cbProducto.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Producto) {
                    Producto p = (Producto) value;
                    setText(p.getNombre() + "  ·  " + String.format("$%.2f", p.getPrecio()) + "  ·  " + grupoCategoria(p));
                }
                return this;
            }
        });

        JLabel lblCatProducto = etiqueta("Categoría: —");
        lblCatProducto.setFont(AppTheme.FONT_BOLD);
        JSpinner spCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
        spCantidad.setPreferredSize(new Dimension(110, 44));
        spCantidad.setFont(AppTheme.FONT_REGULAR.deriveFont(15f));

        List<ComboDetalle> agregados = new ArrayList<>();
        DefaultListModel<ComboDetalle> modeloAgregados = new DefaultListModel<>();
        JList<ComboDetalle> listaAgregados = new JList<>(modeloAgregados);
        listaAgregados.setFont(AppTheme.FONT_REGULAR);
        listaAgregados.setCellRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof ComboDetalle) {
                    ComboDetalle d = (ComboDetalle) value;
                    setText(d.getCantidad() + "x " + d.getProducto().getNombre() + "  ·  " + grupoCategoria(d.getProducto()));
                }
                return this;
            }
        });
        JScrollPane scrollAgregados = new JScrollPane(listaAgregados);
        scrollAgregados.setPreferredSize(new Dimension(0, 180));

        JPanel resumen = new JPanel();
        resumen.setLayout(new BoxLayout(resumen, BoxLayout.Y_AXIS));
        resumen.setBackground(Color.WHITE);

        Runnable actualizarCat = () -> {
            Producto p = (Producto) cbProducto.getSelectedItem();
            if (p == null) {
                lblCatProducto.setText("Categoría: —");
                lblCatProducto.setForeground(AppTheme.TEXT_MUTED);
            } else {
                String grupo = grupoCategoria(p);
                lblCatProducto.setText("Categoría: " + grupo);
                lblCatProducto.setForeground(colorGrupo(grupo));
            }
        };
        cbProducto.addActionListener(e -> actualizarCat.run());

        JButton btnAgregar = botonSecundario("+ Añadir");
        btnAgregar.addActionListener(e -> {
            Producto p = (Producto) cbProducto.getSelectedItem();
            if (p == null) {
                error("No hay productos disponibles para agregar.");
                return;
            }
            int cantidad = (Integer) spCantidad.getValue();
            int idx = indiceProducto(agregados, p);
            if (idx >= 0) {
                // combo_detalle tiene PK (idcombo, idproducto): acumulamos la cantidad
                ComboDetalle fusionado = new ComboDetalle(p, agregados.get(idx).getCantidad() + cantidad);
                agregados.set(idx, fusionado);
                modeloAgregados.set(idx, fusionado);
            } else {
                ComboDetalle d = new ComboDetalle(p, cantidad);
                agregados.add(d);
                modeloAgregados.addElement(d);
            }
            actualizarResumen(resumen, agregados);
            spCantidad.setValue(1);
        });

        JButton btnQuitar = botonSecundario("Quitar seleccionado");
        btnQuitar.addActionListener(e -> {
            int idx = listaAgregados.getSelectedIndex();
            if (idx >= 0) {
                agregados.remove(idx);
                modeloAgregados.remove(idx);
                actualizarResumen(resumen, agregados);
            }
        });

        JPanel izq = new JPanel(new BorderLayout(0, 8));
        izq.setBackground(Color.WHITE);
        JLabel tIzq = new JLabel("Productos agregados al combo");
        tIzq.setFont(AppTheme.FONT_BOLD);
        tIzq.setForeground(AppTheme.TEXT_MAIN);
        izq.add(tIzq, BorderLayout.NORTH);
        izq.add(scrollAgregados, BorderLayout.CENTER);
        izq.add(btnQuitar, BorderLayout.SOUTH);

        JPanel der = new JPanel(new BorderLayout(0, 8));
        der.setBackground(Color.WHITE);
        JLabel tDer = new JLabel("Resumen por categoría");
        tDer.setFont(AppTheme.FONT_BOLD);
        tDer.setForeground(AppTheme.TEXT_MAIN);
        JScrollPane scrollResumen = new JScrollPane(resumen);
        scrollResumen.setBorder(BorderFactory.createEmptyBorder());
        scrollResumen.getViewport().setBackground(Color.WHITE);
        der.add(tDer, BorderLayout.NORTH);
        der.add(scrollResumen, BorderLayout.CENTER);

        JPanel columnas = new JPanel(new GridLayout(1, 2, 16, 0));
        columnas.setBackground(Color.WHITE);
        columnas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 250));
        columnas.add(izq);
        columnas.add(der);

        JPanel filaCantidad = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        filaCantidad.setBackground(Color.WHITE);
        filaCantidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        JLabel lblCantidad = new JLabel("Cantidad");
        lblCantidad.setFont(AppTheme.FONT_BOLD);
        lblCantidad.setForeground(AppTheme.TEXT_MAIN);
        lblCantidad.setPreferredSize(new Dimension(110, 22));
        filaCantidad.add(lblCantidad);
        filaCantidad.add(spCantidad);
        filaCantidad.add(btnAgregar);
        filaCantidad.add(Box.createHorizontalStrut(18));
        filaCantidad.add(lblCatProducto);

        JPanel form = formularioBase();
        form.add(filaDoble("Nombre", txtNombre, "Precio", txtPrecio));
        form.add(fila("Categoría", cbCategoria));
        form.add(fila("Producto", cbProducto));
        form.add(filaCantidad);
        form.add(columnas);
        form.add(botonesFormulario(() -> {
            try {
                String nombre = txtNombre.getText().trim();
                Categoria cat = (Categoria) cbCategoria.getSelectedItem();
                BigDecimal precio = new BigDecimal(txtPrecio.getText().trim());
                if (nombre.isEmpty() || cat == null) {
                    throw new IllegalArgumentException("Complete nombre y categoría.");
                }
                if (agregados.isEmpty()) {
                    throw new IllegalArgumentException("Agregue al menos un producto al combo.");
                }
                ComboBuilder builder = new ComboBuilder().nombre(nombre).categoria(cat).precio(precio);
                for (ComboDetalle d : agregados) {
                    Producto p = d.getProducto();
                    switch (grupoCategoria(p)) {
                        case "Entradas":
                            builder.agregarEntrada(p, d.getCantidad());
                            break;
                        case "Acompañamientos":
                            builder.agregarAcompanamiento(p, d.getCantidad());
                            break;
                        case "Bebidas":
                            builder.agregarBebida(p, d.getCantidad());
                            break;
                        case "Postres":
                            builder.agregarPostre(p, d.getCantidad());
                            break;
                        default:
                            builder.agregarPrincipal(p, d.getCantidad());
                            break;
                    }
                }
                new ProductoController().ProductoAdicionar(builder.build());
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el combo: " + ex.getMessage());
            }
        }));

        actualizarCat.run();
        actualizarResumen(resumen, agregados);
        return form;
    }

    private void actualizarResumen(JPanel resumen, List<ComboDetalle> items) {
        resumen.removeAll();
        String[] orden = {"Entradas", "Platos principales", "Acompañamientos", "Bebidas", "Postres", "Otros"};
        boolean hay = false;
        for (String grupo : orden) {
            List<ComboDetalle> delGrupo = new ArrayList<>();
            for (ComboDetalle d : items) {
                if (grupo.equals(grupoCategoria(d.getProducto()))) {
                    delGrupo.add(d);
                }
            }
            if (delGrupo.isEmpty()) {
                continue;
            }
            hay = true;
            int total = 0;
            for (ComboDetalle d : delGrupo) {
                total += d.getCantidad();
            }
            JLabel titulo = new JLabel("● " + grupo + " (" + total + ")");
            titulo.setFont(AppTheme.FONT_BOLD);
            titulo.setForeground(colorGrupo(grupo));
            resumen.add(titulo);
            resumen.add(Box.createVerticalStrut(2));
            for (ComboDetalle d : delGrupo) {
                JLabel linea = new JLabel("     " + d.getCantidad() + "x " + d.getProducto().getNombre());
                linea.setFont(AppTheme.FONT_SMALL);
                linea.setForeground(AppTheme.TEXT_MUTED);
                resumen.add(linea);
            }
            resumen.add(Box.createVerticalStrut(10));
        }
        if (!hay) {
            resumen.add(etiqueta("Aún no hay productos agregados."));
        }
        resumen.revalidate();
        resumen.repaint();
    }

    private int indiceProducto(List<ComboDetalle> items, Producto p) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProducto().getId().equals(p.getId())) {
                return i;
            }
        }
        return -1;
    }

    private Color colorGrupo(String grupo) {
        switch (grupo) {
            case "Entradas":
                return new Color(0x2563eb);
            case "Platos principales":
                return new Color(0xea580c);
            case "Acompañamientos":
                return new Color(0x16a34a);
            case "Bebidas":
                return new Color(0x0891b2);
            case "Postres":
                return new Color(0xdb2777);
            default:
                return new Color(0x64748b);
        }
    }

    private String grupoCategoria(Producto p) {
        String nombre = p.getCategoria() != null ? p.getCategoria().getNombre() : "";
        String limpio = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();
        switch (limpio) {
            case "entrada":
                return "Entradas";
            case "principal":
                return "Platos principales";
            case "acompanamiento":
                return "Acompañamientos";
            case "bebida":
                return "Bebidas";
            case "postre":
                return "Postres";
            default:
                return "Otros";
        }
    }

    private JButton botonSecundario(String texto) {
        JButton b = new JButton(texto);
        b.setFont(AppTheme.FONT_BOLD);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(140, 44));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0a3d62; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        return b;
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
                new EmpleadoController().EmpleadoAdicionar(EmpleadoFactory.crearEmpleado(0, nombre, telefono, cargo));
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el empleado: " + ex.getMessage());
            }
        }));
        return form;
    }

    private JPanel formularioUsuario() {
        JTextField txtUsername = campo();
        JPasswordField txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(300, 30));
        txtPassword.setFont(AppTheme.FONT_REGULAR);
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");

        JTextField txtNombre = campo();
        JComboBox<RolSistema> cbRol = new JComboBox<>(RolSistema.values());
        cbRol.setPreferredSize(new Dimension(300, 30));

        DefaultComboBoxModel<Sucursal> sucModel = new DefaultComboBoxModel<>();
        sucModel.addElement(null);
        for (Sucursal s : sucursales) {
            sucModel.addElement(s);
        }
        JComboBox<Sucursal> cbSucursal = new JComboBox<>(sucModel);
        cbSucursal.setPreferredSize(new Dimension(300, 30));
        cbSucursal.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                setText(value instanceof Sucursal ? ((Sucursal) value).getNombre() : "Todas (Multi-sede)");
                return this;
            }
        });

        JPanel form = formularioBase();
        form.add(fila("Usuario", txtUsername));
        form.add(fila("Contraseña", txtPassword));
        form.add(fila("Nombre visible", txtNombre));
        form.add(fila("Rol", cbRol));
        form.add(fila("Sucursal", cbSucursal));
        form.add(botonesFormulario(() -> {
            try {
                String username = txtUsername.getText().trim();
                String password = new String(txtPassword.getPassword());
                String nombre = txtNombre.getText().trim();
                RolSistema rol = (RolSistema) cbRol.getSelectedItem();
                Sucursal suc = (Sucursal) cbSucursal.getSelectedItem();
                Long idSuc = suc != null ? suc.getId() : null;
                new UsuarioController().crearUsuario(username, password, nombre, rol, idSuc, null);
                cargarDatosDesdeBD();
            } catch (Exception ex) {
                error("No se pudo registrar el usuario: " + ex.getMessage());
            }
        }));
        return form;
    }

    private void cambiarEstadoUsuario() {
        Component view = tableScroll.getViewport().getView();
        if (!(view instanceof JTable)) {
            return;
        }
        int fila = ((JTable) view).getSelectedRow();
        if (fila < 0 || fila >= usuarios.size()) {
            error("Seleccione un usuario de la tabla.");
            return;
        }
        Usuario seleccionado = usuarios.get(fila);
        try {
            new UsuarioController().cambiarEstado(seleccionado.getId(), !seleccionado.isActivo());
            cargarDatosDesdeBD();
        } catch (Exception ex) {
            error("No se pudo actualizar el estado del usuario: " + ex.getMessage());
        }
    }

    private void crearMesa() {
        try {
            new MesaController().MesaCrear(4);
            cargarDatosDesdeBD();
        } catch (Exception ex) {
            error("No se pudo crear o reactivar la mesa: " + ex.getMessage());
        }
    }

    private void desactivarMesa() {
        Mesa mesa = mesaSeleccionada();
        if (mesa == null) {
            error("Seleccione una mesa.");
            return;
        }
        try {
            new MesaController().MesaDesactivar(mesa);
            cargarDatosDesdeBD();
        } catch (Exception ex) {
            error("No se pudo desactivar la mesa: " + ex.getMessage());
        }
    }

    private void asignarMesero() {
        Mesa mesa = mesaSeleccionada();
        Empleado empleado = (Empleado) cbEmpleadosMesero.getSelectedItem();
        if (mesa == null) {
            error("Seleccione una mesa.");
            return;
        }
        if (empleado == null) {
            error("Seleccione un mesero.");
            return;
        }
        try {
            new MesaController().MesaAsignarMesero(mesa, empleado);
            cargarDatosDesdeBD();
        } catch (Exception ex) {
            error("No se pudo asignar el mesero: " + ex.getMessage());
        }
    }

    private Mesa mesaSeleccionada() {
        JTable table = (JTable) tableScroll.getViewport().getView();
        if (table == null) {
            return null;
        }
        int fila = table.getSelectedRow();
        if (fila < 0) {
            return null;
        }
        int modelo = table.convertRowIndexToModel(fila);
        if (modelo < 0 || modelo >= mesas.size()) {
            return null;
        }
        return mesas.get(modelo);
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
        // La altura se adapta al componente para no recortar combos grandes
        int alto = Math.max(44, componente.getPreferredSize().height + 16);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));
        JLabel lbl = new JLabel(etiqueta);
        lbl.setFont(AppTheme.FONT_BOLD);
        lbl.setForeground(AppTheme.TEXT_MAIN);
        lbl.setPreferredSize(new Dimension(110, 22));
        row.add(lbl);
        row.add(componente);
        return row;
    }

    private JPanel filaDoble(String etiqueta1, JComponent c1, String etiqueta2, JComponent c2) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        row.setBackground(Color.WHITE);
        int alto = Math.max(c1.getPreferredSize().height, c2.getPreferredSize().height) + 16;
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, alto));

        JLabel l1 = new JLabel(etiqueta1);
        l1.setFont(AppTheme.FONT_BOLD);
        l1.setForeground(AppTheme.TEXT_MAIN);
        l1.setPreferredSize(new Dimension(110, 22));

        JLabel l2 = new JLabel(etiqueta2);
        l2.setFont(AppTheme.FONT_BOLD);
        l2.setForeground(AppTheme.TEXT_MAIN);
        l2.setPreferredSize(new Dimension(60, 22));

        row.add(l1);
        row.add(c1);
        row.add(Box.createHorizontalStrut(24));
        row.add(l2);
        row.add(c2);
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
