package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.PedidoController;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Sucursal;
import org.example.pago.CalculadoraPago;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

/**
 * Panel de Entrega y Recojo de Pedidos listos desde Cocina (Salón, Para llevar y Delivery).
 */
public class RecogerProductosPanel extends JPanel {
    private final PedidoController pedidoController;
    private JLabel lblSubtitulo;
    private JButton[] filterButtons;
    private String filtroActual = "Todos";
    private List<Pedido> todosLosPedidos = new ArrayList<>();
    private Timer timerActualizacion;
    private JPanel tarjetasPanel;
    private boolean cargandoCatalogo = false;

    public RecogerProductosPanel(CardLayout cardLayout, JPanel contentPanel) {
        this.pedidoController = new PedidoController();
        initUI();
        iniciarActualizacionAutomatica();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 14));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Cabecera + Barra de filtros
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setBackground(AppTheme.BG_MAIN);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_MAIN);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setBackground(AppTheme.BG_MAIN);

        JLabel lblTitulo = new JLabel("Recoger y Entregar Pedidos");
        lblTitulo.setFont(AppTheme.FONT_TITLE);
        lblTitulo.setForeground(AppTheme.TEXT_MAIN);

        lblSubtitulo = new JLabel("Pedidos marcados como Listo en Cocina esperando entrega");
        lblSubtitulo.setFont(AppTheme.FONT_SMALL);
        lblSubtitulo.setForeground(AppTheme.TEXT_MUTED);

        titleBox.add(lblTitulo);
        titleBox.add(lblSubtitulo);

        JButton btnActualizar = new JButton("↻ Actualizar");
        btnActualizar.setFont(AppTheme.FONT_BOLD);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnActualizar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        btnActualizar.addActionListener(e -> cargarPedidosDesdeBD());

        header.add(titleBox, BorderLayout.WEST);
        header.add(btnActualizar, BorderLayout.EAST);

        topContainer.add(header, BorderLayout.NORTH);
        topContainer.add(crearBarraFiltros(), BorderLayout.SOUTH);
        add(topContainer, BorderLayout.NORTH);

        // Grilla responsive de tarjetas
        tarjetasPanel = new JPanel(new GridLayout(0, 3, 16, 16));
        tarjetasPanel.setBackground(AppTheme.BG_MAIN);

        JPanel gridWrapper = new JPanel(new BorderLayout());
        gridWrapper.setBackground(AppTheme.BG_MAIN);
        gridWrapper.add(tarjetasPanel, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(gridWrapper);
        scroll.setBackground(AppTheme.BG_MAIN);
        scroll.getViewport().setBackground(AppTheme.BG_MAIN);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        add(scroll, BorderLayout.CENTER);

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarPedidosDesdeBD();
            }
        });
        SesionSucursal.getInstancia().suscribirCambio(s -> cargarPedidosDesdeBD());
    }

    private JPanel crearBarraFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.setBackground(AppTheme.BG_MAIN);

        String[] categorias = {"Todos", "Salón", "Para llevar", "Delivery"};
        filterButtons = new JButton[categorias.length];

        for (int i = 0; i < categorias.length; i++) {
            final int idx = i;
            JButton btn = new JButton(categorias[i]);
            btn.setFont(AppTheme.FONT_BOLD);
            btn.setFocusPainted(false);
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            btn.addActionListener(e -> actualizarFiltro(idx));
            filterButtons[i] = btn;
            panel.add(btn);
        }

        filterButtons[0].putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        filterButtons[0].setForeground(Color.WHITE);

        return panel;
    }

    private void actualizarFiltro(int idx) {
        String[] opciones = {"Todos", "Salón", "Para llevar", "Delivery"};
        filtroActual = opciones[idx];
        for (JButton btn : filterButtons) {
            btn.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            btn.setForeground(AppTheme.TEXT_MAIN);
        }
        filterButtons[idx].putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        filterButtons[idx].setForeground(Color.WHITE);

        cargarPedidosFiltro(filtroActual);
        actualizarContadoresFiltro();
    }

    private void actualizarContadoresFiltro() {
        if (filterButtons == null || filterButtons.length < 4) {
            return;
        }
        filterButtons[0].setText(String.format("Todos (%d)", obtenerConteoFiltro("Todos")));
        filterButtons[1].setText(String.format("Salón (%d)", obtenerConteoFiltro("Salón")));
        filterButtons[2].setText(String.format("Para llevar (%d)", obtenerConteoFiltro("Para llevar")));
        filterButtons[3].setText(String.format("Delivery (%d)", obtenerConteoFiltro("Delivery")));
    }

    private int obtenerConteoFiltro(String filtro) {
        Long idSede = SesionSucursal.getInstancia().getIdSucursalActiva();
        int cnt = 0;
        for (Pedido p : todosLosPedidos) {
            if (esPedidoListo(p) && Objects.equals(p.getIdSucursal(), idSede) && aplicaFiltro(p, filtro)) {
                cnt++;
            }
        }
        return cnt;
    }

    private boolean esPedidoListo(Pedido p) {
        String estado = p.getNombreEstado();
        return "Listo".equalsIgnoreCase(estado) || "Listo para entrega".equalsIgnoreCase(estado);
    }

    private boolean aplicaFiltro(Pedido p, String filtro) {
        String canal = p.getCanalVenta() != null ? p.getCanalVenta().canal() : "";
        if ("Todos".equals(filtro)) return true;
        if ("Salón".equals(filtro)) return "local".equalsIgnoreCase(canal);
        if ("Para llevar".equals(filtro)) return !"delivery".equalsIgnoreCase(canal) && !"local".equalsIgnoreCase(canal);
        if ("Delivery".equals(filtro)) return "delivery".equalsIgnoreCase(canal);
        return true;
    }

    public void cargarPedidosDesdeBD() {
        if (cargandoCatalogo) {
            return;
        }
        cargandoCatalogo = true;

        Sucursal suc = SesionSucursal.getInstancia().getSucursalActiva();
        if (lblSubtitulo != null) {
            lblSubtitulo.setText("Pedidos listos en Cocina esperando entrega — "
                    + (suc != null ? suc.getNombre() : "Sede Principal"));
        }

        final Long idSede = SesionSucursal.getInstancia().getIdSucursalActiva();
        new SwingWorker<List<Pedido>, Void>() {
            @Override
            protected List<Pedido> doInBackground() throws Exception {
                return pedidoController.PedidoListarActivosPorSucursal(idSede != null ? idSede : 1L);
            }

            @Override
            protected void done() {
                try {
                    todosLosPedidos = get();
                    cargarPedidosFiltro(filtroActual);
                    actualizarContadoresFiltro();
                } catch (Exception ex) {
                    ex.printStackTrace();
                } finally {
                    cargandoCatalogo = false;
                }
            }
        }.execute();
    }

    private void cargarPedidosFiltro(String filtro) {
        if (tarjetasPanel == null) {
            return;
        }
        tarjetasPanel.removeAll();

        Long idSede = SesionSucursal.getInstancia().getIdSucursalActiva();
        List<Pedido> pedidosMostrar = new ArrayList<>();
        for (Pedido p : todosLosPedidos) {
            if (!esPedidoListo(p) || !Objects.equals(p.getIdSucursal(), idSede)) continue;
            if (aplicaFiltro(p, filtro)) {
                pedidosMostrar.add(p);
            }
        }

        if (pedidosMostrar.isEmpty()) {
            tarjetasPanel.setLayout(new BorderLayout());
            JPanel emptyBox = new JPanel();
            emptyBox.setLayout(new BoxLayout(emptyBox, BoxLayout.Y_AXIS));
            emptyBox.setBackground(Color.WHITE);
            emptyBox.putClientProperty(FlatClientProperties.STYLE,
                    "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
            emptyBox.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                    new EmptyBorder(28, 24, 28, 24)
            ));

            JLabel lblVacio = new JLabel("No hay pedidos listos para entrega en \"" + filtro + "\".");
            lblVacio.setFont(AppTheme.FONT_SUBTITLE);
            lblVacio.setForeground(AppTheme.TEXT_MAIN);
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel lblTip = new JLabel("Cuando Cocina marque un pedido como Listo aparecerá aquí automáticamente.");
            lblTip.setFont(AppTheme.FONT_SMALL);
            lblTip.setForeground(AppTheme.TEXT_MUTED);
            lblTip.setAlignmentX(Component.CENTER_ALIGNMENT);

            emptyBox.add(lblVacio);
            emptyBox.add(Box.createVerticalStrut(6));
            emptyBox.add(lblTip);
            tarjetasPanel.add(emptyBox, BorderLayout.CENTER);
        } else {
            tarjetasPanel.setLayout(new GridLayout(0, 3, 16, 16));
            for (Pedido p : pedidosMostrar) {
                tarjetasPanel.add(crearCardRecoger(p));
            }
        }

        tarjetasPanel.revalidate();
        tarjetasPanel.repaint();
    }

    private JPanel crearCardRecoger(Pedido p) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(14, 16, 14, 16)
        ));

        String canal = p.getCanalVenta() != null ? p.getCanalVenta().canal() : "Para llevar";
        String badgeTexto;
        Color badgeFg;
        Color badgeBg;
        String textoBtn;

        if ("local".equalsIgnoreCase(canal)) {
            Mesa mesa = p.getMesa();
            badgeTexto = mesa != null ? "Salón • Mesa " + mesa.getNumero() : "Salón";
            badgeFg = AppTheme.STATUS_OPTIMO;
            badgeBg = new Color(0xDC, 0xFC, 0xE7);
            textoBtn = "Confirmar en Mesa";
        } else if ("delivery".equalsIgnoreCase(canal)) {
            badgeTexto = "Delivery";
            badgeFg = AppTheme.STATUS_BLUE;
            badgeBg = new Color(0xE0, 0xF2, 0xFE);
            textoBtn = "Entregar a Repartidor";
        } else {
            badgeTexto = "Para llevar";
            badgeFg = AppTheme.PRIMARY;
            badgeBg = new Color(0xFF, 0xF7, 0xED);
            textoBtn = "Entregar al Cliente";
        }

        // Cabecera: #Pedido + badge de canal + tiempo/pago
        JPanel top = new JPanel(new BorderLayout(8, 4));
        top.setBackground(Color.WHITE);

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setBackground(Color.WHITE);

        JLabel titleLbl = new JLabel("Pedido #" + p.getId());
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel canalBadge = new JLabel(badgeTexto);
        canalBadge.setFont(AppTheme.FONT_SMALL);
        canalBadge.setForeground(badgeFg);
        canalBadge.setBackground(badgeBg);
        canalBadge.setOpaque(true);
        canalBadge.setBorder(new EmptyBorder(3, 9, 3, 9));

        topRow.add(titleLbl, BorderLayout.WEST);
        topRow.add(canalBadge, BorderLayout.EAST);

        String tiempoListo = "Listo para entrega";
        LocalDateTime fechaEstado = p.getFechaEstado();
        if (fechaEstado != null) {
            long min = Math.max(0, Duration.between(fechaEstado, LocalDateTime.now()).toMinutes());
            tiempoListo = "Listo hace " + min + " min";
        }
        String metodoPago = p.getMetodoPago() != null ? p.getMetodoPago().metodo() : "Efectivo";

        JLabel metaLbl = new JLabel(tiempoListo + "  •  Pago: " + metodoPago);
        metaLbl.setFont(AppTheme.FONT_SMALL);
        metaLbl.setForeground(AppTheme.TEXT_MUTED);

        top.add(topRow, BorderLayout.NORTH);
        top.add(metaLbl, BorderLayout.SOUTH);
        card.add(top, BorderLayout.NORTH);

        // Centro: lista legible línea por línea de productos
        JPanel itemsBox = new JPanel();
        itemsBox.setLayout(new BoxLayout(itemsBox, BoxLayout.Y_AXIS));
        itemsBox.setBackground(new Color(0xF8, 0xF9, 0xFF));
        itemsBox.setBorder(new EmptyBorder(8, 10, 8, 10));

        List<DetallePedido> detalles = p.getDetallePedido();
        if (detalles == null || detalles.isEmpty()) {
            JLabel sinDet = new JLabel("Sin detalle registrado");
            sinDet.setFont(AppTheme.FONT_SMALL);
            sinDet.setForeground(AppTheme.TEXT_MUTED);
            itemsBox.add(sinDet);
        } else {
            int maxLineas = 4;
            int mostradas = 0;
            for (DetallePedido d : detalles) {
                if (mostradas < maxLineas) {
                    JLabel itemLbl = new JLabel("• " + d.getCantidad() + "x " + d.getDescripcion());
                    itemLbl.setFont(AppTheme.FONT_REGULAR);
                    itemLbl.setForeground(AppTheme.TEXT_MAIN);
                    itemsBox.add(itemLbl);
                    mostradas++;
                }
            }
            if (detalles.size() > maxLineas) {
                JLabel masLbl = new JLabel("+ " + (detalles.size() - maxLineas) + " producto(s) más");
                masLbl.setFont(AppTheme.FONT_SMALL);
                masLbl.setForeground(AppTheme.TEXT_MUTED);
                itemsBox.add(masLbl);
            }
        }
        card.add(itemsBox, BorderLayout.CENTER);

        // Pie: total + botón de acción
        BigDecimal total = p.getTotal() != null ? p.getTotal() : new CalculadoraPago().calcularTotal(p);

        JPanel btm = new JPanel(new BorderLayout(0, 8));
        btm.setBackground(Color.WHITE);

        JPanel totRow = new JPanel(new BorderLayout());
        totRow.setBackground(Color.WHITE);
        JLabel totText = new JLabel("Total:");
        totText.setFont(AppTheme.FONT_BOLD);
        totText.setForeground(AppTheme.TEXT_MUTED);
        JLabel totVal = new JLabel(String.format("S/ %.2f", total.doubleValue()));
        totVal.setFont(AppTheme.FONT_PRICE);
        totVal.setForeground(AppTheme.TEXT_MAIN);
        totRow.add(totText, BorderLayout.WEST);
        totRow.add(totVal, BorderLayout.EAST);

        JButton btnAccion = new JButton(textoBtn);
        btnAccion.setFont(AppTheme.FONT_BOLD);
        btnAccion.setPreferredSize(new Dimension(0, 38));
        btnAccion.setFocusPainted(false);
        btnAccion.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAccion.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnAccion.addActionListener(e -> {
            btnAccion.setEnabled(false);
            btnAccion.setText("Entregando...");
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    p.entregar();
                    pedidoController.PedidoCambiarEstado(p);
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        get();
                        // Actualización local inmediata tras confirmar entrega en BD
                        todosLosPedidos.remove(p);
                        cargarPedidosFiltro(filtroActual);
                        actualizarContadoresFiltro();
                    } catch (Exception ex) {
                        btnAccion.setEnabled(true);
                        btnAccion.setText(textoBtn);
                    }
                }
            }.execute();
        });

        btm.add(totRow, BorderLayout.NORTH);
        btm.add(btnAccion, BorderLayout.SOUTH);
        card.add(btm, BorderLayout.SOUTH);
        return card;
    }

    private void iniciarActualizacionAutomatica() {
        timerActualizacion = new Timer(true);
        timerActualizacion.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    if (isShowing()) {
                        cargarPedidosDesdeBD();
                    }
                });
            }
        }, 30000, 30000);
    }

    @Override
    public void removeNotify() {
        super.removeNotify();
        if (timerActualizacion != null) {
            timerActualizacion.cancel();
            timerActualizacion = null;
        }
    }
}
