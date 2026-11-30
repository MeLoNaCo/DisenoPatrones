package org.example.view;

import com.formdev.flatlaf.FlatLightLaf;
import javax.swing.*;
import java.awt.Color;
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

        FlatLightLaf.setup();
    }
}
