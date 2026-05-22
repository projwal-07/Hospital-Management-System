package gui;

import gui.components.HeaderPanel;
import gui.components.RealTimeClock;
import gui.components.SidebarPanel;
import gui.pages.AppointmentPanel;
import gui.pages.DashboardPanel;
import gui.pages.DoctorPanel;
import gui.pages.PatientPanel;
import gui.pages.ReportPanel;
import gui.pages.SettingsPanel;
import service.HospitalContext;
import utils.UITheme;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Font;

/**
 * Main Swing application window that hosts the sidebar and all HMS pages.
 * Author: HMS Project Team
 * Date: 2026-05-22
 */
public class MainFrame extends JFrame {
    /**
     * Builds the main HMS desktop window using the shared service context.
     */
    public MainFrame(HospitalContext context) {
        super("HMS - Hospital Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 650);
        setMinimumSize(new java.awt.Dimension(1100, 650));
        setResizable(true);
        setExtendedState(JFrame.NORMAL);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.NAVY);
        CardLayout cards = new CardLayout();
        JPanel content = new JPanel(cards);
        content.setOpaque(false);

        content.add(wrap("Dashboard Overview", new DashboardPanel(context)), "Dashboard");
        content.add(new PatientPanel(context.patients(), context.appointments()), "Patients");
        content.add(doctorWrap(new DoctorPanel(context.doctors(), context.schedule())), "Doctors");
        content.add(wrap("Appointment Management", new AppointmentPanel(context.appointments(), context.patients(), context.doctors(), context.schedule())), "Appointments");
        content.add(new ReportPanel(context), "Reports");
        content.add(new SettingsPanel(), "Settings");

        SidebarPanel sidebar = new SidebarPanel(cards, content, () -> {
            dispose();
            new LoginFrame(context).setVisible(true);
        });

        root.add(sidebar, BorderLayout.WEST);
        root.add(content, BorderLayout.CENTER);
        setContentPane(root);
    }

    /**
     * Wraps a standard page with the common HMS header.
     */
    private JPanel wrap(String title, JPanel page) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(new HeaderPanel(title), BorderLayout.NORTH);
        panel.add(page, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Wraps the doctor page with the custom compact doctor header.
     */
    private JPanel doctorWrap(JPanel page) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setPreferredSize(new java.awt.Dimension(0, 55));
        header.setBorder(new EmptyBorder(12, 14, 8, 14));
        JLabel title = new JLabel("Doctor Management");
        title.setForeground(UITheme.TEXT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.add(title, BorderLayout.WEST);
        header.add(new RealTimeClock(), BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);
        panel.add(page, BorderLayout.CENTER);
        return panel;
    }
}
