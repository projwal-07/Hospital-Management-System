package gui.components;

import net.miginfocom.swing.MigLayout;
import utils.UITheme;

import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridLayout;
import java.awt.Window;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

public final class CustomDatePicker {
    private static final Color MAIN = new Color(0x06, 0x1A, 0x2F);
    private static final Color PANEL = new Color(0x09, 0x23, 0x3F);
    private static final Color DAY = new Color(0x15, 0x3A, 0x5B);
    private static final Color SELECTED = new Color(0x28, 0x64, 0xC9);
    private static final Color HOVER = new Color(0x1F, 0x4E, 0x79);
    private static final Color DISABLED = new Color(0x6B, 0x72, 0x80);
    private static final DateTimeFormatter DEFAULT_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private enum ViewMode { DAY, MONTH, YEAR }

    private CustomDatePicker() {}

    public static void show(JTextField field, LocalDate minDate, LocalDate maxDate) {
        show(field, minDate, maxDate, DEFAULT_FORMAT, null);
    }

    public static void show(JTextField field, LocalDate minDate, LocalDate maxDate, Consumer<LocalDate> callback) {
        show(field, minDate, maxDate, DEFAULT_FORMAT, callback);
    }

    public static void show(JTextField field, LocalDate minDate, LocalDate maxDate,
                            DateTimeFormatter dateFormat, Consumer<LocalDate> callback) {
        Window owner = SwingUtilities.getWindowAncestor(field);
        new Picker(owner, field, minDate, maxDate, dateFormat, callback).setVisible(true);
    }

    private static class Picker extends JDialog {
        private final JTextField target;
        private final LocalDate minDate;
        private final LocalDate maxDate;
        private final DateTimeFormatter format;
        private final Consumer<LocalDate> callback;
        private final JPanel center = new JPanel(new BorderLayout());
        private final JLabel monthLabel = clickableLabel("");
        private final JLabel yearLabel = clickableLabel("");
        private LocalDate selectedDate;
        private YearMonth visibleMonth;
        private int firstYear;
        private ViewMode mode = ViewMode.DAY;

        Picker(Window owner, JTextField target, LocalDate minDate, LocalDate maxDate,
               DateTimeFormatter format, Consumer<LocalDate> callback) {
            super(owner, "Select Date", ModalityType.APPLICATION_MODAL);
            this.target = target;
            this.minDate = minDate;
            this.maxDate = maxDate;
            this.format = format == null ? DEFAULT_FORMAT : format;
            this.callback = callback;
            this.selectedDate = parse(target.getText());
            LocalDate base = selectedDate == null ? LocalDate.now() : selectedDate;
            this.visibleMonth = YearMonth.from(base);
            this.firstYear = (base.getYear() / 12) * 12;

            setSize(360, 365);
            setLocationRelativeTo(owner);
            setContentPane(content());
            render();
        }

        private JPanel content() {
            RoundedPanel root = new RoundedPanel(MAIN, 12);
            root.setLayout(new BorderLayout(0, 10));
            root.setBorder(new EmptyBorder(12, 12, 12, 12));
            root.add(header(), BorderLayout.NORTH);
            center.setOpaque(false);
            root.add(center, BorderLayout.CENTER);
            root.add(footer(), BorderLayout.SOUTH);
            return root;
        }

        private JPanel header() {
            JPanel panel = new JPanel(new BorderLayout(8, 0));
            panel.setOpaque(false);
            HMSButton previous = navButton("<");
            HMSButton next = navButton(">");
            previous.addActionListener(e -> {
                if (mode == ViewMode.YEAR) firstYear -= 12;
                else visibleMonth = visibleMonth.minusMonths(1);
                render();
            });
            next.addActionListener(e -> {
                if (mode == ViewMode.YEAR) firstYear += 12;
                else visibleMonth = visibleMonth.plusMonths(1);
                render();
            });

            JPanel title = new JPanel(new MigLayout("insets 0, gap 4", "push[][]push", "[30!]"));
            title.setOpaque(false);
            monthLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    mode = ViewMode.MONTH;
                    render();
                }
            });
            yearLabel.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                    mode = ViewMode.YEAR;
                    render();
                }
            });
            title.add(monthLabel);
            title.add(yearLabel);
            panel.add(previous, BorderLayout.WEST);
            panel.add(title, BorderLayout.CENTER);
            panel.add(next, BorderLayout.EAST);
            return panel;
        }

        private JPanel footer() {
            JPanel panel = new JPanel(new MigLayout("insets 0, gap 8", "push[][]", "[30!]"));
            panel.setOpaque(false);
            HMSButton today = smallButton("Today", SELECTED);
            HMSButton clear = smallButton("Clear", UITheme.NAVY_3);
            today.addActionListener(e -> {
                LocalDate todayDate = LocalDate.now();
                if (isAllowed(todayDate)) select(todayDate);
            });
            clear.addActionListener(e -> {
                target.setText("");
                dispose();
            });
            panel.add(today, "w 80!, h 30!");
            panel.add(clear, "w 80!, h 30!");
            return panel;
        }

        private void render() {
            monthLabel.setText(visibleMonth.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH));
            yearLabel.setText(String.valueOf(visibleMonth.getYear()));
            center.removeAll();
            if (mode == ViewMode.MONTH) center.add(monthView(), BorderLayout.CENTER);
            else if (mode == ViewMode.YEAR) center.add(yearView(), BorderLayout.CENTER);
            else center.add(dayView(), BorderLayout.CENTER);
            center.revalidate();
            center.repaint();
        }

        private JPanel dayView() {
            JPanel panel = new JPanel(new GridLayout(0, 7, 4, 4));
            panel.setOpaque(false);
            for (String day : new String[]{"Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"}) {
                JLabel label = new JLabel(day, SwingConstants.CENTER);
                label.setForeground(UITheme.MUTED);
                label.setFont(UITheme.FONT_SMALL);
                panel.add(label);
            }
            LocalDate first = visibleMonth.atDay(1);
            int offset = first.getDayOfWeek().getValue() - 1;
            for (int i = 0; i < offset; i++) panel.add(new JLabel());
            for (int day = 1; day <= visibleMonth.lengthOfMonth(); day++) {
                LocalDate date = visibleMonth.atDay(day);
                HMSButton button = smallButton(String.valueOf(day), date.equals(selectedDate) ? SELECTED : DAY);
                button.setEnabled(isAllowed(date));
                button.setForeground(button.isEnabled() ? UITheme.TEXT : DISABLED);
                button.addActionListener(e -> select(date));
                panel.add(button);
            }
            return panel;
        }

        private JPanel monthView() {
            JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
            panel.setOpaque(false);
            for (int month = 1; month <= 12; month++) {
                int selectedMonth = month;
                String text = YearMonth.of(visibleMonth.getYear(), month).getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
                HMSButton button = smallButton(text, month == visibleMonth.getMonthValue() ? SELECTED : DAY);
                button.addActionListener(e -> {
                    visibleMonth = YearMonth.of(visibleMonth.getYear(), selectedMonth);
                    mode = ViewMode.DAY;
                    render();
                });
                panel.add(button);
            }
            return panel;
        }

        private JPanel yearView() {
            JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
            panel.setOpaque(false);
            for (int i = 0; i < 12; i++) {
                int year = firstYear + i;
                HMSButton button = smallButton(String.valueOf(year), year == visibleMonth.getYear() ? SELECTED : DAY);
                button.addActionListener(e -> {
                    visibleMonth = YearMonth.of(year, visibleMonth.getMonthValue());
                    mode = ViewMode.DAY;
                    render();
                });
                panel.add(button);
            }
            return panel;
        }

        private void select(LocalDate date) {
            if (!isAllowed(date)) return;
            selectedDate = date;
            target.setText(date.format(format));
            if (callback != null) callback.accept(date);
            dispose();
        }

        private boolean isAllowed(LocalDate date) {
            return (minDate == null || !date.isBefore(minDate)) && (maxDate == null || !date.isAfter(maxDate));
        }

        private LocalDate parse(String text) {
            if (text == null || text.isBlank()) return null;
            for (DateTimeFormatter formatter : List.of(format, DEFAULT_FORMAT, DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH),
                    DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH))) {
                try { return LocalDate.parse(text.trim(), formatter); } catch (RuntimeException ignored) {}
            }
            return null;
        }

        private HMSButton navButton(String text) {
            return smallButton(text, PANEL);
        }

        private HMSButton smallButton(String text, Color color) {
            HMSButton button = new HMSButton(text);
            button.setBackground(color);
            button.setForeground(UITheme.TEXT);
            button.setFont(UITheme.FONT_SMALL);
            button.addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (button.isEnabled()) button.setBackground(HOVER);
                }

                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    if (button.isEnabled()) button.setBackground(color);
                }
            });
            return button;
        }

        private static JLabel clickableLabel(String text) {
            JLabel label = new JLabel(text);
            label.setForeground(UITheme.TEXT);
            label.setFont(UITheme.FONT_BOLD);
            label.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            label.setBorder(new EmptyBorder(0, 5, 0, 5));
            return label;
        }
    }
}
