package gui.pages;

import gui.components.AppIcons;
import gui.components.HMSButton;
import gui.components.RoundedPanel;
import gui.dialogs.AddPatientDialog;
import model.Patient;
import net.miginfocom.swing.MigLayout;
import service.AppointmentService;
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
import java.awt.Color;
import java.awt.Component;
import java.awt.GridLayout;
import java.awt.Dimension;
import java.util.Comparator;
import java.util.List;

public class PatientPanel extends JPanel {
    private static final Color TABLE_BG = new Color(0x07, 0x1D, 0x33);
    private static final Color HEADER_BG = new Color(0x09, 0x2B, 0x4A);

    private final PatientService service;
    private final AppointmentService appointmentService;
    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField searchField = new JTextField();
    private final JComboBox<String> sortBy = new JComboBox<>(new String[]{"Sort By", "Name", "Name + ID", "Age", "ID"});
    private final JLabel idValue = valueLabel("-");
    private final JLabel nameValue = valueLabel("-");
    private final JLabel genderValue = valueLabel("-");
    private final JLabel ageValue = valueLabel("-");
    private final JLabel phoneValue = valueLabel("-");
    private final JLabel emailValue = valueLabel("-");
    private final JLabel addressValue = valueLabel("-");
    private final JLabel bloodValue = valueLabel("-");

    public PatientPanel(PatientService service) {
        this(service, null);
    }

    public PatientPanel(PatientService service, AppointmentService appointmentService) {
        this.service = service;
        this.appointmentService = appointmentService;
        setOpaque(false);
        setBorder(new EmptyBorder(12, 12, 12, 12));
        setLayout(new MigLayout("insets 0, gap 12, fill", "[grow]", "[48!][grow][150!]"));

        model = new DefaultTableModel(new Object[]{"ID", "Name", "Gender", "Age", "Phone", "Email", "Blood Group", "Address"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        styleTable();
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) updateDetails();
        });

        add(toolbar(), "grow, wrap");
        add(tablePanel(), "grow, wrap");
        add(detailPanel(), "grow");
        refresh(service.getAllPatients());
        if (table.getRowCount() > 0) table.setRowSelectionInterval(0, 0);
    }

    private JPanel toolbar() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new MigLayout("insets 8 10 8 10, gap 8", "[][][][][130!]push[190!][]", "[32!]"));

        HMSButton add = smallButton("Add Patient", AppIcons.plus());
        HMSButton edit = smallButton("Edit", AppIcons.edit());
        HMSButton delete = smallButton("Delete", AppIcons.delete());
        HMSButton refresh = smallButton("Refresh", AppIcons.refresh());
        HMSButton search = smallButton("", AppIcons.search());
        searchField.putClientProperty("JTextField.placeholderText", "Search...");
        searchField.setFont(UITheme.FONT_SMALL);

        add.addActionListener(e -> openAddPatientDialog());
        edit.addActionListener(e -> editSelected());
        delete.addActionListener(e -> deleteSelected());
        refresh.addActionListener(e -> refresh(service.getAllPatients()));
        sortBy.addActionListener(e -> sortPatients());
        search.addActionListener(e -> refresh(searchField.getText().isBlank() ? service.getAllPatients() : service.searchByName(searchField.getText())));

        panel.add(add, "h 32!");
        panel.add(edit, "h 32!");
        panel.add(delete, "h 32!");
        panel.add(refresh, "h 32!");
        styleSortCombo(sortBy);
        panel.add(sortBy, "w 130!, h 32!");
        panel.add(searchField, "growx, h 32!");
        panel.add(search, "w 36!, h 32!");
        return panel;
    }

    private void styleSortCombo(JComboBox<String> combo) {
        combo.setFont(UITheme.FONT_SMALL);
        combo.setForeground(UITheme.TEXT);
        combo.setBackground(UITheme.NAVY_3);
    }

    private void sortPatients() {
        String selected = String.valueOf(sortBy.getSelectedItem());
        List<Patient> patients = service.getAllPatients();
        switch (selected) {
            case "Name" -> refresh(service.sortByName());
            case "Name + ID" -> refresh(service.sortByNameThenId());
            case "Age" -> {
                patients.sort(Comparator.comparingInt(Patient::getAge));
                refresh(patients);
            }
            case "ID" -> {
                patients.sort(Comparator.comparing(Patient::getId, String.CASE_INSENSITIVE_ORDER));
                refresh(patients);
            }
            default -> refresh(patients);
        }
        if (table.getRowCount() > 0) table.setRowSelectionInterval(0, 0);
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
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setLayout(new java.awt.BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(TABLE_BG);
        panel.add(scroll);
        return panel;
    }

    private JPanel detailPanel() {
        RoundedPanel panel = new RoundedPanel(UITheme.CARD, 14);
        panel.setBorder(new EmptyBorder(12, 14, 12, 14));
        panel.setLayout(new java.awt.BorderLayout(0, 10));

        JLabel title = new JLabel("Patient Details");
        title.setForeground(UITheme.TEXT);
        title.setFont(UITheme.FONT_BOLD);

        JPanel details = new JPanel(new MigLayout("insets 0, gapx 30, gapy 8, fillx", "[70!][grow][80!][grow]", "[][][][]"));
        details.setOpaque(false);
        addDetail(details, "ID:", idValue, "Phone:", phoneValue);
        addDetail(details, "Name:", nameValue, "Email:", emailValue);
        addDetail(details, "Gender:", genderValue, "Address:", addressValue);
        addDetail(details, "Age:", ageValue, "Blood Group:", bloodValue);

        panel.add(title, java.awt.BorderLayout.NORTH);
        panel.add(details, java.awt.BorderLayout.CENTER);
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
        table.setRowHeight(30);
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

        int[] widths = {58, 120, 70, 44, 105, 160, 86, 180};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));
        header.setBackground(HEADER_BG);
        header.setForeground(UITheme.TEXT);
        header.setFont(UITheme.FONT_BOLD);
    }

    private void openDialog(Patient existing) {
        JTextField id = new JTextField(existing == null ? nextId() : existing.getId());
        JTextField name = new JTextField(existing == null ? "" : existing.getName());
        JComboBox<String> gender = new JComboBox<>(new String[]{"Male", "Female", "Other"});
        JTextField age = new JTextField(existing == null ? "" : String.valueOf(existing.getAge()));
        JTextField phone = new JTextField(existing == null ? "" : existing.getPhone());
        JTextField email = new JTextField(existing == null ? "" : existing.getEmail());
        JTextField blood = new JTextField(existing == null ? "" : existing.getBloodGroup());
        JTextField address = new JTextField(existing == null ? "" : existing.getAddress());
        if (existing != null) gender.setSelectedItem(existing.getGender());
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("ID")); form.add(id);
        form.add(new JLabel("Name")); form.add(name);
        form.add(new JLabel("Gender")); form.add(gender);
        form.add(new JLabel("Age")); form.add(age);
        form.add(new JLabel("Phone")); form.add(phone);
        form.add(new JLabel("Email")); form.add(email);
        form.add(new JLabel("Blood Group")); form.add(blood);
        form.add(new JLabel("Address")); form.add(address);
        int result = JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Patient" : "Edit Patient", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            Patient patient = new Patient(id.getText(), name.getText(), (String) gender.getSelectedItem(),
                    Integer.parseInt(age.getText()), phone.getText(), email.getText(), blood.getText(), address.getText());
            if (existing == null) service.addPatient(patient); else service.updatePatient(existing.getId(), patient);
            refresh(service.getAllPatients());
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row >= 0) service.searchById((String) model.getValueAt(row, 0)).ifPresent(this::openEditPatientDialog);
    }

    private void openAddPatientDialog() {
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new AddPatientDialog(owner, service, () -> {
            service.load();
            refresh(service.getAllPatients());
            if (table.getRowCount() > 0) {
                table.setRowSelectionInterval(table.getRowCount() - 1, table.getRowCount() - 1);
            }
        }).setVisible(true);
    }

    private void openEditPatientDialog(Patient patient) {
        java.awt.Window owner = javax.swing.SwingUtilities.getWindowAncestor(this);
        new AddPatientDialog(owner, service, patient, () -> {
            service.load();
            refresh(service.getAllPatients());
        }).setVisible(true);
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a patient to delete.");
            return;
        }

        String id = (String) model.getValueAt(row, 0);
        String name = (String) model.getValueAt(row, 1);
        String message = "Are you sure you want to delete this patient?";
        if (appointmentService != null && appointmentService.hasAppointmentsForPatient(id)) {
            message += "\n\nThis patient has appointments linked. They will also be deleted to prevent orphan records.";
        }
        int result = JOptionPane.showOptionDialog(this, message, "Delete Patient",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE, null,
                new Object[]{"Yes Delete", "Cancel"}, "Cancel");
        if (result == JOptionPane.YES_OPTION) {
            int linked = appointmentService == null ? 0 : appointmentService.deleteAppointmentsForPatient(id);
            if (service.deletePatientById(id)) {
                refresh(service.getAllPatients());
                JOptionPane.showMessageDialog(this,
                        linked > 0 ? name + " deleted successfully. " + linked + " linked appointment(s) were removed."
                                : "Patient deleted successfully.");
            }
        }
    }

    private void refresh(List<Patient> patients) {
        model.setRowCount(0);
        for (Patient p : patients) {
            model.addRow(new Object[]{p.getId(), p.getName(), p.getGender(), p.getAge(), p.getPhone(), p.getEmail(), p.getBloodGroup(), p.getAddress()});
        }
    }

    private void updateDetails() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) model.getValueAt(row, 0);
        service.searchById(id).ifPresent(patient -> {
            idValue.setText(patient.getId());
            nameValue.setText(patient.getName());
            genderValue.setText(patient.getGender());
            ageValue.setText(String.valueOf(patient.getAge()));
            phoneValue.setText(patient.getPhone());
            emailValue.setText(patient.getEmail());
            addressValue.setText(patient.getAddress());
            bloodValue.setText(patient.getBloodGroup());
        });
    }

    private String nextId() {
        return "P" + String.format("%03d", service.getAllPatients().size() + 1);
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
