package gui.dialogs;

import gui.components.AppIcons;
import gui.components.CustomDatePicker;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import model.Patient;
import net.miginfocom.swing.MigLayout;
import service.PatientService;
import utils.UITheme;

import javax.swing.BorderFactory;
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
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Window;
import java.time.LocalDate;
import java.time.Period;

public class AddPatientDialog extends JDialog {
    private static final Color MODAL = new Color(0x06, 0x1A, 0x2F);
    private static final Color PANEL = new Color(0x09, 0x23, 0x3F);
    private static final Color INPUT = new Color(0x07, 0x1D, 0x33);
    private static final Color BLUE = new Color(0x28, 0x64, 0xC9);
    private static final Color RED = new Color(0xDC, 0x35, 0x45);
    private static final Color REQUIRED = new Color(0xFF, 0x5A, 0x5F);

    private final PatientService service;
    private final Runnable afterSave;
    private final Patient editingPatient;
    private final boolean editMode;
    private final JTextField id = field("Enter patient ID");
    private final JTextField name = field("Enter full name");
    private final JComboBox<String> gender = combo("Select gender", "Male", "Female", "Other");
    private final JTextField dob = field("Select date of birth");
    private final JTextField age = field("Enter age");
    private final JTextField phone = field("Enter phone number");
    private final JTextField email = field("Enter email address");
    private final JComboBox<String> blood = combo("Select blood group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    private final JTextField unitNumber = field("Unit / House No");
    private final JTextField building = field("Building / Floor");
    private final JTextField street = field("Street Name");
    private final JTextField suburb = field("Suburb / City");
    private final JTextField state = field("State");
    private final JTextField postalCode = field("Postal Code");
    private final JComboBox<String> country = combo("Country", "Australia", "United States", "United Kingdom", "India", "Canada");

    public AddPatientDialog(Window owner, PatientService service, Runnable afterSave) {
        this(owner, service, null, afterSave);
    }

    public AddPatientDialog(Window owner, PatientService service, Patient editingPatient, Runnable afterSave) {
        super(owner, editingPatient == null ? "Add New Patient" : "Edit Patient", ModalityType.APPLICATION_MODAL);
        this.service = service;
        this.afterSave = afterSave;
        this.editingPatient = editingPatient;
        this.editMode = editingPatient != null;
        setUndecorated(true);
        setSize(500, 640);
        setLocationRelativeTo(owner);
        setContentPane(content());
        if (editMode) {
            fillPatient(editingPatient);
        }
    }

    private JPanel content() {
        RoundedPanel root = new RoundedPanel(MODAL, 14);
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 18, 16, 18));
        root.add(header(), BorderLayout.NORTH);
        root.add(scrollBody(), BorderLayout.CENTER);
        root.add(footer(), BorderLayout.SOUTH);
        return root;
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

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout(12, 0));
        panel.setOpaque(false);
        JLabel icon = new JLabel(AppIcons.createIcon("USER_PLUS", 26, UITheme.TEXT), SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(BLUE);
        icon.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel title = new JLabel("<html><b style='font-size:16px;color:white'>" + (editMode ? "Edit Patient" : "Add New Patient") + "</b><br><span style='font-size:11px;color:#B8C7D9'>" + (editMode ? "Update patient details" : "Enter patient details to register a new patient") + "</span></html>");
        JButtonX close = new JButtonX();
        close.addActionListener(e -> dispose());
        panel.add(icon, BorderLayout.WEST);
        panel.add(title, BorderLayout.CENTER);
        panel.add(close, BorderLayout.EAST);
        return panel;
    }

    private JPanel formCard() {
        RoundedPanel card = new RoundedPanel(PANEL, 10);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(12, 12, 12, 12)));
        card.setLayout(new MigLayout("insets 0, gapy 10, fillx", "[112!][grow][72!]", "[]"));
        JLabel section = new JLabel("Patient Information", AppIcons.users(), SwingConstants.LEFT);
        section.setForeground(UITheme.TEXT);
        section.setFont(UITheme.FONT_BOLD);
        card.add(section, "span 3, wrap");
        id.setText(editMode ? editingPatient.getId() : nextPatientId());
        card.add(label("Patient ID", true));
        card.add(id, "growx, h 30!");
        HMSButton auto = button("Auto ID", BLUE);
        auto.addActionListener(e -> id.setText(nextPatientId()));
        card.add(auto, "w 72!, h 30!, wrap");
        addRow(card, "Full Name", name, true, "span 2, growx");
        addRow(card, "Gender", gender, true, "span 2, growx");
        addDateRow(card);
        addRow(card, "Age", age, true, "span 2, growx");
        addRow(card, "Phone Number", phone, true, "span 2, growx");
        addRow(card, "Email", email, false, "span 2, growx");
        addRow(card, "Blood Group", blood, false, "span 2, growx");
        JLabel addressTitle = new JLabel("Address Information");
        addressTitle.setForeground(UITheme.TEXT);
        addressTitle.setFont(UITheme.FONT_BOLD);
        card.add(addressTitle, "span 3, gaptop 4, wrap");
        JPanel addressPanel = new JPanel(new MigLayout("insets 0, gap 8, fillx", "[grow][grow]", "[][][][]"));
        addressPanel.setOpaque(false);
        addressPanel.add(addressField("Unit / House No *", unitNumber), "growx");
        addressPanel.add(addressField("Building / Floor", building), "growx, wrap");
        addressPanel.add(addressField("Street Name *", street), "growx");
        addressPanel.add(addressField("Suburb / City *", suburb), "growx, wrap");
        addressPanel.add(addressField("State *", state), "growx");
        addressPanel.add(addressField("Postal Code *", postalCode), "growx, wrap");
        addressPanel.add(addressField("Country *", country), "span 2, growx");
        card.add(addressPanel, "span 3, growx, wrap");
        return card;
    }

    private JPanel footer() {
        JPanel panel = new JPanel(new MigLayout("insets 0, gap 10", "push[][]", "[34!]"));
        panel.setOpaque(false);
        HMSButton cancel = button("Cancel", RED);
        cancel.setIcon(AppIcons.createIcon("TIMES", 13, UITheme.TEXT));
        cancel.setForeground(UITheme.TEXT);
        cancel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cancel.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                cancel.setBackground(new Color(0xB9, 0x1C, 0x1C));
            }

            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                cancel.setBackground(RED);
            }
        });
        cancel.addActionListener(e -> dispose());
        HMSButton save = button(editMode ? "Update Patient" : "Save Patient", BLUE);
        save.setIcon(AppIcons.createIcon("SAVE", 13, UITheme.TEXT));
        save.addActionListener(e -> savePatient());
        panel.add(cancel, "w 90!, h 34!");
        panel.add(save, "w 125!, h 34!");
        return panel;
    }

    private void addRow(JPanel card, String label, java.awt.Component input, boolean required, String constraints) {
        card.add(label(label, required));
        card.add(input, constraints + ", h 30!, wrap");
    }

    private JPanel addressField(String label, java.awt.Component input) {
        JPanel panel = new JPanel(new MigLayout("insets 0, gapy 3, fillx", "[grow]", "[][30!]"));
        panel.setOpaque(false);
        boolean required = label.contains("*");
        panel.add(label(label.replace(" *", ""), required), "wrap");
        panel.add(input, "growx, h 30!");
        return panel;
    }

    private void addDateRow(JPanel card) {
        card.add(label("Date of Birth", true));
        RoundedPanel picker = new RoundedPanel(INPUT, 7);
        picker.setLayout(new BorderLayout(4, 0));
        picker.setBorder(BorderFactory.createLineBorder(UITheme.BORDER));
        picker.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dob.setEditable(false);
        dob.setFocusable(false);
        dob.setBorder(new EmptyBorder(0, 10, 0, 10));
        dob.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        dob.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                openDatePicker();
            }
        });
        HMSButton calendar = button("", INPUT);
        calendar.setIcon(AppIcons.calendar());
        calendar.setBorderPainted(false);
        calendar.setContentAreaFilled(false);
        calendar.addActionListener(e -> openDatePicker());
        picker.add(dob, BorderLayout.CENTER);
        picker.add(calendar, BorderLayout.EAST);
        card.add(picker, "span 2, growx, h 30!, wrap");
    }

    private JLabel label(String text, boolean required) {
        JLabel label = new JLabel(text + (required ? " *" : ""));
        label.setForeground(required ? REQUIRED : UITheme.TEXT);
        label.setFont(UITheme.FONT_SMALL);
        return label;
    }

    private JTextField field(String placeholder) {
        JTextField field = new JTextField();
        field.putClientProperty("JTextField.placeholderText", placeholder);
        field.setFont(UITheme.FONT_SMALL);
        field.setForeground(UITheme.TEXT);
        field.setBackground(INPUT);
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(UITheme.BORDER), new EmptyBorder(0, 10, 0, 10)));
        return field;
    }

    private JComboBox<String> combo(String first, String... values) {
        JComboBox<String> combo = new JComboBox<>();
        combo.addItem(first);
        for (String value : values) combo.addItem(value);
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

    private void savePatient() {
        if (id.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Patient ID cannot be empty.");
            return;
        }
        if (name.getText().isBlank() || !name.getText().trim().matches("[A-Za-z ]+")) {
            JOptionPane.showMessageDialog(this, "Please enter full name.");
            return;
        }
        if (gender.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Please select gender.");
            return;
        }
        if (dob.getText().isBlank()) {
            JOptionPane.showMessageDialog(this, "Please select date of birth.");
            return;
        }
        if (!age.getText().trim().matches("\\d+") || Integer.parseInt(age.getText().trim()) <= 0) {
            JOptionPane.showMessageDialog(this, "Please enter a valid age.");
            return;
        }
        if (!phone.getText().trim().matches("\\d{10}")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.");
            return;
        }
        if (!email.getText().isBlank() && (!email.getText().contains("@") || !email.getText().contains("."))) {
            JOptionPane.showMessageDialog(this, "Invalid email address.");
            return;
        }
        if (!editMode && service.getAllPatients().stream().anyMatch(patient -> patient.getId().equalsIgnoreCase(id.getText().trim()))) {
            JOptionPane.showMessageDialog(this, "Patient ID already exists.");
            return;
        }
        if (editMode && !editingPatient.getId().equalsIgnoreCase(id.getText().trim())
                && service.getAllPatients().stream().anyMatch(patient -> patient.getId().equalsIgnoreCase(id.getText().trim()))) {
            JOptionPane.showMessageDialog(this, "Patient ID already exists.");
            return;
        }
        if (unitNumber.getText().isBlank() || street.getText().isBlank() || suburb.getText().isBlank()
                || state.getText().isBlank() || postalCode.getText().isBlank() || country.getSelectedIndex() == 0
                || !postalCode.getText().trim().matches("\\d+")) {
            JOptionPane.showMessageDialog(this, "Please complete required address fields.");
            return;
        }
        try {
            String address = formattedAddress();
            Patient patient = new Patient(id.getText().trim(), name.getText().trim(), String.valueOf(gender.getSelectedItem()),
                    Integer.parseInt(age.getText().trim()), phone.getText().trim(), email.getText().trim(),
                    blood.getSelectedIndex() == 0 ? "" : String.valueOf(blood.getSelectedItem()), address);
            if (editMode) {
                service.updatePatient(editingPatient.getId(), patient);
            } else {
                service.addPatient(patient);
            }
            if (afterSave != null) afterSave.run();
            JOptionPane.showMessageDialog(this, editMode ? "Patient updated successfully." : "Patient added successfully.");
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number.");
        }
    }

    private void fillPatient(Patient patient) {
        id.setText(patient.getId());
        name.setText(patient.getName());
        gender.setSelectedItem(patient.getGender());
        age.setText(String.valueOf(patient.getAge()));
        phone.setText(patient.getPhone());
        email.setText(patient.getEmail());
        if (patient.getBloodGroup() != null && !patient.getBloodGroup().isBlank()) {
            blood.setSelectedItem(patient.getBloodGroup());
        }
        String[] parts = patient.getAddress() == null ? new String[0] : patient.getAddress().split(",");
        if (parts.length > 0) unitNumber.setText(parts[0].trim());
        if (parts.length > 1) street.setText(parts[1].trim());
        if (parts.length > 2) suburb.setText(parts[2].trim());
        if (parts.length > 3) state.setText(parts[3].trim().replaceAll("\\s*\\d+.*", ""));
        if (parts.length > 4) country.setSelectedItem(parts[4].trim());
    }

    private String formattedAddress() {
        StringBuilder builder = new StringBuilder();
        builder.append(unitNumber.getText().trim()).append(", ");
        if (!building.getText().isBlank()) builder.append(building.getText().trim()).append(", ");
        builder.append(street.getText().trim()).append(", ")
                .append(suburb.getText().trim()).append(", ")
                .append(state.getText().trim()).append(" ")
                .append(postalCode.getText().trim()).append(", ")
                .append(country.getSelectedItem());
        return builder.toString();
    }

    private void openDatePicker() {
        CustomDatePicker.show(dob, null, LocalDate.now(),
                date -> age.setText(String.valueOf(Math.max(0, Period.between(date, LocalDate.now()).getYears()))));
    }

    private String nextPatientId() {
        int max = service.getAllPatients().stream()
                .map(Patient::getId)
                .filter(v -> v.matches("P\\d+"))
                .mapToInt(v -> Integer.parseInt(v.substring(1)))
                .max().orElse(0);
        return String.format("P%03d", max + 1);
    }

    private static class JButtonX extends javax.swing.JButton {
        JButtonX() {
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
