package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/*
 * AdminDashboard
 * --------------
 * Shows the numbers for the whole college:
 *   - 4 count cards
 *   - Activity-wise Participation (bar chart)
 *   - Department-wise Participation (donut chart, short names like CSE)
 *   - Recent Registrations (full width table, green "Registered" status)
 *
 * All boxes use rounded corners.
 * RoundBorder (your own class) draws the rounded outline.
 * RoundPanel / RoundButton (small classes at the bottom of the
 * "ROUND SHAPES" section below) fill the rounded background.
 *
 * Open it from Login with:  new AdminDashboard(name, userId);
 */
public class AdminDashboard extends JFrame {

    private final String username;
    private final int adminId;

    // HOD / IE Faculty / Faculty In-charge (decides the side menu)
    private final AdminRole role;

    // Colours used all over the page
    private final Color NAVY = new Color(9, 42, 80);
    private final Color BLUE = new Color(35, 105, 190);
    private final Color BG = new Color(244, 248, 253);
    private final Color TEXT = new Color(20, 53, 95);
    private final Color LINE = new Color(215, 228, 245);

    // The 4 colours used for bars and donut slices
    private final Color[] CHART_COLORS = {
        new Color(30, 115, 235),   // blue
        new Color(30, 165, 85),    // green
        new Color(145, 75, 210),   // purple
        new Color(255, 150, 30)    // orange
    };

    // Labels whose text is changed after reading the database
    private JLabel studentsValue;
    private JLabel activitiesValue;
    private JLabel registrationsValue;
    private JLabel participatedValue;

    private BarChart activityChart;
    private DonutChart departmentChart;
    private JPanel departmentLegend;
    private DefaultTableModel tableModel;

    public AdminDashboard(String username, int adminId) {
        this.username = username;
        this.adminId = adminId;
        this.role = AdminRole.load(adminId);

        setTitle("CampusPulse - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadDashboardData();

        setVisible(true);
    }

    // ---------------------------------------------------------
    // ROUND SHAPES
    // ---------------------------------------------------------

    // A panel whose background is a rounded box
    // (use together with RoundBorder for the outline)
    class RoundPanel extends JPanel {
        private final int radius;

        RoundPanel(LayoutManager layout, Color background, int radius) {
            super(layout);
            this.radius = radius;
            setBackground(background);
            setOpaque(false);   // so the corners stay see-through
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // A button whose background is a rounded box
    class RoundButton extends JButton {
        private final int radius;

        RoundButton(String text, int radius) {
            super(text);
            this.radius = radius;
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(new Cursor(Cursor.HAND_CURSOR));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), radius, radius);
            g2.dispose();
            super.paintComponent(g);   // draws the text / icon on top
        }
    }

    // ---------------------------------------------------------
    // SHORT DEPARTMENT NAMES
    // Computer Science -> CSE, Electronics and Communication -> ECE ...
    // To add one more department, add one more "else if" line.
    // ---------------------------------------------------------
    private String shortDepartment(String full) {
        if (full == null || full.trim().isEmpty()) {
            return "N/A";
        }

        String d = full.trim().toUpperCase();

        if (d.contains("ARTIFICIAL") && d.contains("DATA")) {
            return "AIDS";
        } else if (d.contains("ARTIFICIAL") && d.contains("MACHINE")) {
            return "AIML";
        } else if (d.contains("COMPUTER SCIENCE")) {
            return "CSE";
        } else if (d.contains("ELECTRICAL")) {
            return "EEE";
        } else if (d.contains("COMMUNICATION")) {
            return "ECE";
        } else if (d.contains("INFORMATION TECHNOLOGY")) {
            return "IT";
        } else if (d.contains("MECHANICAL")) {
            return "MECH";
        } else if (d.contains("CIVIL")) {
            return "CIVIL";
        } else if (d.length() <= 5) {
            return d;   // already short, like "cse" -> "CSE"
        }

        return full.trim();   // unknown department: keep the full name
    }

    // ---------------------------------------------------------
    // IMAGE LOADING (same as the other pages)
    // ---------------------------------------------------------

    // Loads an image and turns every visible pixel WHITE
    private ImageIcon loadWhiteIcon(String path, int size) {
        URL imageURL = getClass().getResource(path);
        if (imageURL == null) {
            return null;   // image file not found
        }

        Image original = new ImageIcon(imageURL).getImage();

        BufferedImage img = new BufferedImage(
            size, size, BufferedImage.TYPE_INT_ARGB
        );
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(
            RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC
        );
        g2.drawImage(original, 0, 0, size, size, null);
        g2.dispose();

        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                int pixel = img.getRGB(x, y);
                int alpha = pixel >>> 24;
                img.setRGB(x, y, (alpha << 24) | 0xFFFFFF);
            }
        }
        return new ImageIcon(img);
    }

    // ---------------------------------------------------------
    // SIDEBAR
    // ---------------------------------------------------------
    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(265, 0));
        sidebar.setBackground(NAVY);

        // Logo, name and the small tagline under it
        JLabel logo = new JLabel("CampusPulse");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));
        logo.setForeground(Color.WHITE);
        logo.setIcon(loadWhiteIcon("/images/cp_logo.png", 40));
        logo.setIconTextGap(12);

        JLabel tagline = new JLabel("Connect \u00B7 Participate \u00B7 Achieve");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tagline.setForeground(new Color(140, 175, 215));

        JPanel logoBox = new JPanel(new GridLayout(2, 1, 0, 4));
        logoBox.setBackground(NAVY);
        logoBox.setBorder(new EmptyBorder(22, 18, 18, 8));
        logoBox.add(logo);
        logoBox.add(tagline);
        sidebar.add(logoBox, BorderLayout.NORTH);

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

        // A null icon path means "use the small symbol instead"
        // The menu depends on the category of the admin
        // (see AdminRole.menu)
        for (String name : role.menu()) {
            addMenu(menu, name, AdminRole.iconFor(name),
                    name.equals("Dashboard"));
        }

        sidebar.add(menu, BorderLayout.CENTER);

        // Logout button at the bottom
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(NAVY);
        bottom.setBorder(new EmptyBorder(10, 12, 25, 12));

        JButton logout = createMenuButton(
            "Logout", "/images/cp_logout.png", false
        );
        logout.addActionListener(e -> {
            int option = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
            );
            if (option == JOptionPane.YES_OPTION) {
                dispose();
                new Login().setVisible(true);
            }
        });
        bottom.add(logout, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        return sidebar;
    }


    private void addMenu(
    	    JPanel panel, String name, String iconPath, boolean selected
    	) {
    	    JButton button = createMenuButton(name, iconPath, selected);

    	    button.addActionListener(e -> {
    	        if ("Dashboard".equals(name)) {
    	            loadDashboardData();   // already here: just refresh
    	        } else {
    	            AdminPage.openPage(this, name, username, adminId);
    	        }
    	    });

    	    panel.add(button);
    	    panel.add(Box.createVerticalStrut(8));
    	}

    private void openPage(JFrame page) {

        // Hide the dashboard while the selected page is open.
        setVisible(false);

        // Show the selected page.
        page.setVisible(true);

        // Return to dashboard when the selected page is closed.
        page.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        page.addWindowListener(new WindowAdapter() {

            @Override
            public void windowClosed(WindowEvent e) {

                setVisible(true);
                loadDashboardData();
            }
        });
    }    private JButton createMenuButton(
        String name, String iconPath, boolean selected
    ) {
        // Rounded menu button
        JButton button = new RoundButton("", 18);
        button.setLayout(new BorderLayout(13, 0));
        button.setBackground(selected ? new Color(39, 105, 180) : NAVY);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(240, 48));

        // Rounded outline using your RoundBorder class
        // (light outline on the selected menu, invisible on the others)
        Color outline = selected ? new Color(110, 165, 230) : NAVY;
        button.setBorder(new RoundBorder(outline, 18));
        button.setBorderPainted(true);

        // Icon: white image if the file exists, otherwise a white symbol
        JLabel iconLabel;
        ImageIcon icon = (iconPath == null) ? null : loadWhiteIcon(iconPath, 23);
        if (icon != null) {
            iconLabel = new JLabel(icon);
        } else {
            iconLabel = createFallbackIcon(name);
        }
        iconLabel.setPreferredSize(new Dimension(25, 25));

        JLabel textLabel = new JLabel(name);
        textLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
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

    // Small white symbol, used when there is no image file
    private JLabel createFallbackIcon(String name) {
        String symbol = "\u25CF";
        if (name.equals("Dashboard")) symbol = "\u2302";
        else if (name.equals("Students")) symbol = "\u263A";
        else if (name.equals("Office Bearers")) symbol = "\u265F";
        else if (name.equals("Participation Reports")) symbol = "\u2637";
        else if (name.equals("Club Approvals")) symbol = "\u2714";
        else if (name.equals("My Profile")) symbol = "\u263A";
        else if (name.equals("Logout")) symbol = "\u21AA";

        JLabel label = new JLabel(symbol, SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        label.setForeground(Color.WHITE);
        return label;
    }

    private void showNotConnected(String page) {
        JOptionPane.showMessageDialog(
            this,
            page + " page is not connected yet.",
            "CampusPulse",
            JOptionPane.INFORMATION_MESSAGE
        );
    }

    // ---------------------------------------------------------
    // MAIN CONTENT
    // ---------------------------------------------------------
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        main.add(createTopBar(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setBackground(BG);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(new EmptyBorder(15, 18, 18, 18));

        content.add(createStatistics());
        content.add(Box.createVerticalStrut(16));
        content.add(createChartsRow());
        content.add(Box.createVerticalStrut(16));
        content.add(createRecentRegistrations());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // TOP BAR: title + welcome text on the left, date + avatar on the right
    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 70));
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(8, 25, 8, 25)
        ));

        JLabel pageTitle = new JLabel("Admin Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        pageTitle.setForeground(NAVY);

        JLabel welcome = new JLabel("Welcome back, " + username + "!");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcome.setForeground(Color.GRAY);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(pageTitle);
        titleBox.add(welcome);

        // Right side: today's date, avatar, name and role
        JLabel dateLabel = new JLabel(
            new SimpleDateFormat("dd MMM yyyy").format(new Date())
        );
        dateLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        dateLabel.setForeground(NAVY);

        String firstLetter = username.isEmpty()
            ? "?" : username.substring(0, 1).toUpperCase();

        JLabel letter = new JLabel(firstLetter, SwingConstants.CENTER);
        letter.setFont(new Font("Segoe UI", Font.BOLD, 18));
        letter.setForeground(Color.WHITE);

        // Round avatar (radius 42 on a 42 x 42 box = a circle)
        JPanel avatar = new RoundPanel(new GridBagLayout(), BLUE, 42);
        avatar.setPreferredSize(new Dimension(42, 42));
        avatar.add(letter);

        JPanel avatarHolder = new JPanel(new GridBagLayout());
        avatarHolder.setOpaque(false);
        avatarHolder.add(avatar);

        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(NAVY);

        JLabel roleLabel = new JLabel(role.label());
        roleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        roleLabel.setForeground(Color.GRAY);

        JPanel nameBox = new JPanel(new GridLayout(2, 1));
        nameBox.setOpaque(false);
        nameBox.add(nameLabel);
        nameBox.add(roleLabel);

        JPanel userBox = new JPanel(new BorderLayout(12, 0));
        userBox.setOpaque(false);
        userBox.add(avatarHolder, BorderLayout.WEST);
        userBox.add(nameBox, BorderLayout.CENTER);

        JPanel rightBox = new JPanel(new BorderLayout(30, 0));
        rightBox.setOpaque(false);
        rightBox.add(dateLabel, BorderLayout.WEST);
        rightBox.add(userBox, BorderLayout.CENTER);

        top.add(titleBox, BorderLayout.WEST);
        top.add(rightBox, BorderLayout.EAST);

        return top;
    }

    // ---------------------------------------------------------
    // STATISTICS CARDS
    // ---------------------------------------------------------
    private JPanel createStatistics() {
        JPanel cards = new JPanel(new GridLayout(1, 4, 16, 0));
        cards.setBackground(BG);
        cards.setPreferredSize(new Dimension(0, 115));
        cards.setMinimumSize(new Dimension(0, 115));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 115));

        studentsValue = new JLabel("0");
        activitiesValue = new JLabel("0");
        registrationsValue = new JLabel("0");
        participatedValue = new JLabel("0");

        cards.add(createStatCard(
            "\u263A", "Total Students", studentsValue,
            new Color(218, 237, 255), new Color(30, 110, 205)
        ));
        cards.add(createStatCard(
            "\u25A3", "Total Activities", activitiesValue,
            new Color(218, 247, 230), new Color(20, 165, 105)
        ));
        cards.add(createStatCard(
            "\u2637", "Total Registrations", registrationsValue,
            new Color(239, 226, 255), new Color(145, 75, 205)
        ));
        cards.add(createStatCard(
            "\u2605", "Participated Students", participatedValue,
            new Color(255, 233, 211), new Color(235, 125, 45)
        ));

        return cards;
    }

    private JPanel createStatCard(
        String symbol, String title, JLabel value,
        Color background, Color accent
    ) {
        // Rounded card: coloured fill + RoundBorder outline
        JPanel card = new RoundPanel(new BorderLayout(14, 0), background, 26);
        card.setBorder(new CompoundBorder(
            new RoundBorder(accent, 26),
            new EmptyBorder(2, 4, 2, 4)
        ));

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 25));
        icon.setForeground(Color.WHITE);

        // Rounded square behind the icon
        JPanel iconBox = new RoundPanel(new GridBagLayout(), accent, 18);
        iconBox.setPreferredSize(new Dimension(52, 52));
        iconBox.add(icon);

        // Holder keeps the icon box square
        JPanel iconHolder = new JPanel(new GridBagLayout());
        iconHolder.setOpaque(false);
        iconHolder.add(iconBox);

        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        value.setForeground(NAVY);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heading.setForeground(TEXT);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(value);
        text.add(heading);

        card.add(iconHolder, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    // ---------------------------------------------------------
    // SECTION BOX (rounded white box, navy heading + button + body)
    // ---------------------------------------------------------
    private JPanel createSection(
        String title, String symbol, String buttonText,
        ActionListener action, JComponent body
    ) {
        // Outer rounded box
        JPanel section = new RoundPanel(new BorderLayout(0, 8), Color.WHITE, 26);
        section.setBorder(new RoundBorder(LINE, 26));

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 20));
        icon.setForeground(Color.WHITE);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(Color.WHITE);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(icon);
        left.add(heading);

        // Rounded (pill shaped) button
        JButton button = new RoundButton(buttonText, 30);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);
        button.setBorder(new EmptyBorder(7, 16, 7, 16));
        button.addActionListener(action);

        // Rounded navy heading bar
        JPanel header = new RoundPanel(new BorderLayout(), NAVY, 20);
        header.setBorder(new EmptyBorder(8, 14, 8, 14));
        header.add(left, BorderLayout.WEST);
        header.add(button, BorderLayout.EAST);

        section.add(header, BorderLayout.NORTH);
        section.add(body, BorderLayout.CENTER);
        return section;
    }

    // ---------------------------------------------------------
    // CHARTS ROW (bar chart + donut chart)
    // ---------------------------------------------------------
    private JPanel createChartsRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 16, 0));
        row.setBackground(BG);
        row.setPreferredSize(new Dimension(0, 350));
        row.setMinimumSize(new Dimension(0, 350));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

        // Bar chart
        activityChart = new BarChart();
        row.add(createSection(
            "Activity-wise Participation", "\u2637", "View Details  \u2192",
            e -> showNotConnected("Participation Reports"),
            activityChart
        ));

        // Donut chart on the left, legend on the right
        departmentChart = new DonutChart();

        departmentLegend = new JPanel();
        departmentLegend.setLayout(
            new BoxLayout(departmentLegend, BoxLayout.Y_AXIS)
        );
        departmentLegend.setBackground(Color.WHITE);

        JPanel legendHolder = new JPanel(new GridBagLayout());
        legendHolder.setBackground(Color.WHITE);
        legendHolder.add(departmentLegend);

        JPanel donutBody = new JPanel(new GridLayout(1, 2, 10, 0));
        donutBody.setBackground(Color.WHITE);
        donutBody.setBorder(new EmptyBorder(5, 5, 5, 5));
        donutBody.add(departmentChart);
        donutBody.add(legendHolder);

        row.add(createSection(
            "Department-wise Participation", "\u25D4", "View Details  \u2192",
            e -> showNotConnected("Participation Reports"),
            donutBody
        ));

        return row;
    }

    // ---------------------------------------------------------
    // BAR CHART  (looks like the reference picture)
    //   - "Registrations" title on the left side
    //   - numbers 0, 25, 50 ... on the y-axis
    //   - number above every bar
    //   - long names (Paper Presentation) go on 2 lines
    // ---------------------------------------------------------
    class BarChart extends JPanel {
        private String[] names = new String[0];
        private int[] values = new int[0];

        BarChart() {
            setBackground(Color.WHITE);
        }

        public void setData(String[] names, int[] values) {
            this.names = names;
            this.values = values;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            // Free space around the chart
            int left = 80;     // space for the title + y-axis numbers
            int right = 25;
            int top = 35;
            int bottom = 60;   // space for the names under the bars

            int chartWidth = getWidth() - left - right;
            int chartHeight = getHeight() - top - bottom;
            if (chartWidth < 50 || chartHeight < 50) {
                g2.dispose();
                return;
            }

            if (names.length == 0) {
                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                g2.drawString("No registrations yet.", left, top + 30);
                g2.dispose();
                return;
            }

            // ----- "Registrations" title, turned sideways -----
            g2.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g2.setColor(TEXT);
            FontMetrics fm = g2.getFontMetrics();
            String axisTitle = "Registrations";
            Graphics2D sideways = (Graphics2D) g2.create();
            sideways.translate(20, top + chartHeight / 2);
            sideways.rotate(-Math.PI / 2);
            sideways.drawString(
                axisTitle, -fm.stringWidth(axisTitle) / 2, 0
            );
            sideways.dispose();

            // Biggest value, rounded up to a multiple of 25 (for the y-axis)
            int biggest = 0;
            for (int i = 0; i < values.length; i++) {
                if (values[i] > biggest) biggest = values[i];
            }
            int axisMax = ((biggest / 25) + 1) * 25;

            // ----- Horizontal grid lines with numbers (5 steps) -----
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            fm = g2.getFontMetrics();
            for (int i = 0; i <= 5; i++) {
                int number = axisMax * i / 5;
                int y = top + chartHeight - (chartHeight * i / 5);

                g2.setColor(LINE);
                g2.drawLine(left, y, left + chartWidth, y);

                g2.setColor(TEXT);
                String label = String.valueOf(number);
                g2.drawString(
                    label, left - 10 - fm.stringWidth(label), y + 4
                );
            }

            // ----- The bars -----
            int slot = chartWidth / names.length;
            int barWidth = slot * 6 / 10;   // bar takes 60% of its slot

            for (int i = 0; i < names.length; i++) {
                int barHeight =
                    (int) ((double) values[i] / axisMax * chartHeight);
                int x = left + slot * i + (slot - barWidth) / 2;
                int y = top + chartHeight - barHeight;

                g2.setColor(CHART_COLORS[i % CHART_COLORS.length]);
                g2.fillRect(x, y, barWidth, barHeight);

                // number above the bar
                g2.setColor(TEXT);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
                fm = g2.getFontMetrics();
                String number = String.valueOf(values[i]);
                g2.drawString(
                    number, x + (barWidth - fm.stringWidth(number)) / 2, y - 6
                );

                // name below the bar
                // If the name is long and has a space, split it in 2 lines
                String line1 = names[i];
                String line2 = "";
                int space = line1.lastIndexOf(' ');
                if (line1.length() > 10 && space > 0) {
                    line2 = line1.substring(space + 1);
                    line1 = line1.substring(0, space);
                }

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                fm = g2.getFontMetrics();
                int centerX = left + slot * i + slot / 2;
                int nameY = top + chartHeight + 20;

                g2.drawString(
                    line1, centerX - fm.stringWidth(line1) / 2, nameY
                );
                if (!line2.isEmpty()) {
                    g2.drawString(
                        line2, centerX - fm.stringWidth(line2) / 2, nameY + 16
                    );
                }
            }

            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // DONUT CHART
    // ---------------------------------------------------------
    class DonutChart extends JPanel {
        private int[] values = new int[0];
        private int total = 0;

        DonutChart() {
            setBackground(Color.WHITE);
        }

        public void setData(int[] values) {
            this.values = values;
            this.total = 0;
            for (int i = 0; i < values.length; i++) {
                this.total = this.total + values[i];
            }
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON
            );

            int ringWidth = 45;
            int size = Math.min(getWidth(), getHeight()) - 40 - ringWidth;
            if (size < 20) {
                g2.dispose();
                return;
            }
            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            g2.setStroke(new BasicStroke(ringWidth));

            if (total == 0) {
                // empty light ring
                g2.setColor(new Color(218, 234, 250));
                g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));
            } else {
                // one slice for every department (starts at the top)
                double start = 90;
                for (int i = 0; i < values.length; i++) {
                    double angle = 360.0 * values[i] / total;
                    g2.setColor(CHART_COLORS[i % CHART_COLORS.length]);
                    g2.draw(new Arc2D.Double(
                        x, y, size, size, start, -angle, Arc2D.OPEN
                    ));
                    start = start - angle;
                }
            }

            // Total in the middle
            g2.setColor(NAVY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 26));
            FontMetrics fm = g2.getFontMetrics();
            String number = String.valueOf(total);
            g2.drawString(
                number, (getWidth() - fm.stringWidth(number)) / 2,
                getHeight() / 2 + 2
            );

            g2.setColor(TEXT);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            fm = g2.getFontMetrics();
            g2.drawString(
                "Total", (getWidth() - fm.stringWidth("Total")) / 2,
                getHeight() / 2 + 20
            );

            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // RECENT REGISTRATIONS TABLE (full width)
    // ---------------------------------------------------------
    private JPanel createRecentRegistrations() {
        String[] columns = {
            "Student Name", "Register Number", "Department",
            "Activity", "Registration Date", "Status"
        };

        // A table whose cells cannot be edited
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable table = new JTable(tableModel);
        table.setRowHeight(44);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Visible lines between rows AND columns
        table.setShowGrid(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.setGridColor(LINE);

        table.setSelectionBackground(new Color(222, 239, 255));
        table.setSelectionForeground(TEXT);

        // Header (the first row with the column names)
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());

        // Normal cells: text with a little space on the left
        table.setDefaultRenderer(Object.class, new CellRenderer());

        // The Status column (index 5) shows a green rounded label
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new StatusRenderer());

        // Column widths (the table stretches to the full width)
        int[] widths = {220, 180, 150, 220, 180, 150};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new LineBorder(LINE, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel section = createSection(
            "Recent Registrations", "\u2637", "View All  \u2192",
            e -> showNotConnected("Registrations"),
            scroll
        );

        // Height: heading bar + column names + 3 rows + rounded border space
        section.setPreferredSize(new Dimension(0, 285));
        section.setMinimumSize(new Dimension(0, 285));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE, 285));
        return section;
    }

    // Draws the column names (light blue background, lines between them)
    class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
            setBackground(new Color(238, 244, 252));
            setForeground(TEXT);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 1, LINE),
                new EmptyBorder(0, 14, 0, 8)
            ));
        }

        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            setText(value == null ? "" : value.toString());
            return this;
        }
    }

    // Draws normal cells (text with space on the left)
    class CellRenderer extends DefaultTableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            super.getTableCellRendererComponent(
                table, value, isSelected, false, row, column
            );
            setBorder(new EmptyBorder(0, 14, 0, 8));
            return this;
        }
    }

    // The small rounded label used in the Status column
    class StatusLabel extends JLabel {
        private final Color fill;

        StatusLabel(String text, Color fill, Color textColor) {
            super(text);
            this.fill = fill;
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.PLAIN, 13));
            setBorder(new EmptyBorder(4, 14, 4, 14));
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                             getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);   // draws the text on top
        }
    }

    // Chooses the colour of the Status label
    class StatusRenderer implements TableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            String status = value == null ? "" : value.toString();

            // Default: grey
            Color fill = new Color(230, 233, 238);
            Color textColor = new Color(90, 100, 115);

            if (status.equals("Registered")) {          // green
                fill = new Color(208, 244, 222);
                textColor = new Color(20, 130, 70);
            } else if (status.equals("Completed")) {    // blue
                fill = new Color(214, 232, 255);
                textColor = new Color(30, 90, 175);
            } else if (status.equals("Cancelled")) {    // red
                fill = new Color(255, 223, 223);
                textColor = new Color(190, 40, 40);
            }

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
            cell.setBackground(
                isSelected ? table.getSelectionBackground() : Color.WHITE
            );
            cell.add(new StatusLabel(status, fill, textColor));
            return cell;
        }
    }

    // ---------------------------------------------------------
    // READING THE DATABASE
    // ---------------------------------------------------------

    // Runs a "SELECT COUNT(...)" query and returns the number
    private int getCount(String sql) throws SQLException {
        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private void loadDashboardData() {
        try {
            loadCounts();
            loadActivityChart();
            loadDepartmentChart();
            loadRecentRegistrations();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Unable to load dashboard data.\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }

    // The 4 numbers on the cards
    private void loadCounts() throws SQLException {
        studentsValue.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM STUDENT_DETAILS"
        )));

        activitiesValue.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM ACTIVITY"
        )));

        registrationsValue.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM REGISTRATION " +
            "WHERE REGISTRATION_STATUS <> 'CANCELLED'"
        )));

        // COMPLETED means the student attended
        participatedValue.setText(String.valueOf(getCount(
            "SELECT COUNT(DISTINCT STUDENT_ID) FROM REGISTRATION " +
            "WHERE REGISTRATION_STATUS = 'COMPLETED'"
        )));
    }

    // Bar chart: the 4 activities with the most registrations
    private void loadActivityChart() throws SQLException {
        String sql =
            "SELECT * FROM (" +
            " SELECT a.NAME AS ACT_NAME, COUNT(*) AS TOTAL " +
            " FROM REGISTRATION r JOIN ACTIVITY a " +
            " ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            " WHERE r.REGISTRATION_STATUS <> 'CANCELLED' " +
            " GROUP BY a.NAME ORDER BY TOTAL DESC" +
            ") WHERE ROWNUM <= 4";

        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                names.add(rs.getString("ACT_NAME"));
                counts.add(rs.getInt("TOTAL"));
            }
        }

        // Copy the lists into simple arrays for the chart
        String[] nameArray = new String[names.size()];
        int[] valueArray = new int[counts.size()];
        for (int i = 0; i < names.size(); i++) {
            nameArray[i] = names.get(i);
            valueArray[i] = counts.get(i);
        }
        activityChart.setData(nameArray, valueArray);
    }

    // Donut chart: the 4 departments with the most registrations
    // Department names are shortened (Computer Science -> CSE)
    private void loadDepartmentChart() throws SQLException {
        String sql =
            " SELECT NVL(s.DEPARTMENT, 'Not set') AS DEPT, COUNT(*) AS TOTAL " +
            " FROM REGISTRATION r JOIN STUDENT_DETAILS s " +
            " ON r.STUDENT_ID = s.USER_ID " +
            " WHERE r.REGISTRATION_STATUS <> 'CANCELLED' " +
            " GROUP BY s.DEPARTMENT";

        ArrayList<String> names = new ArrayList<String>();
        ArrayList<Integer> counts = new ArrayList<Integer>();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String shortName = shortDepartment(rs.getString("DEPT"));
                int number = rs.getInt("TOTAL");

                // If "CSE" is already in the list, just add to its count
                // (this joins "CSE" and "Computer Science" into one slice)
                int index = names.indexOf(shortName);
                if (index == -1) {
                    names.add(shortName);
                    counts.add(number);
                } else {
                    counts.set(index, counts.get(index) + number);
                }
            }
        }

        // Put the biggest department first (simple bubble sort)
        for (int i = 0; i < names.size() - 1; i++) {
            for (int j = 0; j < names.size() - 1 - i; j++) {
                if (counts.get(j) < counts.get(j + 1)) {
                    String tempName = names.get(j);
                    names.set(j, names.get(j + 1));
                    names.set(j + 1, tempName);

                    int tempCount = counts.get(j);
                    counts.set(j, counts.get(j + 1));
                    counts.set(j + 1, tempCount);
                }
            }
        }

        // Keep only the top 4 departments
        while (names.size() > 4) {
            names.remove(names.size() - 1);
            counts.remove(counts.size() - 1);
        }

        int total = 0;
        int[] valueArray = new int[counts.size()];
        for (int i = 0; i < counts.size(); i++) {
            valueArray[i] = counts.get(i);
            total = total + counts.get(i);
        }
        departmentChart.setData(valueArray);

        // Rebuild the legend:  (dot)  CSE  -  120 (29%)
        departmentLegend.removeAll();

        for (int i = 0; i < names.size(); i++) {
            long percent = Math.round(100.0 * counts.get(i) / total);

            JLabel dot = new JLabel("\u25CF");
            dot.setFont(new Font("Segoe UI Symbol", Font.PLAIN, 20));
            dot.setForeground(CHART_COLORS[i % CHART_COLORS.length]);

            // Fixed width so the "-" signs line up under each other
            JLabel nameLabel = new JLabel(names.get(i));
            nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            nameLabel.setForeground(TEXT);
            nameLabel.setPreferredSize(new Dimension(60, 24));

            JLabel valueLabel = new JLabel(
                "\u2013   " + counts.get(i) + " (" + percent + "%)"
            );
            valueLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            valueLabel.setForeground(TEXT);

            JPanel line = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
            line.setBackground(Color.WHITE);
            line.add(dot);
            line.add(nameLabel);
            line.add(valueLabel);
            departmentLegend.add(line);
        }

        departmentLegend.revalidate();
        departmentLegend.repaint();
    }

    // Table: the 3 newest registrations
    private void loadRecentRegistrations() throws SQLException {
        String sql =
            "SELECT * FROM (" +
            " SELECT u.NAME AS STUDENT_NAME, s.REGISTER_NUMBER, " +
            "        s.DEPARTMENT, a.NAME AS ACT_NAME, " +
            "        r.REGISTRATION_DATE, r.REGISTRATION_STATUS " +
            " FROM REGISTRATION r " +
            " JOIN USERS u ON r.STUDENT_ID = u.USER_ID " +
            " JOIN STUDENT_DETAILS s ON r.STUDENT_ID = s.USER_ID " +
            " JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            " ORDER BY r.REGISTRATION_DATE DESC, r.REGISTRATION_ID DESC" +
            ") WHERE ROWNUM <= 3";

        tableModel.setRowCount(0);   // remove the old rows

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Date date = rs.getTimestamp("REGISTRATION_DATE");
                String dateText = date == null ? ""
                    : new SimpleDateFormat("dd MMM yyyy").format(date);

                // REGISTERED -> Registered
                String status = rs.getString("REGISTRATION_STATUS");
                if (status != null && status.length() > 1) {
                    status = status.substring(0, 1)
                        + status.substring(1).toLowerCase();
                }

                tableModel.addRow(new Object[] {
                    rs.getString("STUDENT_NAME"),
                    rs.getString("REGISTER_NUMBER"),
                    shortDepartment(rs.getString("DEPARTMENT")),
                    rs.getString("ACT_NAME"),
                    dateText,
                    status
                });
            }
        }
    }

    // ---------------------------------------------------------
    // TESTING
    // ---------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new AdminDashboard("Admin", 1)
        );
    }
}
