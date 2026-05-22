package gui.dialogs;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import net.miginfocom.swing.MigLayout;
import utils.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class GenerateReportDialog extends JDialog {
    private static final Color MODAL = new Color(0x06, 0x1A, 0x2F);
    private static final Color PANEL = new Color(0x09, 0x23, 0x3F);
    private static final Color INPUT = new Color(0x07, 0x1D, 0x33);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color RED = new Color(0xDC, 0x35, 0x45);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy");

    private final Runnable onGenerate;
    private final Runnable onExportPdf;
    private final Runnable onExportCsv;
    private final JComboBox<String> reportType = combo("Detailed Report", "Appointment Report", "Doctor Performance");
    private final JTextField fromDate = field("01 May 2026");
    private final JTextField toDate = field(LocalDate.now().format(DATE));

    public GenerateReportDialog(Window owner, Runnable onGenerate, Runnable onExportPdf, Runnable onExportCsv) {
        super(owner, "Generate Report", ModalityType.APPLICATION_MODAL);
        this.onGenerate = onGenerate;
        this.onExportPdf = onExportPdf;
        this.onExportCsv = onExportCsv;
        setUndecorated(true);
        setSize(430, 310);
        setLocationRelativeTo(owner);
        setContentPane(content());
    }

    private JPanel content() {
        RoundedPanel root = new RoundedPanel(MODAL, 16);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.add(header(), BorderLayout.NORTH);
        root.add(form(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        JLabel icon = new JLabel(AppIcons.report(), SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(BLUE);
        icon.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("<html><b style='font-size:16px;color:white'>Generate Report</b><br><span style='font-size:11px;color:#B8C7D9'>Choose report filters and export options</span></html>");
        CloseButton close = new CloseButton();
        close.addActionListener(e -> dispose());
        panel.add(icon, BorderLayout.WEST);
        panel.add(title, BorderLayout.CENTER);
        panel.add(close, BorderLayout.EAST);
        return panel;
    }

    private JPanel form() {
        RoundedPanel card = new RoundedPanel(PANEL, 14);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));
        card.setLayout(new MigLayout("insets 0, gapy 10, fillx", "[95!][grow]", "[][][]"));
        addRow(card, "Report Type", reportType);
        addRow(card, "From Date", dateField(fromDate, null));
        addRow(card, "To Date", dateField(toDate, null));
        return card;
    }

    private void addRow(JPanel panel, String label, java.awt.Component field) {
        JLabel text = new JLabel(label);
        text.setForeground(UITheme.TEXT);
        text.setFont(UITheme.FONT_SMALL);
        panel.add(text);
        panel.add(field, "growx, h 32!, wrap");
    }

    private JPanel dateField(JTextField field, LocalDate min) {
        RoundedPanel panel = new RoundedPanel(INPUT, 7);
        panel.setLayout(new BorderLayout(4, 0));
        panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.setEditable(false);
        field.setFocusable(false);
        field.setBorder(new EmptyBorder(0, 10, 0, 10));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        HMSButton calendar = button("", INPUT);
        calendar.setIcon(AppIcons.calendar());
        calendar.setBorderPainted(false);
        calendar.setContentAreaFilled(false);
        Runnable open = () -> CustomDatePicker.show(field, min, null, DATE, selected -> {});
        panel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { open.run(); }
        });
        field.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { open.run(); }
        });
        calendar.addActionListener(e -> open.run());
        panel.add(field, BorderLayout.CENTER);
        panel.add(calendar, BorderLayout.EAST);
        return panel;
    }

    private JPanel footer() {
        JPanel panel = new JPanel(new MigLayout("insets 0, gap 10", "push[][][][]", "[34!]"));
        panel.setOpaque(false);
        HMSButton cancel = button("Cancel", RED);
        cancel.setIcon(AppIcons.createIcon("TIMES", 13, UITheme.TEXT));
        cancel.addActionListener(e -> dispose());
        HMSButton generate = button("Generate", BLUE);
        generate.setIcon(AppIcons.report());
        generate.addActionListener(e -> {
            if (onGenerate != null) onGenerate.run();
            JOptionPane.showMessageDialog(this, "Report generated successfully.");
            dispose();
        });
        HMSButton pdf = button("PDF", BLUE);
        pdf.addActionListener(e -> { if (onExportPdf != null) onExportPdf.run(); });
        HMSButton csv = button("CSV", BLUE);
        csv.addActionListener(e -> { if (onExportCsv != null) onExportCsv.run(); });
        panel.add(cancel, "w 84!, h 34!");
        panel.add(generate, "w 105!, h 34!");
        panel.add(pdf, "w 70!, h 34!");
        panel.add(csv, "w 70!, h 34!");
        return panel;
    }

    private static JTextField field(String value) {
        JTextField field = new JTextField(value);
        field.setFont(UITheme.FONT_SMALL);
        field.setForeground(UITheme.TEXT);
        field.setBackground(INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 10, 0, 10)));
        return field;
    }

    private static JComboBox<String> combo(String first, String... rest) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(first);
        for (String item : rest) combo.addItem(item);
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(INPUT);
        combo.setFont(UITheme.FONT_SMALL);
        return combo;
    }

    private HMSButton button(String text, Color color) {
        HMSButton button = new HMSButton(text);
        button.setBackground(color);
        button.setForeground(UITheme.TEXT);
        button.setFont(UITheme.FONT_SMALL);
        return button;
    }

    private static class CloseButton extends javax.swing.JButton {
        CloseButton() {
            super("x");
            setForeground(UITheme.MUTED);
            setFont(new Font("Segoe UI", Font.BOLD, 18));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }
}
