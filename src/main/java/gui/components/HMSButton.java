package gui.components;

import utils.UITheme;

import javax.swing.JButton;
import javax.swing.Icon;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Insets;

public class HMSButton extends JButton {
    public HMSButton(String text) {
        this(text, null);
    }

    public HMSButton(String text, Icon icon) {
        super(text, icon);
        setFocusPainted(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setBackground(UITheme.NAVY_3);
        setForeground(UITheme.TEXT);
        setFont(new Font("Segoe UI", Font.PLAIN, 12));
        setMargin(new Insets(7, 12, 7, 12));
    }
}
