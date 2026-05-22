package gui.dialogs;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import model.Doctor;
import net.miginfocom.swing.MigLayout;
import service.DoctorService;
import utils.UITheme;

import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.Window;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AddDoctorDialog extends JDialog {
    private static final Color MODAL = new Color(0x06, 0x1A, 0x2F);
    private static final Color PANEL = new Color(0x09, 0x23, 0x3F);
    private static final Color INPUT = new Color(0x07, 0x1D, 0x33);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color RED = new Color(0xDC, 0x35, 0x45);
    private static final Color REQUIRED = new Color(0xFF, 0x5A, 0x5F);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("hh:mm a");

    private final DoctorService service;
    private final Doctor editingDoctor;
    private final Runnable afterSave;
    private final boolean editMode;

    private final JTextField id = field("Enter doctor ID");
    private final JTextField name = field("Enter full name");
    private final JComboBox<String> gender = combo("Select gender", "Male", "Female", "Other");
    private final JTextField dob = field("Select date of birth");
    private final JTextField phone = field("Enter phone number");
    private final JTextField email = field("Enter email address");
    private final JTextField experience = field("Enter experience in years");
    private final JComboBox<String> specialization = combo("Select specialization", "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General Medicine", "Dermatology", "ENT", "Dentistry", "Gynecology", "Psychiatry");
    private final JComboBox<String> department = combo("Select department", "Cardiology", "Neurology", "Orthopedics", "Pediatrics", "General Medicine", "Dermatology", "ENT", "Dentistry", "Gynecology", "Psychiatry");
    private final JTextField qualification = field("Enter qualification");
    private final JTextField licenseNumber = field("DL-XXXX-XXXXXX");
    private final JTextField registrationNumber = field("REG-XXXX-XXXXXX");
    private final JTextField consultationFee = field("A$ Enter consultation fee");
    private final JTextField joiningDate = field("Select joining date");
    private final JComboBox<String> status = combo("Active", "Inactive", "On Leave");
    private final JCheckBox monday = day("Mon");
    private final JCheckBox tuesday = day("Tue");
    private final JCheckBox wednesday = day("Wed");
    private final JCheckBox thursday = day("Thu");
    private final JCheckBox friday = day("Fri");
    private final JCheckBox saturday = day("Sat");
    private final JCheckBox sunday = day("Sun");
    private final JComboBox<String> startTime = timeCombo("Select start time");
    private final JComboBox<String> endTime = timeCombo("Select end time");
    private final JComboBox<String> breakStart = timeCombo("Select break start time");
    private final JComboBox<String> breakEnd = timeCombo("Select break end time");
    private final JComboBox<String> slotDuration = combo("30 Minutes", "15 Minutes", "45 Minutes", "60 Minutes");
    private final JTextField unitNo = field("Enter unit / house no.");
    private final JTextField buildingFloor = field("Enter building / floor");
    private final JTextField streetName = field("Enter street name");
    private final JTextField city = field("Enter suburb / city");
    private final JComboBox<String> state = combo("Select state", "NSW", "VIC", "QLD", "WA", "SA", "TAS", "ACT", "NT", "Other");
    private final JTextField postalCode = field("Enter postal code");
    private final JComboBox<String> country = combo("Select country", "Australia", "United States", "United Kingdom", "India", "Canada");

    public AddDoctorDialog(Window owner, DoctorService service, Runnable afterSave) {
        this(owner, service, null, afterSave);
    }

    public AddDoctorDialog(Window owner, DoctorService service, Doctor editingDoctor, Runnable afterSave) {
        super(owner, editingDoctor == null ? "Add New Doctor" : "Edit Doctor", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.editingDoctor = editingDoctor;
        this.afterSave = afterSave;
        this.editMode = editingDoctor != null;
        setUndecorated(true);
        applySafeDialogSize(owner);
        setLocationRelativeTo(owner);
        setContentPane(content());
        wire();
        if (editMode) fill(editingDoctor); else id.setText(service.generateNextDoctorId());
    }

    private JPanel content() {
        RoundedPanel root = new RoundedPanel(MODAL, 18);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(14, 18, 14, 18));
        root.add(header(), BorderLayout.NORTH);
        root.add(scrollBody(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        return root;
    }

    private void applySafeDialogSize(Window owner) {
        Dimension screen = owner == null
                ? Toolkit.getDefaultToolkit().getScreenSize()
                : owner.getGraphicsConfiguration().getBounds().getSize();
        int width = Math.min(1500, Math.max(1100, screen.width - 50));
        int height = Math.min(850, Math.max(700, screen.height - 70));
        setSize(width, height);
        setMinimumSize(new Dimension(1050, 680));
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setOpaque(false);
        JLabel icon = new JLabel(AppIcons.createIcon("USER_MD_PLUS", 30, UITheme.TEXT), SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(BLUE);
        icon.setBorder(new EmptyBorder(12, 12, 12, 12));
        String title = editMode ? "Edit Doctor" : "Add New Doctor";
        String subtitle = editMode ? "Update doctor details" : "Enter doctor details to register a new doctor";
        JLabel heading = new JLabel("<html><b style='font-size:18px;color:white'>" + title + "</b><br><span style='font-size:12px;color:#B8C7D9'>" + subtitle + "</span></html>");
        CloseButton close = new CloseButton();
        close.addActionListener(e -> dispose());
        panel.add(icon, BorderLayout.WEST);
        panel.add(heading, BorderLayout.CENTER);
        panel.add(close, BorderLayout.EAST);
        return panel;
    }

    private JScrollPane scrollBody() {
        JPanel body = new JPanel(new MigLayout("insets 0, gapy 10, fillx", "[grow]", "[][]"));
        body.setOpaque(false);

        JPanel topRow = new JPanel(new GridLayout(1, 3, 10, 0));
        topRow.setOpaque(false);
        topRow.add(personalCard());
        topRow.add(professionalCard());
        topRow.add(scheduleCard());

        body.add(topRow, "growx, h 420!, wrap");
        body.add(addressCard(), "growx, h 270!");
        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(MODAL);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        return scroll;
    }

    private JPanel personalCard() {
        RoundedPanel card = section("Personal Information", "USER");
        card.setLayout(new MigLayout("insets 12, gapy 8, fillx", "[126!][grow, fill][90!]", "[]"));
        addSectionTitle(card, "Personal Information", "USER", 3);
        card.add(label("Doctor ID", true));
        card.add(id, "growx, h 34!");
        HMSButton auto = button("Auto ID", BLUE);
        auto.addActionListener(e -> id.setText(service.generateNextDoctorId()));
        card.add(auto, "w 90!, h 34!, wrap");
        addRow(card, "Full Name", name, true, "span 2, growx");
        addRow(card, "Gender", gender, true, "span 2, growx");
        addDateRow(card, "Date of Birth", dob, "span 2, growx");
        addRow(card, "Phone Number", phone, true, "span 2, growx");
        addRow(card, "Email", email, true, "span 2, growx");
        addRow(card, "Experience (Years)", experience, true, "span 2, growx");
        return card;
    }

    private JPanel professionalCard() {
        RoundedPanel card = section("Professional Information", "FOLDER");
        card.setLayout(new MigLayout("insets 12, gapy 8, fillx", "[145!][grow, fill]", "[]"));
        addSectionTitle(card, "Professional Information", "FOLDER", 2);
        addRow(card, "Specialization", specialization, true, "growx");
        addRow(card, "Department", department, true, "growx");
        addRow(card, "Qualification", qualification, true, "growx");
        addRow(card, "License Number", licenseNumber, true, "growx");
        addRow(card, "Registration Number", registrationNumber, true, "growx");
        addRow(card, "Consultation Fee (AUD)", consultationFee, true, "growx");
        addDateRow(card, "Joining Date", joiningDate, "growx");
        addRow(card, "Status", status, true, "growx");
        return card;
    }

    private JPanel scheduleCard() {
        RoundedPanel card = section("Schedule Information", "CLOCK");
        card.setLayout(new MigLayout("insets 12, gapy 8, fillx", "[160!][grow, fill]", "[]"));
        addSectionTitle(card, "Schedule Information", "CLOCK", 2);
        card.add(label("Working Days", true), "span 2, wrap");
        JPanel days = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[grow][grow][grow]", "[][][]"));
        days.setOpaque(false);
        for (JCheckBox box : List.of(monday, tuesday, wednesday, thursday, friday, saturday, sunday)) {
            days.add(box, "growx, h 28!" + (box == wednesday || box == saturday || box == sunday ? ", wrap" : ""));
        }
        card.add(days, "span 2, growx, wrap");
        addRow(card, "Working Start Time", startTime, true, "growx");
        addRow(card, "Working End Time", endTime, true, "growx");
        addRow(card, "Break Start Time", breakStart, true, "growx");
        addRow(card, "Break End Time", breakEnd, true, "growx");
        addRow(card, "Slot Duration", slotDuration, true, "growx");
        return card;
    }

    private JPanel addressCard() {
        RoundedPanel card = section("Address Information", "MAP_MARKER");
        card.setLayout(new MigLayout("insets 12, gap 10, fillx", "[grow][grow][grow]", "[]"));
        addSectionTitle(card, "Address Information", "MAP_MARKER", 3);
        card.add(addressField("Unit / House No. *", unitNo), "growx");
        card.add(addressField("Building / Floor", buildingFloor), "growx");
        card.add(addressField("Street Name *", streetName), "growx, wrap");
        card.add(addressField("Suburb / City *", city), "growx");
        card.add(addressField("State *", state), "growx");
        card.add(addressField("Postal Code *", postalCode), "growx, wrap");
        card.add(addressField("Country *", country), "span 2, growx");
        return card;
    }

    private JPanel footer() {
        JPanel panel = new JPanel(new MigLayout("insets 10 0 0 0, gap 10", "push[][]", "[36!]"));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.BORDER));
        HMSButton cancel = button("Cancel", RED);
        cancel.setIcon(AppIcons.createIcon("TIMES", 14, UITheme.TEXT));
        cancel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) { cancel.setBackground(new Color(0xB9, 0x1C, 0x1C)); }
            @Override public void mouseExited(java.awt.event.MouseEvent e) { cancel.setBackground(RED); }
        });
        cancel.addActionListener(e -> dispose());
        HMSButton save = button(editMode ? "Update Doctor" : "Save Doctor", BLUE);
        save.setIcon(AppIcons.createIcon("SAVE", 15, UITheme.TEXT));
        save.addActionListener(e -> saveDoctor());
        panel.add(cancel, "w 112!, h 36!");
        panel.add(save, "w 150!, h 36!");
        return panel;
    }

    private RoundedPanel section(String title, String icon) {
        RoundedPanel panel = new RoundedPanel(PANEL, 14);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 0, 0, 0)));
        return panel;
    }

    private void addSectionTitle(JPanel card, String title, String icon, int span) {
        JLabel section = new JLabel(title, AppIcons.createIcon(icon, 16, BLUE), SwingConstants.LEFT);
        section.setForeground(BLUE);
        section.setFont(UITheme.FONT_BOLD);
        section.setIconTextGap(10);
        card.add(section, "span " + span + ", wrap");
    }

    private void addRow(JPanel card, String label, Component input, boolean required, String constraints) {
        card.add(label(label, required));
        card.add(input, constraints + ", h 34!, wrap");
    }

    private void addDateRow(JPanel card, String label, JTextField field, String constraints) {
        card.add(label(label, true));
        RoundedPanel picker = new RoundedPanel(INPUT, 8);
        picker.setLayout(new BorderLayout(4, 0));
        picker.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        picker.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.setEditable(false);
        field.setFocusable(false);
        field.setBorder(new EmptyBorder(0, 10, 0, 10));
        field.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        field.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { openDatePicker(field); }
        });
        HMSButton calendar = button("", INPUT);
        calendar.setIcon(AppIcons.calendar());
        calendar.setBorderPainted(false);
        calendar.setContentAreaFilled(false);
        calendar.addActionListener(e -> openDatePicker(field));
        picker.add(field, BorderLayout.CENTER);
        picker.add(calendar, BorderLayout.EAST);
        card.add(picker, constraints + ", h 34!, wrap");
    }

    private JPanel addressField(String label, Component input) {
        JPanel panel = new JPanel(new MigLayout("insets 0, gapy 4, fillx", "[grow]", "[][34!]"));
        panel.setOpaque(false);
        boolean required = label.contains("*");
        panel.add(label(label.replace(" *", ""), required), "wrap");
        panel.add(input, "growx, h 34!");
        return panel;
    }

    private JLabel label(String text, boolean required) {
        JLabel label = new JLabel(text + (required ? " *" : ""));
        label.setForeground(required ? REQUIRED : UITheme.TEXT);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private void wire() {
        specialization.addActionListener(e -> {
            if (specialization.getSelectedIndex() > 0) department.setSelectedItem(specialization.getSelectedItem());
        });
    }

    private void fill(Doctor doctor) {
        id.setText(doctor.getId());
        id.setEditable(false);
        name.setText(doctor.getName());
        select(gender, doctor.getGender());
        dob.setText(doctor.getDateOfBirth());
        phone.setText(doctor.getPhone());
        email.setText(doctor.getEmail());
        experience.setText(String.valueOf(doctor.getExperience()));
        select(specialization, doctor.getSpecialization());
        select(department, doctor.getDepartment());
        qualification.setText(doctor.getQualification());
        licenseNumber.setText(doctor.getLicenseNumber());
        registrationNumber.setText(doctor.getRegistrationNumber());
        consultationFee.setText(doctor.getConsultationFee() <= 0 ? "" : String.valueOf(doctor.getConsultationFee()));
        joiningDate.setText(doctor.getJoiningDate());
        select(status, doctor.getStatus());
        setWorkingDays(doctor.getWorkingDays());
        startTime.setSelectedItem(doctor.getStartTime().format(TIME_FORMAT));
        endTime.setSelectedItem(doctor.getEndTime().format(TIME_FORMAT));
        breakStart.setSelectedItem(doctor.getBreakStart().format(TIME_FORMAT));
        breakEnd.setSelectedItem(doctor.getBreakEnd().format(TIME_FORMAT));
        slotDuration.setSelectedItem(doctor.getSlotDuration() + " minutes");
        unitNo.setText(doctor.getUnitNo());
        buildingFloor.setText(doctor.getBuildingFloor());
        streetName.setText(doctor.getStreetName());
        city.setText(doctor.getCity());
        select(state, doctor.getState());
        postalCode.setText(doctor.getPostalCode());
        select(country, doctor.getCountry());
    }

    private void saveDoctor() {
        clearInvalid();
        Doctor doctor = validateAndBuild();
        if (doctor == null) return;
        boolean saved = editMode ? service.updateDoctor(editingDoctor.getId(), doctor) : service.addDoctor(doctor);
        if (!saved) {
            JOptionPane.showMessageDialog(this, editMode ? "Could not update doctor." : "Doctor ID already exists.");
            return;
        }
        if (afterSave != null) afterSave.run();
        JOptionPane.showMessageDialog(this, editMode ? "Doctor updated successfully." : "Doctor added successfully.");
        dispose();
    }

    private Doctor validateAndBuild() {
        if (id.getText().isBlank()) return invalid(id, "Please enter doctor ID.");
        if (!editMode && service.doctorIdExists(id.getText().trim())) return invalid(id, "Doctor ID already exists.");
        if (name.getText().isBlank() || !name.getText().trim().matches("[A-Za-z .]+")) return invalid(name, "Please enter full name.");
        if (gender.getSelectedIndex() == 0) return invalid(gender, "Please select gender.");
        if (dob.getText().isBlank()) return invalid(dob, "Please select date of birth.");
        LocalDate birthDate = parseDate(dob.getText());
        if (birthDate == null || birthDate.isAfter(LocalDate.now())) return invalid(dob, "Please select date of birth.");
        if (!phone.getText().trim().matches("\\d{10}")) return invalid(phone, "Please enter a valid phone number.");
        if (email.getText().isBlank() || !email.getText().contains("@") || !email.getText().contains(".")) return invalid(email, "Please enter a valid email address.");
        if (!experience.getText().trim().matches("\\d+") || Integer.parseInt(experience.getText().trim()) < 0) return invalid(experience, "Please enter valid experience.");
        if (specialization.getSelectedIndex() == 0) return invalid(specialization, "Please select specialization.");
        if (qualification.getText().isBlank()) return invalid(qualification, "Please enter qualification.");
        if (!licenseNumber.getText().trim().matches("DL-\\d{4}-\\d{6}")) return invalid(licenseNumber, "License number format must be DL-XXXX-XXXXXX.");
        if (duplicateLicense()) return invalid(licenseNumber, "License number already exists.");
        if (!registrationNumber.getText().trim().matches("REG-\\d{4}-\\d{6}")) return invalid(registrationNumber, "Registration number format must be REG-XXXX-XXXXXX.");
        if (duplicateRegistration()) return invalid(registrationNumber, "Registration number already exists.");
        if (!consultationFee.getText().trim().matches("\\d+(\\.\\d+)?") || Double.parseDouble(consultationFee.getText().trim()) <= 0) {
            return invalid(consultationFee, "Please enter valid consultation fee.");
        }
        if (joiningDate.getText().isBlank()) return invalid(joiningDate, "Please select date of birth.");
        LocalDate joinDate = parseDate(joiningDate.getText());
        if (joinDate == null || joinDate.isAfter(LocalDate.now())) return invalid(joiningDate, "Please select date of birth.");
        String days = workingDays();
        if (days.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please select at least one working day.");
            return null;
        }
        if (startTime.getSelectedIndex() == 0 || endTime.getSelectedIndex() == 0
                || breakStart.getSelectedIndex() == 0 || breakEnd.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Working start time must be before working end time.");
            return null;
        }
        LocalTime start = parseTime(String.valueOf(startTime.getSelectedItem()));
        LocalTime end = parseTime(String.valueOf(endTime.getSelectedItem()));
        LocalTime bStart = parseTime(String.valueOf(breakStart.getSelectedItem()));
        LocalTime bEnd = parseTime(String.valueOf(breakEnd.getSelectedItem()));
        if (!start.isBefore(end)) {
            JOptionPane.showMessageDialog(this, "Working start time must be before working end time.");
            return null;
        }
        if (bStart.isBefore(start) || bEnd.isAfter(end) || !bStart.isBefore(bEnd)) {
            JOptionPane.showMessageDialog(this, "Break time must be inside working hours.");
            return null;
        }
        if (unitNo.getText().isBlank() || streetName.getText().isBlank() || city.getText().isBlank()
                || state.getSelectedIndex() == 0 || postalCode.getText().isBlank() || country.getSelectedIndex() == 0
                || !postalCode.getText().trim().matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Please complete required address fields.");
            return null;
        }
        return new Doctor(id.getText().trim(), name.getText().trim(), String.valueOf(gender.getSelectedItem()),
                dob.getText().trim(), phone.getText().trim(), email.getText().trim(),
                Integer.parseInt(experience.getText().trim()), String.valueOf(specialization.getSelectedItem()),
                String.valueOf(department.getSelectedItem()), qualification.getText().trim(),
                licenseNumber.getText().trim(), registrationNumber.getText().trim(),
                Double.parseDouble(consultationFee.getText().trim()), joiningDate.getText().trim(),
                String.valueOf(status.getSelectedItem()), days, start, end, bStart, bEnd, durationMinutes(),
                unitNo.getText().trim(), buildingFloor.getText().trim(), streetName.getText().trim(),
                city.getText().trim(), String.valueOf(state.getSelectedItem()), postalCode.getText().trim(),
                String.valueOf(country.getSelectedItem()));
    }

    private boolean duplicateLicense() {
        String value = licenseNumber.getText().trim();
        if (value.isBlank()) return true;
        return service.getAllDoctors().stream().anyMatch(doctor -> value.equalsIgnoreCase(doctor.getLicenseNumber())
                && (!editMode || !doctor.getId().equalsIgnoreCase(editingDoctor.getId())));
    }

    private boolean duplicateRegistration() {
        String value = registrationNumber.getText().trim();
        if (value.isBlank()) return true;
        return service.getAllDoctors().stream().anyMatch(doctor -> value.equalsIgnoreCase(doctor.getRegistrationNumber())
                && (!editMode || !doctor.getId().equalsIgnoreCase(editingDoctor.getId())));
    }

    private Doctor invalid(Component component, String message) {
        component.setBackground(new Color(0x3A, 0x14, 0x20));
        component.setForeground(UITheme.TEXT);
        JOptionPane.showMessageDialog(this, message);
        return null;
    }

    private void clearInvalid() {
        for (Component component : List.of(id, name, dob, phone, email, experience, qualification, licenseNumber,
                registrationNumber, consultationFee, joiningDate, unitNo, buildingFloor, streetName, city, postalCode)) {
            component.setBackground(INPUT);
        }
    }

    private String workingDays() {
        List<String> days = new ArrayList<>();
        if (monday.isSelected()) days.add(DayOfWeek.MONDAY.name());
        if (tuesday.isSelected()) days.add(DayOfWeek.TUESDAY.name());
        if (wednesday.isSelected()) days.add(DayOfWeek.WEDNESDAY.name());
        if (thursday.isSelected()) days.add(DayOfWeek.THURSDAY.name());
        if (friday.isSelected()) days.add(DayOfWeek.FRIDAY.name());
        if (saturday.isSelected()) days.add(DayOfWeek.SATURDAY.name());
        if (sunday.isSelected()) days.add(DayOfWeek.SUNDAY.name());
        return String.join(";", days);
    }

    private void setWorkingDays(String days) {
        String upper = days == null ? "" : days.toUpperCase();
        monday.setSelected(upper.contains("MONDAY"));
        tuesday.setSelected(upper.contains("TUESDAY"));
        wednesday.setSelected(upper.contains("WEDNESDAY"));
        thursday.setSelected(upper.contains("THURSDAY"));
        friday.setSelected(upper.contains("FRIDAY"));
        saturday.setSelected(upper.contains("SATURDAY"));
        sunday.setSelected(upper.contains("SUNDAY"));
    }

    private int durationMinutes() {
        return Integer.parseInt(String.valueOf(slotDuration.getSelectedItem()).replaceAll("\\D+", ""));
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
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(INPUT);
        combo.setFont(UITheme.FONT_SMALL);
        return combo;
    }

    private static JComboBox<String> timeCombo(String selected) {
        JComboBox<String> combo = combo(selected);
        LocalTime time = LocalTime.of(6, 0);
        while (!time.isAfter(LocalTime.of(22, 0))) {
            combo.addItem(time.format(TIME_FORMAT));
            time = time.plusMinutes(30);
        }
        combo.setSelectedItem(selected);
        return combo;
    }

    private static JCheckBox day(String text) {
        JCheckBox box = new JCheckBox(text);
        box.setOpaque(true);
        box.setBackground(INPUT);
        box.setForeground(UITheme.TEXT);
        box.setFont(UITheme.FONT_SMALL);
        box.setFocusPainted(false);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 8, 0, 8)));
        return box;
    }

    private HMSButton button(String text, Color color) {
        HMSButton button = new HMSButton(text);
        button.setBackground(color);
        button.setForeground(UITheme.TEXT);
        button.setFont(UITheme.FONT_SMALL);
        return button;
    }

    private void openDatePicker(JTextField target) {
        CustomDatePicker.show(target, null, LocalDate.now());
    }

    private static LocalDate parseDate(String value) {
        try { return LocalDate.parse(value, DATE_FORMAT); } catch (RuntimeException ex) { return null; }
    }

    private static LocalTime parseTime(String value) {
        return LocalTime.parse(value, TIME_FORMAT);
    }

    private static void select(JComboBox<String> combo, String value) {
        if (value == null || value.isBlank()) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (value.equalsIgnoreCase(combo.getItemAt(i))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
        combo.addItem(value);
        combo.setSelectedItem(value);
    }

    private static class CloseButton extends javax.swing.JButton {
        CloseButton() {
            super("x");
            setForeground(UITheme.MUTED);
            setFont(new Font("Segoe UI", Font.BOLD, 22));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }
}
