package gui.pages;

import gui.components.AppIcons;
import gui.components.HMSButton;
import gui.components.RealTimeClock;
import gui.components.RoundedPanel;
import net.miginfocom.swing.MigLayout;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import utils.UITheme;

import javax.swing.BorderFactory;
import javax.swing.DefaultCellEditor;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class SettingsPanel extends JPanel {
    private static final Color PANEL = new Color(0x15, 0x3A, 0x5B);
    private static final Color FIELD = new Color(0x07, 0x1D, 0x33);
    private static final Color HEADER = new Color(0x09, 0x2B, 0x4A);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color GREEN = new Color(0x28, 0xA7, 0x45);
    private static final Color RED = new Color(0xDC, 0x35, 0x45);
    private static final Color ORANGE = new Color(0xF5, 0x9E, 0x0B);
    private static final Color PURPLE = new Color(0x8B, 0x5C, 0xF6);
    private static final Color CYAN = new Color(0x06, 0xB6, 0xD4);

    private final CardLayout tabCards = new CardLayout();
    private final JPanel tabContent = new JPanel(tabCards);
    private final JButton generalTab = tabButton("General");
    private final JButton usersTab = tabButton("User Management");
    private final JButton backupTab = tabButton("Backup");
    private final JTextField backupFolder = field("data/backup");
    private HMSButton generalSaveButton;
    private JComboBox<String> timezoneCombo;
    private DefaultTableModel userModel;
    private DefaultTableModel backupModel;

    public SettingsPanel() {
        setOpaque(false);
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setOpaque(false);
        root.add(header(), BorderLayout.NORTH);

        tabContent.setOpaque(false);
        tabContent.add(general(), "General");
        tabContent.add(users(), "User Management");
        tabContent.add(backup(), "Backup");

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setOpaque(false);
        center.add(tabs(), BorderLayout.NORTH);
        center.add(tabContent, BorderLayout.CENTER);
        root.add(center, BorderLayout.CENTER);
        add(root, BorderLayout.CENTER);
        switchTab("General");
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(0, 64));
        JPanel titles = new JPanel(new MigLayout("insets 0, gapy 2", "[grow]", "[][]"));
        titles.setOpaque(false);
        JLabel welcome = new JLabel("Welcome, Admin");
        welcome.setForeground(UITheme.TEXT);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel title = new JLabel("Settings");
        title.setForeground(UITheme.TEXT);
        title.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        titles.add(welcome, "wrap");
        titles.add(title);
        panel.add(titles, BorderLayout.WEST);
        panel.add(new RealTimeClock(), BorderLayout.EAST);
        return panel;
    }

    private JPanel tabs() {
        JPanel panel = new JPanel(new MigLayout("insets 0, gap 6, fillx", "[][][]push[]", "[42!]"));
        panel.setOpaque(false);
        panel.add(generalTab, "w 90!, h 42!");
        panel.add(usersTab, "w 150!, h 42!");
        panel.add(backupTab, "w 90!, h 42!");
        generalSaveButton = button("Save Changes", AppIcons.createIcon("SAVE", 14, UITheme.TEXT), BLUE);
        generalSaveButton.addActionListener(e -> saveSettings());
        panel.add(generalSaveButton, "w 150!, h 42!");
        return panel;
    }

    private JButton tabButton(String name) {
        JButton button = new RoundedTabButton(name);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(0, 16, 0, 16));
        button.setForeground(UITheme.TEXT);
        button.setBackground(UITheme.NAVY_3);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> switchTab(name));
        return button;
    }

    private void switchTab(String name) {
        for (JButton button : new JButton[]{generalTab, usersTab, backupTab}) {
            button.setBackground(button.getText().equals(name) ? BLUE : UITheme.NAVY_3);
        }
        if (generalSaveButton != null) {
            generalSaveButton.setVisible("General".equals(name));
        }
        tabCards.show(tabContent, name);
    }

    private JPanel general() {
        JPanel page = pagePanel("[grow]", "[300!][138!][32!]");
        JPanel middle = new JPanel(new MigLayout("insets 0, gap 12, fill", "[grow,fill][grow,fill]", "[300!]"));
        middle.setOpaque(false);
        middle.add(systemConfig(), "grow, wmin 0");
        middle.add(preferences(), "grow, wmin 0");

        page.add(middle, "growx, wrap");
        page.add(quickAccess(), "growx, wrap");
        page.add(generalFooter(), "growx");
        return scroll(page);
    }

    private JPanel systemConfig() {
        RoundedPanel panel = card(14);
        panel.setLayout(new MigLayout("insets 12 14 12 14, gapy 5, fillx", "[118!][grow,fill][34!]", "[][][][][][][][][]"));
        panel.add(sectionTitle("System Configuration", "Manage general system preferences", AppIcons.settings()), "span 3, wrap");
        addField(panel, "Hospital Name", field("HMS Hospital"));
        addField(panel, "Hospital Address", field("123 Healthcare Street, Medical City, MC 10001"));
        addField(panel, "Phone Number", field("+1 234 567 8900"));
        addField(panel, "Email", field("info@hmshospital.com"));
        timezoneCombo = timezoneCombo("Asia/Kolkata");
        addCombo(panel, "Timezone", timezoneCombo);
        addCombo(panel, "Date Format", combo("dd MMM yyyy (21 May 2026)"));
        addCombo(panel, "Time Format", combo("hh:mm:ss a (02:42:37 PM)"));
        return panel;
    }

    private JPanel preferences() {
        RoundedPanel panel = card(14);
        panel.setLayout(new MigLayout("insets 12 14 12 14, gapy 5, fillx", "[grow,fill]", "[][][][][][]push[]"));
        panel.add(sectionTitle("System Preferences", "Configure system behavior", AppIcons.settings()), "wrap");
        panel.add(prefToggle("Enable Notifications", "Receive system notifications", true), "growx, wrap");
        panel.add(prefToggle("Appointment Reminders", "Send reminders for appointments", true), "growx, wrap");
        panel.add(prefDropdown("Auto Logout", "Automatically logout after inactivity", "30 Minutes"), "growx, wrap");
        panel.add(prefDropdown("Data Backup Reminder", "Remind to backup system data", "Daily"), "growx, wrap");
        panel.add(prefToggle("Maintenance Mode", "Temporarily disable system access", false), "growx, wrap");
        HMSButton reset = button("Reset to Default", AppIcons.refresh(), UITheme.NAVY_3);
        reset.addActionListener(e -> JOptionPane.showMessageDialog(this, "Default settings restored."));
        panel.add(reset, "right, w 145!, h 32!");
        return panel;
    }

    private JPanel quickAccess() {
        RoundedPanel panel = card(14);
        panel.setLayout(new MigLayout("insets 10 12 10 12, gap 8, fill", "[grow,fill][grow,fill][grow,fill]", "[][48!][48!]"));
        panel.add(sectionTitle("Quick Access", "Frequently used settings", AppIcons.settings()), "span 3, wrap");
        panel.add(accessCard("Backup Settings", "Configure backups", AppIcons.createIcon("DATABASE", 20, UITheme.TEXT), BLUE, () -> switchTab("Backup")), "grow, wmin 0");
        panel.add(accessCard("User Management", "Manage system users", AppIcons.users(), GREEN, () -> switchTab("User Management")), "grow, wmin 0");
        panel.add(accessCard("System Security", "Configure security", AppIcons.createIcon("SHIELD", 20, UITheme.TEXT), ORANGE, () -> infoDialog("System Security", "Security settings and permission rules will open here.")), "grow, wmin 0, wrap");
        panel.add(accessCard("Email Settings", "Configure email", AppIcons.createIcon("EMAIL", 20, UITheme.TEXT), CYAN, () -> infoDialog("Email Settings", "SMTP and hospital email settings will open here.")), "grow, wmin 0");
        panel.add(accessCard("Application Logs", "View system logs", AppIcons.createIcon("LOGS", 20, UITheme.TEXT), PURPLE, () -> infoDialog("Application Logs", "System activity logs will open here.")), "grow, wmin 0");
        panel.add(accessCard("Database Settings", "Database config", AppIcons.createIcon("DATABASE", 20, UITheme.TEXT), BLUE, () -> infoDialog("Database Settings", "Database connection and maintenance settings will open here.")), "grow, wmin 0");
        return panel;
    }

    private JPanel generalFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JLabel label = muted("© 2026 HMS - Hospital Management System | Settings last updated: Today");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel users() {
        JPanel page = pagePanel("[grow]", "[103!][320!][170!][32!]");
        JPanel statsWrap = new JPanel(new BorderLayout());
        statsWrap.setOpaque(false);
        statsWrap.setBorder(new EmptyBorder(18, 22, 0, 22));
        JPanel stats = new JPanel(new GridLayout(1, 4, 18, 0));
        stats.setOpaque(false);
        stats.add(dashboardStatCard("Total Users", "24", "All registered users", AppIcons.users()));
        stats.add(dashboardStatCard("Active Users", "19", "Currently active", AppIcons.createIcon("USER", 20, UITheme.TEXT)));
        stats.add(dashboardStatCard("Inactive Users", "5", "Disabled accounts", AppIcons.logout()));
        stats.add(dashboardStatCard("Admins", "5", "System administrators", AppIcons.createIcon("SHIELD", 20, UITheme.TEXT)));
        statsWrap.add(stats, BorderLayout.CENTER);
        page.add(statsWrap, "growx, wrap");
        page.add(userManagementCard(), "growx, wrap");
        JPanel bottom = new JPanel(new MigLayout("insets 0, gap 14, fill", "[40%, grow, fill][60%, grow, fill]", "[185!]"));
        bottom.setOpaque(false);
        bottom.add(roleManagement(), "grow, wmin 0");
        bottom.add(userActivityChart(), "grow, wmin 0");
        page.add(bottom, "growx, wrap");
        page.add(userFooter(), "growx");
        return scroll(page);
    }

    private JPanel userManagementCard() {
        RoundedPanel panel = card(14);
        panel.setPreferredSize(new Dimension(0, 320));
        panel.setLayout(new BorderLayout(0, 6));
        JPanel top = new JPanel(new MigLayout("insets 10 12 0 12, gap 8, fillx", "[grow]push[190!][36!][150!][120!]", "[44!]"));
        top.setOpaque(false);
        top.add(sectionTitle("User Management", "Manage system users, roles and permissions", AppIcons.users()), "growx");
        JTextField search = field("Search users");
        search.putClientProperty("JTextField.placeholderText", "Search...");
        HMSButton searchButton = button("", AppIcons.search(), UITheme.NAVY_3);
        JComboBox<String> roles = new JComboBox<>(new String[]{"All Roles", "Administrator", "Doctor", "Nurse", "Receptionist", "Lab Technician"});
        styleCombo(roles);
        HMSButton add = button("Add User", AppIcons.plus(), BLUE);
        top.add(search, "w 190!, h 32!");
        top.add(searchButton, "w 36!, h 32!");
        top.add(roles, "w 150!, h 32!");
        top.add(add, "w 120!, h 32!");

        userModel = new DefaultTableModel(new Object[]{"User", "Role", "Department", "Email", "Status", "Last Login", "Actions"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        loadUserRows(userModel);
        JTable table = table(userModel, 32);
        table.getColumnModel().getColumn(0).setCellRenderer(new UserRenderer());
        table.getColumnModel().getColumn(1).setCellRenderer(new RoleBadgeRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new ActionIconRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new ActionEditor());
        int[] widths = {170, 130, 130, 220, 90, 135, 120};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(userModel);
        table.setRowSorter(sorter);
        search.getDocument().addDocumentListener(simpleDoc(() -> applyUserFilter(sorter, search.getText(), String.valueOf(roles.getSelectedItem()))));
        searchButton.addActionListener(e -> applyUserFilter(sorter, search.getText(), String.valueOf(roles.getSelectedItem())));
        roles.addActionListener(e -> applyUserFilter(sorter, search.getText(), String.valueOf(roles.getSelectedItem())));
        add.addActionListener(e -> userDialog("Add User", null));

        JPanel footer = new JPanel(new MigLayout("insets 2 12 8 12", "[grow]push[][][][][][100!]", "[28!]"));
        footer.setOpaque(false);
        JLabel show = muted("Showing 1 to 5 of 24 entries");
        footer.add(show);
        for (int i = 1; i <= 5; i++) footer.add(pageButton(String.valueOf(i), i == 1), "w 28!, h 26!");
        JComboBox<String> perPage = new JComboBox<>(new String[]{"5 / page", "10 / page", "25 / page"});
        styleCombo(perPage);
        footer.add(perPage, "h 26!");

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void loadUserRows(DefaultTableModel model) {
        model.setRowCount(0);
        Path file = Path.of("data", "users.csv");
        try {
            if (Files.exists(file)) {
                List<String> lines = Files.readAllLines(file);
                for (int i = 1; i < lines.size(); i++) {
                    if (!lines.get(i).isBlank()) {
                        String[] row = parseCsvLine(lines.get(i));
                        model.addRow(new Object[]{
                                valueAt(row, 0), valueAt(row, 1), valueAt(row, 2), valueAt(row, 3),
                                valueAt(row, 4), valueAt(row, 5), "view/edit/delete"
                        });
                    }
                }
                return;
            }
            Object[][] defaults = {
                    {"Admin User", "Administrator", "Administration", "admin@hmshospital.com", "Active", "Today, 02:20 PM", "view/edit/delete"},
                    {"Dr. Smith", "Doctor", "Cardiology", "dr.smith@hmshospital.com", "Active", "Today, 01:15 PM", "view/edit/delete"},
                    {"Nurse Rose", "Nurse", "Nursing", "nurse.rose@hmshospital.com", "Active", "Yesterday, 06:10 PM", "view/edit/delete"},
                    {"Receptionist", "Receptionist", "Front Office", "reception@hmshospital.com", "Active", "Today, 09:05 AM", "view/edit/delete"},
                    {"Lab Technician", "Lab Technician", "Laboratory", "lab.tech@hmshospital.com", "Inactive", "18 May 2026", "view/edit/delete"}
            };
            for (Object[] row : defaults) model.addRow(row);
            saveUserRows(model);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load users: " + ex.getMessage());
        }
    }

    private void saveUserRows(DefaultTableModel model) {
        try {
            Path file = Path.of("data", "users.csv");
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("User,Role,Department,Email,Status,LastLogin");
            for (int row = 0; row < model.getRowCount(); row++) {
                Object[] values = new Object[6];
                for (int col = 0; col < values.length; col++) {
                    values[col] = model.getValueAt(row, col);
                }
                lines.add(toCsvLine(values));
            }
            Files.write(file, lines);
            System.out.println("[INFO] Data saved successfully: " + file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save users: " + ex.getMessage());
        }
    }

    private String valueAt(String[] row, int index) {
        return index < row.length ? row[index] : "";
    }

    private String toCsvLine(Object[] values) {
        List<String> escaped = new ArrayList<>();
        for (Object value : values) {
            String safe = value == null ? "" : String.valueOf(value);
            if (safe.contains(",") || safe.contains("\"") || safe.contains("\n")) {
                safe = "\"" + safe.replace("\"", "\"\"") + "\"";
            }
            escaped.add(safe);
        }
        return String.join(",", escaped);
    }

    private String[] parseCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                if (quoted && i + 1 < line.length() && line.charAt(i + 1) == '"') {
                    current.append('"');
                    i++;
                } else {
                    quoted = !quoted;
                }
            } else if (c == ',' && !quoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(c);
            }
        }
        values.add(current.toString());
        return values.toArray(new String[0]);
    }

    private void applyUserFilter(TableRowSorter<DefaultTableModel> sorter, String query, String role) {
        java.util.List<RowFilter<Object, Object>> filters = new java.util.ArrayList<>();
        if (!query.isBlank()) filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(query)));
        if (!"All Roles".equals(role)) filters.add(RowFilter.regexFilter("^" + java.util.regex.Pattern.quote(role) + "$", 1));
        sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
    }

    private JPanel roleManagement() {
        RoundedPanel panel = card(14);
        panel.setLayout(new MigLayout("insets 14, gap 8, fill", "[grow][grow]", "[34!][46!][46!]"));
        panel.add(sectionTitle("Role Management", "User role distribution", AppIcons.createIcon("SHIELD", 16, UITheme.TEXT)), "growx");
        panel.add(button("Manage Roles", AppIcons.edit(), BLUE), "right, w 130!, h 30!, wrap");
        panel.add(roleCard("Administrator", "5 users", AppIcons.createIcon("SHIELD", 14, UITheme.TEXT), PURPLE), "grow");
        panel.add(roleCard("Doctor", "8 users", AppIcons.doctor(), CYAN), "grow, wrap");
        panel.add(roleCard("Nurse", "6 users", AppIcons.users(), GREEN), "grow");
        panel.add(roleCard("Receptionist", "3 users", AppIcons.createIcon("USER", 14, UITheme.TEXT), ORANGE), "grow, wrap");
        return panel;
    }

    private JPanel roleCard(String role, String count, Icon icon, Color color) {
        RoundedPanel card = new RoundedPanel(UITheme.NAVY_3, 10);
        card.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        card.setLayout(new MigLayout("insets 7 9 7 9, gap 8", "[28!][grow]", "[][]"));
        card.add(iconBubble(icon, color, 26), "spany 2");
        card.add(label(role), "wrap");
        card.add(muted(count));
        return card;
    }

    private JPanel userActivityChart() {
        RoundedPanel panel = card(14);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));
        panel.add(sectionTitle("User Activity Overview", "Last 7 days user activity", AppIcons.createIcon("HISTORY", 16, UITheme.TEXT)), BorderLayout.NORTH);
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        int[] values = {8, 12, 10, 16, 14, 19, 17};
        String[] days = {"Thu", "Fri", "Sat", "Sun", "Mon", "Tue", "Wed"};
        for (int i = 0; i < values.length; i++) ds.addValue(values[i], "Users", days[i]);
        JFreeChart chart = ChartFactory.createLineChart(null, null, "Users", ds, PlotOrientation.VERTICAL, false, false, false);
        CategoryPlot plot = chart.getCategoryPlot();
        chart.setBackgroundPaint(PANEL);
        plot.setBackgroundPaint(PANEL);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(UITheme.BORDER);
        ((NumberAxis) plot.getRangeAxis()).setTickLabelPaint(UITheme.MUTED);
        CategoryAxis axis = plot.getDomainAxis();
        axis.setTickLabelPaint(UITheme.MUTED);
        LineAndShapeRenderer renderer = new LineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, BLUE);
        plot.setRenderer(renderer);
        ChartPanel cp = new ChartPanel(chart);
        cp.setBorder(null);
        cp.setPreferredSize(new Dimension(0, 142));
        panel.add(cp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel userFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        JLabel label = muted("© 2026 HMS - User Management Panel | Secure Access Control System");
        label.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private JPanel backup() {
        JPanel page = pagePanel("[grow]", "[90!][240!][260!]");
        JPanel stats = new JPanel(new MigLayout("insets 0, gap 10, fill", "[grow][grow][grow][grow]", "[90!]"));
        stats.setOpaque(false);
        stats.add(statCard("Last Backup", "21 May 2026, 02:30 PM", "Backup completed successfully", AppIcons.createIcon("SHIELD", 18, UITheme.TEXT), GREEN), "grow");
        stats.add(statCard("Total Backups", "12", "All time backups", AppIcons.createIcon("FOLDER", 18, UITheme.TEXT), BLUE), "grow");
        stats.add(statCard("Backup Size (Latest)", "24.8 MB", "Compressed size", AppIcons.createIcon("DATABASE", 18, UITheme.TEXT), PURPLE), "grow");
        stats.add(statCard("Auto Backup", "Enabled", "Daily at 02:00 AM", AppIcons.clock(), ORANGE), "grow");

        JPanel middle = new JPanel(new MigLayout("insets 0, gap 10, fill", "[50%, grow][50%, grow]", "[240!]"));
        middle.setOpaque(false);
        middle.add(backupConfig(), "grow");
        middle.add(backupActions(), "grow");
        page.add(stats, "growx, wrap");
        page.add(middle, "growx, wrap");
        page.add(backupHistory(), "growx");
        return scroll(page);
    }

    private JPanel backupConfig() {
        RoundedPanel panel = card();
        panel.setPreferredSize(new Dimension(0, 240));
        panel.setLayout(new MigLayout("insets 12, gapy 10, fillx", "[130!][grow][95!]", "[][][][]push[]"));
        panel.add(sectionTitle("Backup Configuration", "", AppIcons.settings()), "span 3, wrap");
        panel.add(label("Backup Folder"));
        panel.add(backupFolder, "growx, h 32!");
        HMSButton browse = button("Browse", AppIcons.createIcon("FOLDER", 14, UITheme.TEXT), UITheme.NAVY_3);
        browse.addActionListener(e -> browseBackup());
        panel.add(browse, "h 32!, wrap");
        panel.add(label("Auto Backup"));
        panel.add(toggle(true), "split 2");
        panel.add(label("Enabled"), "wrap");
        addBackupCombo(panel, "Backup Frequency", "Daily");
        addBackupCombo(panel, "Backup Time", "02:00 AM");
        HMSButton save = button("Save Settings", AppIcons.createIcon("SAVE", 14, UITheme.TEXT), BLUE);
        save.addActionListener(e -> saveBackupSettings());
        panel.add(save, "span 3, right, w 130!, h 32!");
        return panel;
    }

    private JPanel backupActions() {
        RoundedPanel panel = card();
        panel.setPreferredSize(new Dimension(0, 240));
        panel.setLayout(new BorderLayout(0, 8));
        panel.add(sectionTitle("Backup Actions", "", AppIcons.createIcon("DATABASE", 16, UITheme.TEXT)), BorderLayout.NORTH);
        RoundedPanel box = new RoundedPanel(new Color(0x08, 0x24, 0x3E), 10);
        box.setBorder(BorderFactory.createDashedBorder(BLUE));
        box.setLayout(new MigLayout("insets 16, align center center, gapy 6", "[center]", "[][][][][]"));
        JLabel icon = new JLabel(AppIcons.createIcon("DATABASE", 42, UITheme.MUTED));
        JLabel title = heading("Protect your hospital data");
        JLabel line1 = muted("Create a manual backup of your system data");
        JLabel line2 = muted("You can restore your data anytime if needed.");
        HMSButton run = button("Run Backup Now", AppIcons.createIcon("BACKUP", 14, UITheme.TEXT), BLUE);
        run.addActionListener(e -> runBackup());
        box.add(icon, "wrap");
        box.add(title, "wrap");
        box.add(line1, "wrap");
        box.add(line2, "wrap");
        box.add(run, "w 155!, h 34!");
        panel.add(box, BorderLayout.CENTER);
        return panel;
    }

    private JPanel backupHistory() {
        RoundedPanel panel = card();
        panel.setPreferredSize(new Dimension(0, 260));
        panel.setLayout(new BorderLayout(0, 6));
        JPanel top = new JPanel(new MigLayout("insets 2 4 0 4", "[grow]push[200!]", "[32!]"));
        top.setOpaque(false);
        top.add(sectionTitle("Backup History", "", AppIcons.createIcon("HISTORY", 16, UITheme.TEXT)));
        JTextField search = field("Search backups...");
        top.add(search, "h 32!");
        backupModel = new DefaultTableModel(new Object[]{"#", "Backup Name", "Date & Time", "Size", "Type", "Status", "Actions"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return c == 6; }
        };
        loadBackupRows(backupModel);
        JTable table = table(backupModel, 32);
        table.getColumnModel().getColumn(5).setCellRenderer(new CompleteRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new BackupActionRenderer());
        table.getColumnModel().getColumn(6).setCellEditor(new BackupActionEditor());
        JPanel footer = new JPanel(new MigLayout("insets 2 4 4 4", "[grow]push[][][]", "[28!]"));
        footer.setOpaque(false);
        footer.add(muted("Showing 1 to 5 of 12 entries"));
        footer.add(pageButton("1", true), "w 30!, h 26!");
        footer.add(pageButton("2", false), "w 30!, h 26!");
        footer.add(pageButton("3", false), "w 30!, h 26!");
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(footer, BorderLayout.SOUTH);
        return panel;
    }

    private void loadBackupRows(DefaultTableModel model) {
        model.setRowCount(0);
        Path file = Path.of("data", "backup_history.csv");
        try {
            if (Files.exists(file)) {
                List<String> lines = Files.readAllLines(file);
                for (int i = 1; i < lines.size(); i++) {
                    if (!lines.get(i).isBlank()) {
                        String[] row = parseCsvLine(lines.get(i));
                        model.addRow(new Object[]{
                                valueAt(row, 0), valueAt(row, 1), valueAt(row, 2), valueAt(row, 3),
                                valueAt(row, 4), valueAt(row, 5), ""
                        });
                    }
                }
                return;
            }
            Object[][] rows = {
                    {1, "backup_21_05_2026_143021.zip", "21 May 2026, 02:30 PM", "24.8 MB", "Auto", "Completed", ""},
                    {2, "backup_20_05_2026_020000.zip", "20 May 2026, 02:00 AM", "24.1 MB", "Auto", "Completed", ""},
                    {3, "backup_19_05_2026_020000.zip", "19 May 2026, 02:00 AM", "23.7 MB", "Auto", "Completed", ""},
                    {4, "backup_18_05_2026_020000.zip", "18 May 2026, 02:00 AM", "23.5 MB", "Auto", "Completed", ""},
                    {5, "backup_17_05_2026_143012.zip", "17 May 2026, 02:30 PM", "23.2 MB", "Manual", "Completed", ""}
            };
            for (Object[] row : rows) model.addRow(row);
            saveBackupRows(model);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load backup history: " + ex.getMessage());
        }
    }

    private void saveBackupRows(DefaultTableModel model) {
        try {
            Path file = Path.of("data", "backup_history.csv");
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("Number,BackupName,DateTime,Size,Type,Status");
            for (int row = 0; row < model.getRowCount(); row++) {
                Object[] values = new Object[6];
                for (int col = 0; col < values.length; col++) {
                    values[col] = model.getValueAt(row, col);
                }
                lines.add(toCsvLine(values));
            }
            Files.write(file, lines);
            System.out.println("[INFO] Data saved successfully: " + file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save backup history: " + ex.getMessage());
        }
    }

    private JPanel summaryCard(String title, String value, String desc, String action, Icon icon, Color color) {
        RoundedPanel panel = new RoundedPanel(PANEL, 14);
        panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        panel.setLayout(new MigLayout("insets 10, gap 8, fillx", "[38!][grow,fill]", "[][][]"));
        JLabel iconLabel = iconBubble(icon, color, 36);
        panel.add(iconLabel, "spany 3, w 36!, h 36!");
        panel.add(label(title), "wrap");
        JLabel val = new JLabel(value);
        val.setForeground(color);
        val.setFont(new Font("Segoe UI", Font.BOLD, 13));
        panel.add(val, "wrap");
        panel.add(muted(desc), "wrap");
        panel.add(button(action, null, UITheme.NAVY_3), "skip 1, w 108!, h 28!");
        addHover(panel, color, PANEL);
        return panel;
    }

    private JPanel statCard(String title, String value, String desc, Icon icon, Color color) {
        RoundedPanel panel = new RoundedPanel(PANEL, 20);
        panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        panel.setLayout(new MigLayout("insets 12, gap 10, aligny center", "[40!][grow]", "[][]"));
        panel.add(iconBubble(icon, color, 34), "spany 2, w 34!, h 34!");
        panel.add(label(title), "wrap");
        JLabel val = new JLabel(value);
        val.setForeground(color);
        val.setFont(new Font("Segoe UI", Font.BOLD, 18));
        panel.add(val, "wrap");
        panel.add(muted(desc), "skip 1");
        addHover(panel, BLUE, PANEL);
        return panel;
    }

    private JPanel dashboardStatCard(String title, String valueText, String desc, Icon icon) {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new BorderLayout(12, 0));
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));

        RoundedPanel iconBox = new RoundedPanel(UITheme.ACCENT_DARK, 10);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.setLayout(new BorderLayout());
        JLabel iconLabel = new JLabel(icon);
        iconLabel.setHorizontalAlignment(SwingConstants.CENTER);
        iconBox.add(iconLabel);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setForeground(UITheme.MUTED);
        titleLabel.setFont(UITheme.FONT_SMALL);

        JLabel value = new JLabel(valueText);
        value.setForeground(UITheme.TEXT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 24));

        JLabel description = new JLabel(desc);
        description.setForeground(UITheme.MUTED);
        description.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        JPanel text = new JPanel(new MigLayout("insets 0, gapy 0, fillx", "[grow]", "[][][]"));
        text.setOpaque(false);
        text.add(titleLabel, "wrap");
        text.add(value, "wrap");
        text.add(description);

        panel.add(iconBox, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JLabel iconBubble(Icon icon, Color color, int size) {
        JLabel label = new JLabel(icon, SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(color.getRed(), color.getGreen(), color.getBlue(), 90));
        label.setPreferredSize(new Dimension(size, size));
        return label;
    }

    private JLabel sectionTitle(String title, String subtitle, Icon icon) {
        JLabel label = new JLabel("<html><b>" + title + "</b>" + (subtitle.isBlank() ? "" : "<br><span style='font-size:10px;color:#B8C7D9'>" + subtitle + "</span>") + "</html>");
        label.setIcon(icon);
        label.setIconTextGap(8);
        label.setForeground(UITheme.TEXT);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        return label;
    }

    private JPanel accessCard(String title, String desc, Icon icon, Color color, Runnable action) {
        RoundedPanel panel = new RoundedPanel(UITheme.NAVY_3, 12);
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        panel.setLayout(new MigLayout("insets 6 9 6 9, gap 7, fillx", "[28!][grow,fill]", "[][]"));
        panel.add(iconBubble(icon, color, 26), "spany 2");
        panel.add(label(title), "wrap");
        panel.add(muted(desc));
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                panel.setFill(new Color(0x1C, 0x4A, 0x70));
                panel.setBorder(BorderFactory.createLineBorder(color));
            }

            @Override public void mouseExited(MouseEvent e) {
                panel.setFill(UITheme.NAVY_3);
                panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
            }

            @Override public void mouseClicked(MouseEvent e) {
                action.run();
            }
        });
        return panel;
    }

    private void addHover(RoundedPanel panel, Color glow, Color normal) {
        panel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        panel.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                panel.setFill(new Color(0x1C, 0x4A, 0x70));
                panel.setBorder(BorderFactory.createLineBorder(glow));
            }

            @Override public void mouseExited(MouseEvent e) {
                panel.setFill(normal);
                panel.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
            }
        });
    }

    private void addField(JPanel p, String label, JTextField field) {
        field.getDocument().addDocumentListener(simpleDoc(this::markGeneralDirty));
        p.add(label(label));
        p.add(field, "growx, wmin 0, h 30!");
        p.add(button("", AppIcons.edit(), UITheme.NAVY_3), "w 32!, h 30!, wrap");
    }

    private void addCombo(JPanel p, String label, JComboBox<String> combo) {
        combo.addActionListener(e -> markGeneralDirty());
        p.add(label(label));
        p.add(combo, "span 2, growx, wmin 0, h 30!, wrap");
    }

    private void addBackupCombo(JPanel p, String label, String value) {
        p.add(label(label));
        JComboBox<String> combo = combo(value);
        p.add(combo, "span 2, growx, wmin 0, h 30!, wrap");
    }

    private JPanel prefToggle(String title, String desc, boolean on) {
        RoundedPanel p = new RoundedPanel(FIELD, 8);
        p.setLayout(new MigLayout("insets 3 10 3 10", "[24!][grow]push[]", "[][]"));
        p.add(new JLabel(AppIcons.createIcon("CIRCLE", 12, UITheme.MUTED)), "spany 2");
        p.add(label(title), "wrap");
        p.add(muted(desc));
        p.add(toggle(on), "cell 2 0 1 2");
        return p;
    }

    private JPanel prefDropdown(String title, String desc, String selected) {
        RoundedPanel p = new RoundedPanel(FIELD, 8);
        p.setLayout(new MigLayout("insets 3 10 3 10", "[24!][grow]push[135!]", "[][]"));
        p.add(new JLabel(AppIcons.createIcon("CIRCLE", 12, UITheme.MUTED)), "spany 2");
        p.add(label(title), "wrap");
        p.add(muted(desc));
        JComboBox<String> combo = combo(selected);
        p.add(combo, "cell 2 0 1 2, h 28!");
        return p;
    }

    private JCheckBox toggle(boolean selected) {
        JCheckBox box = new ToggleSwitch();
        box.setSelected(selected);
        box.setOpaque(false);
        box.addActionListener(e -> markGeneralDirty());
        return box;
    }

    private JTextField field(String text) {
        JTextField field = new JTextField(text);
        field.setFont(font12());
        field.setForeground(UITheme.TEXT);
        field.setBackground(FIELD);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 10, 0, 10)));
        return field;
    }

    private JComboBox<String> combo(String selected) {
        JComboBox<String> combo = new JComboBox<>(new String[]{selected, "Daily", "Weekly", "Monthly", "Enabled", "Disabled", "30 Minutes"});
        styleCombo(combo);
        return combo;
    }

    private JComboBox<String> timezoneCombo(String selectedZoneId) {
        List<String> zones = new ArrayList<>(ZoneId.getAvailableZoneIds());
        Collections.sort(zones);
        JComboBox<String> combo = new JComboBox<>();
        Instant now = Instant.now();
        for (String zone : zones) {
            combo.addItem(formatZone(zone, now));
        }
        combo.setSelectedItem(formatZone(selectedZoneId, now));
        combo.setEditable(true);
        styleCombo(combo);
        return combo;
    }

    private String formatZone(String zoneId, Instant now) {
        ZoneId zone = ZoneId.of(zoneId);
        ZoneOffset offset = ZonedDateTime.ofInstant(now, zone).getOffset();
        return "(UTC" + offset.getId().replace("Z", "+00:00") + ") " + zoneId;
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(font12());
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(FIELD);
    }

    private HMSButton button(String text, Icon icon, Color color) {
        HMSButton button = icon == null ? new HMSButton(text) : new HMSButton(text, icon);
        button.setFont(font12());
        button.setForeground(UITheme.TEXT);
        button.setBackground(color);
        button.setIconTextGap(8);
        button.setMargin(new java.awt.Insets(4, 10, 4, 10));
        return button;
    }

    private JButton pageButton(String text, boolean active) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setForeground(UITheme.TEXT);
        b.setBackground(active ? BLUE : FIELD);
        b.setFont(font12());
        return b;
    }

    private JTable table(DefaultTableModel model, int rowHeight) {
        JTable table = new JTable(model);
        table.setRowHeight(rowHeight);
        table.setFont(font12());
        table.setBackground(FIELD);
        table.setForeground(UITheme.TEXT);
        table.setGridColor(UITheme.BORDER);
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(UITheme.TEXT);
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.getTableHeader().setBackground(HEADER);
        table.getTableHeader().setForeground(UITheme.TEXT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.setDefaultRenderer(Object.class, new TableRenderer());
        return table;
    }

    private RoundedPanel card() {
        return card(10);
    }

    private RoundedPanel card(int radius) {
        RoundedPanel panel = new RoundedPanel(PANEL, radius);
        panel.setBorder(new EmptyBorder(8, 8, 8, 8));
        return panel;
    }

    private JPanel pagePanel(String cols, String rows) {
        JPanel panel = new ViewportWidthPanel(new MigLayout("insets 0, gap 14, fillx", cols, rows));
        panel.setOpaque(false);
        return panel;
    }

    private JPanel scroll(JPanel panel) {
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.NAVY);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(scroll);
        return wrapper;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(font12());
        return label;
    }

    private JLabel heading(String text) {
        JLabel label = label(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JLabel muted(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.MUTED);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        return label;
    }

    private Font font12() {
        return new Font("Segoe UI", Font.PLAIN, 12);
    }

    private void saveSettings() {
        try {
            Properties props = new Properties();
            props.setProperty("hospital.name", "HMS Hospital");
            if (timezoneCombo != null && timezoneCombo.getSelectedItem() != null) {
                String selected = String.valueOf(timezoneCombo.getSelectedItem());
                int split = selected.indexOf(") ");
                props.setProperty("timezone", split >= 0 ? selected.substring(split + 2) : selected);
            }
            Files.createDirectories(Path.of("data"));
            try (FileOutputStream out = new FileOutputStream("data/settings.properties")) {
                props.store(out, "HMS settings");
            }
            if (generalSaveButton != null) generalSaveButton.setVisible(false);
            JOptionPane.showMessageDialog(this, "Settings saved successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Save failed: " + ex.getMessage());
        }
    }

    private void saveBackupSettings() {
        saveSettings();
    }

    private void browseBackup() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            backupFolder.setText(chooser.getSelectedFile().getPath());
        }
    }

    private void runBackup() {
        try {
            Path folder = Path.of(backupFolder.getText());
            Files.createDirectories(folder);
            String name = "backup_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd_MM_yyyy_HHmmss")) + ".zip";
            Path zip = folder.resolve(name);
            try (ZipOutputStream out = new ZipOutputStream(Files.newOutputStream(zip))) {
                out.putNextEntry(new ZipEntry("backup-info.txt"));
                out.write(("HMS backup created " + LocalDateTime.now()).getBytes());
                out.closeEntry();
            }
            backupModel.insertRow(0, new Object[]{1, name, LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")), "1.0 KB", "Manual", "Completed", ""});
            saveBackupRows(backupModel);
            JOptionPane.showMessageDialog(this, "Backup created successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Backup failed: " + ex.getMessage());
        }
    }

    private void userDialog(String title, Object[] row) {
        JPanel form = new JPanel(new MigLayout("insets 12", "[][220!]", "[][][][]"));
        JTextField name = new JTextField(row == null ? "" : String.valueOf(row[0]));
        JComboBox<String> role = new JComboBox<>(new String[]{"Administrator", "Doctor", "Nurse", "Receptionist", "Lab Technician"});
        JTextField email = new JTextField(row == null ? "" : String.valueOf(row[3]));
        form.add(new JLabel("Name")); form.add(name, "wrap");
        form.add(new JLabel("Role")); form.add(role, "wrap");
        form.add(new JLabel("Email")); form.add(email, "wrap");
        JOptionPane.showMessageDialog(this, form, title, JOptionPane.PLAIN_MESSAGE);
    }

    private void infoDialog(String title, String message) {
        JOptionPane.showMessageDialog(this, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    private void markGeneralDirty() {
        if (generalSaveButton != null) {
            generalSaveButton.setVisible(true);
            generalSaveButton.getParent().revalidate();
            generalSaveButton.getParent().repaint();
        }
    }

    private javax.swing.event.DocumentListener simpleDoc(Runnable r) {
        return new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { r.run(); }
        };
    }

    private static class TableRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            setForeground(UITheme.TEXT);
            Color alternate = row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43);
            setBackground(selected ? BLUE : alternate);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private static class UserRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            String name = String.valueOf(value);
            label.setText("  " + name);
            label.setIcon(AppIcons.createIcon("USER", 16, CYAN));
            label.setForeground(UITheme.TEXT);
            label.setBackground(selected ? BLUE : (row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43)));
            return label;
        }
    }

    private static class BadgeRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            l.setText("  " + value + "  ");
            l.setForeground(roleColor(String.valueOf(value)));
            l.setBackground(selected ? BLUE : (row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43)));
            return l;
        }
    }

    private static class StatusRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            String status = String.valueOf(value);
            l.setText("  " + status + "  ");
            l.setHorizontalAlignment(CENTER);
            l.setForeground("Active".equals(status) ? GREEN : "Pending".equals(status) ? ORANGE : RED);
            l.setBackground(selected ? BLUE : (row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43)));
            return l;
        }
    }

    private static class RoleBadgeRenderer extends BadgePillRenderer {
        @Override Color badgeColor(String value) {
            return roleColor(value);
        }
    }

    private static class StatusBadgeRenderer extends BadgePillRenderer {
        @Override Color badgeColor(String value) {
            return "Active".equals(value) ? GREEN : "Pending".equals(value) ? ORANGE : RED;
        }
    }

    private abstract static class BadgePillRenderer extends JLabel implements javax.swing.table.TableCellRenderer {
        private Color badge = BLUE;

        BadgePillRenderer() {
            setOpaque(false);
            setForeground(UITheme.TEXT);
            setHorizontalAlignment(CENTER);
            setFont(new Font("Segoe UI", Font.PLAIN, 11));
            setBorder(new EmptyBorder(0, 8, 0, 8));
        }

        abstract Color badgeColor(String value);

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            String text = String.valueOf(value);
            setText(text);
            badge = badgeColor(text);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = Math.min(getWidth() - 12, Math.max(68, getFontMetrics(getFont()).stringWidth(getText()) + 22));
            int x = (getWidth() - w) / 2;
            g2.setColor(badge);
            g2.fillRoundRect(x, 6, w, getHeight() - 12, 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static class CompleteRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            l.setText("Completed");
            l.setForeground(GREEN);
            l.setHorizontalAlignment(CENTER);
            l.setBackground(selected ? BLUE : FIELD);
            return l;
        }
    }

    private static class ActionRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            l.setText("Edit   Delete   Reset");
            l.setForeground(UITheme.TEXT);
            l.setHorizontalAlignment(CENTER);
            l.setBackground(selected ? BLUE : (row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43)));
            return l;
        }
    }

    private static class ActionIconRenderer extends JPanel implements javax.swing.table.TableCellRenderer {
        ActionIconRenderer() {
            setOpaque(true);
            setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 5));
            add(new JLabel(AppIcons.createIcon("EYE", 13, CYAN)));
            add(new JLabel(AppIcons.edit()));
            add(new JLabel(AppIcons.delete()));
            add(new JLabel(AppIcons.createIcon("RESTORE", 13, ORANGE)));
        }

        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            setBackground(selected ? BLUE : (row % 2 == 0 ? FIELD : new Color(0x0B, 0x27, 0x43)));
            return this;
        }
    }

    private class ActionEditor extends DefaultCellEditor {
        ActionEditor() { super(new JCheckBox()); }
        @Override public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
            JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.CENTER, 8, 3));
            panel.setBackground(FIELD);
            for (String action : new String[]{"View", "Edit", "Delete", "Reset Password"}) {
                JButton b = actionButton(action);
                b.addActionListener(e -> {
                    int modelRow = table.convertRowIndexToModel(row);
                    Object[] selectedUser = currentUserRow(table, modelRow);
                    if ("Delete".equals(action)) {
                        int result = JOptionPane.showOptionDialog(SettingsPanel.this,
                                "Are you sure you want to delete this user?", "Delete User",
                                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                                new Object[]{"Yes Delete", "Cancel"}, "Cancel");
                        if (result == JOptionPane.YES_OPTION) {
                            DefaultTableModel model = (DefaultTableModel) table.getModel();
                            String user = String.valueOf(model.getValueAt(modelRow, 0));
                            model.removeRow(modelRow);
                            saveUserRows(model);
                            System.out.println("[INFO] User " + user + " deleted successfully");
                            JOptionPane.showMessageDialog(SettingsPanel.this, "User deleted successfully.");
                        }
                    } else if ("Reset Password".equals(action)) {
                        JOptionPane.showMessageDialog(SettingsPanel.this, "Password reset link generated.");
                    } else {
                        userDialog(action + " User", selectedUser);
                    }
                    fireEditingStopped();
                });
                panel.add(b);
            }
            return panel;
        }

        private JButton actionButton(String action) {
            Icon icon = switch (action) {
                case "View" -> AppIcons.createIcon("EYE", 13, CYAN);
                case "Edit" -> AppIcons.edit();
                case "Delete" -> AppIcons.delete();
                default -> AppIcons.createIcon("RESTORE", 13, ORANGE);
            };
            JButton button = new JButton(icon);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setContentAreaFilled(false);
            button.setToolTipText(action);
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            button.setPreferredSize(new Dimension(22, 22));
            return button;
        }

        private Object[] currentUserRow(JTable table, int modelRow) {
            Object[] values = new Object[table.getModel().getColumnCount()];
            for (int i = 0; i < values.length; i++) {
                values[i] = table.getModel().getValueAt(modelRow, i);
            }
            return values;
        }
    }

    private static class BackupActionRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int col) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(table, value, selected, focus, row, col);
            l.setText("Download   Restore   Delete");
            l.setForeground(UITheme.TEXT);
            l.setHorizontalAlignment(CENTER);
            l.setBackground(selected ? BLUE : FIELD);
            return l;
        }
    }

    private class BackupActionEditor extends DefaultCellEditor {
        BackupActionEditor() { super(new JCheckBox()); }
        @Override public Component getTableCellEditorComponent(JTable table, Object value, boolean selected, int row, int column) {
            JPanel p = new JPanel();
            p.setBackground(FIELD);
            for (String text : new String[]{"Download", "Restore", "Delete"}) {
                JButton b = new JButton(text.substring(0, 1));
                b.addActionListener(e -> {
                    if ("Delete".equals(text)) {
                        int modelRow = table.convertRowIndexToModel(row);
                        int result = JOptionPane.showOptionDialog(SettingsPanel.this,
                                "Are you sure you want to delete this backup record?", "Delete Backup",
                                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                                new Object[]{"Yes Delete", "Cancel"}, "Cancel");
                        if (result == JOptionPane.YES_OPTION) {
                            DefaultTableModel model = (DefaultTableModel) table.getModel();
                            String backupName = String.valueOf(model.getValueAt(modelRow, 1));
                            model.removeRow(modelRow);
                            saveBackupRows(model);
                            System.out.println("[INFO] Backup record " + backupName + " deleted successfully");
                            JOptionPane.showMessageDialog(SettingsPanel.this, "Backup record deleted successfully.");
                        }
                    } else {
                        JOptionPane.showMessageDialog(SettingsPanel.this, text + " action completed.");
                    }
                    fireEditingStopped();
                });
                p.add(b);
            }
            return p;
        }
    }

    private static Color roleColor(String role) {
        return switch (role) {
            case "Administrator" -> PURPLE;
            case "Doctor" -> CYAN;
            case "Nurse" -> GREEN;
            case "Receptionist" -> ORANGE;
            default -> UITheme.MUTED;
        };
    }

    private static class RoundedTabButton extends JButton {
        RoundedTabButton(String text) {
            super(text);
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }

        @Override protected void paintBorder(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(UITheme.BORDER);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            g2.dispose();
        }
    }

    private static class ToggleSwitch extends JCheckBox {
        ToggleSwitch() {
            setPreferredSize(new Dimension(42, 22));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? BLUE : new Color(0x4B, 0x55, 0x63));
            g2.fillRoundRect(0, 2, 40, 18, 18, 18);
            g2.setColor(UITheme.TEXT);
            int x = isSelected() ? 22 : 2;
            g2.fillOval(x, 4, 14, 14);
            g2.dispose();
        }
    }

    private static class ViewportWidthPanel extends JPanel implements javax.swing.Scrollable {
        ViewportWidthPanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 16;
        }

        @Override public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return Math.max(48, visibleRect.height - 48);
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }
}
