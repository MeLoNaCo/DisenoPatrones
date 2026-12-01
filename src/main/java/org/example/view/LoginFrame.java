package org.example.view;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.entity.Usuario;
import org.example.repository.ConexionDB;
import org.example.repository.ModoConexion;
import org.example.repository.MotorBD;
import org.example.repository.SesionUsuario;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Pantalla de inicio de sesión con estética RestoApp, failover BD (MySQL Local <-> Supabase Cloud)
 * y autenticación asíncrona por roles.
 */
public class LoginFrame extends JFrame {

    private JTextField txtUsuario;
    private JPasswordField txtPassword;
    private JLabel lblError;
    private JButton btnIngresar;
    private JButton dbBadgeBtn;

    public LoginFrame() {
        setTitle("RestoApp - Iniciar Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(490, 640);
        setMinimumSize(new Dimension(450, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(AppTheme.BG_MAIN);

        initUI();
        verificarConexionInicialAsync();
    }

    private void initUI() {
        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(AppTheme.BG_MAIN);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AppTheme.CARD_BG);
        card.putClientProperty(FlatClientProperties.STYLE,
                "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(24, 28, 22, 28)
        ));

        Box.Filler anchoGuia = new Box.Filler(new Dimension(346, 0), new Dimension(346, 0), new Dimension(346, 0));
        anchoGuia.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(anchoGuia);

        // 1. Cabecera de marca + indicador de BD
        card.add(crearHeaderMarca());
        card.add(Box.createVerticalStrut(16));

        JSeparator sep = new JSeparator();
        sep.setForeground(AppTheme.BORDER);
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        card.add(sep);
        card.add(Box.createVerticalStrut(16));

        // 2. Campo Usuario
        card.add(crearEtiquetaCampo("Usuario"));
        card.add(Box.createVerticalStrut(6));

        txtUsuario = new JTextField();
        txtUsuario.setFont(AppTheme.FONT_REGULAR);
        txtUsuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtUsuario.setPreferredSize(new Dimension(346, 40));
        txtUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtUsuario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ej. admin, cajero, mesero, cocinero");
        txtUsuario.putClientProperty(FlatClientProperties.STYLE, "arc: 8");
        card.add(txtUsuario);
        card.add(Box.createVerticalStrut(14));

        // 3. Campo Contraseña
        card.add(crearEtiquetaCampo("Contraseña"));
        card.add(Box.createVerticalStrut(6));

        txtPassword = new JPasswordField();
        txtPassword.setFont(AppTheme.FONT_REGULAR);
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        txtPassword.setPreferredSize(new Dimension(346, 40));
        txtPassword.setAlignmentX(Component.LEFT_ALIGNMENT);
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingrese su contraseña");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 8; showRevealButton: true");
        card.add(txtPassword);
        card.add(Box.createVerticalStrut(8));

        // 4. Mensaje de error inline
        lblError = new JLabel(" ");
        lblError.setFont(AppTheme.FONT_SMALL);
        lblError.setForeground(AppTheme.STATUS_CRIT);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblError.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        card.add(lblError);
        card.add(Box.createVerticalStrut(10));

        // 5. Botón principal
        btnIngresar = new JButton("Iniciar Sesión");
        btnIngresar.setFont(AppTheme.FONT_BOLD);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnIngresar.setFocusPainted(false);
        btnIngresar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnIngresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnIngresar.setPreferredSize(new Dimension(346, 42));
        btnIngresar.setBackground(AppTheme.PRIMARY);
        btnIngresar.setForeground(Color.WHITE);
        btnIngresar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnIngresar.addActionListener(e -> intentarLogin());
        card.add(btnIngresar);
        card.add(Box.createVerticalStrut(16));

        // 6. Accesos rápidos de prueba
        card.add(crearPanelAccesoRapido());

        root.add(card);
        setContentPane(root);
        getRootPane().setDefaultButton(btnIngresar);

        txtUsuario.getDocument().addDocumentListener(new SimpleDocListener(() -> lblError.setText(" ")));
        txtPassword.getDocument().addDocumentListener(new SimpleDocListener(() -> lblError.setText(" ")));
    }

    private JPanel crearHeaderMarca() {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(AppTheme.CARD_BG);
        header.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(AppTheme.CARD_BG);
        topRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        topRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        JPanel brandRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        brandRow.setBackground(AppTheme.CARD_BG);

        JComponent icono = new JComponent() {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(38, 38);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(AppTheme.PRIMARY);
                g2.fill(new RoundRectangle2D.Double(0, 0, 38, 38, 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Inter", Font.BOLD, 18));
                FontMetrics fm = g2.getFontMetrics();
                String letra = "R";
                int x = (38 - fm.stringWidth(letra)) / 2;
                int y = (38 - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(letra, x, y);
                g2.dispose();
            }
        };

        JLabel lblLogo = new JLabel("  RestoApp");
        lblLogo.setFont(new Font("Inter", Font.BOLD, 21));
        lblLogo.setForeground(AppTheme.TEXT_MAIN);

        brandRow.add(icono);
        brandRow.add(lblLogo);

        dbBadgeBtn = new JButton("Verificando BD...");
        dbBadgeBtn.setFont(AppTheme.FONT_SMALL);
        dbBadgeBtn.setFocusPainted(false);
        dbBadgeBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        dbBadgeBtn.setToolTipText("Clic para alternar entre Automático, MySQL Local (XAMPP) o Supabase Cloud");
        dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: #f1f5f9; foreground: #64748b; borderColor: #e2e8f0; borderWidth: 1;");
        dbBadgeBtn.addActionListener(e -> mostrarSelectorMotorBD());

        topRow.add(brandRow, BorderLayout.WEST);
        topRow.add(dbBadgeBtn, BorderLayout.EAST);

        JLabel lblSubtitulo = new JLabel("Inicia sesión con tu cuenta para acceder al POS");
        lblSubtitulo.setFont(AppTheme.FONT_REGULAR);
        lblSubtitulo.setForeground(AppTheme.TEXT_MUTED);
        lblSubtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        header.add(topRow);
        header.add(Box.createVerticalStrut(10));
        header.add(lblSubtitulo);
        return header;
    }

    private JPanel crearPanelAccesoRapido() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(AppTheme.BG_MAIN);
        box.setAlignmentX(Component.LEFT_ALIGNMENT);
        box.putClientProperty(FlatClientProperties.STYLE,
                "background: #f8f9ff; border: 1,1,1,1,#E2E8F0,1,8");
        box.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(10, 12, 10, 12)
        ));

        JLabel lblHint = new JLabel("Accesos rápidos (clic para autocompletar):");
        lblHint.setFont(AppTheme.FONT_SMALL);
        lblHint.setForeground(AppTheme.TEXT_MUTED);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel chips = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        chips.setBackground(AppTheme.BG_MAIN);
        chips.setAlignmentX(Component.LEFT_ALIGNMENT);

        chips.add(crearChipDemo("Admin", "admin", "admin123"));
        chips.add(crearChipDemo("Cajero", "cajero", "1234"));
        chips.add(crearChipDemo("Mesero", "mesero", "1234"));
        chips.add(crearChipDemo("Cocinero", "cocinero", "1234"));

        box.add(lblHint);
        box.add(chips);
        return box;
    }

    private JButton crearChipDemo(String etiqueta, String user, String pass) {
        JButton chip = new JButton(etiqueta);
        chip.setFont(AppTheme.FONT_SMALL);
        chip.setFocusPainted(false);
        chip.setCursor(new Cursor(Cursor.HAND_CURSOR));
        chip.setToolTipText("Usuario: " + user + " | Contraseña: " + pass);
        chip.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: #ffffff; foreground: #1e293b; borderColor: #e2e8f0; hoverBackground: #fff7ed;");
        chip.addActionListener(e -> {
            txtUsuario.setText(user);
            txtPassword.setText(pass);
            lblError.setText(" ");
            btnIngresar.requestFocusInWindow();
        });
        return chip;
    }

    private JLabel crearEtiquetaCampo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(AppTheme.FONT_BOLD);
        lbl.setForeground(AppTheme.TEXT_MAIN);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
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

    private void refrescarIndicadorConexion() {
        ConexionDB db = ConexionDB.getInstancia();
        if (!db.isConectado()) {
            dbBadgeBtn.setText("⚠ Sin BD");
            dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #fef2f2; foreground: #dc2626; borderColor: #fecaca; borderWidth: 1;");
            return;
        }
        if (db.getMotorActivo() == MotorBD.POSTGRESQL) {
            dbBadgeBtn.setText("☁ Supabase");
            dbBadgeBtn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 999; background: #e0f2fe; foreground: #0369a1; borderColor: #bae6fd; borderWidth: 1;");
        } else {
            dbBadgeBtn.setText("● MySQL");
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
            }
        }.execute();
    }

    private void intentarLogin() {
        String usuario = txtUsuario.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (usuario.isEmpty() || password.isEmpty()) {
            lblError.setText("Completa usuario y contraseña para continuar.");
            if (usuario.isEmpty()) {
                txtUsuario.requestFocusInWindow();
            } else {
                txtPassword.requestFocusInWindow();
            }
            return;
        }

        setControlesCargando(true);
        lblError.setText(" ");

        new SwingWorker<Usuario, Void>() {
            private Exception errorConexion;

            @Override
            protected Usuario doInBackground() {
                try {
                    return SesionUsuario.getInstancia().autenticar(usuario, password);
                } catch (Exception ex) {
                    errorConexion = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                setControlesCargando(false);
                refrescarIndicadorConexion();
                if (errorConexion != null) {
                    lblError.setText("No se pudo conectar a la BD. Verifica MySQL local o Supabase.");
                    return;
                }
                try {
                    Usuario autenticado = get();
                    if (autenticado == null) {
                        lblError.setText("Usuario o contraseña incorrectos (o cuenta inactiva).");
                        txtPassword.selectAll();
                        txtPassword.requestFocusInWindow();
                        return;
                    }
                    abrirSistemaPrincipal();
                } catch (Exception ex) {
                    lblError.setText("Error al validar sesión.");
                }
            }
        }.execute();
    }

    private void setControlesCargando(boolean cargando) {
        btnIngresar.setEnabled(!cargando);
        btnIngresar.setText(cargando ? "Verificando en BD..." : "Iniciar Sesión");
        txtUsuario.setEnabled(!cargando);
        txtPassword.setEnabled(!cargando);
    }

    private void abrirSistemaPrincipal() {
        MainFrame mainFrame = new MainFrame();
        mainFrame.setVisible(true);
        dispose();
    }

    private static class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable onChange;

        SimpleDocListener(Runnable onChange) {
            this.onChange = onChange;
        }

        @Override
        public void insertUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void removeUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }

        @Override
        public void changedUpdate(javax.swing.event.DocumentEvent e) {
            onChange.run();
        }
    }

    public static void main(String[] args) {
        AppTheme.setupFlatLaf();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
