package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.PedidoController;
import org.example.dao.PedidoDao;
import org.example.entity.DetallePedido;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Producto;
import org.example.pago.CalculadoraPago;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;
import java.util.List;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.SwingUtilities;

public class RecogerProductosPanel extends JPanel {
    private final PedidoController pedidoController;
    private final CardLayout cardLayout;
    private JPanel contentPanel;
    private JButton[] filterButtons;
    private String filtroActual = "Todos";
    private List<Pedido> todosLosPedidos = new ArrayList<>();
    private Timer timerActualizacion;
    private JPanel tarjetasPanel;

    public RecogerProductosPanel(CardLayout cardLayout, JPanel contentPanel) {
        this.cardLayout = cardLayout;
        this.contentPanel = contentPanel;
        this.pedidoController = new PedidoController();
        initUI();
        cargarPedidosDesdeBD();
        iniciarActualizacionAutomatica();
    }

    private void initUI() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        // Filtros en la parte superior
        JPanel filterBar = crearBarraFiltros();
        add(filterBar, BorderLayout.NORTH);

        // Contenedor de tarjetas en centro
        JPanel gridContainer = new JPanel(new BorderLayout());
        gridContainer.setBackground(AppTheme.BG_MAIN);
        gridContainer.setBorder(new EmptyBorder(8, 0, 0, 0));

        tarjetasPanel = new JPanel();
        tarjetasPanel.setLayout(new BoxLayout(tarjetasPanel, BoxLayout.Y_AXIS));
        tarjetasPanel.setBackground(AppTheme.BG_MAIN);

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentShown(java.awt.event.ComponentEvent e) {
                cargarPedidosDesdeBD();
            }
        });
        org.example.repository.SesionSucursal.getInstancia().suscribirCambio(s -> cargarPedidosDesdeBD());

        JScrollPane scroll = new JScrollPane(tarjetasPanel);
        scroll.setBackground(AppTheme.BG_MAIN);
        scroll.getViewport().setBackground(AppTheme.BG_MAIN);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);

        gridContainer.add(scroll, BorderLayout.CENTER);
        add(gridContainer, BorderLayout.CENTER);

        // Botón Actualizar al sur
        JButton btnActualizar = new JButton("Actualizar");
        btnActualizar.setFont(AppTheme.FONT_BOLD);
        btnActualizar.setFocusPainted(false);
        btnActualizar.putClientProperty(FlatClientProperties.STYLE, "arc: 6; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        btnActualizar.addActionListener(e -> cargarPedidosDesdeBD());
        add(btnActualizar, BorderLayout.SOUTH);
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
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            btn.addActionListener(e -> actualizarFiltro(idx));
            filterButtons[i] = btn;
            panel.add(btn);
        }

        // Resaltar el primero (Todos)
        filterButtons[0].putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        filterButtons[0].setForeground(Color.WHITE);

        return panel;
    }

    private void actualizarFiltro(int idx) {
        String[] opciones = {"Todos", "Salón", "Para llevar", "Delivery"};
        filtroActual = opciones[idx];
        // Reset estilos de todos
        for (JButton btn : filterButtons) {
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            btn.setForeground(Color.BLACK);
        }
        // Resaltar el seleccionado
        filterButtons[idx].putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
        filterButtons[idx].setForeground(Color.WHITE);

        // Recargar la lista con el filtro aplicado
        cargarPedidosFiltro(filtroActual);
        // Actualizar los contadores en los botones
        actualizarContadoresFiltro();
    }

    private void actualizarContadoresFiltro() {
        int total = obtenerConteoFiltro("Todos");
        int salon = obtenerConteoFiltro("Salón");
        int paraLlevar = obtenerConteoFiltro("Para llevar");
        int delivery = obtenerConteoFiltro("Delivery");

        // Actualizar textos de los botones
        if (filterButtons != null && filterButtons.length > 0) {
            filterButtons[0].setText(String.format("Todos (%d)", total));
        }
        if (filterButtons.length > 1) {
            filterButtons[1].setText(String.format("Salón (%d)", salon));
        }
        if (filterButtons.length > 2) {
            filterButtons[2].setText(String.format("Para llevar (%d)", paraLlevar));
        }
        if (filterButtons.length > 3) {
            filterButtons[3].setText(String.format("Delivery (%d)", delivery));
        }
    }

    private int obtenerConteoFiltro(String filtro) {
        Long idSede = org.example.repository.SesionSucursal.getInstancia().getIdSucursalActiva();
        int cnt = 0;
        for (Pedido p : todosLosPedidos) {
            String estado = p.getNombreEstado();
            boolean esListo = "Listo".equalsIgnoreCase(estado) || "Listo para entrega".equalsIgnoreCase(estado);
            if (esListo && Objects.equals(p.getIdSucursal(), idSede) && aplicaFiltro(p, filtro)) {
                cnt++;
            }
        }
        return cnt;
    }

    private boolean aplicaFiltro(Pedido p, String filtro) {
        String canal = p.getCanalVenta().canal();
        if ("Todos".equals(filtro)) return true;
        if ("Salón".equals(filtro)) return "local".equalsIgnoreCase(canal);
        if ("Para llevar".equals(filtro)) return !"delivery".equalsIgnoreCase(canal) && !"local".equalsIgnoreCase(canal);
        if ("Delivery".equals(filtro)) return "delivery".equalsIgnoreCase(canal);
        return true;
    }

    private void cargarPedidosDesdeBD() {
        if (cargandoCatalogo) {
            return;
        }
        cargandoCatalogo = true;
        new SwingWorker<List<Pedido>, Void>() {
            @Override
            protected List<Pedido> doInBackground() throws Exception {
                return pedidoController.PedidoListar();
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
        if (tarjetasPanel != null) {
            Component[] comps = tarjetasPanel.getComponents();
            for (Component c : comps) {
                tarjetasPanel.remove(c);
            }
            tarjetasPanel.revalidate();
            tarjetasPanel.repaint();
        }

        int maxItemsPorTarjeta = 3;

        Long idSede = org.example.repository.SesionSucursal.getInstancia().getIdSucursalActiva();
        List<Pedido> pedidosMostrar = new ArrayList<>();
        for (Pedido p : todosLosPedidos) {
            String estado = p.getNombreEstado();
            boolean esListo = "Listo".equalsIgnoreCase(estado) || "Listo para entrega".equalsIgnoreCase(estado);
            if (!esListo || !Objects.equals(p.getIdSucursal(), idSede)) continue;
            if (aplicaFiltro(p, filtro)) {
                pedidosMostrar.add(p);
            }
        }

        for (Pedido p : pedidosMostrar) {
            String tiempoListo = "";
            LocalDateTime fechaEstado = p.getFechaEstado();
            if (fechaEstado != null) {
                Duration dur = Duration.between(fechaEstado, LocalDateTime.now());
                long min = dur.toMinutes();
                if (min < 0) min = 0;
                tiempoListo = "Listo hace " + min + " min";
            }

            List<DetallePedido> detalles = p.getDetallePedido();
            String itemsTexto = construirItemsTexto(detalles, maxItemsPorTarjeta);

            String canal = p.getCanalVenta().canal();
            String destino;
            if ("local".equalsIgnoreCase(canal) || "local".equals(canal)) {
                destino = "#" + p.getId() + " - Salón";
                Mesa mesa = p.getMesa();
                if (mesa != null) {
                    destino += " Mesa " + mesa.getNumero();
                }
            } else if ("delivery".equalsIgnoreCase(canal)) {
                destino = "#" + p.getId() + " - Delivery";
            } else {
                destino = "#" + p.getId() + " - Para llevar";
            }

            CalculadoraPago calc = new CalculadoraPago();
            BigDecimal total = calc.calcularTotal(p);
            String totalStr = "S/ " + String.format("%.2f", total);

            JPanel card = crearCardRecoger(p, destino, tiempoListo, itemsTexto, totalStr);
            card.setMaximumSize(new Dimension(300, 180));
            card.setPreferredSize(new Dimension(300, 180));
            if (tarjetasPanel != null) {
                tarjetasPanel.add(card);
                tarjetasPanel.add(Box.createRigidArea(new Dimension(0, 8)));
            }
        }

        if (tarjetasPanel != null && tarjetasPanel.getComponentCount() == 0) {
            JLabel lblVacio = new JLabel("No hay pedidos Listo con el filtro seleccionado.");
            lblVacio.setFont(AppTheme.FONT_REGULAR);
            lblVacio.setForeground(AppTheme.TEXT_MUTED);
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            tarjetasPanel.add(lblVacio);
            tarjetasPanel.revalidate();
            tarjetasPanel.repaint();
        }
    }

    private String construirItemsTexto(List<DetallePedido> detalles, int maxLineas) {
        if (detalles == null || detalles.isEmpty()) return "";
        StringBuilder sb = new StringBuilder();
        int mostradas = 0;
        int totalProductos = detalles.size();

        for (DetallePedido d : detalles) {
            if (mostradas < maxLineas) {
                if (sb.length() > 0) sb.append(" | ");
                sb.append(d.getCantidad()).append("x ").append(d.getDescripcion());
                mostradas++;
            }
        }

        if (detalles.size() > maxLineas) {
            sb.append(" +").append(totalProductos - maxLineas).append(" más");
        }

        return sb.toString();
    }

    private JPanel crearCardRecoger(Pedido p, String destino, String tiempoListo, String items, String total) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        card.setBorder(new EmptyBorder(12, 12, 12, 12));
        card.setMaximumSize(new Dimension(320, 180));
        card.setPreferredSize(new Dimension(320, 180));

        // Fila superior: destino + tiempo
        JLabel titleLbl = new JLabel(destino);
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_MAIN);
        titleLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel tiempoLbl = new JLabel(tiempoListo);
        tiempoLbl.setFont(AppTheme.FONT_SMALL);
        tiempoLbl.setForeground(AppTheme.TEXT_MUTED);
        tiempoLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setBackground(Color.WHITE);
        top.add(titleLbl);
        top.add(Box.createVerticalStrut(2));
        top.add(tiempoLbl);
        card.add(top, BorderLayout.NORTH);

        // Centro: ítems
        JLabel itemsLbl = new JLabel(items);
        itemsLbl.setFont(AppTheme.FONT_REGULAR);
        itemsLbl.setForeground(AppTheme.TEXT_MAIN);
        itemsLbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(itemsLbl, BorderLayout.CENTER);

        // Fila inferior: total + botón
        JPanel btm = new JPanel(new BorderLayout(0, 4));
        btm.setBackground(Color.WHITE);
        JLabel totLbl = new JLabel("Total: " + total);
        totLbl.setFont(AppTheme.FONT_BOLD);
        totLbl.setForeground(AppTheme.TEXT_MAIN);
        btm.add(totLbl, BorderLayout.NORTH);

        // Botón según el canal
        String canal = p.getCanalVenta().canal();
        String textoBtn;
        if ("local".equalsIgnoreCase(canal) || "local".equals(canal)) {
            textoBtn = "Confirmar en mesa";
        } else {
            textoBtn = "Entregar pedido";
        }
        JButton btnAccion = new JButton(textoBtn);
        btnAccion.setFont(AppTheme.FONT_BOLD);
        btnAccion.setFocusPainted(false);
        btnAccion.putClientProperty(FlatClientProperties.STYLE, "arc: 6; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnAccion.addActionListener(e -> {
            btnAccion.setEnabled(false);
            new SwingWorker<Void, Void>() {
                @Override
                protected Void doInBackground() throws Exception {
                    p.entregar();
                    pedidoController.PedidoCambiarEstado(p);
                    return null;
                }

                @Override
                protected void done() {
                    cargarPedidosDesdeBD();
                }
            }.execute();
        });
        btm.add(btnAccion, BorderLayout.SOUTH);

        card.add(btm, BorderLayout.SOUTH);
        return card;
    }

    // Auto-actualización cada 30 segundos
    private boolean cargandoCatalogo = false;

    private void iniciarActualizacionAutomatica() {
        timerActualizacion = new Timer();
        timerActualizacion.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() -> {
                    try {
                        cargarPedidosDesdeBD();
                    } catch (Exception ex) {
                        ex.printStackTrace();
                    }
                });
            }
        }, 0, 30000);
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