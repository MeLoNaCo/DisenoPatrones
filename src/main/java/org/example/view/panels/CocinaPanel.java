package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.command.Comando;
import org.example.command.ControladorComandos;
import org.example.command.EntregarPedidoCommand;
import org.example.command.IniciarPreparacionCommand;
import org.example.command.MarcarListoCommand;
import org.example.command.PedidoCocina;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.observer.PedidoObserver;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CocinaPanel extends JPanel implements PedidoObserver {
    private JPanel colPendiente;
    private JPanel colPrep;
    private JPanel colListo;
    private JLabel lblPendiente;
    private JLabel lblPrep;
    private JLabel lblListo;

    private final List<JPanel> cardsPendiente = new ArrayList<>();
    private final List<JPanel> cardsPrep = new ArrayList<>();
    private final List<JPanel> cardsListo = new ArrayList<>();

    public CocinaPanel() {
        setLayout(new GridLayout(1, 3, 16, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));
        initUI();
    }

    private void initUI() {
        lblPendiente = crearTituloColumna("Pendiente (0)");
        lblPrep = crearTituloColumna("En preparación (0)");
        lblListo = crearTituloColumna("Listo (0)");

        colPendiente = crearColumna(lblPendiente);
        colPrep = crearColumna(lblPrep);
        colListo = crearColumna(lblListo);

        add(new JScrollPane(colPendiente));
        add(new JScrollPane(colPrep));
        add(new JScrollPane(colListo));
    }

    @Override
    public void onPedidoCreado(Pedido pedido) {
        SwingUtilities.invokeLater(() -> {
            String destino = pedido.getMesa() != null
                    ? "Mesa " + pedido.getMesa().getNumero()
                    : pedido.getCanalVenta().canal();
            String titulo = "#" + pedido.getId() + " - " + destino;
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));

            List<String> lineas = new ArrayList<>();
            for (DetallePedido d : pedido.getDetallePedido()) {
                lineas.add(d.getCantidad() + "x " + d.getDescripcion());
            }

            JPanel card = crearCardKDS(titulo, hora, lineas.toArray(new String[0]), "PENDIENTE");
            cardsPendiente.add(card);
            refrescarColumnas();
        });
    }

    private JLabel crearTituloColumna(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(AppTheme.FONT_SUBTITLE);
        lbl.setForeground(AppTheme.TEXT_MAIN);
        lbl.setBorder(new EmptyBorder(0, 0, 12, 0));
        return lbl;
    }

    private JPanel crearColumna(JLabel titulo) {
        JPanel col = new JPanel();
        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(AppTheme.BG_MAIN);
        col.add(titulo);
        return col;
    }

    private void refrescarColumnas() {
        lblPendiente.setText("Pendiente (" + cardsPendiente.size() + ")");
        lblPrep.setText("En preparación (" + cardsPrep.size() + ")");
        lblListo.setText("Listo (" + cardsListo.size() + ")");

        repintarLista(colPendiente, lblPendiente, cardsPendiente);
        repintarLista(colPrep, lblPrep, cardsPrep);
        repintarLista(colListo, lblListo, cardsListo);
    }

    private void repintarLista(JPanel col, JLabel header, List<JPanel> cards) {
        col.removeAll();
        col.add(header);
        for (JPanel c : cards) {
            col.add(c);
            col.add(Box.createVerticalStrut(12));
        }
        col.revalidate();
        col.repaint();
    }

    private JPanel crearCardKDS(String orden, String tiempo, String[] items, String estado) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setMaximumSize(new Dimension(500, 220));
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

        String accionTexto = "PENDIENTE".equals(estado) ? "Iniciar"
                : "PREPARACION".equals(estado) ? "Marcar listo" : "Entregar";
        String hexColor = "PENDIENTE".equals(estado) ? "#ea580c"
                : "PREPARACION".equals(estado) ? "#0284c7" : "#1e293b";

        JButton btn = new JButton(accionTexto);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setPreferredSize(new Dimension(0, 36));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                String.format("arc: 8; background: %s; foreground: #ffffff; borderWidth: 0;", hexColor));

        String numeroPedido = orden.split(" - ")[0].replace("#", "").trim();
        PedidoCocina pedidoCocina = new PedidoCocina(numeroPedido);
        ControladorComandos invocador = new ControladorComandos();

        btn.addActionListener(e -> {
            Comando comando;
            if ("PENDIENTE".equals(estado)) {
                comando = new IniciarPreparacionCommand(pedidoCocina);
                invocador.ejecutar(comando);
                cardsPendiente.remove(card);
                cardsPrep.add(crearCardKDS(orden, tiempo, items, "PREPARACION"));
            } else if ("PREPARACION".equals(estado)) {
                comando = new MarcarListoCommand(pedidoCocina);
                invocador.ejecutar(comando);
                cardsPrep.remove(card);
                cardsListo.add(crearCardKDS(orden, tiempo, items, "LISTO"));
            } else {
                comando = new EntregarPedidoCommand(pedidoCocina);
                invocador.ejecutar(comando);
                cardsListo.remove(card);
            }
            refrescarColumnas();
        });

        card.add(btn, BorderLayout.SOUTH);
        return card;
    }
}