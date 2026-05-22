package gui.pages;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import gui.dialogs.AddDoctorDialog;
import model.Doctor;
import model.TimeSlot;
import net.miginfocom.swing.MigLayout;
import service.DoctorScheduleService;
import service.DoctorService;
import utils.UITheme;

import javax.swing.Icon;
import javax.swing.JDialog;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class DoctorPanel extends JPanel {
    private static final Color PANEL = new Color(0x15, 0x3A, 0x5B);
    private static final Color TABLE_BG = new Color(0x07, 0x1D, 0x33);
    private static final Color HEADER_BG = new Color(0x09, 0x2B, 0x4A);
    private static final Color GREEN = new Color(0x06, 0x4E, 0x3B);
    private static final Color RED = new Color(0x5B, 0x1F, 0x2A);
    private static final Color ORANGE = new Color(0x7A, 0x4A, 0x00);
    private static final Color GRAY = new Color(0x4B, 0x55, 0x63);
    private static final Color PURPLE = new Color(0x5B, 0x21, 0x8A);
    private static final DateTimeFormatter INPUT_DATE = DateTimeFormatter.ofPattern("d MMMM yyyy");
    private static final DateTimeFormatter OUTPUT_SLOT = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter NEXT_SLOT = DateTimeFormatter.ofPattern("d MMMM yyyy, hh:mm a");

    private final DoctorService service;
    private final DoctorScheduleService scheduleService;
    private final DefaultTableModel doctorModel;
    private final DefaultTableModel scheduleModel;
    private final JTable doctorTable;
    private final JTable scheduleTable;
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"Sort By", "Specialization", "Specialization + Name", "Name", "Experience", "Status"});
    private final JTextField dateField = new JTextField("21 May 2026");

    private final JLabel idValue = value("-");
    private final JLabel nameValue = value("-");
    private final JLabel specializationValue = value("-");
    private final JLabel departmentValue = value("-");
    private final JLabel qualificationValue = value("-");
    private final JLabel experienceValue = value("-");
    private final JLabel phoneValue = value("-");
    private final JLabel emailValue = value("-");
    private final JLabel feeValue = value("-");
    private final StatusBadge activeStatusValue = new StatusBadge("-");
    private final StatusBadge todayStatusValue = new StatusBadge("-");
    private final JLabel workingDaysValue = value("-");
    private final JLabel workingHoursValue = value("-");
    private final JLabel breakTimeValue = value("-");
    private final JLabel slotDurationValue = value("-");
    private final JLabel licenseValue = value("-");
    private final JLabel registrationValue = value("-");
    private final JLabel joiningDateValue = value("-");
    private final JLabel nextSlotValue = value("-");

    public DoctorPanel(DoctorService service) {
        this(service, null);
    }

    public DoctorPanel(DoctorService service, DoctorScheduleService scheduleService) {
        this.service = service;
        this.scheduleService = scheduleService;
        setOpaque(false);
        setBorder(new EmptyBorder(0, 14, 14, 14));
        setLayout(new MigLayout("insets 0, gap 10, fill", "[grow]", "[50!][210!][300!][38!]"));

        doctorModel = new DefaultTableModel(new Object[]{"ID", "Name", "Specialization", "Experience", "Phone", "Email", "Today Status", "Next Available Slot"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        doctorTable = new JTable(doctorModel);
        styleDoctorTable();
        doctorTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetailsFromSelection();
        });

        scheduleModel = new DefaultTableModel(new Object[]{"Time Slot", "", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        scheduleTable = new JTable(scheduleModel);
        styleScheduleTable();

        add(toolbar(), "grow, wrap");
        add(tableCard(), "grow, wrap");
        add(bottomRow(), "grow, wrap");
        add(footer(), "grow");

        loadDoctorRows();
        loadReferenceSchedule();
        if (doctorTable.getRowCount() > 1) doctorTable.setRowSelectionInterval(1, 1);
    }

    private JPanel toolbar() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new MigLayout("insets 7 8 7 8, gap 6", "[][][][][145!][][]push[210!][]", "[30!]"));
        HMSButton add = button("Add Doctor", AppIcons.plus());
        HMSButton edit = button("Edit", AppIcons.edit());
        HMSButton delete = button("Delete", AppIcons.delete());
        HMSButton refresh = button("Refresh", AppIcons.refresh());
        HMSButton manage = button("Manage Schedule", AppIcons.calendar());
        add.addActionListener(e -> openDoctorDialog(null));
        edit.addActionListener(e -> selectedDoctor().ifPresentOrElse(this::openDoctorDialog,
                () -> JOptionPane.showMessageDialog(this, "Please select a doctor to edit.")));
        delete.addActionListener(e -> deleteSelectedDoctor());
        refresh.addActionListener(e -> updateDoctorTable());
        sortBy.addActionListener(e -> sortDoctors());
        manage.addActionListener(e -> selectedDoctor().ifPresent(doctor -> openScheduleDialog(doctor, selectedDate())));
        panel.add(add, "h 30!");
        panel.add(edit, "h 30!");
        panel.add(delete, "h 30!");
        panel.add(refresh, "h 30!");
        styleSortCombo(sortBy);
        panel.add(sortBy, "w 145!, h 30!");
        panel.add(manage, "h 30!");
        searchField.putClientProperty("JTextField.placeholderText", "Search doctor...");
        searchField.setFont(font11());
        HMSButton search = button("", AppIcons.search());
        search.addActionListener(e -> refreshDoctorRows(searchField.getText().isBlank() ? service.getAllDoctors() : service.searchByText(searchField.getText())));
        panel.add(searchField, "growx, h 30!");
        panel.add(search, "w 36!, h 30!");
        return panel;
    }

    private void styleSortCombo(JComboBox<String> combo) {
        combo.setFont(font11());
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(UITheme.NAVY_3);
    }

    private void sortDoctors() {
        String selected = String.valueOf(sortBy.getSelectedItem());
        List<Doctor> doctors = service.getAllDoctors();
        switch (selected) {
            case "Specialization" -> refreshDoctorRows(service.sortBySpecialization());
            case "Specialization + Name" -> refreshDoctorRows(service.sortDoctorsBySpecializationThenName());
            case "Name" -> {
                doctors.sort(java.util.Comparator.comparing(Doctor::getName, String.CASE_INSENSITIVE_ORDER));
                refreshDoctorRows(doctors);
            }
            case "Experience" -> {
                doctors.sort(java.util.Comparator.comparingInt(Doctor::getExperience));
                refreshDoctorRows(doctors);
            }
            case "Status" -> {
                doctors.sort(java.util.Comparator.comparing(Doctor::getStatus, String.CASE_INSENSITIVE_ORDER));
                refreshDoctorRows(doctors);
            }
            default -> refreshDoctorRows(doctors);
        }
        if (doctorTable.getRowCount() > 0) doctorTable.setRowSelectionInterval(0, 0);
    }

    private HMSButton button(String text, Icon icon) {
        HMSButton button = new HMSButton(text, icon);
        button.setFont(font11());
        button.setIconTextGap(7);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(UITheme.NAVY_3);
        return button;
    }

    private JPanel tableCard() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(7, 8, 7, 8));
        JScrollPane scroll = new JScrollPane(doctorTable);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(TABLE_BG);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel bottomRow() {
        JPanel row = new JPanel(new MigLayout("insets 0, gap 14, fill", "[58%, grow][42%, grow]", "[300!]"));
        row.setOpaque(false);
        row.add(detailsPanel(), "grow");
        row.add(schedulePanel(), "grow");
        return row;
    }

    private JPanel detailsPanel() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel title = new JLabel("Doctor Details");
        title.setForeground(UITheme.TEXT);
        title.setFont(bold13());

        JPanel grid = new JPanel(new MigLayout("insets 0, gapx 18, fill", "[110!][44%, grow][44%, grow]", "[grow]"));
        grid.setOpaque(false);

        JPanel avatarPanel = new JPanel(new BorderLayout());
        avatarPanel.setOpaque(false);
        avatarPanel.add(new DoctorAvatar(), BorderLayout.NORTH);

        JPanel left = new JPanel(new MigLayout("insets 0, gapy 8, fillx", "[112!][grow]", "[][][][][][][][]"));
        left.setOpaque(false);
        addDetail(left, "ID:", idValue);
        addDetail(left, "Name:", nameValue);
        addDetail(left, "Specialization:", specializationValue);
        addDetail(left, "Department:", departmentValue);
        addDetail(left, "Qualification:", qualificationValue);
        addDetail(left, "Experience:", experienceValue);
        addDetail(left, "Phone:", phoneValue);
        addDetail(left, "Email:", emailValue);
        addDetail(left, "Consultation Fee:", feeValue);
        addDetail(left, "Status:", activeStatusValue);

        JPanel right = new JPanel(new MigLayout("insets 0, gapy 8, fillx", "[136!][grow]", "[][][][][][][][]"));
        right.setOpaque(false);
        addDetail(right, "Today Status:", todayStatusValue);
        addDetail(right, "Working Days:", workingDaysValue);
        addDetail(right, "Working Hours:", workingHoursValue);
        addDetail(right, "Break Time:", breakTimeValue);
        addDetail(right, "Slot Duration:", slotDurationValue);
        addDetail(right, "License Number:", licenseValue);
        addDetail(right, "Registration Number:", registrationValue);
        addDetail(right, "Joining Date:", joiningDateValue);
        addDetail(right, "Next Available Slot:", nextSlotValue);

        grid.add(avatarPanel, "grow");
        grid.add(left, "grow");
        grid.add(right, "grow");

        panel.add(title, BorderLayout.NORTH);
        panel.add(grid, BorderLayout.CENTER);
        return panel;
    }

    private JPanel schedulePanel() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Doctor Schedule");
        title.setForeground(UITheme.TEXT);
        title.setFont(bold13());

        JPanel controls = new JPanel(new MigLayout("insets 0, gap 10", "[75!][grow][120!]", "[34!]"));
        controls.setOpaque(false);
        controls.add(label("Select Date:"));
        controls.add(dateSelector(), "growx, h 34!");
        HMSButton viewSchedule = button("View Schedule", AppIcons.calendar());
        viewSchedule.setBackground(UITheme.ACCENT_DARK);
        viewSchedule.setForeground(UITheme.TEXT);
        viewSchedule.addActionListener(e -> selectedDoctor().ifPresent(doctor -> openScheduleDialog(doctor, selectedDate())));
        controls.add(viewSchedule, "w 120!, h 34!");

        JPanel top = new JPanel(new BorderLayout(0, 10));
        top.setOpaque(false);
        top.add(title, BorderLayout.NORTH);
        top.add(controls, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(scheduleTable);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(TABLE_BG);

        panel.add(top, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(legend(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel dateSelector() {
        RoundedPanel selector = new RoundedPanel(UITheme.NAVY_3, 6);
        selector.setLayout(new BorderLayout(4, 0));
        selector.setBorder(new EmptyBorder(0, 9, 0, 6));
        selector.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        selector.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                openDatePicker();
            }
        });
        dateField.setFont(font11());
        dateField.setForeground(UITheme.TEXT);
        dateField.setBackground(UITheme.NAVY_3);
        dateField.setBorder(null);
        dateField.setEditable(false);
        dateField.setFocusable(false);
        dateField.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        dateField.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                openDatePicker();
            }
        });
        JButton calendar = new JButton(AppIcons.calendar());
        calendar.setBorderPainted(false);
        calendar.setContentAreaFilled(false);
        calendar.setFocusPainted(false);
        calendar.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        calendar.addActionListener(e -> openDatePicker());
        selector.add(dateField, BorderLayout.CENTER);
        selector.add(calendar, BorderLayout.EAST);
        return selector;
    }

    private JPanel legend() {
        JPanel panel = new JPanel(new MigLayout("insets 0, gap 16", "[][][][][]", "[18!]"));
        panel.setOpaque(false);
        panel.add(new LegendItem("Available", GREEN));
        panel.add(new LegendItem("Booked", RED));
        panel.add(new LegendItem("Break", ORANGE));
        panel.add(new LegendItem("Off Duty", GRAY));
        panel.add(new LegendItem("On Leave", PURPLE));
        return panel;
    }

    private JPanel footer() {
        RoundedPanel panel = new RoundedPanel(PANEL, 8);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(0, 12, 0, 12));
        JLabel text = new JLabel("Select a doctor to view detailed information and schedule.");
        text.setIcon(AppIcons.createIcon("CIRCLE", 12, UITheme.MUTED));
        text.setIconTextGap(8);
        text.setForeground(UITheme.TEXT);
        text.setFont(font11());
        panel.add(text, BorderLayout.CENTER);
        return panel;
    }

    private void addDetail(JPanel panel, String name, JLabel value) {
        panel.add(label(name));
        panel.add(value, "growx, wrap");
    }

    private JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(font11());
        return label;
    }

    private static JLabel value(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(font11());
        return label;
    }

    private void styleDoctorTable() {
        doctorTable.setRowHeight(34);
        doctorTable.setFont(font13());
        doctorTable.setBackground(TABLE_BG);
        doctorTable.setForeground(UITheme.TEXT);
        doctorTable.setGridColor(UITheme.BORDER);
        doctorTable.setShowVerticalLines(true);
        doctorTable.setShowHorizontalLines(true);
        doctorTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        doctorTable.setSelectionBackground(UITheme.ACCENT_DARK);
        doctorTable.setSelectionForeground(UITheme.TEXT);
        doctorTable.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        doctorTable.setDefaultRenderer(Object.class, new TableRenderer());
        doctorTable.getColumnModel().getColumn(6).setCellRenderer(new StatusBadgeRenderer());
        int[] widths = {70, 120, 140, 80, 120, 170, 110, 180};
        for (int i = 0; i < widths.length; i++) {
            doctorTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        JTableHeader header = doctorTable.getTableHeader();
        header.setPreferredSize(new Dimension(0, 34));
        header.setBackground(HEADER_BG);
        header.setForeground(UITheme.TEXT);
        header.setFont(font13());
    }

    private void styleScheduleTable() {
        scheduleTable.setRowHeight(24);
        scheduleTable.setFont(font13());
        scheduleTable.setBackground(TABLE_BG);
        scheduleTable.setForeground(UITheme.TEXT);
        scheduleTable.setShowHorizontalLines(true);
        scheduleTable.setShowVerticalLines(false);
        scheduleTable.setGridColor(UITheme.BORDER);
        scheduleTable.setTableHeader(null);
        scheduleTable.setDefaultRenderer(Object.class, new ScheduleRenderer());
        scheduleTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        scheduleTable.getColumnModel().getColumn(1).setPreferredWidth(22);
        scheduleTable.getColumnModel().getColumn(2).setPreferredWidth(110);
    }

    private void loadDoctorRows() {
        refreshDoctorRows(service.getAllDoctors().stream().limit(6).toList());
    }

    private void refreshDoctorRows(List<Doctor> doctors) {
        doctorModel.setRowCount(0);
        for (Doctor doctor : doctors.stream().limit(6).toList()) {
            LocalDateTime next = scheduleService == null ? null : scheduleService.getNextAvailableSlot(doctor.getId());
            doctorModel.addRow(new Object[]{
                    doctor.getId(),
                    doctor.getName(),
                    doctor.getSpecialization(),
                    String.valueOf(doctor.getExperience()),
                    doctor.getPhone(),
                    doctor.getEmail(),
                    todayStatus(doctor.getId()),
                    next == null ? "No slot" : next.format(NEXT_SLOT)
            });
        }
    }

    private void loadReferenceSchedule() {
        scheduleModel.setRowCount(0);
        selectedDoctor().ifPresent(doctor -> loadScheduleFor(doctor, selectedDate()));
    }

    private void addSlot(String time, String status) {
        scheduleModel.addRow(new Object[]{time, "", status});
    }

    private void updateDetailsFromSelection() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) return;
        selectedDoctor().ifPresent(this::updateDoctorDetails);
        selectedDoctor().ifPresent(doctor -> loadScheduleFor(doctor, selectedDate()));
    }

    private java.util.Optional<Doctor> selectedDoctor() {
        int row = doctorTable.getSelectedRow();
        if (row < 0) return java.util.Optional.empty();
        String doctorId = (String) doctorModel.getValueAt(row, 0);
        return service.searchById(doctorId);
    }

    private LocalDate selectedDate() {
        String value = dateField.getText().trim();
        try {
            return LocalDate.parse(value, INPUT_DATE);
        } catch (DateTimeParseException ex) {
            try {
                return LocalDate.parse(value);
            } catch (DateTimeParseException ignored) {
                return LocalDate.now();
            }
        }
    }

    private void openDatePicker() {
        CustomDatePicker.show(dateField, null, null, INPUT_DATE, date -> {
            selectedDoctor().ifPresent(doctor -> loadScheduleFor(doctor, date));
            updateDoctorTable();
        });
    }

    public void updateDoctorDetails(Doctor doctor) {
        idValue.setText(doctor.getId());
        nameValue.setText(doctor.getName());
        specializationValue.setText(doctor.getSpecialization());
        departmentValue.setText(blankFallback(doctor.getDepartment(), doctor.getSpecialization()));
        qualificationValue.setText(blankFallback(doctor.getQualification(), "MBBS"));
        experienceValue.setText(doctor.getExperience() + " Years");
        phoneValue.setText(doctor.getPhone());
        emailValue.setText(doctor.getEmail());
        feeValue.setText(doctor.getConsultationFee() <= 0 ? "-" : "A$ " + String.format("%.2f", doctor.getConsultationFee()));
        activeStatusValue.setText(blankFallback(doctor.getStatus(), "Active"));
        activeStatusValue.setFill(statusColor(activeStatusValue.getText()));
        String status = todayStatus(doctor.getId());
        todayStatusValue.setForeground(UITheme.TEXT);
        todayStatusValue.setFont(font11());
        todayStatusValue.setBackground(PANEL);
        todayStatusValue.setText(status);
        todayStatusValue.setFill(statusColor(status));
        workingDaysValue.setText(formatWorkingDays(doctor.getWorkingDays()));
        workingHoursValue.setText(doctor.getStartTime().format(OUTPUT_SLOT) + " - " + doctor.getEndTime().format(OUTPUT_SLOT));
        breakTimeValue.setText(doctor.getBreakStart().format(OUTPUT_SLOT) + " - " + doctor.getBreakEnd().format(OUTPUT_SLOT));
        slotDurationValue.setText(doctor.getSlotDuration() + " Minutes");
        licenseValue.setText(blankFallback(doctor.getLicenseNumber(), "-"));
        registrationValue.setText(blankFallback(doctor.getRegistrationNumber(), "-"));
        joiningDateValue.setText(blankFallback(doctor.getJoiningDate(), "-"));
        LocalDateTime next = scheduleService == null ? null : scheduleService.getNextAvailableSlot(doctor.getId());
        nextSlotValue.setText(next == null ? "No slot" : next.format(NEXT_SLOT));
    }

    private String blankFallback(String value, String fallback) {
        return value == null || value.isBlank() ? fallback : value;
    }

    private String formatWorkingDays(String days) {
        return java.util.Arrays.stream(days.split(";"))
                .map(String::trim)
                .filter(day -> !day.isEmpty())
                .map(day -> switch (day.toUpperCase()) {
                    case "MONDAY" -> "Mon";
                    case "TUESDAY" -> "Tue";
                    case "WEDNESDAY" -> "Wed";
                    case "THURSDAY" -> "Thu";
                    case "FRIDAY" -> "Fri";
                    case "SATURDAY" -> "Sat";
                    case "SUNDAY" -> "Sun";
                    default -> day;
                })
                .collect(java.util.stream.Collectors.joining(", "));
    }

    public void updateDoctorTable() {
        loadDoctorRows();
        if (doctorTable.getRowCount() > 0) {
            doctorTable.setRowSelectionInterval(Math.min(1, doctorTable.getRowCount() - 1), Math.min(1, doctorTable.getRowCount() - 1));
        }
    }

    private void openDoctorDialog(Doctor doctor) {
        new AddDoctorDialog(javax.swing.SwingUtilities.getWindowAncestor(this), service, doctor, () -> {
            service.load();
            updateDoctorTable();
        }).setVisible(true);
    }

    private void deleteSelectedDoctor() {
        selectedDoctor().ifPresentOrElse(doctor -> {
            String message = "Are you sure you want to delete this doctor?";
            if (scheduleService != null && scheduleService.hasAppointmentsForDoctor(doctor.getId())) {
                message += "\n\nThis doctor has appointments linked. They will also be deleted to prevent orphan records.";
            }
            int result = JOptionPane.showOptionDialog(this, message, "Delete Doctor",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                    new Object[]{"Yes Delete", "Cancel"}, "Cancel");
            if (result == JOptionPane.YES_OPTION) {
                int linked = scheduleService == null ? 0 : scheduleService.deleteAppointmentsForDoctor(doctor.getId());
                if (!service.deleteDoctorById(doctor.getId())) return;
                updateDoctorTable();
                JOptionPane.showMessageDialog(this,
                        linked > 0 ? "Doctor deleted successfully. " + linked + " linked appointment(s) were removed."
                                : "Doctor deleted successfully.");
            }
        }, () -> JOptionPane.showMessageDialog(this, "Please select a doctor to delete."));
    }

    private String todayStatus(String doctorId) {
        if (scheduleService == null) return "Available";
        Doctor doctor = service.getDoctorById(doctorId);
        if (doctor != null) {
            if ("Inactive".equalsIgnoreCase(doctor.getStatus())) return "Off Duty";
            if ("On Leave".equalsIgnoreCase(doctor.getStatus())) return "On Leave";
        }
        List<TimeSlot> slots = scheduleService.generateDoctorSchedule(doctorId, selectedDate());
        if (slots.stream().allMatch(slot -> "Off Duty".equals(slot.getStatus()))) return "Off Duty";
        if (slots.stream().allMatch(slot -> "On Leave".equals(slot.getStatus()))) return "On Leave";
        if (slots.stream().anyMatch(slot -> "Booked".equals(slot.getStatus()))) return "Busy";
        if (slots.stream().anyMatch(slot -> "Break".equals(slot.getStatus())) && !slots.stream().anyMatch(slot -> "Available".equals(slot.getStatus()))) return "Break";
        return "Available";
    }

    private void loadScheduleFor(Doctor doctor, LocalDate date) {
        scheduleModel.setRowCount(0);
        if (scheduleService == null) return;
        for (TimeSlot slot : scheduleService.generateDoctorSchedule(doctor.getId(), date)) {
            addSlot(slot.getStart().format(OUTPUT_SLOT) + " - " + slot.getEnd().format(OUTPUT_SLOT), slot.getStatus());
        }
    }

    public void openScheduleDialog(Doctor doctor, LocalDate date) {
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), "Doctor Schedule", java.awt.Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(460, 560);
        dialog.setLocationRelativeTo(this);

        JPanel root = new JPanel(new BorderLayout(0, 10));
        root.setBackground(UITheme.NAVY);
        root.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel header = new JLabel("<html><b>" + doctor.getName() + "</b> - " + doctor.getSpecialization() + "<br>" + date.format(INPUT_DATE) + "</html>");
        header.setForeground(UITheme.TEXT);
        header.setFont(font11());

        DefaultTableModel dialogModel = new DefaultTableModel(new Object[]{"Time Slot", "", "Status"}, 0);
        JTable dialogTable = new JTable(dialogModel);
        dialogTable.setRowHeight(24);
        dialogTable.setTableHeader(null);
        dialogTable.setDefaultRenderer(Object.class, new ScheduleRenderer());
        dialogTable.getColumnModel().getColumn(0).setPreferredWidth(230);
        dialogTable.getColumnModel().getColumn(1).setPreferredWidth(28);
        dialogTable.getColumnModel().getColumn(2).setPreferredWidth(120);
        for (TimeSlot slot : scheduleService.generateDoctorSchedule(doctor.getId(), date)) {
            dialogModel.addRow(new Object[]{slot.getStart().format(OUTPUT_SLOT) + " - " + slot.getEnd().format(OUTPUT_SLOT), "", slot.getStatus()});
        }

        JScrollPane scroll = new JScrollPane(dialogTable);
        scroll.getViewport().setBackground(TABLE_BG);
        root.add(header, BorderLayout.NORTH);
        root.add(scroll, BorderLayout.CENTER);
        root.add(legend(), BorderLayout.SOUTH);
        dialog.setContentPane(root);
        dialog.setVisible(true);
    }

    private static java.awt.Font font11() {
        return new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 11);
    }

    private static java.awt.Font font13() {
        return new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 13);
    }

    private static java.awt.Font bold11() {
        return new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 11);
    }

    private static java.awt.Font bold13() {
        return new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 13);
    }

    private static Color statusColor(String status) {
        return switch (status) {
            case "Available" -> new Color(0x28, 0xA7, 0x45);
            case "Busy", "Booked" -> new Color(0xDC, 0x35, 0x45);
            case "Break" -> new Color(0xF5, 0x9E, 0x0B);
            case "On Leave" -> new Color(0x8B, 0x5C, 0xF6);
            default -> new Color(0x6B, 0x72, 0x80);
        };
    }

    private static Color rowColor(String status) {
        return switch (status) {
            case "Available" -> GREEN;
            case "Booked" -> RED;
            case "Break" -> ORANGE;
            case "On Leave" -> PURPLE;
            default -> GRAY;
        };
    }

    private static class TableRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            c.setForeground(UITheme.TEXT);
            c.setBackground(selected ? UITheme.ACCENT_DARK : TABLE_BG);
            setHorizontalAlignment(column == 0 || column == 3 ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return c;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            StatusBadge badge = new StatusBadge(value == null ? "" : value.toString());
            badge.setFont(font11());
            badge.setForeground(UITheme.TEXT);
            badge.setBackground(selected ? UITheme.ACCENT_DARK : TABLE_BG);
            badge.setFill(statusColor(badge.getText()));
            return badge;
        }
    }

    private static class StatusBadge extends JLabel {
        private Color fill = GRAY;

        StatusBadge(String text) {
            super(text, SwingConstants.CENTER);
            setOpaque(false);
        }

        void setFill(Color fill) {
            this.fill = fill;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int w = Math.min(getWidth() - 10, Math.max(70, getText().length() * 8 + 16));
            int h = Math.min(24, Math.max(20, getHeight() - 2));
            int x = (getWidth() - w) / 2;
            int y = (getHeight() - h) / 2;
            g2.setColor(fill);
            g2.fillRoundRect(x, y, w, h, 6, 6);
            g2.dispose();
            super.paintComponent(g);
        }
    }


    private static class ScheduleRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            String status = (String) table.getModel().getValueAt(row, 2);
            c.setBackground(rowColor(status));
            c.setForeground(UITheme.TEXT);
            setBorder(new EmptyBorder(0, 6, 0, 6));
            if (column == 1) {
                setText("");
                setIcon(new DotIcon(statusColor(status), 7));
                setHorizontalAlignment(SwingConstants.CENTER);
            } else {
                setIcon(null);
                setHorizontalAlignment(SwingConstants.LEFT);
            }
            return c;
        }
    }

    private static class LegendItem extends JPanel {
        LegendItem(String text, Color color) {
            setOpaque(false);
            setLayout(new BorderLayout(5, 0));
            add(new JLabel(new DotIcon(color, 7)), BorderLayout.WEST);
            JLabel label = new JLabel(text);
            label.setForeground(UITheme.TEXT);
            label.setFont(font11());
            add(label, BorderLayout.CENTER);
        }
    }

    private static class DotIcon implements Icon {
        private final Color color;
        private final int size;

        DotIcon(Color color, int size) {
            this.color = color;
            this.size = size;
        }

        @Override public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }

        @Override public int getIconWidth() { return size; }
        @Override public int getIconHeight() { return size; }
    }

    private static class DoctorAvatar extends JPanel {
        DoctorAvatar() {
            setOpaque(false);
            setPreferredSize(new Dimension(100, 110));
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int size = Math.min(getWidth() - 8, 98);
            int x = (getWidth() - size) / 2;
            int y = 8;
            g2.setColor(new Color(0xC8, 0xD7, 0xE8));
            g2.fillOval(x, y, size, size);
            g2.setColor(new Color(0x1D, 0x4E, 0x76));
            g2.fillOval(x + size / 3, y + 18, size / 3, size / 3);
            g2.fillRoundRect(x + size / 4, y + size / 2, size / 2, size / 3, 22, 22);
            g2.setColor(UITheme.TEXT);
            g2.fillRect(x + size / 3, y + size - 20, size / 3, 8);
            g2.dispose();
        }
    }
}
