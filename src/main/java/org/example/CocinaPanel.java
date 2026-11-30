package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import org.example.command.Comando;
import org.example.command.ControladorComandos;
import org.example.command.PedidoCocina;
import org.example.command.IniciarPreparacionCommand;
import org.example.command.MarcarListoCommand;
import org.example.command.EntregarPedidoCommand;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class CocinaPanel extends JPanel {
    public CocinaPanel() {
        setLayout(new GridLayout(1, 3, 16, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        // Columna 1: Pendiente (2)
        JPanel colPendiente = crearColumna("Pendiente (2)");
        colPendiente.add(crearCardKDS("#1048 - Mesa 7", "Hace 4 min", new String[]{"2x Hamburguesa Clásica", "1x Papas rústicas"}, "Iniciar", "#ea580c"));
        colPendiente.add(Box.createVerticalStrut(12));
        colPendiente.add(crearCardKDS("#1049 - Mesa 2", "Hace 2 min", new String[]{"1x Ensalada César", "2x Limonada"}, "Iniciar", "#ea580c"));
        add(colPendiente);

        // Columna 2: En preparación (2)
        JPanel colPrep = crearColumna("En preparación (2)");
        colPrep.add(crearCardKDS("#1046 - Mesa 4", "Hace 11 min", new String[]{"1x Pizza Margarita", "1x Pizza Pepperoni", "2x Cerveza Artesanal"}, "Marcar listo", "#0284c7"));
        colPrep.add(Box.createVerticalStrut(12));
        colPrep.add(crearCardKDS("#1047 - Para llevar", "Hace 8 min", new String[]{"3x Tacos al Pastor", "1x Agua de Horchata"}, "Marcar listo", "#0284c7"));
        add(colPrep);

        // Columna 3: Listo (1)
        JPanel colListo = crearColumna("Listo (1)");
        colListo.add(crearCardKDS("#1044 - Mesa 1", "Hace 16 min", new String[]{"2x Pasta Alfredo", "1x Pan de Ajo"}, "Entregar", "#1e293b"));
        add(colListo);
    }

    private JPanel crearColumna(String titulo) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(AppTheme.BG_MAIN);

        JLabel lbl = new JLabel(titulo);
        lbl.setFont(AppTheme.FONT_SUBTITLE);
        lbl.setForeground(AppTheme.TEXT_MAIN);
        lbl.setBorder(new EmptyBorder(0, 0, 12, 0));
        col.add(lbl);

        return col;
    }

    private JPanel crearCardKDS(String orden, String tiempo, String[] items, String accionTexto, String hexColor) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(500, 200));
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel head = new JPanel(new BorderLayout());
        head.setBackground(Color.WHITE);
        JLabel oLbl = new JLabel(orden);
        oLbl.setFont(AppTheme.FONT_SUBTITLE);
        oLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel tLbl = new JLabel(tiempo);
        tLbl.setFont(AppTheme.FONT_SMALL);
        tLbl.setForeground(AppTheme.TEXT_MUTED);

        head.add(oLbl, BorderLayout.WEST);
        head.add(tLbl, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        for (String it : items) {
            JLabel iLbl = new JLabel(it);
            iLbl.setFont(AppTheme.FONT_REGULAR);
            iLbl.setForeground(AppTheme.TEXT_MAIN);
            body.add(iLbl);
            body.add(Box.createVerticalStrut(4));
        }
        card.add(body, BorderLayout.CENTER);

        JButton btn = new JButton(accionTexto);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setPreferredSize(new Dimension(0, 36));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, String.format("arc: 8; background: %s; foreground: #ffffff; borderWidth: 0;", hexColor));
        card.add(btn, BorderLayout.SOUTH);

        // Command: el boton solicita una accion y el invocador ejecuta
        // el comando correspondiente sobre el pedido (receptor).
        String numeroPedido = orden.split(" - ")[0].replace("#", "").trim();
        PedidoCocina pedido = new PedidoCocina(numeroPedido);
        ControladorComandos invocador = new ControladorComandos();

        btn.addActionListener(e -> {
            String accionActual = btn.getText();
            Comando comando;

            if ("Iniciar".equals(accionActual)) {
                comando = new IniciarPreparacionCommand(pedido);
                invocador.ejecutar(comando);
                btn.setText("Marcar listo");
            } else if ("Marcar listo".equals(accionActual)) {
                comando = new MarcarListoCommand(pedido);
                invocador.ejecutar(comando);
                btn.setText("Entregar");
            } else if ("Entregar".equals(accionActual)) {
                comando = new EntregarPedidoCommand(pedido);
                invocador.ejecutar(comando);
                btn.setText("Entregado");
                btn.setEnabled(false);
            }
        });

        return card;
    }
}
