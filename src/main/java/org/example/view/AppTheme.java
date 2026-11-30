package org.example.view;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.Font;

public class AppTheme {
    // Colores corporativos RestoApp
    public static final Color BG_MAIN       = new Color(0xF8, 0xF9, 0xFF);
    public static final Color CARD_BG       = Color.WHITE;
    public static final Color PRIMARY       = new Color(0xEA, 0x58, 0x0C); // Naranja #ea580c
    public static final Color PRIMARY_HOVER = new Color(0xC2, 0x41, 0x0C);
    public static final Color SECONDARY     = new Color(0x1E, 0x29, 0x3B); // Slate oscuro #1e293b
    public static final Color TEXT_MAIN     = new Color(0x0F, 0x17, 0x2A);
    public static final Color TEXT_MUTED    = new Color(0x64, 0x74, 0x8B);
    public static final Color BORDER        = new Color(0xE2, 0xE8, 0xF0);
    public static final Color BORDER_ACTIVE = new Color(0xEA, 0x58, 0x0C);
    
    // Estados de stock y pedidos
    public static final Color STATUS_OPTIMO = new Color(0x16, 0xA3, 0x4A); // Verde
    public static final Color STATUS_BAJO   = new Color(0xEA, 0x58, 0x0C); // Naranja
    public static final Color STATUS_CRIT   = new Color(0xDC, 0x26, 0x26); // Rojo
    public static final Color STATUS_BLUE   = new Color(0x02, 0x84, 0xC7); // Azul cielo

    // Tipografías
    public static final Font FONT_LOGO     = new Font("Inter", Font.BOLD, 17);
    public static final Font FONT_TITLE    = new Font("Inter", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Inter", Font.BOLD, 15);
    public static final Font FONT_BOLD     = new Font("Inter", Font.BOLD, 13);
    public static final Font FONT_REGULAR  = new Font("Inter", Font.PLAIN, 13);
    public static final Font FONT_SMALL    = new Font("Inter", Font.PLAIN, 11);
    public static final Font FONT_PRICE    = new Font("Inter", Font.BOLD, 16);

    // Filas de los desplegables: texto oscuro sobre fondo claro
    private static final Color COMBO_ROW_BG    = Color.WHITE;
    private static final Color COMBO_ROW_SEL_BG = new Color(0xFF, 0xED, 0xD5);

    /**
     * Inicializa FlatLaf configurando variables de interfaz personalizadas
     */
    public static void setupFlatLaf() {
        // Redondeo general y colores de acento FlatLaf
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("ScrollBar.thumbArc", 999);
        UIManager.put("ScrollBar.width", 8);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("Component.focusedBorderColor", PRIMARY);
        
        // Estilos de tablas
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("TableHeader.bottomSeparatorColor", BORDER);

        // Estilos globales de desplegables (control y lista)
        UIManager.put("ComboBox.font", FONT_REGULAR);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.foreground", TEXT_MAIN);
        UIManager.put("ComboBox.selectionBackground", COMBO_ROW_SEL_BG);
        UIManager.put("ComboBox.selectionForeground", TEXT_MAIN);
        UIManager.put("ComboBox.buttonBackground", Color.WHITE);
        UIManager.put("ComboBox.buttonArrowColor", TEXT_MAIN);

        FlatLightLaf.setup();
    }

    /**
     * Aplica el estilo común a todos los JComboBox contenidos en un panel.
     * Centraliza altura, fuente, filas visibles y colores de la lista desplegable.
     */
    public static void styleComboBoxes(Container root) {
        for (Component c : root.getComponents()) {
            if (c instanceof JComboBox) {
                styleComboBox((JComboBox<?>) c);
            }
            if (c instanceof Container) {
                styleComboBoxes((Container) c);
            }
        }
    }

    /** Configura un JComboBox: control de altura normal y lista legible (máx. 8 filas). */
    @SuppressWarnings("unchecked")
    public static void styleComboBox(JComboBox<?> cb) {
        cb.setFont(FONT_REGULAR);
        Dimension pref = cb.getPreferredSize();
        int ancho = (pref == null || pref.width < 120) ? 200 : pref.width;
        cb.setPreferredSize(new Dimension(ancho, 34));
        cb.setMaximumRowCount(8);
        cb.setBackground(Color.WHITE);
        cb.setForeground(TEXT_MAIN);

        if (Boolean.TRUE.equals(cb.getClientProperty("restoapp.comboStyled"))) {
            return;
        }
        cb.putClientProperty("restoapp.comboStyled", Boolean.TRUE);

        ListCellRenderer<Object> base = (ListCellRenderer<Object>) cb.getRenderer();
        ListCellRenderer<Object> envoltorio = (list, value, index, isSelected, cellHasFocus) -> {
            Component c = base.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (c instanceof JComponent) {
                JComponent jc = (JComponent) c;
                jc.setFont(FONT_REGULAR);
                jc.setBorder(new EmptyBorder(6, 8, 6, 8));
                jc.setOpaque(true);
                boolean enLista = index >= 0;
                jc.setBackground(enLista && isSelected ? COMBO_ROW_SEL_BG : COMBO_ROW_BG);
                jc.setForeground(TEXT_MAIN);
            }
            return c;
        };
        cb.setRenderer(envoltorio);
    }
}
