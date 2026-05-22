package gui.pages;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import gui.components.StatusCellRenderer;
import gui.dialogs.BookAppointmentDialog;
import model.Appointment;
import model.Doctor;
import model.Patient;
import model.TimeSlot;
import net.miginfocom.swing.MigLayout;
import service.AppointmentService;
import service.DoctorScheduleService;
import service.DoctorService;
import service.PatientService;
import utils.UITheme;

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
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class AppointmentPanel extends JPanel {
    private static final Color TABLE_BG = new Color(0x07, 0x1D, 0x33);
    private static final Color HEADER_BG = new Color(0x09, 0x2B, 0x4A);
    private static final DateTimeFormatter DATE_DISPLAY = DateTimeFormatter.ofPattern("dd-MM-yyyy");
    private static final DateTimeFormatter TIME_DISPLAY = DateTimeFormatter.ofPattern("hh:mm a");

    private final AppointmentService service;
    private final PatientService patientService;
    private final DoctorService doctorService;
    private final DoctorScheduleService scheduleService;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"Sort By", "Date", "Date + ID", "Patient Name", "Doctor Name", "Status"});
    private final JLabel patientValue = valueLabel("-");
    private final JLabel doctorValue = valueLabel("-");
    private final JLabel departmentValue = valueLabel("-");
    private final JLabel dateValue = valueLabel("-");
    private final JLabel timeValue = valueLabel("-");
    private final JLabel statusValue = valueLabel("-");
    private final JLabel phoneValue = valueLabel("-");
    private final JLabel emailValue = valueLabel("-");
    private final JLabel notesValue = valueLabel("-");

    public AppointmentPanel(AppointmentService service) {
        this(service, null, null, null);
    }

    public AppointmentPanel(AppointmentService service, PatientService patientService, DoctorService doctorService, DoctorScheduleService scheduleService) {
        this.service = service;
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.scheduleService = scheduleService;
        setOpaque(false);
        setBorder(new EmptyBorder(0, 14, 14, 14));
        setLayout(new MigLayout("insets 0, gap 14, fill", "[grow]", "[58!][290!][250!]"));

        model = new DefaultTableModel(new Object[]{"ID", "Patient Name", "Doctor Name", "Date", "Time", "Department", "Status"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        styleTable();
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                updateDetails();
            }
        });

        add(toolbar(), "grow, wrap");
        add(tablePanel(), "grow, wrap");
        add(detailPanel(), "grow");
        refresh(service.getAllAppointments());
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private JPanel toolbar() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 10);
        panel.setLayout(new MigLayout("insets 10 12 10 12, gap 8", "[][][][][135!]push[220!][40!]", "[34!]"));

        HMSButton add = smallButton("New Appointment", AppIcons.plus());
        HMSButton edit = smallButton("Edit", AppIcons.edit());
        HMSButton delete = smallButton("Delete", AppIcons.delete());
        HMSButton refresh = smallButton("Refresh", AppIcons.refresh());
        HMSButton search = smallButton("", AppIcons.search());

        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchField.setFont(UITheme.FONT_SMALL);
        add.addActionListener(e -> openBookAppointmentDialog());
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> refresh(service.getAllAppointments()));
        sortBy.addActionListener(e -> sortAppointments());
        search.addActionListener(e -> refresh(searchField.getText().isBlank() ? service.getAllAppointments() : service.searchText(searchField.getText())));

        panel.add(add, "h 34!");
        panel.add(edit, "h 34!");
        panel.add(delete, "h 34!");
        panel.add(refresh, "h 34!");
        styleSortCombo(sortBy);
        panel.add(sortBy, "w 135!, h 34!");
        panel.add(searchField, "growx, h 34!");
        panel.add(search, "w 40!, h 34!");
        return panel;
    }

    private void styleSortCombo(JComboBox<String> combo) {
        combo.setFont(UITheme.FONT_SMALL);
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(UITheme.NAVY_3);
    }

    private void sortAppointments() {
        String selected = String.valueOf(sortBy.getSelectedItem());
        List<Appointment> appointments = service.getAllAppointments();
        switch (selected) {
            case "Date" -> refresh(service.sortByDate());
            case "Date + ID" -> refresh(service.sortByDateThenId());
            case "Patient Name" -> {
                appointments.sort(Comparator.comparing(Appointment::getPatientName, String.CASE_INSENSITIVE_ORDER));
                refresh(appointments);
            }
            case "Doctor Name" -> {
                appointments.sort(Comparator.comparing(Appointment::getDoctorName, String.CASE_INSENSITIVE_ORDER));
                refresh(appointments);
            }
            case "Status" -> {
                appointments.sort(Comparator.comparing(Appointment::getStatus, String.CASE_INSENSITIVE_ORDER));
                refresh(appointments);
            }
            default -> refresh(appointments);
        }
        selectFirstRow();
    }

    private HMSButton smallButton(String text, javax.swing.Icon icon) {
        HMSButton button = new HMSButton(text, icon);
        button.setFont(UITheme.FONT_SMALL);
        button.setIconTextGap(8);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBackground(UITheme.NAVY_3);
        return button;
    }

    private JPanel tablePanel() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 10);
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(TABLE_BG);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel detailPanel() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 10);
        panel.setBorder(new EmptyBorder(20, 18, 18, 18));
        panel.setLayout(new BorderLayout(0, 16));

        JLabel title = new JLabel("Appointment Details");
        title.setForeground(UITheme.TEXT);
        title.setFont(UITheme.FONT_BOLD);

        JPanel details = new JPanel(new MigLayout("insets 0, gapx 70, gapy 12, fillx", "[110!][grow][100!][grow]", "[][][][][]"));
        details.setOpaque(false);
        addDetail(details, "Patient Name:", patientValue, "Time:", timeValue);
        addDetail(details, "Doctor Name:", doctorValue, "Status:", statusValue);
        addDetail(details, "Department:", departmentValue, "Phone:", phoneValue);
        addDetail(details, "Date:", dateValue, "Email:", emailValue);
        details.add(new JLabel());
        details.add(new JLabel());
        details.add(nameLabel("Reason / Notes:"));
        details.add(notesValue, "growx, wrap");

        panel.add(title, BorderLayout.NORTH);
        panel.add(details, BorderLayout.CENTER);
        return panel;
    }

    private void addDetail(JPanel panel, String leftName, JLabel leftValue, String rightName, JLabel rightValue) {
        panel.add(nameLabel(leftName));
        panel.add(leftValue, "growx");
        panel.add(nameLabel(rightName));
        panel.add(rightValue, "growx, wrap");
    }

    private JLabel nameLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.MUTED);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private static JLabel valueLabel(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(UITheme.TEXT);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private void styleTable() {
        table.setRowHeight(32);
        table.setFont(UITheme.FONT_SMALL);
        table.setForeground(UITheme.TEXT);
        table.setBackground(TABLE_BG);
        table.setGridColor(UITheme.BORDER);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(UITheme.ACCENT_DARK);
        table.setSelectionForeground(UITheme.TEXT);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        table.setDefaultRenderer(Object.class, new DarkCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new StatusCellRenderer(false));

        int[] widths = {70, 150, 130, 100, 90, 120, 105};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 34));
        header.setBackground(HEADER_BG);
        header.setForeground(UITheme.TEXT);
        header.setFont(UITheme.FONT_BOLD);
    }

    private void openBookAppointmentDialog() {
        if (patientService == null || doctorService == null || scheduleService == null) {
            openDialog(null);
            return;
        }
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new BookAppointmentDialog(owner, patientService, doctorService, service, scheduleService, () -> {
            service.load();
            refresh(service.getAllAppointments());
            selectFirstRow();
        }).setVisible(true);
    }

    private void openDialog(Appointment existing) {
        JTextField id = new JTextField(existing == null ? "APT" + String.format("%03d", service.getAllAppointments().size() + 1) : existing.getId());
        JComboBox<Patient> patient = new JComboBox<>(patientService == null ? new Patient[0] : patientService.getAllPatients().toArray(new Patient[0]));
        JComboBox<Doctor> doctor = new JComboBox<>(doctorService == null ? new Doctor[0] : doctorService.getAllDoctors().toArray(new Doctor[0]));
        JTextField date = new JTextField(existing == null ? LocalDate.now().toString() : existing.getDate().toString());
        JComboBox<LocalTime> time = new JComboBox<>();
        JTextField department = new JTextField(existing == null ? "" : existing.getDepartment());
        JComboBox<String> status = new JComboBox<>(new String[]{"Scheduled", "Completed", "Cancelled", "No Show"});
        if (existing != null) {
            status.setSelectedItem(existing.getStatus());
            selectCombo(patient, p -> p.getId().equals(existing.getPatientId()) || p.getName().equals(existing.getPatientName()));
            selectCombo(doctor, d -> d.getId().equals(existing.getDoctorId()) || d.getName().equals(existing.getDoctorName()));
        }
        Runnable refreshSlots = () -> {
            time.removeAllItems();
            Doctor selectedDoctor = (Doctor) doctor.getSelectedItem();
            if (selectedDoctor == null || scheduleService == null) return;
            LocalDate selectedDate;
            try {
                selectedDate = LocalDate.parse(date.getText());
            } catch (RuntimeException ex) {
                return;
            }
            for (TimeSlot slot : scheduleService.generateSlotsForDoctor(selectedDoctor.getId(), selectedDate)) {
                if ("Available".equals(slot.getStatus()) || (existing != null && slot.getStart().equals(existing.getTime()))) {
                    time.addItem(slot.getStart());
                }
            }
            if (existing != null) time.setSelectedItem(existing.getTime());
        };
        doctor.addActionListener(e -> {
            Doctor selected = (Doctor) doctor.getSelectedItem();
            if (selected != null) department.setText(selected.getSpecialization());
            refreshSlots.run();
        });
        date.addActionListener(e -> refreshSlots.run());
        JPanel datePicker = datePickerPanel(date, refreshSlots);
        if (doctor.getItemCount() > 0) doctor.setSelectedIndex(0);
        refreshSlots.run();
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Appointment ID")); form.add(id);
        form.add(new JLabel("Patient Name")); form.add(patient);
        form.add(new JLabel("Doctor Name")); form.add(doctor);
        form.add(new JLabel("Date yyyy-MM-dd")); form.add(datePicker);
        form.add(new JLabel("Available Time")); form.add(time);
        form.add(new JLabel("Department")); form.add(department);
        form.add(new JLabel("Status")); form.add(status);
        if (time.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No available slots for this doctor on selected date.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "New Appointment" : "Edit Appointment", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            Patient selectedPatient = (Patient) patient.getSelectedItem();
            Doctor selectedDoctor = (Doctor) doctor.getSelectedItem();
            LocalTime selectedTime = (LocalTime) time.getSelectedItem();
            Appointment appointment = new Appointment(id.getText(), selectedPatient.getId(), selectedPatient.getName(),
                    selectedDoctor.getId(), selectedDoctor.getName(), LocalDate.parse(date.getText()), selectedTime,
                    department.getText(), (String) status.getSelectedItem(), selectedPatient.getPhone(), selectedPatient.getEmail(),
                    existing == null ? "" : existing.getNotes());
            if (existing == null) {
                if (!service.bookAppointment(appointment)) {
                    JOptionPane.showMessageDialog(this, "This doctor is already booked at this time. Please choose another slot.");
                    return;
                }
            } else {
                service.updateAppointment(existing.getId(), appointment);
            }
            refresh(service.getAllAppointments());
        }
    }

    private JPanel datePickerPanel(JTextField field, Runnable afterSelect) {
        RoundedPanel panel = new RoundedPanel(UITheme.FIELD, 6);
        panel.setLayout(new BorderLayout(6, 0));
        panel.setBorder(new EmptyBorder(0, 8, 0, 8));
        field.setBorder(null);
        field.setEditable(false);
        field.setFocusable(false);
        field.setBackground(UITheme.FIELD);
        field.setForeground(UITheme.TEXT);
        JLabel icon = new JLabel(AppIcons.calendar());
        panel.add(field, BorderLayout.CENTER);
        panel.add(icon, BorderLayout.EAST);
        java.awt.event.MouseAdapter listener = new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                CustomDatePicker.show(field, LocalDate.now(), null, date -> afterSelect.run());
            }
        };
        panel.addMouseListener(listener);
        field.addMouseListener(listener);
        icon.addMouseListener(listener);
        return panel;
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row >= 0) {
            String id = (String) model.getValueAt(row, 0);
            service.getAllAppointments().stream().filter(a -> a.getId().equals(id)).findFirst().ifPresent(this::openEditAppointmentDialog);
        }
    }

    private void openEditAppointmentDialog(Appointment appointment) {
        if (patientService == null || doctorService == null || scheduleService == null) {
            openDialog(appointment);
            return;
        }
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new BookAppointmentDialog(owner, patientService, doctorService, service, scheduleService, appointment, () -> {
            service.load();
            refresh(service.getAllAppointments());
            selectFirstRow();
        }).setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an appointment to delete.");
            return;
        }

        int result = JOptionPane.showOptionDialog(this, "Are you sure you want to delete this appointment?", "Delete Appointment",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Yes Delete", "Cancel"}, "Cancel");
        if (result == JOptionPane.YES_OPTION) {
            service.deleteAppointmentById((String) model.getValueAt(row, 0));
            refresh(service.getAllAppointments());
            JOptionPane.showMessageDialog(this, "Appointment deleted successfully.");
        }
    }

    private void refresh(List<Appointment> appointments) {
        model.setRowCount(0);
        for (Appointment a : appointments) {
            model.addRow(new Object[]{a.getId(), a.getPatientName(), a.getDoctorName(), a.getDate().format(DATE_DISPLAY), a.getTime().format(TIME_DISPLAY), a.getDepartment(), a.getStatus()});
        }
    }

    private void selectFirstRow() {
        if (table.getRowCount() > 0) {
            table.setRowSelectionInterval(0, 0);
        }
    }

    private void updateDetails() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String patient = (String) model.getValueAt(row, 1);
        patientValue.setText(patient);
        doctorValue.setText((String) model.getValueAt(row, 2));
        dateValue.setText((String) model.getValueAt(row, 3));
        timeValue.setText((String) model.getValueAt(row, 4));
        departmentValue.setText((String) model.getValueAt(row, 5));
        statusValue.setText((String) model.getValueAt(row, 6));
        service.getAllAppointments().stream()
                .filter(a -> a.getId().equals(model.getValueAt(row, 0)))
                .findFirst()
                .ifPresent(a -> {
                    phoneValue.setText(a.getPhone().isBlank() ? contactFor(patient)[0] : a.getPhone());
                    emailValue.setText(a.getEmail().isBlank() ? contactFor(patient)[1] : a.getEmail());
                    notesValue.setText(a.getNotes() == null || a.getNotes().isBlank() ? "-" : a.getNotes());
                });
    }

    private String[] contactFor(String patient) {
        Map<String, String[]> contacts = Map.ofEntries(
                Map.entry("John Doe", new String[]{"9876543210", "johndoe@gmail.com"}),
                Map.entry("Mary Jane", new String[]{"8765432109", "maryjane@gmail.com"}),
                Map.entry("Robert William", new String[]{"7654321098", "robertw@gmail.com"}),
                Map.entry("Patricia Davis", new String[]{"6543210987", "patricia@gmail.com"}),
                Map.entry("Michael Lee", new String[]{"5432109876", "michael@gmail.com"}),
                Map.entry("Linda White", new String[]{"4321098765", "linda@gmail.com"}),
                Map.entry("David Martin", new String[]{"3210987654", "davidm@gmail.com"}),
                Map.entry("Barbara Clark", new String[]{"2109876543", "barbara@gmail.com"}),
                Map.entry("William Lewis", new String[]{"1098765432", "william@gmail.com"}),
                Map.entry("Jennifer Hall", new String[]{"9988776655", "jennifer@gmail.com"})
        );
        return contacts.getOrDefault(patient, new String[]{"-", "-"});
    }

    private <T> void selectCombo(JComboBox<T> combo, java.util.function.Predicate<T> matcher) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (matcher.test(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private static class DarkCellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focus, int row, int column) {
            Component component = super.getTableCellRendererComponent(table, value, selected, focus, row, column);
            component.setForeground(UITheme.TEXT);
            component.setBackground(selected ? UITheme.ACCENT_DARK : TABLE_BG);
            setBorder(new EmptyBorder(0, 8, 0, 8));
            return component;
        }
    }
}
