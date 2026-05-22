package gui;

import gui.components.HMSButton;
import gui.components.RoundedPanel;
import net.miginfocom.swing.MigLayout;
import service.HospitalContext;
import utils.UITheme;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class LoginFrame extends JFrame {
    private final JTextField username = new JTextField("admin");
    private final JPasswordField password = new JPasswordField("admin");
    private final HospitalContext context;

    public LoginFrame(HospitalContext context) {
        super("HMS - Hospital Management System");
        this.context = context;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(920, 600);
        setLocationRelativeTo(null);
        setContentPane(new BackgroundPanel());

        RoundedPanel card = new RoundedPanel(new Color(10, 35, 65, 238), 18);
        card.setLayout(new MigLayout("insets 34, fillx", "[grow]", "[][]28[][]18[]"));

        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        JLabel plus = new PlusBadge();
        JLabel logo = new JLabel("HMS");
        logo.setForeground(UITheme.TEXT);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 34));
        brand.add(plus, BorderLayout.WEST);
        brand.add(logo, BorderLayout.CENTER);

        JLabel subtitle = new JLabel("Hospital Management System");
        subtitle.setForeground(UITheme.MUTED);
        subtitle.setFont(UITheme.FONT_SMALL);
        username.putClientProperty("JTextField.placeholderText", "Username");
        password.putClientProperty("JTextField.placeholderText", "Password");

        HMSButton login = new HMSButton("Login");
        JButton exit = new HMSButton("Exit");
        login.addActionListener(e -> login());
        exit.addActionListener(e -> System.exit(0));

        card.add(brand, "center, wrap");
        card.add(subtitle, "center, wrap");
        card.add(username, "growx, h 40!, wrap");
        card.add(password, "growx, h 40!, wrap");
        card.add(login, "growx, split 2");
        card.add(exit, "growx");

        getContentPane().setLayout(new MigLayout("fill", "[center]", "[center]"));
        getContentPane().add(card, "w 390!, h 390!");
    }

    private void login() {
        if ("admin".equalsIgnoreCase(username.getText()) && "admin".equals(new String(password.getPassword()))) {
            dispose();
            new MainFrame(context).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Use username admin and password admin for the demo.");
        }
    }

    private static class BackgroundPanel extends JPanel {
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setPaint(new GradientPaint(0, 0, new Color(1, 14, 30), getWidth(), getHeight(), new Color(8, 52, 98)));
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
    }

    private static class PlusBadge extends JLabel {
        PlusBadge() {
            setPreferredSize(new Dimension(48, 48));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(UITheme.ACCENT_DARK);
            g2.fillRoundRect(0, 0, 48, 48, 8, 8);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(20, 10, 8, 28, 4, 4);
            g2.fillRoundRect(10, 20, 28, 8, 4, 4);
            g2.dispose();
        }
    }
}
