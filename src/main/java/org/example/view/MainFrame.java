package org.example.view;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.panels.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] navButtons;
    private final String[] tabs = {
        "Pedido", "Mesas", "Cocina", "Inventario", "Recoger productos", "Mantenimiento", "Reportes"
    };

    public MainFrame() {
        setTitle("RestoApp - Sistema POS Gastronómico (FlatLaf)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1380, 860);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_MAIN);

        initUI();
    }

    private void initUI() {
        setLayout(new BorderLayout());

        // TOP NAVBAR
        JPanel navbarPanel = new JPanel(new BorderLayout());
        navbarPanel.setBackground(Color.WHITE);
        navbarPanel.setBorder(new MatteBorder(0, 0, 1, 0, AppTheme.BORDER));
        navbarPanel.setPreferredSize(new Dimension(getWidth(), 56));

        // Logo + Botones
        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        leftNav.setBackground(Color.WHITE);

        // Logo naranja cuadrado estilizado con FlatLaf arc
        JLabel logoBox = new JLabel(" RestoApp ");
        logoBox.setFont(AppTheme.FONT_LOGO);
        logoBox.setForeground(AppTheme.TEXT_MAIN);
        logoBox.setBorder(new EmptyBorder(0, 12, 0, 16));
        leftNav.add(logoBox);

        navButtons = new JButton[tabs.length];
        for (int i = 0; i < tabs.length; i++) {
            final String tabName = tabs[i];
            JButton btn = new JButton(tabName);
            btn.setFont(AppTheme.FONT_BOLD);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
            btn.putClientProperty("JButton.buttonType", "roundRect");
            
            final int index = i;
            btn.addActionListener(e -> switchTab(tabName, index));
            navButtons[i] = btn;
            leftNav.add(btn);
        }
        navbarPanel.add(leftNav, BorderLayout.WEST);

        // Sucursal y cajero
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 16));
        rightInfo.setBackground(Color.WHITE);
        JLabel userInfo = new JLabel("Sucursal Centro  |  Carlos M.");
        userInfo.setFont(AppTheme.FONT_REGULAR);
        userInfo.setForeground(AppTheme.TEXT_MUTED);
        rightInfo.add(userInfo);
        navbarPanel.add(rightInfo, BorderLayout.EAST);

        add(navbarPanel, BorderLayout.NORTH);

        // CardLayout Multi-pantalla
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BG_MAIN);

        // Registrar las 7 pantallas
        contentPanel.add(new PedidoPanel(), "Pedido");
        contentPanel.add(new MesasPanel(), "Mesas");
        contentPanel.add(new CocinaPanel(), "Cocina");
        contentPanel.add(new InventarioPanel(), "Inventario");
        contentPanel.add(new RecogerProductosPanel(), "Recoger productos");
        contentPanel.add(new MantenimientoPanel(), "Mantenimiento");
        contentPanel.add(new ReportesPanel(), "Reportes");

        add(contentPanel, BorderLayout.CENTER);

        updateNavButtonStyles(0);
    }

    private void switchTab(String name, int index) {
        cardLayout.show(contentPanel, name);
        updateNavButtonStyles(index);
    }

    private void updateNavButtonStyles(int activeIndex) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                navButtons[i].setBackground(AppTheme.SECONDARY);
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff;");
            } else {
                navButtons[i].setBackground(Color.WHITE);
                navButtons[i].setForeground(AppTheme.TEXT_MAIN);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            }
        }
    }

    public static void main(String[] args) {
        // Inicializar FlatLaf antes de arrancar los componentes Swing
        AppTheme.setupFlatLaf();

        SwingUtilities.invokeLater(() -> {
            new MainFrame().setVisible(true);
        });
    }
}
