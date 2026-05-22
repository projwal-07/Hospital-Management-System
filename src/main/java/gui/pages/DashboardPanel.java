package gui.pages;

import gui.components.AppIcons;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import gui.components.StatusCellRenderer;
import gui.dialogs.AddDoctorDialog;
import gui.dialogs.AddPatientDialog;
import gui.dialogs.BookAppointmentDialog;
import gui.dialogs.GenerateReportDialog;
import model.Appointment;
import net.miginfocom.swing.MigLayout;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.NumberAxis;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import service.DataChangeNotifier;
import service.DashboardDataService;
import service.HospitalContext;
import utils.UITheme;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Window;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final HospitalContext context;
    private final DashboardDataService dataService;
    private final PieChartManager pieChartManager = new PieChartManager();

    private JLabel totalPatientsValue;
    private JLabel totalDoctorsValue;
    private JLabel totalAppointmentsValue;
    private JLabel todayAppointmentsValue;
    private ChartPanel barChartPanel;
    private ChartPanel pieChartPanel;
    private DefaultTableModel appointmentsModel;
    private JPanel pieLegendPanel;
    private final Runnable realtimeRefresh = this::refreshFromDataChange;
    private boolean refreshing;

    public DashboardPanel(HospitalContext context) {
        this.context = context;
        dataService = new DashboardDataService(context);
        setOpaque(false);
        setBorder(new EmptyBorder(16, 16, 16, 16));
        setLayout(new MigLayout("insets 0, gap 12", "[grow][grow][200!]", "[85!][220!][210!]"));

        JPanel topCards = new JPanel(new GridLayout(1, 4, 12, 0));
        topCards.setOpaque(false);
        topCards.add(card("Total Patients", "USERS", label -> totalPatientsValue = label));
        topCards.add(card("Total Doctors", "USER_MD", label -> totalDoctorsValue = label));
        topCards.add(card("Appointments", "CALENDAR_ALT", label -> totalAppointmentsValue = label));
        topCards.add(card("Today's Appointments", "CALENDAR_CHECK", label -> todayAppointmentsValue = label));
        add(topCards, "span 3, grow, wrap");

        barChartPanel = chartPanel(createBarChart());
        pieChartPanel = chartPanel(pieChartManager.createDepartmentChart(dataService.departmentDistribution()));
        add(chartCard("Appointment Overview (This Month)", barChartPanel), "grow");
        add(pieChartCard(), "span 2, grow, wrap");
        add(appointmentsTable(), "span 2, grow");
        add(quickActions(), "grow");

        refreshDashboard();
        DataChangeNotifier.addListener(realtimeRefresh);
        new Timer(5000, event -> refreshDashboard()).start();
    }

    private void refreshFromDataChange() {
        SwingUtilities.invokeLater(this::refreshDashboard);
    }

    @Override
    public void removeNotify() {
        DataChangeNotifier.removeListener(realtimeRefresh);
        super.removeNotify();
    }

    private JPanel card(String title, String iconName, java.util.function.Consumer<JLabel> valueConsumer) {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new BorderLayout(12, 0));
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));

        RoundedPanel iconBox = new RoundedPanel(UITheme.ACCENT_DARK, 10);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.setLayout(new BorderLayout());
        JLabel icon = new JLabel(AppIcons.createIcon(iconName, 20, UITheme.TEXT));
        icon.setHorizontalAlignment(SwingConstants.CENTER);
        iconBox.add(icon);

        JLabel value = new JLabel("0");
        value.setForeground(UITheme.TEXT);
        value.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueConsumer.accept(value);

        JLabel label = new JLabel(title);
        label.setForeground(UITheme.MUTED);
        label.setFont(UITheme.FONT_SMALL);

        JPanel text = new JPanel(new BorderLayout(0, 2));
        text.setOpaque(false);
        text.add(label, BorderLayout.NORTH);
        text.add(value, BorderLayout.CENTER);

        panel.add(iconBox, BorderLayout.WEST);
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private JPanel chartCard(String title, ChartPanel chartPanel) {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new BorderLayout(0, 6));
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel label = new JLabel(title);
        label.setForeground(UITheme.TEXT);
        label.setFont(UITheme.FONT_BOLD);
        panel.add(label, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private ChartPanel chartPanel(JFreeChart chart) {
        ChartPanel panel = new ChartPanel(chart);
        panel.setOpaque(false);
        panel.setBackground(UITheme.CARD);
        panel.setPreferredSize(new Dimension(360, 170));
        panel.setMinimumDrawHeight(140);
        panel.setMaximumDrawHeight(220);
        panel.setMouseWheelEnabled(false);
        return panel;
    }

    private JPanel pieChartCard() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new BorderLayout(8, 0));
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));

        JLabel title = new JLabel("Department Wise Patients");
        title.setForeground(UITheme.TEXT);
        title.setFont(UITheme.FONT_BOLD);

        JPanel body = new JPanel(new BorderLayout(8, 0));
        body.setOpaque(false);
        pieChartPanel.setPreferredSize(new Dimension(140, 160));
        body.add(pieChartPanel, BorderLayout.CENTER);

        pieLegendPanel = new JPanel(new MigLayout("insets 0, gapy 8, fillx", "[12!][grow][42!, right]", ""));
        pieLegendPanel.setOpaque(false);
        body.add(pieLegendPanel, BorderLayout.EAST);

        panel.add(title, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JFreeChart createBarChart() {
        DefaultCategoryDataset data = new DefaultCategoryDataset();
        Map<String, Map<String, Integer>> weekly = dataService.appointmentsByWeekAndStatus();
        weekly.forEach((week, statuses) -> statuses.forEach((status, count) -> data.addValue(count, status, week)));
        JFreeChart chart = ChartFactory.createBarChart(null, null, null, data, PlotOrientation.VERTICAL, true, false, false);
        styleBarChart(chart);
        return chart;
    }

    private void styleBarChart(JFreeChart chart) {
        chart.setBackgroundPaint(UITheme.CARD);
        if (chart.getLegend() != null) {
            chart.getLegend().setBackgroundPaint(UITheme.CARD);
            chart.getLegend().setItemPaint(UITheme.TEXT);
        }
        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(UITheme.CARD);
        plot.setOutlineVisible(false);
        plot.setInsets(new org.jfree.chart.ui.RectangleInsets(2, 2, 2, 2));
        plot.setRangeGridlinePaint(new Color(0x2D, 0x4D, 0x6A));

        CategoryAxis domain = plot.getDomainAxis();
        domain.setTickLabelPaint(UITheme.MUTED);
        domain.setLabelPaint(UITheme.MUTED);
        domain.setLowerMargin(0.03);
        domain.setUpperMargin(0.03);
        domain.setCategoryMargin(0.22);

        NumberAxis range = (NumberAxis) plot.getRangeAxis();
        range.setTickLabelPaint(UITheme.MUTED);
        range.setLabelPaint(UITheme.MUTED);
        range.setStandardTickUnits(NumberAxis.createIntegerTickUnits());

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);
        renderer.setMaximumBarWidth(0.06);
        renderer.setSeriesPaint(0, UITheme.GREEN);
        renderer.setSeriesPaint(1, UITheme.ACCENT_DARK);
        renderer.setSeriesPaint(2, UITheme.RED);
    }

    private JPanel appointmentsTable() {
        RoundedPanel panel = tableCard("Recent Appointments");
        appointmentsModel = new DefaultTableModel(new Object[]{"ID", "Patient Name", "Doctor Name", "Date", "Time", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = styledTable(appointmentsModel);
        table.getColumnModel().getColumn(5).setCellRenderer(new StatusCellRenderer());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private RoundedPanel tableCard(String title) {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 12, 10, 12));
        JLabel label = new JLabel(title);
        label.setForeground(UITheme.TEXT);
        label.setFont(UITheme.FONT_BOLD);
        panel.add(label, BorderLayout.NORTH);
        return panel;
    }

    private JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            private int hoverRow = -1;

            {
                addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
                    @Override public void mouseMoved(java.awt.event.MouseEvent e) {
                        hoverRow = rowAtPoint(e.getPoint());
                        repaint();
                    }
                });
                addMouseListener(new java.awt.event.MouseAdapter() {
                    @Override public void mouseExited(java.awt.event.MouseEvent e) {
                        hoverRow = -1;
                        repaint();
                    }
                });
            }

            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component component = super.prepareRenderer(renderer, row, column);
                if (column != getColumnCount() - 1 || !(renderer instanceof StatusCellRenderer)) {
                    component.setForeground(UITheme.TEXT);
                    component.setBackground(row == hoverRow ? UITheme.NAVY_3 : UITheme.NAVY);
                }
                return component;
            }
        };
        table.setRowHeight(32);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(UITheme.BORDER);
        table.setBackground(UITheme.NAVY);
        table.setForeground(UITheme.TEXT);
        table.setSelectionBackground(UITheme.ACCENT_DARK);
        table.setSelectionForeground(UITheme.TEXT);
        table.setFont(UITheme.FONT_SMALL);
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setBackground(UITheme.NAVY_2);
        header.setForeground(UITheme.TEXT);
        header.setFont(UITheme.FONT_BOLD);
        if (model.getColumnCount() == 6) {
            table.getColumnModel().getColumn(0).setPreferredWidth(66);
            table.getColumnModel().getColumn(1).setPreferredWidth(150);
            table.getColumnModel().getColumn(2).setPreferredWidth(130);
            table.getColumnModel().getColumn(3).setPreferredWidth(96);
            table.getColumnModel().getColumn(4).setPreferredWidth(72);
            table.getColumnModel().getColumn(5).setPreferredWidth(102);
        }
        return table;
    }

    private JPanel quickActions() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new MigLayout("insets 12, gap 8, fillx", "[grow]", "[][][][][]push"));
        JLabel title = new JLabel("Quick Actions");
        title.setForeground(UITheme.TEXT);
        title.setFont(UITheme.FONT_BOLD);
        panel.add(title, "wrap");
        panel.add(action("New Appointment", "CALENDAR_PLUS", this::openBookAppointmentDialog), "growx, h 32!, wrap");
        panel.add(action("Add New Patient", "USER_PLUS", this::openAddPatientDialog), "growx, h 32!, wrap");
        panel.add(action("Add New Doctor", "USER_MD_PLUS", this::openAddDoctorDialog), "growx, h 32!, wrap");
        panel.add(action("Generate Report", "FILE_MEDICAL", this::openGenerateReportDialog), "growx, h 32!");
        return panel;
    }

    private HMSButton action(String text, String iconName, Runnable handler) {
        HMSButton button = new HMSButton(text, AppIcons.createIcon(iconName, 15, UITheme.TEXT));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIconTextGap(10);
        button.addActionListener(e -> handler.run());
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(UITheme.ACCENT_DARK);
            }

            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(UITheme.NAVY_3);
            }
        });
        return button;
    }

    private void openAddPatientDialog() {
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new AddPatientDialog(owner, context.patients(), this::refreshDashboard).setVisible(true);
    }

    private void openBookAppointmentDialog() {
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new BookAppointmentDialog(owner, context.patients(), context.doctors(), context.appointments(), context.schedule(), this::refreshDashboard).setVisible(true);
    }

    private void openAddDoctorDialog() {
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new AddDoctorDialog(owner, context.doctors(), this::refreshDashboard).setVisible(true);
    }

    private void openGenerateReportDialog() {
        Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new GenerateReportDialog(owner, this::refreshDashboard, null, null).setVisible(true);
    }

    private void refreshDashboard() {
        if (refreshing) return;
        refreshing = true;
        totalPatientsValue.setText(String.valueOf(dataService.totalPatients()));
        totalDoctorsValue.setText(String.valueOf(dataService.totalDoctors()));
        totalAppointmentsValue.setText(String.valueOf(dataService.totalAppointments()));
        todayAppointmentsValue.setText(String.valueOf(dataService.todayAppointments()));

        barChartPanel.setChart(createBarChart());
        Map<String, Integer> departments = dataService.departmentDistribution();
        pieChartPanel.setChart(pieChartManager.createDepartmentChart(departments));
        refreshPieLegend(departments);

        appointmentsModel.setRowCount(0);
        List<Appointment> appointments = dataService.recentAppointments(5);
        for (Appointment a : appointments) {
            appointmentsModel.addRow(new Object[]{a.getId(), a.getPatientName(), a.getDoctorName(), a.getDate(), a.getTime(), a.getStatus()});
        }
        refreshing = false;
    }

    private void refreshPieLegend(Map<String, Integer> departments) {
        pieLegendPanel.removeAll();
        int total = departments.values().stream().mapToInt(Integer::intValue).sum();
        departments.forEach((department, count) -> {
            JLabel dot = new JLabel("●");
            dot.setForeground(pieChartManager.colorFor(department));
            dot.setFont(new Font("Segoe UI", Font.BOLD, 11));

            JLabel name = new JLabel(department);
            name.setForeground(UITheme.TEXT);
            name.setFont(UITheme.FONT_SMALL);

            int percent = total == 0 ? 0 : Math.round((count * 100f) / total);
            JLabel value = new JLabel(percent + "%");
            value.setForeground(UITheme.TEXT);
            value.setFont(UITheme.FONT_SMALL);
            pieLegendPanel.add(dot);
            pieLegendPanel.add(name, "growx");
            pieLegendPanel.add(value, "wrap");
        });
        pieLegendPanel.revalidate();
        pieLegendPanel.repaint();
    }
}
