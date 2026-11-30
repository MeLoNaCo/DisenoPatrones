package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.command.Comando;
import org.example.command.ControladorComandos;
import org.example.command.EntregarPedidoCommand;
import org.example.command.IniciarPreparacionCommand;
import org.example.command.MarcarListoCommand;
import org.example.command.PedidoCocina;
import org.example.controller.PedidoController;
import org.example.entity.DetallePedido;
import org.example.entity.Pedido;
import org.example.observer.PedidoObserver;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * Tablero KDS de Cocina: integra Observer, Command y State persistiendo estados en BD.
 */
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
    private final Set<Integer> idsEnTablero = new HashSet<>();

    public CocinaPanel() {
        setLayout(new GridLayout(1, 3, 16, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));
        initUI();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                sincronizarDesdeBD();
            }
        });
    }

    private void initUI() {
        lblPendiente = crearTituloColumna("Pendiente (0)");
        lblPrep = crearTituloColumna("En preparación (0)");
        lblListo = crearTituloColumna("Listo (0)");

        colPendiente = crearColumna(lblPendiente);
        colPrep = crearColumna(lblPrep);
        colListo = crearColumna(lblListo);

        JScrollPane s1 = new JScrollPane(colPendiente);
        JScrollPane s2 = new JScrollPane(colPrep);
        JScrollPane s3 = new JScrollPane(colListo);
        s1.setBorder(BorderFactory.createEmptyBorder());
        s2.setBorder(BorderFactory.createEmptyBorder());
        s3.setBorder(BorderFactory.createEmptyBorder());

        add(s1);
        add(s2);
        add(s3);
    }

    public void sincronizarDesdeBD() {
        final Long idSedeActiva = SesionSucursal.getInstancia().getIdSucursalActiva();
        new SwingWorker<List<Pedido>, Void>() {
            @Override
            protected List<Pedido> doInBackground() throws Exception {
                return new PedidoController().PedidoListar();
            }

            @Override
            protected void done() {
                try {
                    List<Pedido> todos = get();
                    cardsPendiente.clear();
                    cardsPrep.clear();
                    cardsListo.clear();
                    idsEnTablero.clear();

                    for (Pedido p : todos) {
                        if (!Objects.equals(p.getIdSucursal(), idSedeActiva)) {
                            continue;
                        }
                        String est = p.getNombreEstado();
                        if ("Entregado".equalsIgnoreCase(est)) {
                            continue;
                        }
                        idsEnTablero.add(p.getId());
                        String hora = p.getFechaEstado() != null
                                ? p.getFechaEstado().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm"))
                                : LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                        String titulo = armarTitulo(p);
                        String[] lineas = armarLineas(p);

                        if ("En preparación".equalsIgnoreCase(est) || "En preparacion".equalsIgnoreCase(est)) {
                            cardsPrep.add(crearCardKDS(p, titulo, hora, lineas, "PREPARACION"));
                        } else if ("Listo".equalsIgnoreCase(est) || "Listo para entrega".equalsIgnoreCase(est)) {
                            cardsListo.add(crearCardKDS(p, titulo, hora, lineas, "LISTO"));
                        } else {
                            cardsPendiente.add(crearCardKDS(p, titulo, hora, lineas, "PENDIENTE"));
                        }
                    }
                    refrescarColumnas();
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    @Override
    public void onPedidoCreado(Pedido pedido) {
        SwingUtilities.invokeLater(() -> {
            if (pedido.getId() > 0 && idsEnTablero.contains(pedido.getId())) {
                return;
            }
            if (pedido.getId() > 0) {
                idsEnTablero.add(pedido.getId());
            }
            String hora = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            JPanel card = crearCardKDS(pedido, armarTitulo(pedido), hora, armarLineas(pedido), "PENDIENTE");
            cardsPendiente.add(card);
            refrescarColumnas();
        });
    }

    private String armarTitulo(Pedido pedido) {
        String destino = pedido.getMesa() != null
                ? "Mesa " + pedido.getMesa().getNumero()
                : pedido.getCanalVenta().canal();
        return "#" + pedido.getId() + " - " + destino;
    }

    private String[] armarLineas(Pedido pedido) {
        List<String> lineas = new ArrayList<>();
        for (DetallePedido d : pedido.getDetallePedido()) {
            lineas.add(d.getCantidad() + "x " + d.getDescripcion());
        }
        return lineas.toArray(new String[0]);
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

    private JPanel crearCardKDS(Pedido pedido, String orden, String tiempo, String[] items, String estado) {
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
            JLabel iLbl = new JLabel("• " + it);
            iLbl.setFont(AppTheme.FONT_REGULAR);
            iLbl.setForeground(AppTheme.TEXT_MAIN);
            body.add(iLbl);
            body.add(Box.createVerticalStrut(4));
        }
        card.add(body, BorderLayout.CENTER);

        String btnTxt;
        String hexColor;
        if ("PENDIENTE".equals(estado)) {
            btnTxt = "Iniciar preparación";
            hexColor = "#ea580c";
        } else if ("PREPARACION".equals(estado)) {
            btnTxt = "Marcar listo";
            hexColor = "#16a34a";
        } else {
            btnTxt = "Entregar";
            hexColor = "#1e293b";
        }

        JButton btn = new JButton(btnTxt);
        btn.setFont(AppTheme.FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE,
                String.format("arc: 8; background: %s; foreground: #ffffff; borderWidth: 0;", hexColor));

        String numeroPedido = orden.split(" - ")[0].replace("#", "").trim();
        PedidoCocina pedidoCocina = new PedidoCocina(numeroPedido.isEmpty() ? "0" : numeroPedido);
        ControladorComandos invocador = new ControladorComandos();

        btn.addActionListener(e -> {
            Comando comando;
            if ("PENDIENTE".equals(estado)) {
                comando = new IniciarPreparacionCommand(pedidoCocina);
                invocador.ejecutar(comando);
                if (pedido != null) {
                    try { pedido.iniciarPreparacion(); } catch (Exception ignored) {}
                    persistirEstadoEnBD(pedido);
                }
                cardsPendiente.remove(card);
                cardsPrep.add(crearCardKDS(pedido, orden, tiempo, items, "PREPARACION"));
            } else if ("PREPARACION".equals(estado)) {
                comando = new MarcarListoCommand(pedidoCocina);
                invocador.ejecutar(comando);
                if (pedido != null) {
                    try { pedido.marcarComoListo(); } catch (Exception ignored) {}
                    persistirEstadoEnBD(pedido);
                }
                cardsPrep.remove(card);
                cardsListo.add(crearCardKDS(pedido, orden, tiempo, items, "LISTO"));
            } else {
                comando = new EntregarPedidoCommand(pedidoCocina);
                invocador.ejecutar(comando);
                if (pedido != null) {
                    try { pedido.entregar(); } catch (Exception ignored) {}
                    persistirEstadoEnBD(pedido);
                    idsEnTablero.remove(pedido.getId());
                }
                cardsListo.remove(card);
            }
            refrescarColumnas();
        });
        card.add(btn, BorderLayout.SOUTH);

        return card;
    }

    private void persistirEstadoEnBD(Pedido pedido) {
        if (pedido == null || pedido.getId() <= 0) {
            return;
        }
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new PedidoController().PedidoCambiarEstado(pedido);
                return null;
            }
        }.execute();
    }
}
