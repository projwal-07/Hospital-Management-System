package gui.components;

import utils.UITheme;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class RealTimeClock extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm:ss a");

    private final JLabel dateLabel = new JLabel();
    private final JLabel timeLabel = new JLabel();

    public RealTimeClock() {
        setOpaque(false);
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        add(row("CALENDAR_ALT", dateLabel));
        add(Box.createVerticalStrut(4));
        add(row("CLOCK", timeLabel));
        update();
        new Timer(1000, event -> update()).start();
    }

    private JPanel row(String iconName, JLabel valueLabel) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        panel.setOpaque(false);
        JLabel iconLabel = new JLabel(AppIcons.createIcon(iconName, 14, UITheme.TEXT));
        valueLabel.setForeground(UITheme.TEXT);
        valueLabel.setFont(UITheme.FONT_SMALL);
        panel.add(iconLabel, BorderLayout.WEST);
        panel.add(valueLabel, BorderLayout.CENTER);
        return panel;
    }

    private void update() {
        LocalDateTime now = LocalDateTime.now();
        dateLabel.setText(now.format(DATE_FORMAT));
        timeLabel.setText(now.format(TIME_FORMAT));
    }
}
