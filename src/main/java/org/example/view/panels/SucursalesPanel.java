package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import org.example.view.MainFrame;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Pantalla de Selección de Sucursal para RestoApp POS.
 * Diseño minimalista con componentes nativos de Swing / FlatLaf.
 */
public class SucursalesPanel extends JPanel {
    private String sucursalActiva = "Sucursal Centro";
    private MainFrame mainFrame; // Referencia opcional para actualizar título o navbar
    private JPanel gridSucursales;

    // Datos de las sucursales: {Nombre, Dirección, Terminal}
    private final String[][] sucursalesData = {
        {"Sucursal Centro", "Av. Principal #450, Centro Histórico", "Terminal #01"},
        {"Sucursal Norte - Mall Plaza", "C.C. Mall Plaza, Nivel 2, Local 210", "Terminal #03"},
        {"Sucursal Costanera", "Paseo del Mar #120", "Terminal #02"},
        {"Sucursal Poniente - Financiero", "Av. Las Palmas #780, Distrito Empresarial", "Terminal #04"}
    };

    public SucursalesPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(32, 40, 32, 40));

        initUI();
    }

    // Constructor alternativo si no se pasa referencia al MainFrame
    public SucursalesPanel() {
        this(null);
    }

    private void initUI() {
        // 1. Encabezado simple
        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(AppTheme.BG_MAIN);

        JLabel lblTitulo = new JLabel("Seleccionar Sucursal");
        lblTitulo.setFont(new Font("Inter", Font.BOLD, 22));
        lblTitulo.setForeground(AppTheme.TEXT_MAIN);

        JLabel lblSubtitulo = new JLabel("Elija la sucursal activa para operar la terminal");
        lblSubtitulo.setFont(AppTheme.FONT_REGULAR);
        lblSubtitulo.setForeground(AppTheme.TEXT_MUTED);

        headerPanel.add(lblTitulo);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(lblSubtitulo);
        headerPanel.add(Box.createVerticalStrut(28));

        add(headerPanel, BorderLayout.NORTH);

        // 2. Cuadrícula 2x2 de Sucursales
        gridSucursales = new JPanel(new GridLayout(2, 2, 24, 24));
        gridSucursales.setBackground(AppTheme.BG_MAIN);

        construirCardsSucursales();

        // Contenedor con límite superior para que no se estire demasiado verticalmente
        JPanel wrapperCenter = new JPanel(new BorderLayout());
        wrapperCenter.setBackground(AppTheme.BG_MAIN);
        wrapperCenter.add(gridSucursales, BorderLayout.NORTH);

        add(wrapperCenter, BorderLayout.CENTER);
    }

    private void construirCardsSucursales() {
        gridSucursales.removeAll();

        for (String[] suc : sucursalesData) {
            String nombre = suc[0];
            String direccion = suc[1];
            String terminal = suc[2];
            boolean esActiva = nombre.equals(sucursalActiva);

            JPanel card = crearCardSucursal(nombre, direccion, terminal, esActiva);
            gridSucursales.add(card);
        }

        gridSucursales.revalidate();
        gridSucursales.repaint();
    }

    private JPanel crearCardSucursal(String nombre, String direccion, String terminal, boolean esActiva) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(0, 140));

        // Estilo de borde FlatLaf o borde nativo
        if (esActiva) {
            card.putClientProperty(FlatClientProperties.STYLE, 
                "background: #ffffff; border: 1,1,1,1,#EA580C,2,12");
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.PRIMARY, 2),
                new EmptyBorder(16, 20, 16, 20)
            ));
        } else {
            card.putClientProperty(FlatClientProperties.STYLE, 
                "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(16, 20, 16, 20)
            ));
        }

        // Parte Superior: Nombre, Dirección e Indicador
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JPanel infoText = new JPanel();
        infoText.setLayout(new BoxLayout(infoText, BoxLayout.Y_AXIS));
        infoText.setBackground(Color.WHITE);

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(AppTheme.FONT_SUBTITLE);
        lblNombre.setForeground(AppTheme.TEXT_MAIN);

        JLabel lblDir = new JLabel(direccion);
        lblDir.setFont(AppTheme.FONT_SMALL);
        lblDir.setForeground(AppTheme.TEXT_MUTED);

        infoText.add(lblNombre);
        infoText.add(Box.createVerticalStrut(4));
        infoText.add(lblDir);
        topPanel.add(infoText, BorderLayout.WEST);

        // Badge a la derecha
        if (esActiva) {
            JLabel badgeActiva = new JLabel("Activa");
            badgeActiva.setFont(AppTheme.FONT_SMALL);
            badgeActiva.setForeground(AppTheme.PRIMARY);
            badgeActiva.putClientProperty(FlatClientProperties.STYLE, 
                "background: #fff7ed; foreground: #ea580c;");
            badgeActiva.setOpaque(true);
            badgeActiva.setBackground(new Color(0xFF, 0xF7, 0xED));
            badgeActiva.setBorder(new EmptyBorder(4, 10, 4, 10));
            topPanel.add(badgeActiva, BorderLayout.EAST);
        } else {
            JLabel badgeTerm = new JLabel(terminal);
            badgeTerm.setFont(AppTheme.FONT_SMALL);
            badgeTerm.setForeground(AppTheme.TEXT_MUTED);
            badgeTerm.setBackground(new Color(0xF1, 0xF5, 0xF9));
            badgeTerm.setOpaque(true);
            badgeTerm.setBorder(new EmptyBorder(4, 8, 4, 8));
            topPanel.add(badgeTerm, BorderLayout.EAST);
        }

        card.add(topPanel, BorderLayout.CENTER);

        // Botón Inferior: "Operando actualmente" o "Seleccionar"
        JButton actionBtn;
        if (esActiva) {
            actionBtn = new JButton("✓  Operando actualmente");
            actionBtn.setFont(AppTheme.FONT_BOLD);
            actionBtn.setPreferredSize(new Dimension(0, 38));
            actionBtn.setFocusPainted(false);
            actionBtn.setEnabled(false); // Deshabilitado para la sucursal ya activa
            actionBtn.setBackground(AppTheme.SECONDARY);
            actionBtn.setForeground(Color.WHITE);
            actionBtn.putClientProperty(FlatClientProperties.STYLE, 
                "arc: 8; background: #1e293b; foreground: #ffffff; disabledBackground: #1e293b; disabledText: #ffffff; borderWidth: 0;");
        } else {
            actionBtn = new JButton("⊙  Seleccionar");
            actionBtn.setFont(AppTheme.FONT_BOLD);
            actionBtn.setPreferredSize(new Dimension(0, 38));
            actionBtn.setFocusPainted(false);
            actionBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            actionBtn.setBackground(AppTheme.PRIMARY);
            actionBtn.setForeground(Color.WHITE);
            actionBtn.putClientProperty(FlatClientProperties.STYLE, 
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");

            actionBtn.addActionListener(e -> {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "¿Desea cambiar la terminal activa a '" + nombre + "'?",
                    "Cambiar Sucursal",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    sucursalActiva = nombre;
                    construirCardsSucursales();

                    // Notificar al MainFrame si existe
                    if (mainFrame != null) {
                        mainFrame.actualizarSucursalActiva(nombre);
                        // Redirigir opcionalmente al panel de Pedido tras seleccionar
                        mainFrame.cambiarPestaña("Pedido", 1);
                    }
                }
            });
        }

        card.add(actionBtn, BorderLayout.SOUTH);
        return card;
    }

    public String getSucursalActiva() {
        return sucursalActiva;
    }
}
