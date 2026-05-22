package gui.components;

import utils.UITheme;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Font;

public class HeaderPanel extends JPanel {
    public HeaderPanel(String title) {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(UITheme.empty(12, 14, 8, 14));

        JLabel left = new JLabel("<html><b>Welcome, Admin</b><br>" + title + "</html>");
        left.setForeground(UITheme.TEXT);
        left.setFont(new Font("Segoe UI", Font.PLAIN, 16));

        add(left, BorderLayout.WEST);
        add(new RealTimeClock(), BorderLayout.EAST);
    }
}
