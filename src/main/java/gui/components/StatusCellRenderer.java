package gui.components;

import utils.UITheme;

import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class StatusCellRenderer extends DefaultTableCellRenderer {
    private final boolean filled;

    public StatusCellRenderer() {
        this(true);
    }

    public StatusCellRenderer(boolean filled) {
        this.filled = filled;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
        BadgeLabel badge = new BadgeLabel(value == null ? "" : value.toString());
        badge.setHorizontalAlignment(SwingConstants.CENTER);
        Color[] colors = colorsFor(badge.getText());
        badge.setForeground(filled ? UITheme.TEXT : colors[0]);
        badge.setFont(UITheme.FONT_SMALL);
        badge.setOpaque(false);
        badge.setColors(colors, filled);
        return badge;
    }

    private Color[] colorsFor(String status) {
        if ("Completed".equalsIgnoreCase(status)) {
            return new Color[]{new Color(0x28, 0xA7, 0x45), new Color(0x7B, 0xD8, 0x8C)};
        }
        if ("Cancelled".equalsIgnoreCase(status)) {
            return new Color[]{new Color(0xDC, 0x35, 0x45), new Color(0xF0, 0x8A, 0x93)};
        }
        return new Color[]{new Color(0x28, 0x64, 0xC9), new Color(0x7D, 0xA8, 0xF5)};
    }

    private static class BadgeLabel extends JLabel {
        private Color fill = UITheme.ACCENT_DARK;
        private Color border = UITheme.ACCENT;
        private boolean filled = true;

        BadgeLabel(String text) {
            super(text);
        }

        void setColors(Color[] colors, boolean filled) {
            fill = colors[0];
            border = colors[1];
            this.filled = filled;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = Math.min(getWidth() - 8, 82);
            int x = (getWidth() - width) / 2;
            int y = 6;
            int height = getHeight() - 12;
            g2.setColor(filled ? fill : UITheme.NAVY);
            g2.fillRoundRect(x, y, width, height, 8, 8);
            g2.setColor(border);
            g2.drawRoundRect(x, y, width, height, 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
