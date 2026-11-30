package org.example.view;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.panels.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * Ventana Principal de RestoApp POS.
 * Incluye la Top Navbar con "Sucursales" en la primera posición
 * e inicializa el CardLayout con Sucursales como vista inicial.
 */
public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] navButtons;
    private JLabel userInfoLabel;
    private PedidoPanel pedidoPanel;

    // Lista oficial de pestañas con "Sucursales" primero
    private final String[] tabs = {
        "Sucursales", "Pedido", "Mesas", "Cocina", "Inventario", "Recoger productos", "Mantenimiento", "Reportes"
    };

    public MainFrame() {
        setTitle("RestoApp - Sistema POS Gastronómico");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 860);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_MAIN);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // ==========================================
        // 1. TOP NAVBAR
        // ==========================================
        JPanel navbarPanel = new JPanel(new BorderLayout());
        navbarPanel.setBackground(Color.WHITE);
        navbarPanel.setBorder(new MatteBorder(0, 0, 1, 0, AppTheme.BORDER));
        navbarPanel.setPreferredSize(new Dimension(getWidth(), 56));

        // Lado Izquierdo: Icono/Logo + Botones de Navegación
        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 10));
        leftNav.setBackground(Color.WHITE);

        // Logo RestoApp
        JLabel logoBox = new JLabel(" RestoApp ");
        logoBox.setFont(AppTheme.FONT_LOGO);
        logoBox.setForeground(AppTheme.TEXT_MAIN);
        logoBox.setBorder(new EmptyBorder(0, 10, 0, 14));
        leftNav.add(logoBox);

        // Generar botones de pestañas
        navButtons = new JButton[tabs.length];
        for (int i = 0; i < tabs.length; i++) {
            final String tabName = tabs[i];
            JButton btn = new JButton(tabName);
            btn.setFont(AppTheme.FONT_BOLD);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

            // Estilos FlatLaf / Swing estándar
            btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
            btn.putClientProperty("JButton.buttonType", "roundRect");

            final int index = i;
            btn.addActionListener(e -> cambiarPestaña(tabName, index));
            navButtons[i] = btn;
            leftNav.add(btn);
        }
        navbarPanel.add(leftNav, BorderLayout.WEST);

        // Lado Derecho: Sucursal activa y cajero en turno
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 17));
        rightInfo.setBackground(Color.WHITE);

        userInfoLabel = new JLabel("Sucursal actual: Centro  |  Carlos M.");
        userInfoLabel.setFont(AppTheme.FONT_REGULAR);
        userInfoLabel.setForeground(AppTheme.TEXT_MUTED);
        rightInfo.add(userInfoLabel);
        navbarPanel.add(rightInfo, BorderLayout.EAST);

        add(navbarPanel, BorderLayout.NORTH);

        // ==========================================
        // 2. CONTENEDOR MULTI-VISTA (CardLayout)
        // ==========================================
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BG_MAIN);

        // Pestaña 0: Sucursales (inicia primero)
        contentPanel.add(new SucursalesPanel(this), "Sucursales");

        // Pestañas restantes (vistas de la app)
        pedidoPanel = new PedidoPanel();
        CocinaPanel cocinaPanel = new CocinaPanel();
        pedidoPanel.agregarPedidoObserver(cocinaPanel);
        pedidoPanel.agregarPedidoObserver(new org.example.observer.RegistroPedidoObserver());

        contentPanel.add(pedidoPanel, "Pedido");
        contentPanel.add(new MesasPanel(), "Mesas");
        contentPanel.add(cocinaPanel, "Cocina");
        contentPanel.add(new InventarioPanel(), "Inventario");
        contentPanel.add(new RecogerProductosPanel(cardLayout, contentPanel), "Recoger productos");
        contentPanel.add(new MantenimientoPanel(), "Mantenimiento");
        contentPanel.add(new ReportesPanel(), "Reportes");

        add(contentPanel, BorderLayout.CENTER);
        AppTheme.styleComboBoxes(contentPanel);

        // Activar la pestaña 0 ("Sucursales") al iniciar
        cambiarPestaña("Sucursales", 0);
    }

    /**
     * Conmuta entre vistas y actualiza el estilo de la pestaña activa en la navbar
     */
    public void cambiarPestaña(String tabName, int index) {
        cardLayout.show(contentPanel, tabName);
        actualizarEstiloBotonesNav(index);
        // Al entrar a Pedido se recarga el catálogo (incluye combos recién creados)
        if ("Pedido".equals(tabName) && pedidoPanel != null) {
            pedidoPanel.recargarCatalogo();
        }
    }

    private void actualizarEstiloBotonesNav(int activeIndex) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                // Pestaña Activa: Fondo slate oscuro #1e293b, texto blanco
                navButtons[i].setBackground(AppTheme.SECONDARY);
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE, 
                    "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
            } else {
                // Pestañas Inactivas: Fondo blanco, borde suave #e2e8f0, texto oscuro
                navButtons[i].setBackground(Color.WHITE);
                navButtons[i].setForeground(AppTheme.TEXT_MAIN);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE, 
                    "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; borderWidth: 1;");
            }
        }
    }

    /**
     * Actualiza el indicador superior cuando se selecciona una nueva sucursal
     */
    public void actualizarSucursalActiva(String nombreSucursal) {
        String limpio = nombreSucursal.replace("Sucursal ", "");
        userInfoLabel.setText("Sucursal actual: " + limpio + "  |  Carlos M.");
    }

    public static void main(String[] args) {
        // Inicializar FlatLaf (si está disponible en classpath)
        AppTheme.setupFlatLaf();

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
