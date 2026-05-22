package utils;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.BorderFactory;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;

public final class UITheme {
    public static final Color NAVY = new Color(0x06, 0x1A, 0x2F);
    public static final Color SIDEBAR = new Color(0x09, 0x23, 0x3F);
    public static final Color NAVY_2 = new Color(0x09, 0x23, 0x3F);
    public static final Color NAVY_3 = new Color(0x10, 0x32, 0x56);
    public static final Color CARD = new Color(0x15, 0x3A, 0x5B);
    public static final Color CARD_2 = new Color(0x10, 0x31, 0x50);
    public static final Color FIELD = new Color(0x0D, 0x2A, 0x49);
    public static final Color ACCENT = new Color(0x39, 0x7C, 0xF6);
    public static final Color ACCENT_DARK = new Color(0x28, 0x64, 0xC9);
    public static final Color GREEN = new Color(94, 186, 88);
    public static final Color RED = new Color(244, 76, 85);
    public static final Color YELLOW = new Color(244, 203, 30);
    public static final Color PURPLE = new Color(128, 88, 205);
    public static final Color TEXT = Color.WHITE;
    public static final Color MUTED = new Color(0xB8, 0xC7, 0xD9);
    public static final Color BORDER = new Color(0x2D, 0x4D, 0x6A);
    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {}

    public static void install() {
        FlatDarkLaf.setup();
        UIManager.put("defaultFont", FONT);
        UIManager.put("Button.arc", 7);
        UIManager.put("Button.borderWidth", 0);
        UIManager.put("Component.arc", 7);
        UIManager.put("TextComponent.arc", 7);
        UIManager.put("Component.focusWidth", 1);
        UIManager.put("Component.innerFocusWidth", 0);
        UIManager.put("Component.borderColor", BORDER);
        UIManager.put("TextField.background", FIELD);
        UIManager.put("TextField.foreground", TEXT);
        UIManager.put("TextField.placeholderForeground", MUTED);
        UIManager.put("ComboBox.background", FIELD);
        UIManager.put("ComboBox.foreground", TEXT);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.background", NAVY);
        UIManager.put("Table.foreground", TEXT);
        UIManager.put("Table.gridColor", new Color(28, 60, 96));
        UIManager.put("Table.selectionBackground", ACCENT_DARK);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("TableHeader.background", NAVY_2);
        UIManager.put("TableHeader.foreground", TEXT);
        UIManager.put("TableHeader.separatorColor", BORDER);
        UIManager.put("ScrollPane.background", NAVY);
        UIManager.put("ScrollPane.border", BorderFactory.createLineBorder(BORDER));
        UIManager.put("TabbedPane.selectedBackground", ACCENT_DARK);
        UIManager.put("TabbedPane.contentAreaColor", NAVY);
        UIManager.put("Panel.background", NAVY);
    }

    public static javax.swing.border.Border empty(int top, int left, int bottom, int right) {
        return BorderFactory.createEmptyBorder(top, left, bottom, right);
    }
}
