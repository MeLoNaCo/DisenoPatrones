package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.SucursalController;
import org.example.entity.Sucursal;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;
import org.example.view.MainFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Pantalla de Seleccion y Alta de Sucursales reales conectada a BD (MySQL / Supabase).
 */
public class SucursalesPanel extends JPanel {
    private final MainFrame mainFrame;
    private JPanel gridSucursales;
    private JLabel lblEstadoCarga;
    private List<Sucursal> sucursales = new ArrayList<>();

    public SucursalesPanel(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new BorderLayout());
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(32, 40, 32, 40));

        initUI();
        cargarSucursalesDesdeBD();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarSucursalesDesdeBD();
            }
        });
    }

    public SucursalesPanel() {
        this(null);
    }

    private void initUI() {
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(AppTheme.BG_MAIN);
        topBar.setBorder(new EmptyBorder(0, 0, 24, 0));

        JPanel headerPanel = new JPanel();
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBackground(AppTheme.BG_MAIN);

        JLabel lblTitulo = new JLabel("Seleccionar Sucursal");
        lblTitulo.setFont(new Font("Inter", Font.BOLD, 22));
        lblTitulo.setForeground(AppTheme.TEXT_MAIN);

        JLabel lblSubtitulo = new JLabel("Elija la sede activa para registrar ventas y consultar reportes");
        lblSubtitulo.setFont(AppTheme.FONT_REGULAR);
        lblSubtitulo.setForeground(AppTheme.TEXT_MUTED);

        lblEstadoCarga = new JLabel("Cargando sucursales desde la base de datos...");
        lblEstadoCarga.setFont(AppTheme.FONT_SMALL);
        lblEstadoCarga.setForeground(AppTheme.TEXT_MUTED);

        headerPanel.add(lblTitulo);
        headerPanel.add(Box.createVerticalStrut(6));
        headerPanel.add(lblSubtitulo);
        headerPanel.add(Box.createVerticalStrut(4));
        headerPanel.add(lblEstadoCarga);

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        actionsPanel.setBackground(AppTheme.BG_MAIN);

        JButton btnRefrescar = new JButton("↻ Recargar");
        btnRefrescar.setFont(AppTheme.FONT_BOLD);
        btnRefrescar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefrescar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
        btnRefrescar.addActionListener(e -> cargarSucursalesDesdeBD());

        JButton btnNueva = new JButton("+ Nueva Sucursal");
        btnNueva.setFont(AppTheme.FONT_BOLD);
        btnNueva.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNueva.setBackground(AppTheme.PRIMARY);
        btnNueva.setForeground(Color.WHITE);
        btnNueva.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnNueva.addActionListener(e -> mostrarDialogoNuevaSucursal());

        actionsPanel.add(btnRefrescar);
        actionsPanel.add(btnNueva);

        topBar.add(headerPanel, BorderLayout.WEST);
        topBar.add(actionsPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        gridSucursales = new JPanel(new GridLayout(0, 2, 24, 24));
        gridSucursales.setBackground(AppTheme.BG_MAIN);

        JPanel wrapperCenter = new JPanel(new BorderLayout());
        wrapperCenter.setBackground(AppTheme.BG_MAIN);
        wrapperCenter.add(gridSucursales, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapperCenter);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(AppTheme.BG_MAIN);
        add(scroll, BorderLayout.CENTER);
    }

    public void cargarSucursalesDesdeBD() {
        lblEstadoCarga.setText("Consultando sedes en base de datos...");
        lblEstadoCarga.setForeground(AppTheme.TEXT_MUTED);

        new SwingWorker<List<Sucursal>, Void>() {
            @Override
            protected List<Sucursal> doInBackground() throws Exception {
                return new SucursalController().SucursalListarActivas();
            }

            @Override
            protected void done() {
                try {
                    sucursales = get();
                    if (!sucursales.isEmpty()) {
                        sincronizarSucursalActivaConLista(sucursales);
                        lblEstadoCarga.setText(sucursales.size() + " sucursales activas encontradas en la base de datos.");
                        lblEstadoCarga.setForeground(AppTheme.STATUS_OPTIMO);
                    } else {
                        lblEstadoCarga.setText("No hay sucursales registradas. Use '+ Nueva Sucursal' para crear una.");
                        lblEstadoCarga.setForeground(AppTheme.STATUS_BAJO);
                    }
                    if (mainFrame != null) {
                        mainFrame.refrescarIndicadorConexion();
                    }
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    sucursales = new ArrayList<>();
                    lblEstadoCarga.setText("Sin conexión a BD (" + causa.getMessage() + "). Verifique XAMPP o active Supabase.");
                    lblEstadoCarga.setForeground(AppTheme.STATUS_CRIT);
                    if (mainFrame != null) {
                        mainFrame.refrescarIndicadorConexion();
                    }
                }
                construirCardsSucursales();
            }
        }.execute();
    }

    private void sincronizarSucursalActivaConLista(List<Sucursal> lista) {
        Sucursal actual = SesionSucursal.getInstancia().getSucursalActiva();
        for (Sucursal s : lista) {
            if (actual != null && actual.getId() != null && actual.getId().equals(s.getId())) {
                SesionSucursal.getInstancia().setSucursalActiva(s);
                if (mainFrame != null) {
                    mainFrame.actualizarSucursalActiva(s.getNombre());
                }
                return;
            }
        }
        Sucursal primera = lista.get(0);
        SesionSucursal.getInstancia().setSucursalActiva(primera);
        if (mainFrame != null) {
            mainFrame.actualizarSucursalActiva(primera.getNombre());
        }
    }

    private void construirCardsSucursales() {
        gridSucursales.removeAll();
        Long idActiva = SesionSucursal.getInstancia().getIdSucursalActiva();

        for (Sucursal suc : sucursales) {
            boolean esActiva = suc.getId() != null && suc.getId().equals(idActiva);
            gridSucursales.add(crearCardSucursal(suc, esActiva));
        }

        gridSucursales.revalidate();
        gridSucursales.repaint();
    }

    private JPanel crearCardSucursal(Sucursal suc, boolean esActiva) {
        JPanel card = new JPanel(new BorderLayout(0, 16));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(0, 148));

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

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);

        JPanel infoText = new JPanel();
        infoText.setLayout(new BoxLayout(infoText, BoxLayout.Y_AXIS));
        infoText.setBackground(Color.WHITE);

        JLabel lblNombre = new JLabel(suc.getNombre());
        lblNombre.setFont(AppTheme.FONT_SUBTITLE);
        lblNombre.setForeground(AppTheme.TEXT_MAIN);

        String textoDir = (suc.getCiudad() != null && !suc.getCiudad().isBlank() ? suc.getCiudad() + " • " : "")
                + suc.getDireccion();
        JLabel lblDir = new JLabel(textoDir);
        lblDir.setFont(AppTheme.FONT_SMALL);
        lblDir.setForeground(AppTheme.TEXT_MUTED);

        infoText.add(lblNombre);
        infoText.add(Box.createVerticalStrut(4));
        infoText.add(lblDir);
        topPanel.add(infoText, BorderLayout.WEST);

        if (esActiva) {
            JLabel badgeActiva = new JLabel("Activa (ID #" + suc.getId() + ")");
            badgeActiva.setFont(AppTheme.FONT_SMALL);
            badgeActiva.setForeground(AppTheme.PRIMARY);
            badgeActiva.setOpaque(true);
            badgeActiva.setBackground(new Color(0xFF, 0xF7, 0xED));
            badgeActiva.setBorder(new EmptyBorder(4, 10, 4, 10));
            topPanel.add(badgeActiva, BorderLayout.EAST);
        } else {
            JLabel badgeTerm = new JLabel(suc.getTerminal());
            badgeTerm.setFont(AppTheme.FONT_SMALL);
            badgeTerm.setForeground(AppTheme.TEXT_MUTED);
            badgeTerm.setBackground(new Color(0xF1, 0xF5, 0xF9));
            badgeTerm.setOpaque(true);
            badgeTerm.setBorder(new EmptyBorder(4, 8, 4, 8));
            topPanel.add(badgeTerm, BorderLayout.EAST);
        }

        card.add(topPanel, BorderLayout.CENTER);

        JButton actionBtn;
        if (esActiva) {
            actionBtn = new JButton("✓  Operando actualmente");
            actionBtn.setFont(AppTheme.FONT_BOLD);
            actionBtn.setPreferredSize(new Dimension(0, 38));
            actionBtn.setFocusPainted(false);
            actionBtn.setEnabled(false);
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
                        "¿Desea operar en '" + suc.getNombre() + "'?\nLas nuevas ventas quedarán asociadas a esta sucursal.",
                        "Cambiar Sucursal Activa",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

                if (confirm == JOptionPane.YES_OPTION) {
                    SesionSucursal.getInstancia().setSucursalActiva(suc);
                    construirCardsSucursales();
                    if (mainFrame != null) {
                        mainFrame.actualizarSucursalActiva(suc.getNombre());
                        mainFrame.cambiarPestaña("Pedido", 1);
                    }
                }
            });
        }

        card.add(actionBtn, BorderLayout.SOUTH);
        return card;
    }

    private void mostrarDialogoNuevaSucursal() {
        JTextField txtNombre = new JTextField();
        JTextField txtCiudad = new JTextField("Lima");
        JTextField txtDireccion = new JTextField();
        JTextField txtTerminal = new JTextField("Terminal #0" + (sucursales.size() + 1));

        JPanel form = new JPanel(new GridLayout(0, 1, 4, 6));
        form.add(new JLabel("Nombre de la sucursal:"));
        form.add(txtNombre);
        form.add(new JLabel("Ciudad:"));
        form.add(txtCiudad);
        form.add(new JLabel("Dirección:"));
        form.add(txtDireccion);
        form.add(new JLabel("Código de terminal:"));
        form.add(txtTerminal);

        int res = JOptionPane.showConfirmDialog(this, form, "Registrar Nueva Sucursal",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) {
            return;
        }

        String nombre = txtNombre.getText().trim();
        String ciudad = txtCiudad.getText().trim();
        String direccion = txtDireccion.getText().trim();
        String terminal = txtTerminal.getText().trim();

        if (nombre.isEmpty() || direccion.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre y la dirección son obligatorios.",
                    "Validación", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Sucursal nueva = new Sucursal(null, nombre, ciudad, direccion, terminal, true);
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new SucursalController().SucursalAdicionar(nueva);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    cargarSucursalesDesdeBD();
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(SucursalesPanel.this,
                            "No se pudo guardar la sucursal: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    public String getSucursalActiva() {
        Sucursal s = SesionSucursal.getInstancia().getSucursalActiva();
        return s != null ? s.getNombre() : "Sucursal Centro";
    }
}
