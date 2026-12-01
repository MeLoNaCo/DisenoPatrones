package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.controller.MesaController;
import org.example.controller.PedidoController;
import org.example.entity.DetallePedido;
import org.example.entity.EstadoMesa;
import org.example.entity.Mesa;
import org.example.entity.Pedido;
import org.example.entity.Sucursal;
import org.example.repository.SesionSucursal;
import org.example.view.AppTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Panel interactivo de Mesas del Salón.
 * Permite seleccionar cualquier mesa para consultar sus pedidos activos desde BD y cobrar/liberar la mesa.
 */
public class MesasPanel extends JPanel {
    private JLabel lblTituloSede;
    private JPanel gridMesas;
    private JLabel detalleMesaTitulo;
    private JLabel detalleMesaSubtitulo;
    private JPanel itemsMesa;
    private JLabel vtot;
    private JButton btnCobrar;

    private List<Mesa> mesasActivas = new ArrayList<>();
    private final Map<Long, List<Pedido>> pedidosPorMesa = new LinkedHashMap<>();
    private Mesa mesaSeleccionada;

    public MesasPanel() {
        setLayout(new BorderLayout(20, 0));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();

        SesionSucursal.getInstancia().suscribirCambio(s -> cargarMesas());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                cargarMesas();
            }
        });
    }

    private void initUI() {
        // Columna izquierda: cabecera + grilla de mesas
        JPanel leftContainer = new JPanel(new BorderLayout(0, 14));
        leftContainer.setBackground(AppTheme.BG_MAIN);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_MAIN);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setBackground(AppTheme.BG_MAIN);

        lblTituloSede = new JLabel("Mesas del Salón");
        lblTituloSede.setFont(AppTheme.FONT_TITLE);
        lblTituloSede.setForeground(AppTheme.TEXT_MAIN);

        JLabel lblSub = new JLabel("Haz clic en una mesa para revisar sus pedidos activos y realizar el cobro");
        lblSub.setFont(AppTheme.FONT_SMALL);
        lblSub.setForeground(AppTheme.TEXT_MUTED);

        titleBox.add(lblTituloSede);
        titleBox.add(lblSub);

        JButton btnActualizar = new JButton("↻ Actualizar");
        btnActualizar.setFont(AppTheme.FONT_BOLD);
        btnActualizar.setFocusPainted(false);
        btnActualizar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnActualizar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0; hoverBackground: #f1f5f9;");
        btnActualizar.addActionListener(e -> cargarMesas());

        header.add(titleBox, BorderLayout.WEST);
        header.add(btnActualizar, BorderLayout.EAST);
        leftContainer.add(header, BorderLayout.NORTH);

        gridMesas = new JPanel(new GridLayout(0, 3, 14, 14));
        gridMesas.setBackground(AppTheme.BG_MAIN);

        JPanel gridWrap = new JPanel(new BorderLayout());
        gridWrap.setBackground(AppTheme.BG_MAIN);
        gridWrap.add(gridMesas, BorderLayout.NORTH);

        JScrollPane scrollMesas = new JScrollPane(gridWrap);
        scrollMesas.setBorder(BorderFactory.createEmptyBorder());
        scrollMesas.getViewport().setBackground(AppTheme.BG_MAIN);
        leftContainer.add(scrollMesas, BorderLayout.CENTER);

        add(leftContainer, BorderLayout.CENTER);

        // Panel Cobro Lateral
        JPanel panelCobro = new JPanel(new BorderLayout(0, 14));
        panelCobro.setPreferredSize(new Dimension(360, 0));
        panelCobro.setBackground(Color.WHITE);
        panelCobro.putClientProperty(FlatClientProperties.STYLE, "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12");
        panelCobro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AppTheme.BORDER, 1),
                new EmptyBorder(18, 18, 18, 18)
        ));

        JPanel cobroHeader = new JPanel(new GridLayout(2, 1, 0, 4));
        cobroHeader.setBackground(Color.WHITE);

        detalleMesaTitulo = new JLabel("Seleccione una mesa");
        detalleMesaTitulo.setFont(AppTheme.FONT_TITLE);
        detalleMesaTitulo.setForeground(AppTheme.TEXT_MAIN);

        detalleMesaSubtitulo = new JLabel("Haz clic en una tarjeta para ver sus pedidos");
        detalleMesaSubtitulo.setFont(AppTheme.FONT_SMALL);
        detalleMesaSubtitulo.setForeground(AppTheme.TEXT_MUTED);

        cobroHeader.add(detalleMesaTitulo);
        cobroHeader.add(detalleMesaSubtitulo);
        panelCobro.add(cobroHeader, BorderLayout.NORTH);

        itemsMesa = new JPanel();
        itemsMesa.setLayout(new BoxLayout(itemsMesa, BoxLayout.Y_AXIS));
        itemsMesa.setBackground(Color.WHITE);

        JScrollPane scrollItems = new JScrollPane(itemsMesa);
        scrollItems.setBorder(BorderFactory.createEmptyBorder());
        scrollItems.getViewport().setBackground(Color.WHITE);
        panelCobro.add(scrollItems, BorderLayout.CENTER);

        // Footer Cobro
        JPanel footerMesa = new JPanel(new BorderLayout(0, 12));
        footerMesa.setBackground(Color.WHITE);

        JPanel rowTot = new JPanel(new BorderLayout());
        rowTot.setBackground(Color.WHITE);
        JLabel lbt = new JLabel("Total mesa:");
        lbt.setFont(AppTheme.FONT_BOLD);
        lbt.setForeground(AppTheme.TEXT_MAIN);
        vtot = new JLabel("S/ 0.00");
        vtot.setFont(new Font("Inter", Font.BOLD, 22));
        vtot.setForeground(AppTheme.PRIMARY);
        rowTot.add(lbt, BorderLayout.WEST);
        rowTot.add(vtot, BorderLayout.EAST);
        footerMesa.add(rowTot, BorderLayout.NORTH);

        btnCobrar = new JButton("Cobrar y liberar mesa");
        btnCobrar.setFont(AppTheme.FONT_BOLD);
        btnCobrar.setPreferredSize(new Dimension(0, 44));
        btnCobrar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnCobrar.setEnabled(false);
        btnCobrar.putClientProperty(FlatClientProperties.STYLE,
                "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btnCobrar.addActionListener(e -> cobrarMesaSeleccionada());
        footerMesa.add(btnCobrar, BorderLayout.SOUTH);

        panelCobro.add(footerMesa, BorderLayout.SOUTH);
        add(panelCobro, BorderLayout.EAST);
    }

    public void cargarMesas() {
        Sucursal suc = SesionSucursal.getInstancia().getSucursalActiva();
        long idSede = suc != null && suc.getId() != null ? suc.getId() : 1L;
        if (lblTituloSede != null) {
            lblTituloSede.setText("Mesas del Salón — " + (suc != null ? suc.getNombre() : "Sede Principal"));
        }

        new SwingWorker<DatosMesas, Void>() {
            @Override
            protected DatosMesas doInBackground() throws Exception {
                List<Mesa> mesas = new MesaController().MesaListarActivas();
                List<Pedido> pedidos = new PedidoController().PedidoListarActivosPorSucursal(idSede);
                return new DatosMesas(mesas, pedidos);
            }

            @Override
            protected void done() {
                try {
                    DatosMesas datos = get();
                    mesasActivas = datos.mesas;
                    pedidosPorMesa.clear();
                    for (Pedido p : datos.pedidos) {
                        if (p.getMesa() == null || p.getMesa().getId() == null) {
                            continue;
                        }
                        if (!Objects.equals(p.getIdSucursal(), idSede)) {
                            continue;
                        }
                        if ("Entregado".equalsIgnoreCase(p.getNombreEstado())) {
                            continue;
                        }
                        pedidosPorMesa
                                .computeIfAbsent(p.getMesa().getId(), k -> new ArrayList<>())
                                .add(p);
                    }
                    sincronizarSeleccionInicial();
                    mostrarMesas();
                    actualizarPanelDetalle();
                } catch (Exception ex) {
                    gridMesas.removeAll();
                    gridMesas.add(new JLabel("No se pudieron cargar las mesas."));
                    gridMesas.revalidate();
                    gridMesas.repaint();
                }
            }
        }.execute();
    }

    private void sincronizarSeleccionInicial() {
        if (mesasActivas.isEmpty()) {
            mesaSeleccionada = null;
            return;
        }
        if (mesaSeleccionada != null && mesaSeleccionada.getId() != null) {
            for (Mesa m : mesasActivas) {
                if (mesaSeleccionada.getId().equals(m.getId())) {
                    mesaSeleccionada = m;
                    return;
                }
            }
        }
        // Si no había selección previa, prioriza la primera mesa con pedidos activos
        for (Mesa m : mesasActivas) {
            List<Pedido> ped = pedidosPorMesa.get(m.getId());
            if ((ped != null && !ped.isEmpty()) || !m.estaDisponible()) {
                mesaSeleccionada = m;
                return;
            }
        }
        mesaSeleccionada = mesasActivas.get(0);
    }

    private void mostrarMesas() {
        gridMesas.removeAll();
        if (mesasActivas.isEmpty()) {
            JLabel lblVacio = new JLabel("No hay mesas activas.");
            lblVacio.setFont(AppTheme.FONT_REGULAR);
            lblVacio.setForeground(AppTheme.TEXT_MUTED);
            gridMesas.add(lblVacio);
        } else {
            for (Mesa m : mesasActivas) {
                List<Pedido> activos = pedidosPorMesa.getOrDefault(m.getId(), List.of());
                boolean ocupada = !activos.isEmpty() || !m.estaDisponible();
                boolean selected = mesaSeleccionada != null && Objects.equals(mesaSeleccionada.getId(), m.getId());
                gridMesas.add(crearMesaCard(m, activos, ocupada, selected));
            }
        }
        gridMesas.revalidate();
        gridMesas.repaint();
    }

    private JPanel crearMesaCard(Mesa m, List<Pedido> activos, boolean ocupada, boolean selected) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(0, 126));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color borderColor = selected ? AppTheme.PRIMARY : AppTheme.BORDER;
        int borderThickness = selected ? 2 : 1;
        String borderStyle = selected
                ? "background: #ffffff; border: 1,1,1,1,#EA580C,2,12"
                : "background: #ffffff; border: 1,1,1,1,#E2E8F0,1,12";
        card.putClientProperty(FlatClientProperties.STYLE, borderStyle);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor, borderThickness),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);

        JLabel nameLbl = new JLabel("Mesa " + m.getNumero());
        nameLbl.setFont(AppTheme.FONT_SUBTITLE);
        nameLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel stateLbl = new JLabel(ocupada ? "Ocupada" : "Libre");
        stateLbl.setFont(AppTheme.FONT_SMALL);
        stateLbl.setOpaque(true);
        stateLbl.setBorder(new EmptyBorder(3, 8, 3, 8));
        if (ocupada) {
            stateLbl.setForeground(AppTheme.STATUS_BAJO);
            stateLbl.setBackground(new Color(0xFF, 0xF7, 0xED));
        } else {
            stateLbl.setForeground(AppTheme.STATUS_BLUE);
            stateLbl.setBackground(new Color(0xE0, 0xF2, 0xFE));
        }

        top.add(nameLbl, BorderLayout.WEST);
        top.add(stateLbl, BorderLayout.EAST);
        card.add(top, BorderLayout.NORTH);

        String infoMedio = m.getMesero() != null
                ? m.getCapacidad() + " pers. • Mesero: " + m.getMesero().getNombre()
                : m.getCapacidad() + " personas";
        JLabel capLbl = new JLabel(infoMedio);
        capLbl.setFont(AppTheme.FONT_SMALL);
        capLbl.setForeground(AppTheme.TEXT_MUTED);
        card.add(capLbl, BorderLayout.CENTER);

        String resumenPedidos;
        if (!activos.isEmpty()) {
            BigDecimal sum = sumarPedidos(activos);
            resumenPedidos = activos.size() + (activos.size() == 1 ? " pedido activo" : " pedidos activos")
                    + " • S/ " + String.format("%.2f", sum.doubleValue());
        } else {
            resumenPedidos = "Sin pedidos activos";
        }
        JLabel pedLbl = new JLabel(resumenPedidos);
        pedLbl.setFont(!activos.isEmpty() ? AppTheme.FONT_BOLD : AppTheme.FONT_SMALL);
        pedLbl.setForeground(!activos.isEmpty() ? AppTheme.TEXT_MAIN : AppTheme.TEXT_MUTED);
        card.add(pedLbl, BorderLayout.SOUTH);

        card.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mesaSeleccionada = m;
                mostrarMesas();
                actualizarPanelDetalle();
            }
        });

        return card;
    }

    private void actualizarPanelDetalle() {
        itemsMesa.removeAll();

        if (mesaSeleccionada == null) {
            detalleMesaTitulo.setText("Seleccione una mesa");
            detalleMesaSubtitulo.setText("Haz clic en una mesa de la izquierda");
            vtot.setText("S/ 0.00");
            btnCobrar.setEnabled(false);
            itemsMesa.revalidate();
            itemsMesa.repaint();
            return;
        }

        List<Pedido> activos = pedidosPorMesa.getOrDefault(mesaSeleccionada.getId(), List.of());
        boolean ocupada = !activos.isEmpty() || !mesaSeleccionada.estaDisponible();

        detalleMesaTitulo.setText("Mesa " + mesaSeleccionada.getNumero());
        if (activos.isEmpty()) {
            detalleMesaSubtitulo.setText(ocupada
                    ? "Mesa marcada como ocupada (sin pedidos pendientes)"
                    : "Mesa libre • Capacidad " + mesaSeleccionada.getCapacidad() + " personas");

            JLabel lblVacio = new JLabel("<html><body style='width:280px; color:#64748b;'>"
                    + "No hay pedidos activos asignados a esta mesa.<br><br>"
                    + "Puedes enviar platos desde la pestaña <b>Pedido</b> seleccionando canal <b>Salón</b> y esta mesa."
                    + "</body></html>");
            lblVacio.setFont(AppTheme.FONT_REGULAR);
            lblVacio.setAlignmentX(Component.LEFT_ALIGNMENT);
            itemsMesa.add(lblVacio);

            vtot.setText("S/ 0.00");
            btnCobrar.setEnabled(ocupada);
            btnCobrar.setText(ocupada ? "Liberar mesa" : "Cobrar y liberar mesa");
        } else {
            detalleMesaSubtitulo.setText(activos.size() + (activos.size() == 1 ? " orden activa" : " órdenes activas")
                    + (mesaSeleccionada.getMesero() != null ? " • Mesero: " + mesaSeleccionada.getMesero().getNombre() : ""));

            BigDecimal totalMesa = BigDecimal.ZERO;
            for (Pedido p : activos) {
                BigDecimal totOrden = p.getTotal() != null ? p.getTotal() : p.calcularMontoFinal();
                totalMesa = totalMesa.add(totOrden);

                JPanel orderHeader = new JPanel(new BorderLayout());
                orderHeader.setBackground(new Color(0xF8, 0xF9, 0xFF));
                orderHeader.setBorder(new EmptyBorder(6, 8, 6, 8));
                orderHeader.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
                orderHeader.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel lblOrd = new JLabel("Orden #" + p.getId());
                lblOrd.setFont(AppTheme.FONT_BOLD);
                lblOrd.setForeground(AppTheme.TEXT_MAIN);

                JLabel lblEst = new JLabel(p.getNombreEstado());
                lblEst.setFont(AppTheme.FONT_SMALL);
                lblEst.setForeground(AppTheme.PRIMARY);

                orderHeader.add(lblOrd, BorderLayout.WEST);
                orderHeader.add(lblEst, BorderLayout.EAST);
                itemsMesa.add(orderHeader);
                itemsMesa.add(Box.createVerticalStrut(6));

                if (p.getDetallePedido() != null) {
                    for (DetallePedido d : p.getDetallePedido()) {
                        String desc = d.getCantidad() + "x " + d.getDescripcion();
                        String monto = String.format("S/ %.2f", d.getSubtotal().doubleValue());
                        itemsMesa.add(crearFila(desc, monto));
                        itemsMesa.add(Box.createVerticalStrut(5));
                    }
                }

                String metodo = p.getMetodoPago() != null ? p.getMetodoPago().metodo() : "Efectivo";
                JLabel lblMeta = new JLabel("Pago: " + metodo + "  •  Total orden: S/ " + String.format("%.2f", totOrden.doubleValue()));
                lblMeta.setFont(AppTheme.FONT_SMALL);
                lblMeta.setForeground(AppTheme.TEXT_MUTED);
                lblMeta.setAlignmentX(Component.LEFT_ALIGNMENT);
                itemsMesa.add(lblMeta);
                itemsMesa.add(Box.createVerticalStrut(12));
            }

            vtot.setText(String.format("S/ %.2f", totalMesa.doubleValue()));
            btnCobrar.setEnabled(true);
            btnCobrar.setText("Cobrar y liberar mesa");
        }

        itemsMesa.revalidate();
        itemsMesa.repaint();
    }

    private void cobrarMesaSeleccionada() {
        if (mesaSeleccionada == null) {
            return;
        }
        List<Pedido> activos = pedidosPorMesa.getOrDefault(mesaSeleccionada.getId(), List.of());
        BigDecimal total = sumarPedidos(activos);

        String mensaje = activos.isEmpty()
                ? "¿Deseas marcar la Mesa " + mesaSeleccionada.getNumero() + " como Libre?"
                : "¿Confirmas el cobro de la Mesa " + mesaSeleccionada.getNumero()
                + " por " + String.format("S/ %.2f", total.doubleValue())
                + " (" + activos.size() + " orden/es)?\nLos pedidos pasarán a estado Entregado y la mesa quedará Libre.";

        int confirm = JOptionPane.showConfirmDialog(
                this,
                mensaje,
                "Cobrar Mesa",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        btnCobrar.setEnabled(false);
        Mesa mesaObjetivo = mesaSeleccionada;
        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                PedidoController pedidoController = new PedidoController();
                for (Pedido p : activos) {
                    p.entregar();
                    pedidoController.PedidoCambiarEstado(p);
                }
                mesaObjetivo.setEstado(EstadoMesa.LIBRE);
                new MesaController().MesaActualizar(mesaObjetivo);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    // Actualización inmediata en memoria sin esperar otra recarga completa a BD
                    mesaObjetivo.setEstado(EstadoMesa.LIBRE);
                    pedidosPorMesa.remove(mesaObjetivo.getId());
                    mostrarMesas();
                    actualizarPanelDetalle();
                    JOptionPane.showMessageDialog(MesasPanel.this,
                            "Mesa " + mesaObjetivo.getNumero() + " cobrada y liberada correctamente.",
                            "Cobro POS", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
                    JOptionPane.showMessageDialog(MesasPanel.this,
                            "No se pudo completar el cobro: " + causa.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    btnCobrar.setEnabled(true);
                }
            }
        }.execute();
    }

    private BigDecimal sumarPedidos(List<Pedido> pedidos) {
        BigDecimal sum = BigDecimal.ZERO;
        for (Pedido p : pedidos) {
            BigDecimal tot = p.getTotal() != null ? p.getTotal() : p.calcularMontoFinal();
            sum = sum.add(tot);
        }
        return sum;
    }

    private JPanel crearFila(String item, String precio) {
        JPanel r = new JPanel(new BorderLayout(8, 0));
        r.setBackground(Color.WHITE);
        r.setMaximumSize(new Dimension(Integer.MAX_VALUE, 24));
        r.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel l1 = new JLabel(item);
        l1.setFont(AppTheme.FONT_REGULAR);
        l1.setForeground(AppTheme.TEXT_MAIN);

        JLabel l2 = new JLabel(precio);
        l2.setFont(AppTheme.FONT_BOLD);
        l2.setForeground(AppTheme.TEXT_MAIN);

        r.add(l1, BorderLayout.CENTER);
        r.add(l2, BorderLayout.EAST);
        return r;
    }

    private static final class DatosMesas {
        final List<Mesa> mesas;
        final List<Pedido> pedidos;

        DatosMesas(List<Mesa> mesas, List<Pedido> pedidos) {
            this.mesas = mesas;
            this.pedidos = pedidos;
        }
    }
}
