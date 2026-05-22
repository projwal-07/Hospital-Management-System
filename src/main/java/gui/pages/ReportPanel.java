package gui.pages;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RealTimeClock;
import gui.components.RoundedPanel;
import gui.dialogs.GenerateReportDialog;
import model.Appointment;
import model.Doctor;
import net.miginfocom.swing.MigLayout;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;
import service.DataChangeNotifier;
import service.HospitalContext;
import utils.UITheme;

import javax.swing.DefaultCellEditor;
import javax.swing.Icon;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.RowFilter;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import javax.swing.table.TableRowSorter;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportPanel extends JPanel {
    private static final Color PANEL = new Color(0x15, 0x3A, 0x5B);
    private static final Color TABLE_BG = new Color(0x07, 0x1D, 0x33);
    private static final Color HEADER_BG = new Color(0x09, 0x2B, 0x4A);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color GREEN = new Color(0x28, 0xA7, 0x45);
    private static final Color RED = new Color(0xDC, 0x35, 0x45);
    private static final Color ORANGE = new Color(0xF5, 0x9E, 0x0B);
    private static final Color PURPLE = new Color(0x7E, 0x57, 0xC2);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TABLE_DATE = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);

    private final HospitalContext context;
    private final JComboBox<String> reportType = new JComboBox<>(new String[]{"Detailed Report", "Appointment Report", "Doctor Performance"});
    private final JTextField fromDate = new JTextField("01 May 2026");
    private final JTextField toDate = new JTextField("21 May 2026");
    private final JComboBox<String> trendMode = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
    private final JComboBox<String> departmentMode = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
    private final JComboBox<String> doctorMode = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
    private final JComboBox<String> statusMode = new JComboBox<>(new String[]{"Daily", "Weekly", "Monthly"});
    private DefaultTableModel activityLogModel;
    private final JComboBox<String> compareMode = new JComboBox<>(new String[]{"By Month", "By Week"});
    private final JPanel content = new ReportContent();
    private final Runnable realtimeRefresh = this::refreshFromDataChange;
    private boolean rebuilding;

    public ReportPanel(HospitalContext context) {
        this.context = context;
        setOpaque(false);
        setLayout(new BorderLayout());

        content.setOpaque(false);
        content.setBorder(new EmptyBorder(8, 16, 14, 16));
        content.setLayout(new MigLayout("insets 0, gap 10, fillx", "[grow, fill]", "[]10[]14[]12[]10[]"));
        rebuild();

        JScrollPane scroll = new JScrollPane(content);
        scroll.setPreferredSize(new Dimension(900, 580));
        scroll.setBorder(null);
        scroll.getViewport().setBackground(UITheme.NAVY);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        add(scroll, BorderLayout.CENTER);
        DataChangeNotifier.addListener(realtimeRefresh);
    }

    private void rebuild() {
        if (rebuilding) return;
        rebuilding = true;
        content.removeAll();
        ReportData data = loadData();
        content.add(header(), "growx, wrap");
        content.add(filterBar(), "growx, wrap");
        content.add(middleAnalytics(data), "growx, wrap");
        content.add(lowerAnalytics(data), "growx, wrap");
        content.add(activityLog(), "growx");
        revalidate();
        repaint();
        rebuilding = false;
    }

    private void refreshFromDataChange() {
        SwingUtilities.invokeLater(this::rebuild);
    }

    @Override
    public void removeNotify() {
        DataChangeNotifier.removeListener(realtimeRefresh);
        super.removeNotify();
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel titles = new JPanel(new MigLayout("insets 0, gap 0", "[grow]", "[][]"));
        titles.setOpaque(false);
        JLabel title = new JLabel("Reports & Analytics");
        title.setForeground(UITheme.TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel subtitle = new JLabel("In-depth insights and performance metrics");
        subtitle.setForeground(UITheme.MUTED);
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titles.add(title, "wrap");
        titles.add(subtitle);
        panel.add(titles, BorderLayout.WEST);
        panel.add(new RealTimeClock(), BorderLayout.EAST);
        return panel;
    }

    private JPanel filterBar() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setPreferredSize(new Dimension(0, 58));
        panel.setMinimumSize(new Dimension(0, 58));
        panel.setLayout(new MigLayout("insets 10 12 10 12, gap 8, fillx",
                "[][130!][][118!][][118!]push[130!][120!][120!]", "[32!]"));
        panel.add(label("Report Type"));
        styleCombo(reportType);
        panel.add(reportType, "h 32!");
        panel.add(label("From Date"));
        panel.add(dateField(fromDate), "h 32!");
        panel.add(label("To Date"));
        panel.add(dateField(toDate), "h 32!");

        HMSButton generate = actionButton("Generate Report", AppIcons.report(), BLUE);
        generate.addActionListener(e -> openGenerateReportDialog());
        HMSButton pdf = actionButton("Export to PDF", AppIcons.report(), BLUE);
        HMSButton csv = actionButton("Export to CSV", AppIcons.report(), BLUE);
        pdf.addActionListener(e -> exportPdf());
        csv.addActionListener(e -> exportCsv());
        panel.add(generate, "w 130!, h 32!");
        panel.add(pdf, "w 120!, h 32!");
        panel.add(csv, "w 120!, h 32!");
        return panel;
    }

    private void openGenerateReportDialog() {
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new GenerateReportDialog(owner, this::rebuild, this::exportPdf, this::exportCsv).setVisible(true);
    }

    private JPanel dateField(JTextField field) {
        RoundedPanel panel = new RoundedPanel(UITheme.FIELD, 6);
        panel.setLayout(new BorderLayout(6, 0));
        panel.setBorder(new EmptyBorder(0, 9, 0, 8));
        panel.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        field.setBorder(null);
        field.setEditable(false);
        field.setFocusable(false);
        field.setFont(font11());
        field.setForeground(UITheme.TEXT);
        field.setBackground(UITheme.FIELD);
        JLabel icon = new JLabel(AppIcons.calendar());
        panel.add(icon, BorderLayout.WEST);
        panel.add(field, BorderLayout.CENTER);
        java.awt.event.MouseAdapter listener = new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                LocalDate min = field == toDate ? parseDate(fromDate.getText(), null) : null;
                LocalDate max = field == fromDate ? parseDate(toDate.getText(), null) : null;
                CustomDatePicker.show(field, min, max, DATE, date -> rebuild());
            }
        };
        panel.addMouseListener(listener);
        field.addMouseListener(listener);
        icon.addMouseListener(listener);
        return panel;
    }

    private JPanel kpiRow(ReportData data) {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 8, fill", "[0, grow][0, grow][0, grow][0, grow][0, grow][0, grow]", "[86!]"));
        row.setOpaque(false);
        row.add(kpiCard("Total Revenue", "Rs " + indianMoney(data.revenue), "+12.5%", GREEN, AppIcons.createIcon("CIRCLE", 22, Color.WHITE)), "grow, w 0!");
        row.add(kpiCard("Total Appointments", String.valueOf(data.total), "+12.5%", GREEN, AppIcons.calendarCheck()), "grow, w 0!");
        row.add(kpiCard("Completed", String.valueOf(data.statusCount("Completed")), "+8.2%", GREEN, AppIcons.createIcon("CALENDAR_CHECK", 22, Color.WHITE)), "grow, w 0!");
        row.add(kpiCard("Scheduled", String.valueOf(data.statusCount("Scheduled")), "+16.7%", ORANGE, AppIcons.clock()), "grow, w 0!");
        row.add(kpiCard("Cancelled", String.valueOf(data.statusCount("Cancelled")), "-6.3%", RED, AppIcons.logout()), "grow, w 0!");
        row.add(kpiCard("No Show", String.valueOf(data.statusCount("No Show")), "-3.6%", RED, AppIcons.users()), "grow, w 0!");
        return row;
    }

    private JPanel kpiCard(String title, String value, String change, Color changeColor, Icon icon) {
        RoundedPanel card = new RoundedPanel(PANEL, 8);
        card.setLayout(new MigLayout("insets 10, gap 8, fill", "[34!][grow]", "[][][]"));
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setOpaque(true);
        iconLabel.setBackground(BLUE);
        iconLabel.setPreferredSize(new Dimension(34, 34));
        card.add(iconLabel, "spany 3, w 34!, h 34!");
        JLabel t = label(title);
        JLabel v = new JLabel(value);
        v.setForeground(UITheme.TEXT);
        v.setFont(new Font("Segoe UI", Font.BOLD, 17));
        JLabel c = new JLabel(change + " vs 21 days");
        c.setForeground(changeColor);
        c.setFont(font10());
        card.add(t, "wrap");
        card.add(v, "wrap");
        card.add(c);
        return card;
    }

    private JPanel middleAnalytics(ReportData data) {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 10, fill", "[34%, grow][33%, grow][33%, grow]", "[225!]"));
        row.setOpaque(false);
        row.add(chartCard("Appointment Trend", trendMode, lineChart(data)), "grow");
        row.add(departmentDonut(data), "grow");
        row.add(chartCard("Monthly Comparison", compareMode, monthlyChart(data)), "grow");
        return row;
    }

    private JPanel lowerAnalytics(ReportData data) {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 10, fill", "[34%, grow][33%, grow][33%, grow]", "[210!]"));
        row.setOpaque(false);
        row.add(doctorTable(data), "grow");
        row.add(statusDonut(data), "grow");
        row.add(insightsCard(data), "grow");
        return row;
    }

    private RoundedPanel chartCard(String title, JComboBox<String> selector, JFreeChart chart) {
        RoundedPanel panel = card(title);
        JPanel head = cardHeader(title, selector);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setOpaque(false);
        chartPanel.setBackground(PANEL);
        chartPanel.setBorder(null);
        panel.add(head, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private JFreeChart lineChart(ReportData data) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        LocalDate end = parseDate(toDate.getText(), LocalDate.of(2026, 5, 21));
        for (int i = 10; i >= 0; i--) {
            LocalDate day = end.minusDays(i * 2L);
            String label = day.format(DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH));
            ds.addValue(countOn(data.appointments, day, "Completed"), "Completed", label);
            ds.addValue(countOn(data.appointments, day, "Scheduled"), "Scheduled", label);
            ds.addValue(countOn(data.appointments, day, "Cancelled"), "Cancelled", label);
        }
        JFreeChart chart = ChartFactory.createLineChart(null, null, "Appointments", ds, PlotOrientation.VERTICAL, true, false, false);
        styleCategoryChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        LineAndShapeRenderer renderer = new LineAndShapeRenderer(true, true);
        renderer.setSeriesPaint(0, GREEN);
        renderer.setSeriesPaint(1, new Color(0x1E, 0x88, 0xE5));
        renderer.setSeriesPaint(2, RED);
        renderer.setDefaultStroke(new java.awt.BasicStroke(2f));
        plot.setRenderer(renderer);
        return chart;
    }

    private RoundedPanel departmentDonut(ReportData data) {
        RoundedPanel panel = card("Appointments by Department");
        panel.add(cardHeader("Appointments by Department", departmentMode), BorderLayout.NORTH);
        JPanel body = new JPanel(new MigLayout("insets 0, gap 8, fill", "[48%, grow][52%, grow]", "[grow]"));
        body.setOpaque(false);
        ChartPanel chart = new ChartPanel(donutChart(data.departmentCounts, "Total", data.total, departmentColors()));
        chart.setOpaque(false);
        chart.setBorder(null);
        body.add(chart, "grow");
        body.add(legendList(data.departmentCounts, departmentColors()), "grow");
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private RoundedPanel statusDonut(ReportData data) {
        RoundedPanel panel = card("Appointment Status Summary");
        panel.add(cardHeader("Appointment Status Summary", statusMode), BorderLayout.NORTH);
        JPanel body = new JPanel(new MigLayout("insets 0, gap 8, fill", "[48%, grow][52%, grow]", "[grow]"));
        body.setOpaque(false);
        ChartPanel chart = new ChartPanel(donutChart(data.statusCounts, "Total", data.total, statusColors()));
        chart.setOpaque(false);
        chart.setBorder(null);
        body.add(chart, "grow");
        body.add(legendList(data.statusCounts, statusColors()), "grow");
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JFreeChart donutChart(Map<String, Integer> counts, String centerLabel, int total, Map<String, Color> colors) {
        DefaultPieDataset<String> ds = new DefaultPieDataset<>();
        counts.forEach(ds::setValue);
        JFreeChart chart = ChartFactory.createRingChart(null, ds, false, false, false);
        chart.setBackgroundPaint(PANEL);
        RingPlot plot = (RingPlot) chart.getPlot();
        plot.setBackgroundPaint(PANEL);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);
        plot.setLabelGenerator(null);
        plot.setSectionDepth(0.36);
        plot.setSeparatorsVisible(false);
        plot.setCenterText(total + "\n" + centerLabel);
        plot.setCenterTextColor(UITheme.TEXT);
        plot.setCenterTextFont(new Font("Segoe UI", Font.BOLD, 15));
        colors.forEach(plot::setSectionPaint);
        return chart;
    }

    private RoundedPanel doctorTable(ReportData data) {
        RoundedPanel panel = card("Top 10 Doctors by Appointments");
        panel.add(cardHeader("Top 10 Doctors by Appointments", doctorMode), BorderLayout.NORTH);
        DefaultTableModel model = new DefaultTableModel(new Object[]{"Doctor", "Department", "Appointments"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        Map<String, Long> byDoctor = data.appointments.stream()
                .collect(Collectors.groupingBy(Appointment::getDoctorName, LinkedHashMap::new, Collectors.counting()));
        List<Map.Entry<String, Long>> rows = byDoctor.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(10)
                .toList();
        int max = rows.stream().mapToInt(e -> e.getValue().intValue()).max().orElse(1);
        for (Map.Entry<String, Long> entry : rows) {
            String department = data.appointments.stream()
                    .filter(a -> a.getDoctorName().equals(entry.getKey()))
                    .map(Appointment::getDepartment)
                    .findFirst()
                    .orElse("General Medicine");
            model.addRow(new Object[]{entry.getKey(), department, entry.getValue().intValue()});
        }
        if (model.getRowCount() == 0) sampleDoctorRows(model);
        JTable table = compactTable(model, 24);
        table.getColumnModel().getColumn(2).setCellRenderer(new ProgressRenderer(max));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JFreeChart monthlyChart(ReportData data) {
        DefaultCategoryDataset ds = new DefaultCategoryDataset();
        for (String status : List.of("Completed", "Scheduled", "Cancelled", "No Show")) {
            ds.addValue(data.statusCount(status), "This Month", status);
            ds.addValue(Math.max(1, Math.round(data.statusCount(status) * 0.78f)), "Last Month", status);
        }
        JFreeChart chart = ChartFactory.createBarChart(null, null, "Appointments", ds, PlotOrientation.VERTICAL, true, false, false);
        styleCategoryChart(chart);
        CategoryPlot plot = chart.getCategoryPlot();
        BarRenderer renderer = new BarRenderer();
        renderer.setSeriesPaint(0, new Color(0x1E, 0x88, 0xE5));
        renderer.setSeriesPaint(1, new Color(0x6B, 0x72, 0x80));
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.08);
        plot.setRenderer(renderer);
        return chart;
    }

    private RoundedPanel insightsCard(ReportData data) {
        RoundedPanel panel = card("Key Insights");
        panel.add(heading("Key Insights"), BorderLayout.NORTH);
        JPanel list = new JPanel(new MigLayout("insets 6 0 0 0, gapy 8, fillx", "[24!][grow]", "[][][][]"));
        list.setOpaque(false);
        addInsight(list, GREEN, "Appointments increased by", "12.5% compared to last 21 days.");
        addInsight(list, ORANGE, "Peak time for appointments is", "11 AM - 01 PM.");
        addInsight(list, PURPLE, topDepartment(data) + " has the highest", "appointments.");
        addInsight(list, RED, "Cancellation rate is", percent(data.statusCount("Cancelled"), data.total) + " this period.");
        panel.add(list, BorderLayout.CENTER);
        return panel;
    }

    private void addInsight(JPanel panel, Color color, String top, String bottom) {
        JLabel dot = new JLabel(AppIcons.createIcon("CIRCLE", 12, color));
        JLabel text = new JLabel("<html>" + top + "<br><b>" + bottom + "</b></html>");
        text.setForeground(UITheme.TEXT);
        text.setFont(font11());
        panel.add(dot, "top");
        panel.add(text, "growx, wrap");
    }

    private RoundedPanel activityLog() {
        RoundedPanel panel = new RoundedPanel(new Color(0x17, 0x42, 0x66), 10);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));
        panel.setPreferredSize(new Dimension(0, 310));

        JPanel header = new JPanel(new MigLayout("insets 0, gap 10, fillx", "[grow]push[220!][130!][130!]", "[36!]"));
        header.setOpaque(false);
        header.add(heading("Recent Activity Log"));
        RoundedPanel searchBox = new RoundedPanel(UITheme.FIELD, 14);
        searchBox.setLayout(new BorderLayout(8, 0));
        searchBox.setBorder(new EmptyBorder(0, 12, 0, 10));
        JLabel searchIcon = new JLabel(AppIcons.search());
        JTextField search = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !hasFocus()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setColor(UITheme.MUTED);
                    g2.setFont(getFont());
                    g2.drawString("Search activity...", 2, getHeight() / 2 + 4);
                    g2.dispose();
                }
            }
        };
        search.setFont(font11());
        search.setForeground(UITheme.TEXT);
        search.setBackground(UITheme.FIELD);
        search.setOpaque(false);
        search.setBorder(null);
        search.putClientProperty("JComponent.outline", new Color(0x28, 0x64, 0xC9));
        searchBox.add(searchIcon, BorderLayout.WEST);
        searchBox.add(search, BorderLayout.CENTER);
        JComboBox<String> filter = new JComboBox<>(new String[]{"All", "Generate", "PDF Export", "CSV Export", "Update", "Delete", "Login", "Backup"});
        styleCombo(filter);
        filter.setRenderer(new FilterRenderer());
        HMSButton clear = actionButton("Clear Logs", AppIcons.delete(), RED);
        header.add(searchBox, "w 220!, h 36!");
        header.add(filter, "w 130!, h 36!");
        header.add(clear, "w 130!, h 36!");

        JPanel stats = new JPanel(new MigLayout("insets 0, gap 10, fill", "[grow][grow][grow][grow]", "[64!]"));
        stats.setOpaque(false);
        List<Object[]> rows = activityRows();
        stats.add(activityStat("Reports Generated", countType(rows, "Generate"), BLUE, AppIcons.report()), "grow");
        stats.add(activityStat("PDF Exports", countType(rows, "PDF Export"), RED, AppIcons.report()), "grow");
        stats.add(activityStat("CSV Exports", countType(rows, "CSV Export"), GREEN, AppIcons.report()), "grow");
        stats.add(activityStat("Last Activity", "Today, 10:35 AM", ORANGE, AppIcons.clock()), "grow");

        JPanel top = new JPanel(new BorderLayout(0, 8));
        top.setOpaque(false);
        top.add(header, BorderLayout.NORTH);
        top.add(stats, BorderLayout.SOUTH);

        activityLogModel = new DefaultTableModel(new Object[]{"Type", "ID", "Action", "Performed By", "Date & Time", "Details"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        for (Object[] row : rows) {
            activityLogModel.addRow(row);
        }
        ActivityTable table = new ActivityTable(activityLogModel);
        styleActivityTable(table);
        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(activityLogModel);
        table.setRowSorter(sorter);
        Runnable applyFilter = () -> {
            List<RowFilter<Object, Object>> filters = new ArrayList<>();
            String text = search.getText().trim();
            if (!text.isEmpty()) filters.add(RowFilter.regexFilter("(?i)" + java.util.regex.Pattern.quote(text)));
            String type = String.valueOf(filter.getSelectedItem());
            if (!"All".equals(type)) filters.add(RowFilter.regexFilter("^" + type + "$", 0));
            sorter.setRowFilter(filters.isEmpty() ? null : RowFilter.andFilter(filters));
        };
        search.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { applyFilter.run(); }
            @Override public void removeUpdate(DocumentEvent e) { applyFilter.run(); }
            @Override public void changedUpdate(DocumentEvent e) { applyFilter.run(); }
        });
        filter.addActionListener(e -> applyFilter.run());
        clear.addActionListener(e -> {
            activityLogModel.setRowCount(0);
            saveActivityRows(activityLogModel);
            System.out.println("[INFO] Activity logs cleared successfully");
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(TABLE_BG);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        scroll.getVerticalScrollBar().setBackground(new Color(0x10, 0x32, 0x56));
        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private List<Object[]> activityRows() {
        Path file = Path.of("data", "activity_logs.csv");
        try {
            if (Files.exists(file)) {
                List<Object[]> rows = new ArrayList<>();
                List<String> lines = Files.readAllLines(file);
                for (int i = 1; i < lines.size(); i++) {
                    if (!lines.get(i).isBlank()) {
                        String[] row = parseActivityCsvLine(lines.get(i));
                        rows.add(new Object[]{activityValueAt(row, 0), activityValueAt(row, 1), activityValueAt(row, 2),
                                activityValueAt(row, 3), activityValueAt(row, 4), activityValueAt(row, 5)});
                    }
                }
                return rows;
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not load activity logs: " + ex.getMessage());
        }
        List<Object[]> defaults = List.of(
                new Object[]{"Generate", "LOG125", "Report Generated - Detailed Report", "Admin", "Today, 10:35 AM", "Date Range: 01 May 2026 - 21 May 2026"},
                new Object[]{"PDF Export", "LOG124", "Report Exported - PDF", "Admin", "Today, 09:15 AM", "File: HMS_Report_21_05_2026.pdf"},
                new Object[]{"CSV Export", "LOG123", "Report Exported - CSV", "Admin", "Today, 09:10 AM", "File: HMS_Report_21_05_2026.csv"},
                new Object[]{"Update", "LOG122", "Appointment Updated - Dr. Brown", "Reception", "Yesterday, 05:30 PM", "Appointment APT002 moved from 09:00 AM to 09:30 AM"},
                new Object[]{"Login", "LOG121", "Login Activity - Admin", "System", "Yesterday, 08:55 AM", "Admin signed in from desktop workstation"},
                new Object[]{"Delete", "LOG120", "Record Deleted - Draft Report", "Admin", "20 May, 04:20 PM", "Removed temporary report draft from local reports folder"},
                new Object[]{"Backup", "LOG119", "Backup Created - Reports", "System", "20 May, 03:15 PM", "Automatic reports backup completed successfully"}
        );
        saveActivityRows(defaults);
        return defaults;
    }

    private void saveActivityRows(DefaultTableModel model) {
        List<Object[]> rows = new ArrayList<>();
        for (int row = 0; row < model.getRowCount(); row++) {
            Object[] values = new Object[model.getColumnCount()];
            for (int col = 0; col < values.length; col++) {
                values[col] = model.getValueAt(row, col);
            }
            rows.add(values);
        }
        saveActivityRows(rows);
    }

    private void saveActivityRows(List<Object[]> rows) {
        try {
            Path file = Path.of("data", "activity_logs.csv");
            Files.createDirectories(file.getParent());
            List<String> lines = new ArrayList<>();
            lines.add("Type,ID,Action,PerformedBy,DateTime,Details");
            for (Object[] row : rows) {
                lines.add(activityCsvLine(row));
            }
            Files.write(file, lines);
            System.out.println("[INFO] Data saved successfully: " + file);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not save activity logs: " + ex.getMessage());
        }
    }

    private String activityValueAt(String[] row, int index) {
        return index < row.length ? row[index] : "";
    }

    private String activityCsvLine(Object[] values) {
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

    private String[] parseActivityCsvLine(String line) {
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

    private JPanel activityStat(String title, Object value, Color color, Icon icon) {
        RoundedPanel card = new RoundedPanel(new Color(0x10, 0x32, 0x56), 8);
        card.setLayout(new MigLayout("insets 10 12 10 12, gap 8, fill", "[28!][grow]", "[][]"));
        JLabel iconLabel = new JLabel(icon, SwingConstants.CENTER);
        iconLabel.setForeground(color);
        card.add(iconLabel, "spany 2, w 28!, h 28!");
        JLabel top = new JLabel(title);
        top.setForeground(UITheme.MUTED);
        top.setFont(font10());
        JLabel bottom = new JLabel(String.valueOf(value));
        bottom.setForeground(color);
        bottom.setFont(new Font("Segoe UI", Font.BOLD, 15));
        card.add(top, "wrap");
        card.add(bottom);
        return card;
    }

    private long countType(List<Object[]> rows, String type) {
        return rows.stream().filter(row -> type.equals(row[0])).count();
    }

    private long countAction(List<Object[]> rows, String text) {
        return rows.stream().filter(row -> String.valueOf(row[2]).contains(text)).count();
    }

    private JPanel legendList(Map<String, Integer> counts, Map<String, Color> colors) {
        JPanel panel = new JPanel(new MigLayout("insets 10 0 0 0, gapy 11, fillx", "[14!][grow][45!]", ""));
        panel.setOpaque(false);
        int total = Math.max(1, counts.values().stream().mapToInt(Integer::intValue).sum());
        counts.forEach((name, count) -> {
            panel.add(new JLabel(AppIcons.createIcon("CIRCLE", 9, colors.getOrDefault(name, BLUE))));
            panel.add(value(name));
            panel.add(value(count + " (" + Math.round(count * 100.0 / total) + "%)"), "right, wrap");
        });
        return panel;
    }

    private RoundedPanel card(String title) {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        return panel;
    }

    private JPanel cardHeader(String title, JComboBox<String> selector) {
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        styleCombo(selector);
        selector.setFont(font11());
        selector.setPreferredSize(new Dimension(82, 28));
        head.add(heading(title), BorderLayout.WEST);
        head.add(selector, BorderLayout.EAST);
        return head;
    }

    private JTable compactTable(DefaultTableModel model, int rowHeight) {
        JTable table = new JTable(model);
        table.setRowHeight(rowHeight);
        table.setFont(font11());
        table.setBackground(TABLE_BG);
        table.setForeground(UITheme.TEXT);
        table.setGridColor(UITheme.BORDER);
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(UITheme.TEXT);
        table.setShowVerticalLines(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 28));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(UITheme.TEXT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.setDefaultRenderer(Object.class, new AnalyticsTableRenderer());
        return table;
    }

    private void styleActivityTable(ActivityTable table) {
        table.setRowHeight(34);
        table.setFont(font11());
        table.setBackground(TABLE_BG);
        table.setForeground(UITheme.TEXT);
        table.setGridColor(UITheme.BORDER);
        table.setSelectionBackground(BLUE);
        table.setSelectionForeground(UITheme.TEXT);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(UITheme.TEXT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        table.setDefaultRenderer(Object.class, new ActivityRenderer());
        table.getColumnModel().getColumn(0).setCellRenderer(new TypeBadgeRenderer());
        table.getColumnModel().getColumn(2).setCellRenderer(new ActionRenderer());
        int[] widths = {118, 75, 230, 105, 125, 332};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.setFillsViewportHeight(true);
    }

    private ReportData loadData() {
        List<Appointment> appointments = context.appointments().getAllAppointments();
        if (appointments.isEmpty()) appointments = sampleAppointments();
        LocalDate start = parseDate(fromDate.getText(), LocalDate.of(2026, 5, 1));
        LocalDate end = parseDate(toDate.getText(), LocalDate.of(2026, 5, 21));
        List<Appointment> filtered = appointments.stream()
                .filter(a -> !a.getDate().isBefore(start) && !a.getDate().isAfter(end))
                .collect(Collectors.toCollection(ArrayList::new));
        if (filtered.isEmpty()) filtered = appointments;
        return new ReportData(filtered, context.doctors().getAllDoctors(),
                context.patients().getAllPatients().size(), context.doctors().getAllDoctors().size());
    }

    private List<Appointment> sampleAppointments() {
        List<Appointment> sample = new ArrayList<>();
        LocalDate base = LocalDate.of(2026, 5, 1);
        String[] departments = {"Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General Medicine"};
        String[] doctors = {"Dr. Smith", "Dr. Brown", "Dr. Wilson", "Dr. Anderson", "Dr. Thomas"};
        String[] statuses = {"Completed", "Scheduled", "Completed", "Cancelled", "Completed", "No Show"};
        int id = 1;
        for (int day = 0; day < 21; day++) {
            for (int i = 0; i < 6; i++) {
                sample.add(new Appointment("APT" + String.format("%03d", id++), "P001", "Sample Patient",
                        "D00" + ((i % 5) + 1), doctors[i % doctors.length], base.plusDays(day),
                        LocalTime.of(9 + (i * 2), i % 2 == 0 ? 0 : 30), departments[i % departments.length],
                        statuses[(day + i) % statuses.length], "", ""));
            }
        }
        return sample;
    }

    private void downloadReport() {
        try {
            writePdf(reportPath("pdf"));
            writeCsv(reportPath("csv"));
            JOptionPane.showMessageDialog(this, "Report downloaded successfully.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Download failed: " + ex.getMessage());
        }
    }

    private void exportCsv() {
        try {
            Path path = writeCsv(reportPath("csv"));
            JOptionPane.showMessageDialog(this, "CSV report exported successfully:\n" + path.toAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }

    private void exportPdf() {
        try {
            Path path = writePdf(reportPath("pdf"));
            JOptionPane.showMessageDialog(this, "PDF report exported successfully:\n" + path.toAbsolutePath());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage());
        }
    }

    private Path reportPath(String extension) throws Exception {
        Path folder = Path.of("reports");
        Files.createDirectories(folder);
        String suffix = parseDate(toDate.getText(), LocalDate.now()).format(DateTimeFormatter.ofPattern("dd_MM_yyyy"));
        return folder.resolve("HMS_Report_" + suffix + "." + extension);
    }

    private Path writeCsv(Path path) throws Exception {
        ReportData data = loadData();
        try (BufferedWriter writer = Files.newBufferedWriter(path)) {
            writer.write("HMS Reports & Analytics");
            writer.newLine();
            writer.write("Report Type," + reportType.getSelectedItem());
            writer.newLine();
            writer.write("Date Range," + fromDate.getText() + " - " + toDate.getText());
            writer.newLine();
            writer.newLine();
            writer.write("Metric,Value");
            writer.newLine();
            writer.write("Total Patients," + data.totalPatients);
            writer.newLine();
            writer.write("Total Doctors," + data.totalDoctors);
            writer.newLine();
            writer.write("Total Appointments," + data.total);
            writer.newLine();
            writer.write("Completed Appointments," + data.statusCount("Completed"));
            writer.newLine();
            writer.write("Scheduled Appointments," + data.statusCount("Scheduled"));
            writer.newLine();
            writer.write("Cancelled Appointments," + data.statusCount("Cancelled"));
            writer.newLine();
            writer.newLine();
            writer.write("Department,Appointments");
            writer.newLine();
            for (Map.Entry<String, Integer> entry : data.departmentCounts.entrySet()) {
                writer.write(entry.getKey() + "," + entry.getValue());
                writer.newLine();
            }
            writer.newLine();
            writer.write("Doctor,Department,Appointments");
            writer.newLine();
            for (DoctorSummary doctor : data.topDoctors()) {
                writer.write(doctor.name + "," + doctor.department + "," + doctor.count);
                writer.newLine();
            }
            writer.newLine();
            writer.write("Recent Activity Log");
            writer.newLine();
            writer.write("Type,ID,Action,Performed By,Date & Time,Details");
            writer.newLine();
            for (Object[] row : activityRows()) {
                writer.write(String.join(",", java.util.Arrays.stream(row).map(String::valueOf).toArray(String[]::new)));
                writer.newLine();
            }
        }
        return path;
    }

    private Path writePdf(Path path) throws Exception {
        ReportData data = loadData();
        try (PDDocument document = new PDDocument()) {
            PDPage page = new PDPage();
            document.addPage(page);
            try (PDPageContentStream content = new PDPageContentStream(document, page)) {
                content.beginText();
                content.setFont(PDType1Font.HELVETICA_BOLD, 18);
                content.newLineAtOffset(50, 750);
                content.showText("HMS - Reports & Analytics");
                content.setFont(PDType1Font.HELVETICA, 10);
                writeLine(content, "Report Type: " + reportType.getSelectedItem());
                writeLine(content, "Date Range: " + fromDate.getText() + " - " + toDate.getText());
                writeLine(content, "Total Patients: " + data.totalPatients);
                writeLine(content, "Total Doctors: " + data.totalDoctors);
                writeLine(content, "Total Appointments: " + data.total);
                writeLine(content, "Completed: " + data.statusCount("Completed") + "    Scheduled: " + data.statusCount("Scheduled")
                        + "    Cancelled: " + data.statusCount("Cancelled"));
                writeLine(content, "");
                writeLine(content, "Department Wise Appointment Count");
                for (Map.Entry<String, Integer> entry : data.departmentCounts.entrySet()) {
                    writeLine(content, " - " + entry.getKey() + ": " + entry.getValue());
                }
                writeLine(content, "");
                writeLine(content, "Top Doctors by Appointments");
                for (DoctorSummary doctor : data.topDoctors()) {
                    writeLine(content, " - " + doctor.name + " | " + doctor.department + " | " + doctor.count);
                }
                writeLine(content, "");
                writeLine(content, "Recent Activity Log");
                for (Object[] row : activityRows()) {
                    writeLine(content, " - " + row[1] + " | " + row[2] + " | " + row[4]);
                }
                content.endText();
            }
            document.save(path.toFile());
        }
        return path;
    }

    private void writeLine(PDPageContentStream content, String text) throws Exception {
        content.newLineAtOffset(0, -16);
        content.showText(text.replace("\n", " "));
    }

    private void styleCategoryChart(JFreeChart chart) {
        chart.setBackgroundPaint(PANEL);
        chart.getLegend().setBackgroundPaint(PANEL);
        chart.getLegend().setItemPaint(UITheme.TEXT);
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(PANEL);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(new Color(0x2D, 0x4D, 0x6A));
        CategoryAxis domain = plot.getDomainAxis();
        domain.setTickLabelPaint(UITheme.TEXT);
        domain.setTickLabelFont(font10());
        NumberAxis range = (NumberAxis) plot.getRangeAxis();
        range.setTickLabelPaint(UITheme.TEXT);
        range.setLabelPaint(UITheme.TEXT);
        range.setTickLabelFont(font10());
    }

    private void styleCombo(JComboBox<String> combo) {
        combo.setFont(font11());
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(UITheme.FIELD);
    }

    private HMSButton actionButton(String text, Icon icon, Color color) {
        HMSButton button = new HMSButton(text, icon);
        button.setFont(font11());
        button.setBackground(color);
        button.setForeground(UITheme.TEXT);
        button.setIconTextGap(8);
        return button;
    }

    private JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        return label;
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(font11());
        return label;
    }

    private JLabel value(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(font11());
        return label;
    }

    private static Font font10() { return new Font("Segoe UI", Font.PLAIN, 10); }
    private static Font font11() { return new Font("Segoe UI", Font.PLAIN, 11); }

    private LocalDate parseDate(String text, LocalDate fallback) {
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (Exception ex) {
            return fallback;
        }
    }

    private int countOn(List<Appointment> appointments, LocalDate date, String status) {
        return (int) appointments.stream()
                .filter(a -> a.getDate().equals(date) && a.getStatus().equalsIgnoreCase(status))
                .count();
    }

    private String percent(int count, int total) {
        if (total == 0) return "0%";
        return String.format(Locale.ENGLISH, "%.1f%%", count * 100.0 / total);
    }

    private String topDepartment(ReportData data) {
        return data.departmentCounts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Cardiology");
    }

    private String indianMoney(int value) {
        String s = String.valueOf(value);
        if (s.length() <= 3) return s;
        String last = s.substring(s.length() - 3);
        String rest = s.substring(0, s.length() - 3);
        StringBuilder out = new StringBuilder();
        while (rest.length() > 2) {
            out.insert(0, "," + rest.substring(rest.length() - 2));
            rest = rest.substring(0, rest.length() - 2);
        }
        return rest + out + "," + last;
    }

    private Map<String, Color> departmentColors() {
        Map<String, Color> colors = new LinkedHashMap<>();
        colors.put("Cardiology", new Color(0x4A, 0x90, 0xE2));
        colors.put("Neurology", new Color(0x28, 0xA7, 0x45));
        colors.put("Orthopedics", new Color(0xFF, 0x9F, 0x1C));
        colors.put("Pediatrics", PURPLE);
        colors.put("General Medicine", new Color(0x00, 0xA8, 0xA8));
        return colors;
    }

    private Map<String, Color> statusColors() {
        Map<String, Color> colors = new LinkedHashMap<>();
        colors.put("Completed", GREEN);
        colors.put("Scheduled", new Color(0x1E, 0x88, 0xE5));
        colors.put("Cancelled", RED);
        colors.put("No Show", PURPLE);
        return colors;
    }

    private void sampleDoctorRows(DefaultTableModel model) {
        model.addRow(new Object[]{"Dr. Smith", "Cardiology", 28});
        model.addRow(new Object[]{"Dr. Brown", "Neurology", 22});
        model.addRow(new Object[]{"Dr. Wilson", "Orthopedics", 20});
        model.addRow(new Object[]{"Dr. Anderson", "Pediatrics", 18});
        model.addRow(new Object[]{"Dr. Taylor", "Cardiology", 15});
    }

    private static class ReportContent extends JPanel implements Scrollable {
        @Override public Dimension getPreferredScrollableViewportSize() {
            return new Dimension(900, 580);
        }

        @Override public int getScrollableUnitIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return 22;
        }

        @Override public int getScrollableBlockIncrement(java.awt.Rectangle visibleRect, int orientation, int direction) {
            return Math.max(80, visibleRect.height - 80);
        }

        @Override public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private static class ReportData {
        private final List<Appointment> appointments;
        private final List<Doctor> doctors;
        private final int total;
        private final int totalPatients;
        private final int totalDoctors;
        private final int revenue;
        private final Map<String, Integer> statusCounts;
        private final Map<String, Integer> departmentCounts;

        ReportData(List<Appointment> appointments, List<Doctor> doctors, int totalPatients, int totalDoctors) {
            this.appointments = appointments;
            this.doctors = doctors;
            this.totalPatients = totalPatients;
            this.totalDoctors = totalDoctors;
            this.total = appointments.size();
            this.revenue = Math.max(appointments.stream()
                    .filter(a -> a.getStatus().equalsIgnoreCase("Completed"))
                    .mapToInt(a -> 1950)
                    .sum(), total * 1250);
            this.statusCounts = new LinkedHashMap<>();
            for (String status : List.of("Completed", "Scheduled", "Cancelled", "No Show")) {
                statusCounts.put(status, (int) appointments.stream().filter(a -> a.getStatus().equalsIgnoreCase(status)).count());
            }
            this.departmentCounts = new LinkedHashMap<>();
            for (String dept : List.of("Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General Medicine")) {
                departmentCounts.put(dept, (int) appointments.stream().filter(a -> a.getDepartment().equalsIgnoreCase(dept)).count());
            }
        }

        int statusCount(String status) {
            return statusCounts.getOrDefault(status, 0);
        }

        List<DoctorSummary> topDoctors() {
            Map<String, Long> counts = appointments.stream()
                    .collect(Collectors.groupingBy(Appointment::getDoctorName, LinkedHashMap::new, Collectors.counting()));
            return counts.entrySet().stream()
                    .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                    .limit(10)
                    .map(entry -> {
                        String department = appointments.stream()
                                .filter(a -> a.getDoctorName().equals(entry.getKey()))
                                .map(Appointment::getDepartment)
                                .findFirst()
                                .orElse("General Medicine");
                        return new DoctorSummary(entry.getKey(), department, entry.getValue().intValue());
                    })
                    .toList();
        }
    }

    private static class DoctorSummary {
        private final String name;
        private final String department;
        private final int count;

        DoctorSummary(String name, String department, int count) {
            this.name = name;
            this.department = department;
            this.count = count;
        }
    }

    private static class AnalyticsTableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            c.setForeground(UITheme.TEXT);
            c.setBackground(selected ? BLUE : TABLE_BG);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return c;
        }
    }

    private static class ActivityTable extends JTable {
        private int hoverRow = -1;

        ActivityTable(DefaultTableModel model) {
            super(model);
            addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                    int row = rowAtPoint(e.getPoint());
                    if (row != hoverRow) {
                        hoverRow = row;
                        repaint();
                    }
                }
            });
            addMouseListener(new java.awt.event.MouseAdapter() {
                @Override public void mouseExited(java.awt.event.MouseEvent e) {
                    hoverRow = -1;
                    repaint();
                }
            });
        }

        boolean isHoverRow(int row) {
            return row == hoverRow;
        }

        @Override public String getToolTipText(java.awt.event.MouseEvent event) {
            int row = rowAtPoint(event.getPoint());
            int col = columnAtPoint(event.getPoint());
            if (row < 0 || col < 0) return null;
            Object value = getValueAt(row, col);
            return value == null ? null : value.toString();
        }
    }

    private static class ActivityRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setForeground(UITheme.TEXT);
            setBackground(activityRowColor(table, row, selected));
            setBorder(new EmptyBorder(0, 9, 0, 9));
            setVerticalAlignment(SwingConstants.CENTER);
            return this;
        }
    }

    private static class FilterRenderer extends JLabel implements ListCellRenderer<String> {
        @Override
        public Component getListCellRendererComponent(javax.swing.JList<? extends String> list, String value, int index, boolean selected, boolean focused) {
            setText("  " + value);
            setIcon(AppIcons.createIcon("CIRCLE", 8, typeColor(value)));
            setIconTextGap(8);
            setOpaque(true);
            setForeground(UITheme.TEXT);
            setBackground(selected ? BLUE : UITheme.FIELD);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }
    }

    private static class ActionRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            String text = value == null ? "" : value.toString();
            setText(text);
            setIcon(activityIcon(text));
            setIconTextGap(8);
            setForeground(UITheme.TEXT);
            setBackground(activityRowColor(table, row, selected));
            setBorder(new EmptyBorder(0, 9, 0, 9));
            return this;
        }

        private Icon activityIcon(String action) {
            Color color = action.contains("PDF") ? RED
                    : action.contains("CSV") ? GREEN
                    : action.contains("Updated") ? ORANGE
                    : action.contains("Deleted") ? new Color(0xB9, 0x1C, 0x1C)
                    : action.contains("Login") ? new Color(0x06, 0xB6, 0xD4)
                    : action.contains("Backup") ? new Color(0x8B, 0x5C, 0xF6)
                    : BLUE;
            return AppIcons.createIcon("CIRCLE", 9, color);
        }
    }

    private static class TypeBadgeRenderer extends DefaultTableCellRenderer {
        private String type = "";

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            this.type = value == null ? "" : value.toString();
            setText("");
            setHorizontalAlignment(SwingConstants.CENTER);
            setForeground(UITheme.TEXT);
            setBackground(activityRowColor(table, row, selected));
            setBorder(new EmptyBorder(0, 6, 0, 6));
            setOpaque(false);
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            String text = displayType(type);
            FontMetrics metrics = g2.getFontMetrics(getFont());
            int w = Math.min(getWidth() - 12, Math.max(76, metrics.stringWidth(text) + 22));
            int h = 22;
            int x = (getWidth() - w) / 2;
            int y = (getHeight() - h) / 2;
            g2.setColor(typeColor(type));
            g2.fillRoundRect(x, y, w, h, 14, 14);
            g2.setColor(UITheme.TEXT);
            int textX = x + (w - metrics.stringWidth(text)) / 2;
            int textY = y + ((h - metrics.getHeight()) / 2) + metrics.getAscent();
            g2.drawString(text, textX, textY);
            g2.dispose();
        }
    }

    private static String displayType(String type) {
        return type;
    }

    private static Color activityRowColor(JTable table, int row, boolean selected) {
        if (selected) return new Color(0x2F, 0x6F, 0xD6);
        if (table instanceof ActivityTable activityTable && activityTable.isHoverRow(row)) return new Color(0x0F, 0x33, 0x56);
        return row % 2 == 0 ? TABLE_BG : new Color(0x08, 0x24, 0x3E);
    }

    private static Color typeColor(String type) {
        return switch (type) {
            case "PDF Export" -> RED;
            case "CSV Export" -> GREEN;
            case "Generate" -> BLUE;
            case "Delete" -> new Color(0xB9, 0x1C, 0x1C);
            case "Update" -> ORANGE;
            case "Login" -> new Color(0x06, 0xB6, 0xD4);
            case "Backup" -> new Color(0x8B, 0x5C, 0xF6);
            default -> new Color(0x6B, 0x72, 0x80);
        };
    }

    private static class ProgressRenderer extends DefaultTableCellRenderer {
        private final int max;
        private int value;

        ProgressRenderer(int max) {
            this.max = Math.max(1, max);
            setHorizontalAlignment(SwingConstants.LEFT);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            this.value = value instanceof Number n ? n.intValue() : 0;
            setText(String.valueOf(this.value));
            setForeground(UITheme.TEXT);
            setBackground(selected ? BLUE : TABLE_BG);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return this;
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = Math.max(18, (getWidth() - 56) * value / max);
            int y = getHeight() / 2 - 4;
            g2.setColor(new Color(0x1E, 0x88, 0xE5));
            g2.fillRoundRect(getWidth() - w - 8, y, w, 8, 8, 8);
            g2.dispose();
        }
    }

}
