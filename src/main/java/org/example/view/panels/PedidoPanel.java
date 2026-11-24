package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PedidoPanel extends JPanel {
    private JPanel gridProductos;
    private JPanel listaComanda;
    private JLabel totalLabel;
    private double currentTotal = 60.94;
    private JButton btnSalon, btnLlevar, btnDelivery;

    public PedidoPanel() {
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        // Izquierda: Categorías + Catálogo
        JPanel leftArea = new JPanel(new BorderLayout(0, 14));
        leftArea.setBackground(AppTheme.BG_MAIN);

        // Barra de Categorías
        JPanel catBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        catBar.setBackground(AppTheme.BG_MAIN);
        String[] cats = {"Todos", "Entradas", "Platos Fuertes", "Menús", "Bebidas", "Postres"};
        for (int i = 0; i < cats.length; i++) {
            JButton cBtn = new JButton(cats[i]);
            cBtn.setFont(AppTheme.FONT_BOLD);
            cBtn.setFocusPainted(false);
            if (i == 0) {
                cBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; borderWidth: 0;");
            } else {
                cBtn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            }
            catBar.add(cBtn);
        }
        leftArea.add(catBar, BorderLayout.NORTH);

        // Grilla de Productos
        gridProductos = new JPanel(new GridLayout(2, 3, 14, 14));
        gridProductos.setBackground(AppTheme.BG_MAIN);

        gridProductos.add(crearCardProducto("Hamburguesa Clásica", "Carne de res, queso cheddar y vegetal...", 14.00));
        gridProductos.add(crearCardProducto("Tacos al Pastor x3", "Cerdo adobado, piña asada, cilantro y ...", 12.50));
        gridProductos.add(crearCardProducto("Limonada Menta", "Jugo de limón natural con hojas de me...", 4.20));
        gridProductos.add(crearCardProducto("Pizza Margarita", "Salsa de tomate, mozzarella fresca y al...", 16.50));
        gridProductos.add(crearCardProducto("Tiramisú", "Bizcocho de café con crema de masca...", 6.50));
        gridProductos.add(crearCardProducto("Ceviche Mixto", "Pesca del día, camarones y leche de ti...", 15.20));

        leftArea.add(gridProductos, BorderLayout.CENTER);
        add(leftArea, BorderLayout.CENTER);

        // Panel Comanda Lateral
        JPanel rightOrder = new JPanel(new BorderLayout(0, 12));
        rightOrder.setPreferredSize(new Dimension(340, 0));
        rightOrder.setBackground(Color.WHITE);
        rightOrder.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff; borderColor: #e2e8f0; borderWidth: 1;");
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

    private JPanel crearCardProducto(String nombre, String desc, double precio) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff; borderColor: #e2e8f0; borderWidth: 1;");
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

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
