package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * The left navy menu bar, shared by EVERY page (Dashboard, Opportunities,
 * My Registrations, Achievements, Clubs, My Profile ...).
 * Change the menu here once and all pages are updated.
 *
 * Usage inside a page:
 *     add(new CampusSidebar(this, username, studentId, "Clubs & Organizations"),
 *         BorderLayout.WEST);
 *
 * Office Bearers automatically get an extra "Manage Club" menu.
 */
public class CampusSidebar extends JPanel {

    private final JFrame owner;          // the page that shows this menu
    private final String username;
    private final int studentId;
    private final String selectedMenu;   // the menu that is highlighted

    private boolean isOfficeBearer = false;
    private Runnable selectedAction;     // optional: what to do when the selected menu is clicked

    private final Color NAVY = new Color(9, 42, 80);

    public CampusSidebar(JFrame owner, String username, int studentId,
                         String selectedMenu) {
        super(new BorderLayout());
        this.owner = owner;
        this.username = username;
        this.studentId = studentId;
        this.selectedMenu = selectedMenu;

        checkRole();

        setPreferredSize(new Dimension(265, 0));
        setBackground(NAVY);

        // Graduation cap logo (light version for the navy background) + name
        JPanel logoBox = new JPanel();
        logoBox.setLayout(new BoxLayout(logoBox, BoxLayout.X_AXIS));
        logoBox.setBackground(NAVY);
        logoBox.setBorder(new EmptyBorder(20, 18, 18, 8));

        GradCapLogo cap = new GradCapLogo(50, true);
        cap.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel logoText = new JLabel("CampusPulse");
        logoText.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logoText.setForeground(Color.WHITE);
        logoText.setAlignmentY(Component.CENTER_ALIGNMENT);

        logoBox.add(cap);
        logoBox.add(Box.createHorizontalStrut(10));
        logoBox.add(logoText);
        add(logoBox, BorderLayout.NORTH);

        // Menu buttons
        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(NAVY);
        menu.setBorder(new EmptyBorder(5, 12, 10, 12));

        JLabel caption = new JLabel("MAIN MENU");
        caption.setFont(new Font("Segoe UI", Font.BOLD, 11));
        caption.setForeground(new Color(140, 175, 215));
        caption.setAlignmentX(Component.LEFT_ALIGNMENT);
        caption.setBorder(new EmptyBorder(0, 8, 10, 0));
        menu.add(caption);

        addMenu(menu, "Dashboard");
        if (isOfficeBearer) {
            addMenu(menu, "Manage Club");     // only Office Bearers see this
        }
        addMenu(menu, "Opportunities & Activities");
        addMenu(menu, "My Registrations");
        addMenu(menu, "Achievements & Certificates");
        addMenu(menu, "Clubs & Organizations");
        addMenu(menu, "My Profile");

        add(menu, BorderLayout.CENTER);

        // Logout button at the bottom
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(NAVY);
        bottom.setBorder(new EmptyBorder(10, 12, 25, 12));

        JButton logout = createMenuButton("Logout", false);
        logout.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                owner,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );
            if (option == JOptionPane.YES_OPTION) {
                owner.dispose();
                new Login().setVisible(true);
            }
        });
        bottom.add(logout, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Optional: run something when the already-selected menu is clicked
     *  (the Dashboard uses this to refresh its data). */
    public void setOnSelectedClick(Runnable action) {
        this.selectedAction = action;
    }

    // ---------------------------------------------------------
    // ROLE CHECK (Office Bearer sees "Manage Club")
    // ---------------------------------------------------------
    private void checkRole() {
        if (studentId <= 0) return;

        String sql = "SELECT ROLE FROM USERS WHERE USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("ROLE");
                    if (role != null && role.toUpperCase().contains("OFFICE")) {
                        isOfficeBearer = true;
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ---------------------------------------------------------
    // MENU BUTTONS
    // ---------------------------------------------------------
    private void addMenu(JPanel panel, String name) {
        boolean selected = name.equals(selectedMenu);
        JButton button = createMenuButton(name, selected);
        button.addActionListener(e -> goTo(name));
        panel.add(button);
        panel.add(Box.createVerticalStrut(8));
    }

    // Opens the page that belongs to the clicked menu
    private void goTo(String page) {
        // Already on this page -> nothing to open
        if (page.equals(selectedMenu) && !(owner instanceof ClubPage)) {
            if (selectedAction != null) selectedAction.run();
            return;
        }

        owner.dispose();   // close the current page, then open the new one

        if (page.equals("Dashboard")) {
            new StudentDashboard(username, studentId);
        } else if (page.equals("Manage Club")) {
            new ManageClub(username, studentId);
        } else if (page.equals("Opportunities & Activities")) {
            new OpportunitiesActivities(username, studentId);
        } else if (page.equals("My Registrations")) {
            new MyRegistrations(username, studentId);
        } else if (page.equals("Achievements & Certificates")) {
            new AchievementsCertificates(username, studentId);
        } else if (page.equals("Clubs & Organizations")) {
            new ClubsOrganizations(username, studentId);
        } else if (page.equals("My Profile")) {
            new MyProfile(username, studentId);
        }
    }

    // Chooses the icon drawing for each menu name
    private String iconTypeFor(String name) {
        switch (name) {
            case "Dashboard":                   return "home";
            case "Manage Club":                 return "sliders";
            case "Opportunities & Activities":  return "calendar";
            case "My Registrations":            return "clipboard";
            case "Achievements & Certificates": return "star";
            case "Clubs & Organizations":       return "group";
            case "My Profile":                  return "user";
            case "Logout":                      return "logout";
            default:                            return "dot";
        }
    }

    private JButton createMenuButton(String name, boolean selected) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout(14, 0));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(selected ? new Color(39, 105, 180) : NAVY);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(240, 48));

        // Small white bar on the left side of the selected menu
        Color barColor = selected ? Color.WHITE : button.getBackground();
        button.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, barColor),
            new EmptyBorder(10, 12, 10, 10)
        ));

        // Clean white line icon (drawn in code, always sharp)
        JLabel iconLabel = new JLabel(
            new MenuIcon(iconTypeFor(name), 24, Color.WHITE)
        );
        iconLabel.setPreferredSize(new Dimension(26, 26));

        JLabel textLabel = new JLabel(name);
        textLabel.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 14));
        textLabel.setForeground(Color.WHITE);

        button.add(iconLabel, BorderLayout.WEST);
        button.add(textLabel, BorderLayout.CENTER);

        // Hover effect
        button.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!selected) button.setBackground(new Color(24, 70, 120));
            }

            public void mouseExited(MouseEvent e) {
                if (!selected) button.setBackground(NAVY);
            }
        });

        return button;
    }
}
