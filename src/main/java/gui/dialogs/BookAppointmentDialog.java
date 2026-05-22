package gui.dialogs;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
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

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicComboBoxEditor;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class BookAppointmentDialog extends JDialog {
    private static final Color MODAL = new Color(0x06, 0x1A, 0x2F);
    private static final Color PANEL = new Color(0x09, 0x23, 0x3F);
    private static final Color INPUT = new Color(0x07, 0x1D, 0x33);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color REQUIRED = new Color(0xFF, 0x5A, 0x5F);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private final PatientService patientService;
    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final DoctorScheduleService scheduleService;
    private final Runnable afterSave;
    private final Appointment editingAppointment;
    private final boolean editMode;
    private final List<Patient> allPatients = new ArrayList<>();
    private final List<Doctor> allDoctors = new ArrayList<>();

    private final JComboBox<Patient> patient = new JComboBox<>();
    private final JComboBox<Doctor> doctor = new JComboBox<>();
    private final JTextField department = field("Department will appear here");
    private final JTextField date = field("Select date");
    private final JComboBox<LocalTime> time = new JComboBox<>();
    private final JComboBox<String> status = combo("Scheduled", "Completed", "Cancelled", "No Show");
    private final JTextArea notes = new JTextArea();
    private final JTextField phone = field("Patient phone will appear here");
    private final JTextField email = field("Patient email will appear here");

    private boolean filteringPatients;
    private boolean filteringDoctors;

    public BookAppointmentDialog(Window owner, PatientService patientService, DoctorService doctorService,
                                 AppointmentService appointmentService, DoctorScheduleService scheduleService,
                                 Runnable afterSave) {
        this(owner, patientService, doctorService, appointmentService, scheduleService, null, afterSave);
    }

    public BookAppointmentDialog(Window owner, PatientService patientService, DoctorService doctorService,
                                 AppointmentService appointmentService, DoctorScheduleService scheduleService,
                                 Appointment editingAppointment, Runnable afterSave) {
        super(owner, editingAppointment == null ? "Book New Appointment" : "Edit Appointment", ModalityType.APPLICATION_MODAL);
        this.patientService = patientService;
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.scheduleService = scheduleService;
        this.afterSave = afterSave;
        this.editingAppointment = editingAppointment;
        this.editMode = editingAppointment != null;
        setUndecorated(true);
        setSize(440, 560);
        setLocationRelativeTo(owner);
        setContentPane(content());
        loadPatients();
        loadDoctors();
        wire();
        if (editMode) {
            fillAppointment(editingAppointment);
        }
    }

    private JPanel content() {
        RoundedPanel root = new RoundedPanel(MODAL, 16);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.add(header(), BorderLayout.NORTH);
        root.add(scrollBody(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        return root;
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        JLabel icon = new JLabel(AppIcons.createIcon("CALENDAR_PLUS", 24, UITheme.TEXT), SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(BLUE);
        icon.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("<html><b style='font-size:16px;color:white'>" + (editMode ? "Edit Appointment" : "Book New Appointment") + "</b><br><span style='font-size:11px;color:#B8C7D9'>" + (editMode ? "Update appointment details" : "Schedule a new appointment for a patient") + "</span></html>");
        CloseButton close = new CloseButton();
        close.addActionListener(e -> dispose());
        panel.add(icon, BorderLayout.WEST);
        panel.add(title, BorderLayout.CENTER);
        panel.add(close, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane scrollBody() {
        JScrollPane scroll = new JScrollPane(formCard());
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(MODAL);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel formCard() {
        RoundedPanel card = new RoundedPanel(PANEL, 14);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));
        card.setLayout(new MigLayout("insets 0, gapy 10, fillx", "[105!][grow][34!]", "[]"));
        JLabel section = new JLabel("Appointment Information", AppIcons.calendar(), SwingConstants.LEFT);
        section.setForeground(UITheme.TEXT);
        section.setFont(UITheme.FONT_BOLD);
        card.add(section, "span 3, wrap");
        addComboButton(card, "Patient", patient, AppIcons.search(), this::searchPatients);
        addComboButton(card, "Doctor", doctor, AppIcons.search(), () -> {
            searchDoctors();
        });
        addRow(card, "Department", department, true, "span 2, growx");
        addDateRow(card);
        addRow(card, "Time Slot", time, true, "span 2, growx");
        addRow(card, "Status", status, true, "span 2, growx");
        notes.setForeground(UITheme.TEXT);
        notes.setBackground(INPUT);
        notes.setFont(UITheme.FONT_SMALL);
        notes.setBorder(new EmptyBorder(8, 10, 8, 10));
        card.add(label("Reason / Notes", false));
        card.add(notes, "span 2, growx, h 54!, wrap");
        department.setEditable(false);
        email.setEditable(false);
        addRow(card, "Phone", phone, true, "span 2, growx");
        addRow(card, "Email", email, false, "span 2, growx");
        return card;
    }

    private JPanel footer() {
        JPanel panel = new JPanel(new MigLayout("insets 0, gap 10", "push[][]", "[34!]"));
        panel.setOpaque(false);
        HMSButton cancel = button("Cancel", UITheme.NAVY_3);
        cancel.setIcon(AppIcons.createIcon("TIMES", 13, UITheme.TEXT));
        cancel.addActionListener(e -> dispose());
        HMSButton book = button(editMode ? "Update Appointment" : "Book Appointment", BLUE);
        book.setIcon(AppIcons.calendar());
        book.addActionListener(e -> bookAppointment());
        panel.add(cancel, "w 82!, h 34!");
        panel.add(book, "w 145!, h 34!");
        return panel;
    }

    private void addComboButton(JPanel card, String label, JComboBox<?> combo, javax.swing.Icon icon, Runnable action) {
        card.add(label(label, true));
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(INPUT);
        combo.setFont(UITheme.FONT_SMALL);
        card.add(combo, "growx, h 30!");
        HMSButton button = button("", BLUE);
        button.setIcon(icon);
        button.addActionListener(e -> action.run());
        card.add(button, "w 30!, h 30!, wrap");
    }

    private void addRow(JPanel card, String label, java.awt.Component input, boolean required, String constraints) {
        card.add(label(label, required));
        card.add(input, constraints + ", h 30!, wrap");
    }

    private void addDateRow(JPanel card) {
        card.add(label("Appointment Date", true));
        RoundedPanel picker = new RoundedPanel(INPUT, 7);
        picker.setLayout(new BorderLayout(4, 0));
        picker.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        picker.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        date.setBorder(new EmptyBorder(0, 10, 0, 10));
        date.setEditable(false);
        date.setFocusable(false);
        date.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        date.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                openDatePicker();
            }
        });
        HMSButton calendar = button("", INPUT);
        calendar.setIcon(AppIcons.calendar());
        calendar.setBorderPainted(false);
        calendar.setContentAreaFilled(false);
        calendar.addActionListener(e -> openDatePicker());
        picker.add(date, BorderLayout.CENTER);
        picker.add(calendar, BorderLayout.EAST);
        card.add(picker, "span 2, growx, h 30!, wrap");
    }

    private JLabel label(String text, boolean required) {
        JLabel label = new JLabel(text + (required ? " *" : ""));
        label.setForeground(required ? REQUIRED : UITheme.TEXT);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private void wire() {
        setupPatientSearch();
        setupDoctorSearch();
        styleTimeCombo();
        patient.addActionListener(e -> {
            if (!filteringPatients) fillPatient();
        });
        doctor.addActionListener(e -> {
            Doctor selected = selectedDoctor();
            department.setText(selected == null ? "" : selected.getDepartment());
            refreshSlots();
        });
        date.addActionListener(e -> refreshSlots());
        status.setSelectedItem("Scheduled");
        patient.setSelectedIndex(-1);
        doctor.setSelectedIndex(-1);
        time.removeAllItems();
        phone.setText("");
        email.setText("");
        department.setText("");
    }

    private void setupPatientSearch() {
        patient.setEditable(true);
        patient.setRenderer(patientRenderer());
        patient.setEditor(new PatientComboEditor());
        JTextField editor = (JTextField) patient.getEditor().getEditorComponent();
        editor.putClientProperty("JTextField.placeholderText", "Search patient by ID, name, or phone");
        editor.addActionListener(e -> searchPatients());
    }

    private void setupDoctorSearch() {
        doctor.setEditable(true);
        doctor.setRenderer(doctorRenderer());
        doctor.setEditor(new DoctorComboEditor());
        JTextField editor = (JTextField) doctor.getEditor().getEditorComponent();
        editor.putClientProperty("JTextField.placeholderText", "Search doctor by ID or name");
        editor.addActionListener(e -> searchDoctors());
    }

    private void styleTimeCombo() {
        time.setForeground(UITheme.TEXT);
        time.setBackground(INPUT);
        time.setFont(UITheme.FONT_SMALL);
    }

    private void searchPatients() {
        JTextField editor = (JTextField) patient.getEditor().getEditorComponent();
        filterPatients(editor.getText());
        patient.requestFocusInWindow();
        if (patient.getItemCount() > 0) patient.showPopup();
    }

    private void filterPatients(String query) {
        if (filteringPatients) return;
        filteringPatients = true;
        Object selected = patient.getEditor().getItem();
        patient.removeAllItems();
        String lower = query == null ? "" : query.toLowerCase();
        for (Patient p : allPatients) {
            if (lower.isBlank()
                    || p.getId().toLowerCase().contains(lower)
                    || p.getName().toLowerCase().contains(lower)
                    || p.getPhone().toLowerCase().contains(lower)
                    || p.getEmail().toLowerCase().contains(lower)) {
                patient.addItem(p);
            }
        }
        patient.getEditor().setItem(selected);
        filteringPatients = false;
    }

    private void selectFirstPatientMatch() {
        if (patient.getItemCount() > 0) {
            patient.setSelectedIndex(0);
            patient.hidePopup();
            fillPatient();
        }
    }

    private void searchDoctors() {
        JTextField editor = (JTextField) doctor.getEditor().getEditorComponent();
        filterDoctors(editor.getText());
        doctor.requestFocusInWindow();
        if (doctor.getItemCount() > 0) doctor.showPopup();
    }

    private void filterDoctors(String query) {
        if (filteringDoctors) return;
        filteringDoctors = true;
        Object selected = doctor.getEditor().getItem();
        doctor.removeAllItems();
        String lower = query == null ? "" : query.toLowerCase();
        for (Doctor d : allDoctors) {
            if (lower.isBlank()
                    || d.getId().toLowerCase().contains(lower)
                    || d.getName().toLowerCase().contains(lower)
                    || d.getSpecialization().toLowerCase().contains(lower)) {
                doctor.addItem(d);
            }
        }
        doctor.getEditor().setItem(selected);
        filteringDoctors = false;
    }

    private void selectFirstDoctorMatch() {
        if (doctor.getItemCount() > 0) {
            doctor.setSelectedIndex(0);
            doctor.hidePopup();
            Doctor selected = selectedDoctor();
            department.setText(selected == null ? "" : selected.getDepartment());
            refreshSlots();
        }
    }

    private void loadPatients() {
        allPatients.clear();
        allPatients.addAll(patientService.getAllPatients());
        patient.removeAllItems();
        for (Patient p : allPatients) patient.addItem(p);
        patient.setSelectedIndex(-1);
    }

    private void loadDoctors() {
        allDoctors.clear();
        allDoctors.addAll(doctorService.getAllDoctors());
        doctor.removeAllItems();
        for (Doctor d : allDoctors) doctor.addItem(d);
        doctor.setSelectedIndex(-1);
    }

    private void fillPatient() {
        Patient selected = selectedPatient();
        phone.setText(selected == null ? "" : selected.getPhone());
        email.setText(selected == null ? "" : selected.getEmail());
    }

    private void refreshSlots() {
        time.removeAllItems();
        Doctor selected = selectedDoctor();
        if (selected == null || date.getText().isBlank()) return;
        LocalDate selectedDate;
        try {
            selectedDate = LocalDate.parse(date.getText().trim(), DATE_FORMAT);
        } catch (RuntimeException ex) {
            return;
        }
        for (TimeSlot slot : scheduleService.generateSlotsForDoctor(selected.getId(), selectedDate)) {
            if ("Available".equals(slot.getStatus()) || isEditingSameSlot(slot.getStart(), selected.getId(), selectedDate)) {
                time.addItem(slot.getStart());
            }
        }
        if (time.getItemCount() == 0) {
            JOptionPane.showMessageDialog(this, "No available slots for this doctor on selected date.");
        }
    }

    private void bookAppointment() {
        Patient selectedPatient = selectedPatient();
        Doctor selectedDoctor = selectedDoctor();
        LocalTime selectedTime = (LocalTime) time.getSelectedItem();
        if (selectedPatient == null) {
            JOptionPane.showMessageDialog(this, "Please select a patient.");
            return;
        }
        if (selectedDoctor == null) {
            JOptionPane.showMessageDialog(this, "Please select a doctor.");
            return;
        }
        if (date.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Please select appointment date.");
            return;
        }
        if (selectedTime == null) {
            JOptionPane.showMessageDialog(this, "Please select available time slot.");
            return;
        }
        if (String.valueOf(status.getSelectedItem()).isBlank()) {
            JOptionPane.showMessageDialog(this, "Please fill all required fields.");
            return;
        }
        if (phone.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Phone number is required.");
            return;
        }
        if (!phone.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Invalid phone number.");
            return;
        }
        if (!email.getText().isBlank() && (!email.getText().contains("@") || !email.getText().contains("."))) {
            JOptionPane.showMessageDialog(this, "Invalid email address.");
            return;
        }
        LocalDate selectedDate;
        try {
            selectedDate = LocalDate.parse(date.getText().trim(), DATE_FORMAT);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Date must be yyyy-MM-dd.");
            return;
        }
        if (selectedDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(this, "Appointment date cannot be in the past.");
            return;
        }
        if (!isEditingSameSlot(selectedTime, selectedDoctor.getId(), selectedDate)
                && scheduleService.isSlotBooked(selectedDoctor.getId(), selectedDate, selectedTime)
                || !scheduleService.isDoctorAvailable(selectedDoctor.getId(), selectedDate, selectedTime)) {
            JOptionPane.showMessageDialog(this, "This doctor is already booked at this time.");
            refreshSlots();
            return;
        }
        Appointment appointment = new Appointment(editMode ? editingAppointment.getId() : nextAppointmentId(), selectedPatient.getId(), selectedPatient.getName(),
                selectedDoctor.getId(), selectedDoctor.getName(), selectedDate, selectedTime,
                department.getText(), String.valueOf(status.getSelectedItem()),
                phone.getText().trim(), email.getText().trim(), notes.getText().trim());
        if (editMode) {
            appointmentService.updateAppointment(editingAppointment.getId(), appointment);
        } else if (!appointmentService.bookAppointment(appointment)) {
            JOptionPane.showMessageDialog(this, "This doctor is already booked at this time.");
            refreshSlots();
            return;
        }
        if (afterSave != null) afterSave.run();
        JOptionPane.showMessageDialog(this, editMode ? "Appointment updated successfully." : "Appointment booked successfully.");
        dispose();
    }

    private boolean isEditingSameSlot(LocalTime slotTime, String doctorId, LocalDate selectedDate) {
        return editMode
                && editingAppointment.getDoctorId().equalsIgnoreCase(doctorId)
                && editingAppointment.getDate().equals(selectedDate)
                && editingAppointment.getTime().equals(slotTime);
    }

    private void fillAppointment(Appointment appointment) {
        allPatients.stream()
                .filter(p -> p.getId().equalsIgnoreCase(appointment.getPatientId()) || p.getName().equalsIgnoreCase(appointment.getPatientName()))
                .findFirst()
                .ifPresent(patient::setSelectedItem);
        allDoctors.stream()
                .filter(d -> d.getId().equalsIgnoreCase(appointment.getDoctorId()) || d.getName().equalsIgnoreCase(appointment.getDoctorName()))
                .findFirst()
                .ifPresent(doctor::setSelectedItem);
        department.setText(appointment.getDepartment());
        date.setText(appointment.getDate().format(DATE_FORMAT));
        phone.setText(appointment.getPhone());
        email.setText(appointment.getEmail());
        notes.setText(appointment.getNotes());
        status.setSelectedItem(appointment.getStatus());
        refreshSlots();
        time.setSelectedItem(appointment.getTime());
    }

    private void openAddDoctorDialog() {
        new AddDoctorDialog(this, doctorService, () -> {
            loadDoctors();
            List<Doctor> doctors = doctorService.getAllDoctors();
            if (!doctors.isEmpty()) doctor.setSelectedItem(doctors.get(doctors.size() - 1));
            refreshSlots();
        }).setVisible(true);
    }

    private void openDatePicker() {
        CustomDatePicker.show(date, LocalDate.now(), null, selected -> refreshSlots());
    }

    private Patient selectedPatient() {
        Object selected = patient.getSelectedItem();
        if (selected instanceof Patient p) return p;
        String text = String.valueOf(patient.getEditor().getItem()).trim();
        return allPatients.stream().filter(p -> patientText(p).equalsIgnoreCase(text)).findFirst().orElse(null);
    }

    private Doctor selectedDoctor() {
        Object selected = doctor.getSelectedItem();
        if (selected instanceof Doctor d) return d;
        String text = String.valueOf(doctor.getEditor().getItem()).trim();
        return allDoctors.stream().filter(d -> doctorText(d).equalsIgnoreCase(text)).findFirst().orElse(null);
    }

    private String nextAppointmentId() {
        int max = appointmentService.getAllAppointments().stream()
                .map(Appointment::getId)
                .filter(v -> v.matches("APT\\d+"))
                .mapToInt(v -> Integer.parseInt(v.substring(3)))
                .max().orElse(0);
        return String.format("APT%03d", max + 1);
    }

    private static JTextField field(String placeholder) {
        JTextField field = new JTextField();
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.setFont(UITheme.FONT_SMALL);
        field.setForeground(UITheme.TEXT);
        field.setBackground(INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 10, 0, 10)));
        return field;
    }

    private static JComboBox<String> combo(String first, String... values) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(first);
        for (String value : values) combo.addItem(value);
        combo.setSelectedIndex(0);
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

    private static String patientText(Patient p) {
        return p == null ? "" : p.getId() + " - " + p.getName();
    }

    private static String doctorText(Doctor d) {
        return d == null ? "" : d.getId() + " - " + d.getName();
    }

    private static ListCellRenderer<? super Patient> patientRenderer() {
        return (list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setText(patientText(value));
            return label;
        };
    }

    private static ListCellRenderer<? super Doctor> doctorRenderer() {
        return (list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = (JLabel) new DefaultListCellRenderer().getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            label.setText(doctorText(value));
            return label;
        };
    }

    private static class PatientComboEditor extends BasicComboBoxEditor {
        @Override public void setItem(Object item) {
            editor.setText(item instanceof Patient p ? patientText(p) : item == null ? "" : String.valueOf(item));
        }
    }

    private static class DoctorComboEditor extends BasicComboBoxEditor {
        @Override public void setItem(Object item) {
            editor.setText(item instanceof Doctor d ? doctorText(d) : item == null ? "" : String.valueOf(item));
        }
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
