package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.comboBuilder.Combo;
import org.example.controller.ProductoController;
import org.example.entity.Producto;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;

public class PedidoPanel extends JPanel {
    private JPanel gridProductos;
    private JPanel listaComanda;
    private JLabel totalLabel;
    private JLabel lblEstadoProductos;
    private double currentTotal = 60.94;
    private JButton btnSalon, btnLlevar, btnDelivery;
    private JButton[] catButtons;
    private String categoriaActiva = "Todos";
    private List<Producto> productos = new ArrayList<>();

    public PedidoPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
        cargarProductosDesdeBD();
    }

    /** Carga el catálogo con ProductoController.ProductoListar() sin bloquear el EDT. */
    private void cargarProductosDesdeBD() {
        new SwingWorker<List<Producto>, Void>() {
            @Override
            protected List<Producto> doInBackground() throws Exception {
                return new ProductoController().ProductoListar();
            }

            @Override
            protected void done() {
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

    private void initUI() {
        // Izquierda: Categorías + Catálogo
        JPanel leftArea = new JPanel(new BorderLayout(0, 14));
        leftArea.setBackground(AppTheme.BG_MAIN);

        // Barra de Categorías
        JPanel catBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        catBar.setBackground(AppTheme.BG_MAIN);
        String[] cats = {"Todos", "Entradas", "Platos principales", "Menús", "Bebidas", "Postres"};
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

        JLabel ordenTitulo = new JLabel("Orden #1042 - Mesa 4");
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

        btnSalon.addActionListener(e -> { styleTypeBtn(btnSalon, true); styleTypeBtn(btnLlevar, false); styleTypeBtn(btnDelivery, false); });
        btnLlevar.addActionListener(e -> { styleTypeBtn(btnSalon, false); styleTypeBtn(btnLlevar, true); styleTypeBtn(btnDelivery, false); });
        btnDelivery.addActionListener(e -> { styleTypeBtn(btnSalon, false); styleTypeBtn(btnLlevar, false); styleTypeBtn(btnDelivery, true); });

        typeBar.add(btnSalon);
        typeBar.add(btnLlevar);
        typeBar.add(btnDelivery);
        headerOrder.add(typeBar, BorderLayout.CENTER);
        rightOrder.add(headerOrder, BorderLayout.NORTH);

        // Lista de items
        listaComanda = new JPanel();
        listaComanda.setLayout(new BoxLayout(listaComanda, BoxLayout.Y_AXIS));
        listaComanda.setBackground(Color.WHITE);

        listaComanda.add(crearFilaItem("2x Hamburguesa Clásica", "$28.00"));
        listaComanda.add(Box.createVerticalStrut(10));
        listaComanda.add(crearFilaItem("1x Tacos al Pastor", "$12.50"));
        listaComanda.add(Box.createVerticalStrut(10));
        listaComanda.add(crearFilaItem("2x Limonada Menta", "$8.40"));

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
        totalLabel = new JLabel("$60.94");
        totalLabel.setFont(new Font("Inter", Font.BOLD, 22));
        totalLabel.setForeground(AppTheme.PRIMARY);

        totalRow.add(lblTotalT, BorderLayout.WEST);
        totalRow.add(totalLabel, BorderLayout.EAST);
        footerOrder.add(totalRow, BorderLayout.NORTH);

        JButton btnEnviar = new JButton("Enviar a cocina");
        btnEnviar.setFont(AppTheme.FONT_BOLD);
        btnEnviar.setPreferredSize(new Dimension(0, 44));
        btnEnviar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEnviar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnEnviar.addActionListener(e -> JOptionPane.showMessageDialog(this, "¡Pedido #1042 enviado a Cocina!", "Éxito", JOptionPane.INFORMATION_MESSAGE));
        footerOrder.add(btnEnviar, BorderLayout.SOUTH);

        rightOrder.add(footerOrder, BorderLayout.SOUTH);
        add(rightOrder, BorderLayout.EAST);

        mostrarProductos("Todos");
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
        if ("Menús".equals(categoria)) {
            return p instanceof Combo;
        }
        return categoria.equals(categoriaUi(p));
    }

    /** Mapea la categoría de la BD (entrada, principal, bebida...) al botón de la UI. */
    private String categoriaUi(Producto p) {
        if (p instanceof Combo) {
            return "Menús";
        }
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
        card.setPreferredSize(new Dimension(0, 170));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        String nombre = p.getNombre();
        String desc = (p instanceof Combo ? "Combo · " : "Categoría: ") + categoriaUi(p);
        double precio = p.getPrecio() != null ? p.getPrecio().doubleValue() : 0.0;

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setBackground(Color.WHITE);
        JLabel nameLbl = new JLabel(nombre);
        nameLbl.setFont(AppTheme.FONT_SUBTITLE);
        nameLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel descLbl = new JLabel(desc);
        descLbl.setFont(AppTheme.FONT_SMALL);
        descLbl.setForeground(AppTheme.TEXT_MUTED);

        top.add(nameLbl);
        top.add(descLbl);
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
        addBtn.addActionListener(e -> {
            listaComanda.add(crearFilaItem("1x " + nombre, String.format("$%.2f", precio)));
            listaComanda.add(Box.createVerticalStrut(8));
            currentTotal += precio;
            totalLabel.setText(String.format("$%.2f", currentTotal));
            listaComanda.revalidate();
            listaComanda.repaint();
        });

        bottom.add(priceLbl, BorderLayout.WEST);
        bottom.add(addBtn, BorderLayout.EAST);
        card.add(bottom, BorderLayout.SOUTH);

        return card;
    }

    private JPanel crearFilaItem(String nombre, String precio) {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(Color.WHITE);
        row.setMaximumSize(new Dimension(300, 24));

        JLabel name = new JLabel(nombre);
        name.setFont(AppTheme.FONT_REGULAR);
        name.setForeground(AppTheme.TEXT_MAIN);

        JLabel pr = new JLabel(precio);
        pr.setFont(AppTheme.FONT_BOLD);
        pr.setForeground(AppTheme.TEXT_MAIN);

        row.add(name, BorderLayout.WEST);
        row.add(pr, BorderLayout.EAST);
        return row;
    }
}
