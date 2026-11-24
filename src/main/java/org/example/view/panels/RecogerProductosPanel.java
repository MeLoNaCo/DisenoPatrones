package org.example.view.panels;

import com.formdev.flatlaf.FlatClientProperties;
import org.example.view.AppTheme;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RecogerProductosPanel extends JPanel {
    public RecogerProductosPanel() {
        setLayout(new BorderLayout(0, 16));
        setBackground(AppTheme.BG_MAIN);
        setBorder(new EmptyBorder(16, 20, 16, 20));

        initUI();
    }

    private void initUI() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AppTheme.BG_MAIN);

        JLabel title = new JLabel("Recoger Pedidos");
        title.setFont(AppTheme.FONT_TITLE);
        title.setForeground(AppTheme.TEXT_MAIN);
        header.add(title, BorderLayout.WEST);

        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        filterBar.setBackground(AppTheme.BG_MAIN);
        String[] f = {"Todos (4)", "Para llevar (2)", "Delivery (2)"};
        for (int i = 0; i < f.length; i++) {
            JButton btn = new JButton(f[i]);
            btn.setFont(AppTheme.FONT_BOLD);
            if (i == 0) {
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #1e293b; foreground: #ffffff; borderWidth: 0;");
            } else {
                btn.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ffffff; foreground: #0f172a; borderColor: #e2e8f0;");
            }
            filterBar.add(btn);
        }
        header.add(filterBar, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Grilla 2x2
        JPanel grid = new JPanel(new GridLayout(2, 2, 16, 16));
        grid.setBackground(AppTheme.BG_MAIN);

        grid.add(crearCardRecoger("#1044 - Para llevar", "Cliente: Ana G. · Listo hace 3 min", new String[]{"2x Hamburguesa Clásica", "1x Papas Fritas", "1x Limonada Menta"}, "$32.20"));
        grid.add(crearCardRecoger("#1045 - Delivery", "Cliente: Luis R. · Listo hace 5 min", new String[]{"1x Pizza Margarita Grande", "2x Refresco Cola"}, "$24.50"));
        grid.add(crearCardRecoger("#1047 - Para llevar", "Cliente: Marta S. · Listo hace 1 min", new String[]{"3x Tacos al Pastor", "1x Agua de Horchata"}, "$18.00"));
        grid.add(crearCardRecoger("#1043 - Delivery", "Cliente: Jorge P. · Listo hace 8 min", new String[]{"1x Ensalada César con Pollo", "1x Sopa del Día"}, "$21.75"));

        add(grid, BorderLayout.CENTER);
    }

    private JPanel crearCardRecoger(String idTitle, String clienteInfo, String[] items, String total) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #ffffff; borderColor: #e2e8f0; borderWidth: 1;");
        card.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setBackground(Color.WHITE);
        JLabel titleLbl = new JLabel(idTitle);
        titleLbl.setFont(AppTheme.FONT_SUBTITLE);
        titleLbl.setForeground(AppTheme.TEXT_MAIN);

        JLabel subLbl = new JLabel(clienteInfo);
        subLbl.setFont(AppTheme.FONT_SMALL);
        subLbl.setForeground(AppTheme.TEXT_MUTED);
        top.add(titleLbl);
        top.add(subLbl);
        card.add(top, BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(Color.WHITE);
        body.setBorder(new EmptyBorder(8, 0, 8, 0));
        for (String it : items) {
            JLabel lbl = new JLabel(it);
            lbl.setFont(AppTheme.FONT_REGULAR);
            lbl.setForeground(AppTheme.TEXT_MAIN);
            body.add(lbl);
            body.add(Box.createVerticalStrut(4));
        }
        card.add(body, BorderLayout.CENTER);

        JPanel btm = new JPanel(new BorderLayout(0, 8));
        btm.setBackground(Color.WHITE);

        JLabel totLbl = new JLabel("Total: " + total);
        totLbl.setFont(AppTheme.FONT_BOLD);
        totLbl.setForeground(AppTheme.TEXT_MAIN);
        btm.add(totLbl, BorderLayout.NORTH);

        JButton btnEntregar = new JButton("Entregar pedido");
        btnEntregar.setFont(AppTheme.FONT_BOLD);
        btnEntregar.setPreferredSize(new Dimension(0, 36));
        btnEntregar.setFocusPainted(false);
        btnEntregar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnEntregar.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #ea580c; foreground: #ffffff; hoverBackground: #c2410c; borderWidth: 0;");
        btm.add(btnEntregar, BorderLayout.SOUTH);

        card.add(btm, BorderLayout.SOUTH);
        return card;
    }
}
