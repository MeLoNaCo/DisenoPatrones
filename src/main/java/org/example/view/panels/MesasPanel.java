package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.MesaController;
import org.example.entity.Mesa;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.util.List;

public class MesasPanel extends JPanel {
    private JPanel gridMesas;

    public MesasPanel() {
        setLayout(new BorderLayout(20, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarMesas();
            }
        });
    }

    private void initUI() {
        gridMesas = new JPanel(new GridLayout(3, 4, 14, 14));
        gridMesas.setBackground(AppTheme.BG_MAIN);
        add(gridMesas, BorderLayout.CENTER);

        // Panel Cobro Lateral
        JPanel panelCobro = new JPanel(new BorderLayout(0, 14));
        panelCobro.setPreferredSize(new Dimension(340, 0));
        panelCobro.setBackground(Color.WHITE);
        panelCobro.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        panelCobro.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel detalleMesaTitulo = new JLabel("Mesa 4 - Orden #1042");
        detalleMesaTitulo.setFont(AppTheme.FONT_TITLE);
        detalleMesaTitulo.setForeground(AppTheme.TEXT_MAIN);
        panelCobro.add(detalleMesaTitulo, BorderLayout.NORTH);

        JPanel itemsMesa = new JPanel();
        itemsMesa.setLayout(new BoxLayout(itemsMesa, BoxLayout.Y_AXIS));
        itemsMesa.setBackground(Color.WHITE);

        itemsMesa.add(crearFila("2x Hamburguesa Clásica", "$28.00"));
        itemsMesa.add(Box.createVerticalStrut(10));
        itemsMesa.add(crearFila("1x Tacos al Pastor", "$12.50"));
        itemsMesa.add(Box.createVerticalStrut(10));
        itemsMesa.add(crearFila("2x Limonada Menta", "$8.40"));
        panelCobro.add(new JScrollPane(itemsMesa), BorderLayout.CENTER);

        // Footer Cobro
        JPanel footerMesa = new JPanel(new BorderLayout(0, 12));
        footerMesa.setBackground(Color.WHITE);

        JPanel rowTot = new JPanel(new BorderLayout());
        rowTot.setBackground(Color.WHITE);
        JLabel lbt = new JLabel("Total:");
        lbt.setFont(AppTheme.FONT_BOLD);
        JLabel vtot = new JLabel("$60.94");
        vtot.setFont(new Font("Inter", Font.BOLD, 22));
        vtot.setForeground(AppTheme.PRIMARY);
        rowTot.add(lbt, BorderLayout.WEST);
        rowTot.add(vtot, BorderLayout.EAST);
        footerMesa.add(rowTot, BorderLayout.NORTH);

        JButton btnCobrar = new JButton("Cobrar mesa");
        btnCobrar.setFont(AppTheme.FONT_BOLD);
        btnCobrar.setPreferredSize(new Dimension(0, 44));
        btnCobrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCobrar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnCobrar.addActionListener(e -> JOptionPane.showMessageDialog(this, "Mesa cobrada exitosamente.", "Cobro POS", JOptionPane.INFORMATION_MESSAGE));
        footerMesa.add(btnCobrar, BorderLayout.SOUTH);

        panelCobro.add(footerMesa, BorderLayout.SOUTH);
        add(panelCobro, BorderLayout.EAST);
    }

    private void cargarMesas() {
        new SwingWorker<List<Mesa>, Void>() {
            @Override
            protected List<Mesa> doInBackground() throws Exception {
                return new MesaController().MesaListarActivas();
            }

            @Override
            protected void done() {
                try {
                    mostrarMesas(get());
                } catch (Exception ex) {
                    gridMesas.removeAll();
                    gridMesas.add(new JLabel("No se pudieron cargar las mesas."));
                    gridMesas.revalidate();
                    gridMesas.repaint();
                }
            }
        }.execute();
    }

    private void mostrarMesas(List<Mesa> mesas) {
        gridMesas.removeAll();
        if (mesas.isEmpty()) {
            gridMesas.add(new JLabel("No hay mesas activas."));
        } else {
            for (Mesa m : mesas) {
                boolean ocupada = !m.estaDisponible();
                gridMesas.add(crearMesaCard("Mesa " + m.getNumero(),
                        ocupada ? "Ocupada" : "Libre",
                        m.getCapacidad() + " personas",
                        ocupada, false));
            }
        }
        gridMesas.revalidate();
        gridMesas.repaint();
    }

    private JPanel crearMesaCard(String nombre, String estado, String personas, boolean ocupada, boolean selected) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        String borderStyle = selected 
            ? "background: #ffffff; border: 1,1,1,1,#EA580C,2,12"
            : "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12";
        card.putClientProperty(FlatClientProperties.STYLE, borderStyle);
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);

        JLabel nameLbl = new JLabel(nombre);
        nameLbl.setFont(AppTheme.FONT_SUBTITLE);
        nameLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel stateLbl = new JLabel(estado);
        stateLbl.setFont(AppTheme.FONT_BOLD);
        stateLbl.setForeground(ocupada ? AppTheme.STATUS_BAJO : AppTheme.STATUS_BLUE);

        top.add(nameLbl, BorderLayout.WEST);
        top.add(stateLbl, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        JLabel capLbl = new JLabel(personas);
        capLbl.setFont(AppTheme.FONT_SMALL);
        capLbl.setForeground(AppTheme.TEXT_MUTED);
        card.add(capLbl, BorderLayout.SOUTH);

        return card;
    }

    private JPanel crearFila(String item, String precio) {
        JPanel r = new JPanel(new BorderLayout());
        r.setBackground(Color.WHITE);
        r.setMaximumSize(new Dimension(300, 24));
        JLabel l1 = new JLabel(item);
        l1.setFont(AppTheme.FONT_REGULAR);
        JLabel l2 = new JLabel(precio);
        l2.setFont(AppTheme.FONT_BOLD);
        r.add(l1, BorderLayout.WEST);
        r.add(l2, BorderLayout.EAST);
        return r;
    }
}
