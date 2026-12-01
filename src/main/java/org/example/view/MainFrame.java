package org.example.view;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.entity.Sucursal;
import org.example.entity.Usuario;
import org.example.repository.ConexionDB;
import org.example.repository.ModoConexion;
import org.example.repository.MotorBD;
import org.example.repository.SesionSucursal;
import org.example.repository.SesionUsuario;
import org.example.view.panels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;

/**
 * Ventana Principal de RestoApp POS.
 * Incluye indicador y conmutador en caliente de Base de Datos (Local MySQL <-> Supabase Cloud).
 */
public class MainFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] navButtons;
    private JLabel userInfoLabel;
    private JButton dbBadgeBtn;
    private PedidoPanel pedidoPanel;
    private SucursalesPanel sucursalesPanel;
    private MesasPanel mesasPanel;
    private CocinaPanel cocinaPanel;
    private InventarioPanel inventarioPanel;
    private RecogerProductosPanel recogerPanel;
    private ReportesPanel reportesPanel;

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

        // 1. TOP NAVBAR
        JPanel navbarPanel = new JPanel(new BorderLayout());
        navbarPanel.setBackground(Color.WHITE);
        navbarPanel.setBorder(new MatteBorder(0, 0, 1, 0, AppTheme.BORDER));
        navbarPanel.setPreferredSize(new Dimension(getWidth(), 56));

        JPanel leftNav = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 10));
        leftNav.setBackground(Color.WHITE);

        JLabel logoBox = new JLabel(" RestoApp ");
        logoBox.setFont(AppTheme.FONT_LOGO);
        logoBox.setForeground(AppTheme.TEXT_MAIN);
        logoBox.setBorder(new EmptyBorder(0, 8, 0, 10));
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
            btn.addActionListener(e -> cambiarPestaña(tabName, index));
            btn.setVisible(SesionUsuario.getInstancia().tieneAccesoPestana(tabName));
            navButtons[i] = btn;
            leftNav.add(btn);
        }
        navbarPanel.add(leftNav, BorderLayout.WEST);

        // Lado Derecho: Indicador/Selector de BD + Sucursal activa + Sesión
        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 12));
        rightInfo.setBackground(Color.WHITE);

        dbBadgeBtn = new JButton("Verificando BD...");
        dbBadgeBtn.setFont(AppTheme.FONT_SMALL);
        dbBadgeBtn.setFocusPainted(false);
        dbBadgeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dbBadgeBtn.setToolTipText("Clic para cambiar entre modo Automático, MySQL Local (XAMPP) o Supabase Cloud");
        dbBadgeBtn.addActionListener(e -> mostrarSelectorMotorBD());

        Sucursal sucursalInicial = SesionSucursal.getInstancia().getSucursalActiva();
        String nombreSede = sucursalInicial != null ? sucursalInicial.getNombre().replace("Sucursal ", "") : "Centro";
        userInfoLabel = new JLabel("Sede: " + nombreSede);
        userInfoLabel.setFont(AppTheme.FONT_SMALL);
        userInfoLabel.setForeground(AppTheme.TEXT_MUTED);

        JLabel sesionBadge = crearBadgeUsuarioActivo();
        JButton btnCerrarSesion = new JButton("Salir");
        btnCerrarSesion.setFont(AppTheme.FONT_SMALL);
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCerrarSesion.setToolTipText("Cerrar sesión actual y volver al login");
        btnCerrarSesion.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #dc2626; borderColor: #fecaca; hoverBackground: #fef2f2;");
        btnCerrarSesion.addActionListener(e -> cerrarSesion());

        rightInfo.add(dbBadgeBtn);
        rightInfo.add(userInfoLabel);
        rightInfo.add(sesionBadge);
        rightInfo.add(btnCerrarSesion);
        navbarPanel.add(rightInfo, BorderLayout.EAST);

        add(navbarPanel, BorderLayout.NORTH);

        // 2. CONTENEDOR MULTI-VISTA (instanciación solo de pestañas permitidas para el rol)
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);
        contentPanel.setBackground(AppTheme.BG_MAIN);

        SesionUsuario sesion = SesionUsuario.getInstancia();
        if (sesion.tieneAccesoPestana("Sucursales")) {
            sucursalesPanel = new SucursalesPanel(this);
            contentPanel.add(sucursalesPanel, "Sucursales");
        }
        if (sesion.tieneAccesoPestana("Pedido")) {
            pedidoPanel = new PedidoPanel();
            pedidoPanel.agregarPedidoObserver(new org.example.observer.RegistroPedidoObserver());
            contentPanel.add(pedidoPanel, "Pedido");
        }
        if (sesion.tieneAccesoPestana("Mesas")) {
            mesasPanel = new MesasPanel();
            contentPanel.add(mesasPanel, "Mesas");
        }
        if (sesion.tieneAccesoPestana("Cocina")) {
            cocinaPanel = new CocinaPanel();
            if (pedidoPanel != null) {
                pedidoPanel.agregarPedidoObserver(cocinaPanel);
            }
            contentPanel.add(cocinaPanel, "Cocina");
        }
        if (sesion.tieneAccesoPestana("Inventario")) {
            inventarioPanel = new InventarioPanel();
            contentPanel.add(inventarioPanel, "Inventario");
        }
        if (sesion.tieneAccesoPestana("Recoger productos")) {
            recogerPanel = new RecogerProductosPanel(cardLayout, contentPanel);
            contentPanel.add(recogerPanel, "Recoger productos");
        }
        if (sesion.tieneAccesoPestana("Mantenimiento")) {
            contentPanel.add(new MantenimientoPanel(), "Mantenimiento");
        }
        if (sesion.tieneAccesoPestana("Reportes")) {
            reportesPanel = new ReportesPanel();
            contentPanel.add(reportesPanel, "Reportes");
        }

        add(contentPanel, BorderLayout.CENTER);
        AppTheme.styleComboBoxes(contentPanel);

        String tabInicial = SesionUsuario.getInstancia().getPestanaInicial();
        int idxInicial = buscarIndicePestana(tabInicial);
        cambiarPestaña(tabs[idxInicial], idxInicial);
        verificarConexionInicialAsync();
    }

    private void verificarConexionInicialAsync() {
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                ConexionDB.getInstancia().resolverMotorActivo();
                return null;
            }

            @Override
            protected void done() {
                refrescarIndicadorConexion();
            }
        }.execute();
    }

    public void refrescarIndicadorConexion() {
        ConexionDB db = ConexionDB.getInstancia();
        if (!db.isConectado()) {
            dbBadgeBtn.setText("⚠ Sin BD");
            dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #fef2f2; foreground: #dc2626; borderColor: #fecaca; borderWidth: 1;");
            return;
        }
        if (db.getMotorActivo() == MotorBD.POSTGRESQL) {
            dbBadgeBtn.setText("☁ Supabase Cloud");
            dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #e0f2fe; foreground: #0369a1; borderColor: #bae6fd; borderWidth: 1;");
        } else {
            dbBadgeBtn.setText("● MySQL Local");
            dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #dcfce7; foreground: #15803d; borderColor: #bbf7d0; borderWidth: 1;");
        }
    }

    private void mostrarSelectorMotorBD() {
        ModoConexion[] opciones = ModoConexion.values();
        ModoConexion actual = ConexionDB.getInstancia().getModoConfigurado();
        ModoConexion elegido = (ModoConexion) JOptionPane.showInputDialog(
                this,
                "Seleccione el origen de Base de Datos (Abstract Factory + Failover):",
                "Configurar Conexión de Base de Datos",
                JOptionPane.QUESTION_MESSAGE,
                null,
                opciones,
                actual
        );
        if (elegido == null) {
            return;
        }

        dbBadgeBtn.setText("Conectando...");
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() {
                ConexionDB.getInstancia().cambiarModo(elegido);
                return null;
            }

            @Override
            protected void done() {
                refrescarIndicadorConexion();
                if (sucursalesPanel != null) {
                    sucursalesPanel.cargarSucursalesDesdeBD();
                }
                if (pedidoPanel != null) {
                    pedidoPanel.recargarCatalogo();
                }
                if (cocinaPanel != null) {
                    cocinaPanel.sincronizarDesdeBD();
                }
                if (mesasPanel != null) {
                    mesasPanel.cargarMesas();
                }
                if (inventarioPanel != null) {
                    inventarioPanel.cargarInventarioDesdeBD();
                }
                if (recogerPanel != null) {
                    recogerPanel.cargarPedidosDesdeBD();
                }
                if (reportesPanel != null) {
                    reportesPanel.recargarSucursalesYDatos();
                }
            }
        }.execute();
    }

    private int buscarIndicePestana(String tabName) {
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i].equals(tabName) && SesionUsuario.getInstancia().tieneAccesoPestana(tabs[i])) {
                return i;
            }
        }
        for (int i = 0; i < tabs.length; i++) {
            if (SesionUsuario.getInstancia().tieneAccesoPestana(tabs[i])) {
                return i;
            }
        }
        return 0;
    }

    public void cambiarPestaña(String tabName, int index) {
        if (!SesionUsuario.getInstancia().tieneAccesoPestana(tabName)) {
            return;
        }
        cardLayout.show(contentPanel, tabName);
        actualizarEstiloBotonesNav(index);
        if ("Pedido".equals(tabName) && pedidoPanel != null) {
            pedidoPanel.recargarCatalogo();
        } else if ("Mesas".equals(tabName) && mesasPanel != null) {
            mesasPanel.cargarMesas();
        } else if ("Cocina".equals(tabName) && cocinaPanel != null) {
            cocinaPanel.sincronizarDesdeBD();
        } else if ("Inventario".equals(tabName) && inventarioPanel != null) {
            inventarioPanel.cargarInventarioDesdeBD();
        } else if ("Recoger productos".equals(tabName) && recogerPanel != null) {
            recogerPanel.cargarPedidosDesdeBD();
        } else if ("Reportes".equals(tabName) && reportesPanel != null) {
            reportesPanel.recargarSucursalesYDatos();
        }
    }

    private void actualizarEstiloBotonesNav(int activeIndex) {
        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                navButtons[i].setBackground(AppTheme.SECONDARY);
                navButtons[i].setForeground(Color.WHITE);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE,
                        "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
            } else {
                navButtons[i].setBackground(Color.WHITE);
                navButtons[i].setForeground(AppTheme.TEXT_MAIN);
                navButtons[i].putClientProperty(FlatClientProperties.STYLE,
                        "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; borderWidth: 1;");
            }
        }
    }

    private JLabel crearBadgeUsuarioActivo() {
        Usuario usuario = SesionUsuario.getInstancia().getUsuarioActivo();
        String texto = usuario != null
                ? usuario.getNombreMostrar() + " • " + usuario.getRol().getEtiqueta()
                : "Modo Invitado";
        JLabel badge = new JLabel(texto);
        badge.setFont(AppTheme.FONT_SMALL);
        badge.setForeground(AppTheme.SECONDARY);
        badge.setOpaque(true);
        badge.setBackground(new Color(0xF1, 0xF5, 0xF9));
        badge.setBorder(new EmptyBorder(4, 9, 4, 9));
        return badge;
    }

    private void cerrarSesion() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "¿Desea cerrar la sesión actual?",
                "Cerrar Sesión",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            SesionUsuario.getInstancia().cerrarSesion();
            new LoginFrame().setVisible(true);
            dispose();
        }
    }

    public void actualizarSucursalActiva(String nombreSucursal) {
        String limpio = nombreSucursal.replace("Sucursal ", "");
        userInfoLabel.setText("Sede: " + limpio);
    }

    public static void main(String[] args) {
        AppTheme.setupFlatLaf();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
