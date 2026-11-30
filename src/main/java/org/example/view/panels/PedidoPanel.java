package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.Estructural.Decorator.BebidaGrandeDecorator;
import org.example.Estructural.Decorator.EmpaqueEspecialDecorator;
import org.example.Estructural.Decorator.PapasExtraDecorator;
import org.example.Estructural.Decorator.QuesoExtraDecorator;
import org.example.Estructural.Facade.PedidoFacade;
import org.example.Estructural.Facade.ResultadoPedido;
import org.example.canalVenta.CanalVenta;
import org.example.canalVenta.Delivery;
import org.example.canalVenta.Local;
import org.example.comboBuilder.Combo;
import org.example.comboBuilder.ComboDetalle;
import org.example.controller.ComboController;
import org.example.controller.MesaController;
import org.example.controller.ProductoController;
import org.example.descuento.SinDescuento;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.Efectivo;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class PedidoPanel extends JPanel {
    private static final CanalVenta CANAL_LLEVAR = () -> "Para llevar";

    private JPanel gridProductos;
    private JPanel listaComanda;
    private JLabel totalLabel;
    private JLabel lblEstadoProductos;
    private JLabel ordenTitulo;
    private JPanel mesaRow;
    private JComboBox<Mesa> cbMesa;
    private double currentTotal = 0.0;
    private JButton btnSalon, btnLlevar, btnDelivery;
    private JButton[] catButtons;
    private String categoriaActiva = "Todos";
    private List<Producto> productos = new ArrayList<>();
    private final List<DetallePedido> detalles = new ArrayList<>();
    private CanalVenta canalActual = new Local();

    private final org.example.memento.PedidoCaretaker caretaker = new org.example.memento.PedidoCaretaker();
    private final PedidoFacade pedidoFacade = new PedidoFacade();
    private JButton btnDeshacer;

    public void agregarPedidoObserver(org.example.observer.PedidoObserver observer) {
        pedidoFacade.suscribirObservador(observer);
    }

    private final ComboController comboController = new ComboController();
    private boolean cargandoCatalogo = false;

    public PedidoPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
        AppTheme.styleComboBoxes(this);
        cargarProductosDesdeBD();
        cargarMesasDesdeBD();
    }

    /** Vuelve a leer el catálogo (incluye combos) desde la base de datos. */
    public void recargarCatalogo() {
        cargarProductosDesdeBD();
    }

    /** Carga el catálogo con ProductoController.ProductoListar() sin bloquear el EDT. */
    private void cargarProductosDesdeBD() {
        if (cargandoCatalogo) {
            return;
        }
        cargandoCatalogo = true;
        new SwingWorker<List<Producto>, Void>() {
            @Override
            protected List<Producto> doInBackground() throws Exception {
                List<Producto> lista = new ProductoController().ProductoListar();
                // Ítems de los combos: una sola vez por carga, con caché
                comboController.ComboLimpiarCache();
                comboController.ComboPrecargarDetalles(lista);
                return lista;
            }

            @Override
            protected void done() {
                cargandoCatalogo = false;
                try {
                    productos = get();
                    lblEstadoProductos.setVisible(false);
                    mostrarProductos(categoriaActiva);
                } catch (Exception ex) {
                    lblEstadoProductos.setText("No se pudo cargar el catálogo desde la base de datos.");
                    lblEstadoProductos.setVisible(true);
                    mostrarProductos(categoriaActiva);
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    /** Carga solo mesas activas para el canal salón. */
    private void cargarMesasDesdeBD() {
        new SwingWorker<List<Mesa>, Void>() {
            @Override
            protected List<Mesa> doInBackground() throws Exception {
                return new MesaController().MesaListarActivas();
            }

            @Override
            protected void done() {
                try {
                    DefaultComboBoxModel<Mesa> model = new DefaultComboBoxModel<>();
                    for (Mesa m : get()) {
                        model.addElement(m);
                    }
                    cbMesa.setModel(model);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
                actualizarTituloOrden();
            }
        }.execute();
    }

    private void initUI() {
        // Izquierda: Categorías + Catálogo
        JPanel leftArea = new JPanel(new BorderLayout(0, 14));
        leftArea.setBackground(AppTheme.BG_MAIN);

        // Barra de Categorías
        JPanel catBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        catBar.setBackground(AppTheme.BG_MAIN);
        String[] cats = {"Todos", "Entradas", "Platos principales", "Menús", "Combos", "Bebidas", "Postres"};
        catButtons = new JButton[cats.length];
        for (int i = 0; i < cats.length; i++) {
            final String categoria = cats[i];
            JButton cBtn = new JButton(categoria);
            cBtn.setFont(AppTheme.FONT_BOLD);
            cBtn.setFocusPainted(false);
            cBtn.addActionListener(e -> {
                categoriaActiva = categoria;
                mostrarProductos(categoria);
            });
            catButtons[i] = cBtn;
            catBar.add(cBtn);
        }
        actualizarEstiloCategorias("Todos");
        leftArea.add(catBar, BorderLayout.NORTH);

        lblEstadoProductos = new JLabel("Cargando productos...");
        lblEstadoProductos.setFont(AppTheme.FONT_SMALL);
        lblEstadoProductos.setForeground(AppTheme.TEXT_MUTED);
        lblEstadoProductos.setBorder(new EmptyBorder(6, 2, 0, 0));
        leftArea.add(lblEstadoProductos, BorderLayout.SOUTH);

        // Grilla de Productos: 3 columnas por fila y alto uniforme
        gridProductos = new JPanel(new GridLayout(0, 3, 14, 14));
        gridProductos.setBackground(AppTheme.BG_MAIN);

        JPanel wrapperProductos = new JPanel(new BorderLayout());
        wrapperProductos.setBackground(AppTheme.BG_MAIN);
        wrapperProductos.add(gridProductos, BorderLayout.NORTH);

        JScrollPane scrollProductos = new JScrollPane(wrapperProductos);
        scrollProductos.setBorder(BorderFactory.createEmptyBorder());
        scrollProductos.getViewport().setBackground(AppTheme.BG_MAIN);
        scrollProductos.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        leftArea.add(scrollProductos, BorderLayout.CENTER);
        add(leftArea, BorderLayout.CENTER);

        // Panel Comanda Lateral
        JPanel rightOrder = new JPanel(new BorderLayout(0, 12));
        rightOrder.setPreferredSize(new Dimension(340, 0));
        rightOrder.setBackground(Color.WHITE);
        rightOrder.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        rightOrder.setBorder(new EmptyBorder(16, 16, 16, 16));

        // Encabezado
        JPanel headerOrder = new JPanel(new BorderLayout(0, 10));
        headerOrder.setBackground(Color.WHITE);

        ordenTitulo = new JLabel("Nueva orden");
        ordenTitulo.setFont(AppTheme.FONT_TITLE);
        ordenTitulo.setForeground(AppTheme.TEXT_MAIN);
        headerOrder.add(ordenTitulo, BorderLayout.NORTH);

        // Selector Salón / Para llevar / Delivery
        JPanel typeBar = new JPanel(new GridLayout(1, 3, 8, 0));
        typeBar.setBackground(Color.WHITE);
        btnSalon = new JButton("Salón");
        btnLlevar = new JButton("Para llevar");
        btnDelivery = new JButton("Delivery");

        styleTypeBtn(btnSalon, true);
        styleTypeBtn(btnLlevar, false);
        styleTypeBtn(btnDelivery, false);

        btnSalon.addActionListener(e -> seleccionarCanal(new Local(), btnSalon));
        btnLlevar.addActionListener(e -> seleccionarCanal(CANAL_LLEVAR, btnLlevar));
        btnDelivery.addActionListener(e -> seleccionarCanal(new Delivery(), btnDelivery));

        typeBar.add(btnSalon);
        typeBar.add(btnLlevar);
        typeBar.add(btnDelivery);
        headerOrder.add(typeBar, BorderLayout.CENTER);

        // Selector de mesa destino (solo canal salón)
        mesaRow = new JPanel(new BorderLayout(8, 0));
        mesaRow.setBackground(Color.WHITE);
        JLabel lblMesa = new JLabel("Mesa destino");
        lblMesa.setFont(AppTheme.FONT_SMALL);
        lblMesa.setForeground(AppTheme.TEXT_MUTED);

        cbMesa = new JComboBox<>();
        cbMesa.setPreferredSize(new Dimension(150, 30));
        cbMesa.setFont(AppTheme.FONT_REGULAR);
        cbMesa.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> l, Object value, int index, boolean sel, boolean focus) {
                super.getListCellRendererComponent(l, value, index, sel, focus);
                if (value instanceof Mesa) {
                    setText("Mesa " + ((Mesa) value).getNumero());
                }
                return this;
            }
        });
        cbMesa.addActionListener(e -> {
            actualizarTituloOrden();
            refrescarComanda();
        });

        mesaRow.add(lblMesa, BorderLayout.WEST);
        mesaRow.add(cbMesa, BorderLayout.CENTER);
        headerOrder.add(mesaRow, BorderLayout.SOUTH);

        rightOrder.add(headerOrder, BorderLayout.NORTH);

        // Lista de items
        listaComanda = new JPanel();
        listaComanda.setLayout(new BoxLayout(listaComanda, BoxLayout.Y_AXIS));
        listaComanda.setBackground(Color.WHITE);

        JScrollPane scroll = new JScrollPane(listaComanda);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        rightOrder.add(scroll, BorderLayout.CENTER);

        // Footer Total y Botón
        JPanel footerOrder = new JPanel(new BorderLayout(0, 12));
        footerOrder.setBackground(Color.WHITE);

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setBackground(Color.WHITE);
        JLabel lblTotalT = new JLabel("Total:");
        lblTotalT.setFont(AppTheme.FONT_BOLD);
        totalLabel = new JLabel("$0.00");
        totalLabel.setFont(new Font("Inter", Font.BOLD, 22));
        totalLabel.setForeground(AppTheme.PRIMARY);

        totalRow.add(lblTotalT, BorderLayout.WEST);
        totalRow.add(totalLabel, BorderLayout.EAST);
        footerOrder.add(totalRow, BorderLayout.NORTH);

        JPanel accionesFooter = new JPanel(new GridLayout(1, 2, 8, 0));
        accionesFooter.setBackground(Color.WHITE);

        btnDeshacer = new JButton("Deshacer");
        btnDeshacer.setFont(AppTheme.FONT_BOLD);
        btnDeshacer.setPreferredSize(new Dimension(0, 44));
        btnDeshacer.setEnabled(false);
        btnDeshacer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDeshacer.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        btnDeshacer.addActionListener(e -> deshacerCambio());

        JButton btnEnviar = new JButton("Enviar a cocina");
        btnEnviar.setFont(AppTheme.FONT_BOLD);
        btnEnviar.setPreferredSize(new Dimension(0, 44));
        btnEnviar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEnviar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnEnviar.addActionListener(e -> enviarPedido());

        accionesFooter.add(btnDeshacer);
        accionesFooter.add(btnEnviar);
        footerOrder.add(accionesFooter, BorderLayout.SOUTH);

        rightOrder.add(footerOrder, BorderLayout.SOUTH);
        add(rightOrder, BorderLayout.EAST);

        mostrarProductos("Todos");
        refrescarComanda();
    }

    private void seleccionarCanal(CanalVenta canal, JButton activo) {
        if (canal != canalActual) {
            guardarSnapshot();
        }
        canalActual = canal;
        styleTypeBtn(btnSalon, activo == btnSalon);
        styleTypeBtn(btnLlevar, activo == btnLlevar);
        styleTypeBtn(btnDelivery, activo == btnDelivery);
        mesaRow.setVisible(canal instanceof Local);
        actualizarTituloOrden();
        refrescarComanda();
    }

    private void actualizarTituloOrden() {
        if (canalActual instanceof Local) {
            Mesa mesa = (Mesa) cbMesa.getSelectedItem();
            ordenTitulo.setText(mesa != null ? "Nueva orden - Mesa " + mesa.getNumero() : "Nueva orden - Salón");
        } else {
            ordenTitulo.setText("Nueva orden - " + (canalActual != null ? canalActual.canal() : ""));
        }
    }

    private void agregarProducto(Producto p) {
        if (canalActual instanceof Local && cbMesa.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione una mesa activa para el canal Salón.",
                    "Mesa requerida", JOptionPane.WARNING_MESSAGE);
            return;
        } 
        guardarSnapshot();
        for (DetallePedido d : detalles) {
            if (!d.tieneExtras() && d.getProducto().getId().equals(p.getId())) {
                d.setCantidad(d.getCantidad() + 1);
                refrescarComanda();
                return;
            }
        }
        detalles.add(new DetallePedido(p, 1));
        refrescarComanda();
    }

    private void refrescarComanda() {
        listaComanda.removeAll();

        JLabel destino = new JLabel(textoDestino());
        destino.setFont(AppTheme.FONT_BOLD);
        destino.setForeground(AppTheme.PRIMARY);
        listaComanda.add(destino);
        listaComanda.add(Box.createVerticalStrut(10));

        currentTotal = 0.0;
        for (DetallePedido d : detalles) {
            double subtotal = d.getSubtotal().doubleValue();
            currentTotal += subtotal;
            listaComanda.add(crearFilaItem(d, d.getCantidad() + "x " + d.getDescripcion(), String.format("$%.2f", subtotal)));
            listaComanda.add(Box.createVerticalStrut(8));
        }

        if (detalles.isEmpty()) {
            JLabel vacio = new JLabel("Agregue productos al pedido");
            vacio.setFont(AppTheme.FONT_SMALL);
            vacio.setForeground(AppTheme.TEXT_MUTED);
            listaComanda.add(vacio);
        }

        totalLabel.setText(String.format("$%.2f", currentTotal));
        listaComanda.revalidate();
        listaComanda.repaint();
    }

    private String textoDestino() {
        String sede = org.example.repository.SesionSucursal.getInstancia().getSucursalActiva().getNombre();
        if (canalActual instanceof Local) {
            Mesa mesa = (Mesa) cbMesa.getSelectedItem();
            String base = mesa != null ? "Mesa " + mesa.getNumero() + " - Salón" : "Salón";
            return base + "  •  " + sede;
        }
        String canal = canalActual != null ? canalActual.canal() : "";
        return canal + "  •  " + sede;
    }

    private void enviarPedido() {
        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto al pedido.",
                    "Pedido vacío", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Mesa mesaSeleccionada = (canalActual instanceof Local) ? (Mesa) cbMesa.getSelectedItem() : null;
        final Pedido pedidoValidado;
        try {
            pedidoValidado = pedidoFacade.construirPedido(
                    detalles, canalActual, mesaSeleccionada, new SinDescuento(), new Efectivo());
        } catch (IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<ResultadoPedido, Void>() {
            @Override
            protected ResultadoPedido doInBackground() throws Exception {
                return pedidoFacade.procesarPedido(pedidoValidado);
            }

            @Override
            protected void done() {
                try {
                    ResultadoPedido resultado = get();
                    JOptionPane.showMessageDialog(PedidoPanel.this,
                            "Pedido #" + resultado.getPedido().getId() + " enviado a cocina.",
                            "Éxito", JOptionPane.INFORMATION_MESSAGE);
                    detalles.clear();
                    caretaker.limpiar();
                    btnDeshacer.setEnabled(false);
                    refrescarComanda();
                    cargarMesasDesdeBD();
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(PedidoPanel.this,
                            "No se pudo guardar el pedido: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    /**
     * Reconstruye la grilla con los productos de la categoría indicada.
     * "Todos" muestra el catálogo completo; "Menús" muestra los combos.
     */
    private void mostrarProductos(String categoria) {
        gridProductos.removeAll();

        for (Producto p : productos) {
            if (perteneceACategoria(p, categoria)) {
                gridProductos.add(crearCardProducto(p));
            }
        }

        if (gridProductos.getComponentCount() == 0) {
            JLabel vacio = new JLabel("Sin productos en esta categoría");
            vacio.setFont(AppTheme.FONT_REGULAR);
            vacio.setForeground(AppTheme.TEXT_MUTED);
            gridProductos.add(vacio);
        }

        actualizarEstiloCategorias(categoria);
        gridProductos.revalidate();
        gridProductos.repaint();
    }

    private boolean perteneceACategoria(Producto p, String categoria) {
        if ("Todos".equals(categoria)) {
            return true;
        }
        if ("Menús".equals(categoria) || "Combos".equals(categoria)) {
            return p instanceof Combo;
        }
        return categoria.equals(categoriaUi(p));
    }

    /** Mapea la categoría de la BD (entrada, principal, bebida...) al botón de la UI. */
    private String categoriaUi(Producto p) {
        String nombre = p.getCategoria() != null ? p.getCategoria().getNombre() : "";
        String limpio = Normalizer.normalize(nombre, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").trim().toLowerCase();
        switch (limpio) {
            case "entrada":
                return "Entradas";
            case "principal":
                return "Platos principales";
            case "bebida":
                return "Bebidas";
            case "postre":
                return "Postres";
            case "acompanamiento":
                return "Acompañamientos";
            default:
                return "Otros";
        }
    }

    private void actualizarEstiloCategorias(String categoria) {
        for (JButton btn : catButtons) {
            if (btn.getText().equals(categoria)) {
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; borderWidth: 0;");
            } else {
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            }
        }
    }

    private void styleTypeBtn(JButton btn, boolean active) {
        btn.setFont(AppTheme.FONT_SMALL);
        btn.setFocusPainted(false);
        if (active) {
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 6; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        } else {
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 6; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        }
    }

    private JPanel crearCardProducto(Producto p) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setPreferredSize(new Dimension(0, 195));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        String nombre = p.getNombre();
        String desc = (p instanceof Combo ? "Combo · " : "Categoría: ") + categoriaUi(p);
        double precio = p.getPrecio() != null ? p.getPrecio().doubleValue() : 0.0;

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);

        JLabel nameLbl = new JLabel(nombre);
        nameLbl.setFont(AppTheme.FONT_SUBTITLE);
        nameLbl.setForeground(AppTheme.TEXT_MAIN);
        nameLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameLbl.setToolTipText(nombre);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(AppTheme.FONT_SMALL);
        descLbl.setForeground(AppTheme.TEXT_MUTED);
        descLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        top.add(nameLbl);
        top.add(Box.createVerticalStrut(2));
        top.add(descLbl);

        if (p instanceof Combo) {
            String completo = textoIncluye((Combo) p);
            if (!completo.isEmpty()) {
                String corto = recortarDosLineas(completo);
                JLabel incluyeLbl = new JLabel("<html><div style='width:230px;'>Incluye: "
                        + escaparHtml(corto) + "</div></html>");
                incluyeLbl.setFont(AppTheme.FONT_SMALL);
                incluyeLbl.setForeground(AppTheme.TEXT_MUTED);
                incluyeLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
                incluyeLbl.setToolTipText("Incluye: " + completo);
                top.add(Box.createVerticalStrut(4));
                top.add(incluyeLbl);
                card.setToolTipText("Incluye: " + completo);
            }
        }

        card.add(top, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Color.WHITE);

        JLabel priceLbl = new JLabel(String.format("$%.2f", precio));
        priceLbl.setFont(AppTheme.FONT_PRICE);
        priceLbl.setForeground(AppTheme.PRIMARY);

        JButton addBtn = new JButton("+ Agregar");
        addBtn.setFont(AppTheme.FONT_BOLD);
        addBtn.setFocusPainted(false);
        addBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 6; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        addBtn.addActionListener(e -> agregarProducto(p));

        bottom.add(priceLbl, BorderLayout.WEST);
        bottom.add(addBtn, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private void quitarUno(DetallePedido detalle) {
        guardarSnapshot();
        if (detalle.getCantidad() > 1) {
            detalle.setCantidad(detalle.getCantidad() - 1);
        } else {
            detalles.remove(detalle);
        }
        refrescarComanda();
    }

    private void guardarSnapshot() {
        Mesa mesa = (cbMesa != null) ? (Mesa) cbMesa.getSelectedItem() : null;
        caretaker.guardar(new org.example.memento.PedidoMemento(detalles, canalActual, mesa));
        if (btnDeshacer != null) {
            btnDeshacer.setEnabled(caretaker.hayHistorial());
        }
    }

    private void deshacerCambio() {
        org.example.memento.PedidoMemento previo = caretaker.deshacer();
        if (previo == null) {
            return;
        }
        detalles.clear();
        detalles.addAll(previo.getDetalles());
        canalActual = previo.getCanalVenta() != null ? previo.getCanalVenta() : new Local();

        styleTypeBtn(btnSalon, canalActual instanceof Local);
        styleTypeBtn(btnLlevar, !(canalActual instanceof Local) && !(canalActual instanceof Delivery));
        styleTypeBtn(btnDelivery, canalActual instanceof Delivery);
        mesaRow.setVisible(canalActual instanceof Local);

        if (previo.getMesa() != null && cbMesa != null) {
            for (int i = 0; i < cbMesa.getItemCount(); i++) {
                if (cbMesa.getItemAt(i).getId().equals(previo.getMesa().getId())) {
                    cbMesa.setSelectedIndex(i);
                    break;
                }
            }
        }
        btnDeshacer.setEnabled(caretaker.hayHistorial());
        actualizarTituloOrden();
        refrescarComanda();
    }

    /** Lista "1x Lomo Saltado, 1x Papas Fritas..." usando la caché del controlador. */
    private String textoIncluye(Combo combo) {
        List<ComboDetalle> items = comboController.ComboDetalles(combo.getId());
        StringBuilder sb = new StringBuilder();
        for (ComboDetalle d : items) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(d.getCantidad()).append("x ").append(d.getProducto().getNombre());
        }
        return sb.toString();
    }

    /** Recorta a ~2 líneas de texto; el resto va en el tooltip. */
    private String recortarDosLineas(String texto) {
        if (texto.length() <= 95) {
            return texto;
        }
        return texto.substring(0, 92).trim() + "...";
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private JPanel crearFilaItem(DetallePedido detalle, String nombre, String precio) {
        JPanel row = new JPanel(new BorderLayout(6, 0));
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(300, 28));

        JLabel name = new JLabel(nombre);
        name.setFont(AppTheme.FONT_REGULAR);
        name.setForeground(AppTheme.TEXT_MAIN);
        name.setToolTipText(nombre);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        right.setBackground(Color.WHITE);

        JButton extraBtn = new JButton("+ Extra");
        extraBtn.setFont(AppTheme.FONT_SMALL);
        extraBtn.setMargin(new Insets(1, 5, 1, 5));
        extraBtn.setFocusPainted(false);
        extraBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        extraBtn.addActionListener(e -> mostrarMenuExtras(detalle, extraBtn));

        JLabel pr = new JLabel(precio);
        pr.setFont(AppTheme.FONT_BOLD);
        pr.setForeground(AppTheme.TEXT_MAIN);

        right.add(extraBtn);
        right.add(pr);

        row.add(name, BorderLayout.CENTER);
        row.add(right, BorderLayout.EAST);
        return row;
    }

    private void mostrarMenuExtras(DetallePedido detalle, Component anchor) {
        JPopupMenu menu = new JPopupMenu();

        JMenuItem queso = new JMenuItem("Queso extra (+$" + QuesoExtraDecorator.COSTO_EXTRA + ")");
        queso.addActionListener(e -> aplicarExtraADetalle(detalle, QuesoExtraDecorator::new));

        JMenuItem grande = new JMenuItem("Tamaño grande (+$" + BebidaGrandeDecorator.COSTO_EXTRA + ")");
        grande.addActionListener(e -> aplicarExtraADetalle(detalle, BebidaGrandeDecorator::new));

        JMenuItem papas = new JMenuItem("Papas extra (+$" + PapasExtraDecorator.COSTO_EXTRA + ")");
        papas.addActionListener(e -> aplicarExtraADetalle(detalle, PapasExtraDecorator::new));

        JMenuItem empaque = new JMenuItem("Empaque especial (+$" + EmpaqueEspecialDecorator.COSTO_EXTRA + ")");
        empaque.addActionListener(e -> aplicarExtraADetalle(detalle, EmpaqueEspecialDecorator::new));

        menu.add(queso);
        menu.add(grande);
        menu.add(papas);
        menu.add(empaque);

        if (detalle.tieneExtras()) {
            menu.addSeparator();
            JMenuItem quitar = new JMenuItem("Quitar extras");
            quitar.addActionListener(e -> {
                guardarSnapshot();
                detalle.limpiarExtras();
                refrescarComanda();
            });
            menu.add(quitar);
        }

        menu.show(anchor, 0, anchor.getHeight());
    }

    private void aplicarExtraADetalle(DetallePedido detalle,
                                      java.util.function.UnaryOperator<org.example.Estructural.Decorator.ItemPedido> decorador) {
        guardarSnapshot();
        detalle.aplicarExtra(decorador);
        refrescarComanda();
    }
}