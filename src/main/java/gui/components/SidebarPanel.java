package gui.components;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import utils.UITheme;

import javax.swing.Box;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.LinkedHashMap;
import java.util.Map;

public class SidebarPanel extends JPanel {
    private final Map<String, JButton> buttons = new LinkedHashMap<>();
    private final CardLayout cardLayout;
    private final JPanel content;
    public SidebarPanel(CardLayout cardLayout, JPanel content, Runnable logoutAction) {
        this.cardLayout = cardLayout;
        this.content = content;
        setLayout(new BorderLayout());
        setBackground(UITheme.SIDEBAR);
        setPreferredSize(new Dimension(190, 0));
        setMinimumSize(new Dimension(190, 0));
        setMaximumSize(new Dimension(190, Integer.MAX_VALUE));
        setBorder(UITheme.empty(14, 10, 14, 10));

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setOpaque(false);
        JLabel logo = new JLabel(AppIcons.createIcon("HOSPITAL", 27, UITheme.TEXT));
        JLabel title = new JLabel("<html><b style='font-size:22px;color:#FFFFFF'>HMS</b><br><span style='font-size:7px;color:#FFFFFF'>Hospital Management System</span></html>");
        title.setForeground(UITheme.TEXT);
        top.add(logo, BorderLayout.WEST);
        top.add(title, BorderLayout.CENTER);

        JPanel menu = new JPanel();
        menu.setOpaque(false);
        menu.setLayout(new javax.swing.BoxLayout(menu, javax.swing.BoxLayout.Y_AXIS));
        addNav(menu, "Dashboard", FontAwesomeSolid.TH_LARGE);
        addNav(menu, "Appointments", FontAwesomeSolid.CALENDAR_ALT);
        addNav(menu, "Patients", FontAwesomeSolid.USERS);
        addNav(menu, "Doctors", FontAwesomeSolid.USER_MD);
        addNav(menu, "Reports", FontAwesomeSolid.FILE_ALT);
        addNav(menu, "Settings", FontAwesomeSolid.COG);

        JButton logout = createNavButton("Logout", FontAwesomeSolid.POWER_OFF);
        logout.addActionListener(e -> logoutAction.run());

        add(top, BorderLayout.NORTH);
        add(menu, BorderLayout.CENTER);
        add(logout, BorderLayout.SOUTH);
        setActive("Dashboard");
    }

    private void addNav(JPanel menu, String name, Ikon icon) {
        JButton button = createNavButton(name, icon);
        button.addActionListener(e -> {
            cardLayout.show(content, name);
            setActive(name);
        });
        buttons.put(name, button);
        menu.add(Box.createVerticalStrut(8));
        menu.add(button);
    }

    private JButton createNavButton(String text, Ikon icon) {
        JButton button = new JButton(text, AppIcons.icon(icon));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(170, 38));
        button.setPreferredSize(new Dimension(170, 38));
        button.setHorizontalAlignment(JButton.LEFT);
        button.setIconTextGap(12);
        button.setFocusPainted(false);
        button.setForeground(UITheme.TEXT);
        button.setBackground(UITheme.SIDEBAR);
        button.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        button.setMargin(new Insets(6, 8, 6, 8));
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                if (!button.getBackground().equals(UITheme.ACCENT_DARK)) {
                    button.setBackground(UITheme.NAVY_3);
                }
            }
            @Override public void mouseExited(MouseEvent e) {
                if (!button.getBackground().equals(UITheme.ACCENT_DARK)) {
                    button.setBackground(UITheme.SIDEBAR);
                }
            }
        });
        return button;
    }

    public void setActive(String active) {
        buttons.forEach((name, button) -> {
            button.setBackground(name.equals(active) ? UITheme.ACCENT_DARK : UITheme.SIDEBAR);
            button.setForeground(UITheme.TEXT);
        });
    }
}
