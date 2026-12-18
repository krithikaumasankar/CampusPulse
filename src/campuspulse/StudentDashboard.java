package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Arc2D;
import java.net.URL;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class StudentDashboard extends JFrame {

    private final String username;
    private final int studentId;

    // Colours used all over the page
    private final Color NAVY = new Color(9, 42, 80);
    private final Color BLUE = new Color(35, 105, 190);
    private final Color BG = new Color(244, 248, 253);
    private final Color TEXT = new Color(20, 53, 95);
    private final Color LINE = new Color(215, 228, 245);

    // Labels whose text is changed after reading the database
    private JLabel upcomingValue;
    private JLabel registeredValue;
    private JLabel achievementsValue;
    private JLabel eventsValue;
    private JLabel hackathonsValue;
    private JLabel workshopsValue;
    private JLabel competitionsValue;

    private DonutChart participationChart;
    private JPanel recentList;

    // true when the logged-in user is an Office Bearer
    private boolean isOfficeBearer = false;

    public StudentDashboard(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        checkRole();   // finds out if this user is an Office Bearer

        setTitle("CampusPulse - Student Dashboard");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Shared left menu (same class is used by every page)
        CampusSidebar sidebar = new CampusSidebar(this, username, studentId, "Dashboard");
        sidebar.setOnSelectedClick(this::loadDashboardData);   // clicking Dashboard refreshes it
        add(sidebar, BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        if (studentId <= 0) {
            JOptionPane.showMessageDialog(
                this,
                "A valid logged-in student USER_ID is required.",
                "Student ID Required",
                JOptionPane.WARNING_MESSAGE
            );
        } else {
            loadDashboardData();
        }

        setVisible(true);
    }

    // ---------------------------------------------------------
    // ROLE CHECK
    // ---------------------------------------------------------

    // Reads the ROLE of the logged-in user from the USERS table.
    // If the role contains the word OFFICE (OFFICE_BEARER or Office Bearer),
    // the Office Bearer dashboard is shown. Otherwise the student dashboard.
    private void checkRole() {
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

    // Makes a colour lighter (used for soft icon backgrounds)
    private Color lighten(Color c) {
        int r = 255 - (255 - c.getRed()) / 6;
        int g = 255 - (255 - c.getGreen()) / 6;
        int b = 255 - (255 - c.getBlue()) / 6;
        return new Color(r, g, b);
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

        content.add(createHeroBanner());
        content.add(Box.createVerticalStrut(18));
        content.add(createStatistics());
        content.add(Box.createVerticalStrut(18));
        content.add(createLowerSection());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // TOP BAR
    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 70));
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(8, 25, 8, 25)
        ));

        // Left side: page title and today's date
        JLabel pageTitle = new JLabel("Student Dashboard");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        pageTitle.setForeground(NAVY);

        JLabel dateLabel = new JLabel(
            new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date())
        );
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(pageTitle);
        titleBox.add(dateLabel);

        // Right side: avatar with first letter + name + role
        String firstLetter = username.isEmpty()
            ? "?" : username.substring(0, 1).toUpperCase();

        JLabel avatar = new JLabel(firstLetter, SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 18));
        avatar.setForeground(Color.WHITE);
        avatar.setOpaque(true);
        avatar.setBackground(BLUE);
        avatar.setPreferredSize(new Dimension(42, 42));

        JPanel avatarHolder = new JPanel(new GridBagLayout());
        avatarHolder.setOpaque(false);
        avatarHolder.add(avatar);

        JLabel nameLabel = new JLabel(username);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        nameLabel.setForeground(NAVY);

        // shows "Office Bearer" or "Student"
        JLabel roleLabel = new JLabel(isOfficeBearer ? "Office Bearer" : "Student");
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

        top.add(titleBox, BorderLayout.WEST);
        top.add(userBox, BorderLayout.EAST);

        return top;
    }

    // ---------------------------------------------------------
    // HERO BANNER
    // ---------------------------------------------------------
    private JPanel createHeroBanner() {
        HeroPanel hero = new HeroPanel();
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 210));
        hero.setMinimumSize(new Dimension(0, 210));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        // Greeting changes with the time of the day
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greeting = "Good evening";
        if (hour < 12) {
            greeting = "Good morning";
        } else if (hour < 17) {
            greeting = "Good afternoon";
        }

        JPanel welcomeBox = new JPanel();
        welcomeBox.setLayout(new BoxLayout(welcomeBox, BoxLayout.Y_AXIS));
        welcomeBox.setBackground(Color.WHITE);
        welcomeBox.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, BLUE),
            new EmptyBorder(18, 22, 18, 28)
        ));

        JLabel greetingLabel = new JLabel(greeting.toUpperCase());
        greetingLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        greetingLabel.setForeground(BLUE);

        JLabel welcome = new JLabel("Welcome back, " + username + "!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcome.setForeground(NAVY);

        JLabel description = new JLabel(
            "Explore opportunities, participate in activities"
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description.setForeground(TEXT);

        JLabel description2 = new JLabel("and track your achievements.");
        description2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        description2.setForeground(TEXT);

        welcomeBox.add(greetingLabel);
        welcomeBox.add(Box.createVerticalStrut(6));
        welcomeBox.add(welcome);
        welcomeBox.add(Box.createVerticalStrut(8));
        welcomeBox.add(description);
        welcomeBox.add(description2);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(30, 24, 30, 0));
        left.add(welcomeBox, BorderLayout.WEST);

        hero.add(left, BorderLayout.WEST);
        return hero;
    }

    // Draws the college photo so it always fills the banner
    class HeroPanel extends JPanel {
        private Image collegeImage;

        HeroPanel() {
            URL imageURL = getClass().getResource(
                "/images/convention_center.png"
            );
            if (imageURL != null) {
                collegeImage = new ImageIcon(imageURL).getImage();
            } else {
                System.out.println(
                    "College image not found: /images/convention_center.png"
                );
            }
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            if (collegeImage != null) {
                int panelWidth = getWidth();
                int panelHeight = getHeight();
                int imageWidth = collegeImage.getWidth(this);
                int imageHeight = collegeImage.getHeight(this);

                if (imageWidth > 0 && imageHeight > 0) {
                    double scale = Math.max(
                        (double) panelWidth / imageWidth,
                        (double) panelHeight / imageHeight
                    );
                    int scaledWidth = (int) (imageWidth * scale);
                    int scaledHeight = (int) (imageHeight * scale);
                    int x = (panelWidth - scaledWidth) / 2;
                    int y = (panelHeight - scaledHeight) / 2;

                    g2.setRenderingHint(
                        RenderingHints.KEY_INTERPOLATION,
                        RenderingHints.VALUE_INTERPOLATION_BICUBIC
                    );
                    g2.drawImage(
                        collegeImage, x, y, scaledWidth, scaledHeight, this
                    );
                }
            } else {
                g2.setColor(new Color(190, 220, 245));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(NAVY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
                g2.drawString(
                    "MEPCO SCHLENK ENGINEERING COLLEGE", 30, 100
                );
            }
            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // STATISTICS CARDS  (Surveys card removed)
    // ---------------------------------------------------------
    private JPanel createStatistics() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setBackground(BG);
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

        cards.add(createStatCard(
            "\u25A3", "Upcoming Events", "0",
            new Color(218, 237, 255), new Color(30, 110, 205)
        ));
        cards.add(createStatCard(
            "\u263A", "Registered Events", "0",
            new Color(218, 247, 230), new Color(20, 165, 105)
        ));
        cards.add(createStatCard(
            "\u2605", "Achievements", "0",
            new Color(239, 226, 255), new Color(145, 75, 205)
        ));

        return cards;
    }

    private JPanel createStatCard(
        String symbol, String title, String number,
        Color background, Color accent
    ) {
        JPanel card = new JPanel(new BorderLayout(14, 5));
        card.setBackground(background);
        // coloured line at the bottom of every card
        card.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 4, 0, accent),
            new EmptyBorder(15, 16, 8, 12)
        ));

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 25));
        icon.setForeground(Color.WHITE);
        icon.setOpaque(true);
        icon.setBackground(accent);
        icon.setPreferredSize(new Dimension(52, 52));

        // Put the icon in a holder so it stays square at the top
        JPanel iconHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        iconHolder.setOpaque(false);
        iconHolder.add(icon);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heading.setForeground(TEXT);

        JLabel value = new JLabel(number);
        value.setFont(new Font("Segoe UI", Font.BOLD, 30));
        value.setForeground(NAVY);

        if (title.equals("Upcoming Events")) upcomingValue = value;
        else if (title.equals("Registered Events")) registeredValue = value;
        else if (title.equals("Achievements")) achievementsValue = value;

        text.add(heading);
        text.add(Box.createVerticalStrut(3));
        text.add(value);

        card.add(iconHolder, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);

        return card;
    }

    // ---------------------------------------------------------
    // LOWER SECTION
    // ---------------------------------------------------------
    private JPanel createLowerSection() {
        JPanel lower = new JPanel(new GridLayout(1, 2, 16, 0));
        lower.setBackground(BG);
        lower.setPreferredSize(new Dimension(0, 360));
        lower.setMinimumSize(new Dimension(0, 360));
        lower.setMaximumSize(new Dimension(Integer.MAX_VALUE, 360));

        lower.add(createParticipationPanel());
        lower.add(createRecentActivitiesPanel());

        return lower;
    }

    private JPanel createParticipationPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new BorderLayout(10, 15));

        JLabel title = new JLabel("Monthly Participation Tracker");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(NAVY);

        JLabel month = new JLabel(
            new SimpleDateFormat("MMMM yyyy").format(new Date())
        );
        month.setFont(new Font("Segoe UI", Font.BOLD, 12));
        month.setForeground(BLUE);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(month, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        JPanel details = new JPanel(new GridLayout(4, 1, 8, 8));
        details.setOpaque(false);

        eventsValue = new JLabel("0 attended");
        hackathonsValue = new JLabel("0 attended");
        workshopsValue = new JLabel("0 attended");
        competitionsValue = new JLabel("0 attended");

        details.add(createTrackerItem(
            "Events", eventsValue, new Color(222, 239, 255),
            new Color(35, 115, 210)
        ));
        details.add(createTrackerItem(
            "Hackathons", hackathonsValue, new Color(255, 229, 237),
            new Color(225, 75, 105)
        ));
        details.add(createTrackerItem(
            "Workshops", workshopsValue, new Color(220, 248, 235),
            new Color(30, 165, 110)
        ));
        details.add(createTrackerItem(
            "Competitions", competitionsValue, new Color(242, 231, 255),
            new Color(145, 80, 200)
        ));

        participationChart = new DonutChart(0, 0);

        JPanel center = new JPanel(new GridLayout(1, 2, 12, 0));
        center.setOpaque(false);
        center.add(participationChart);
        center.add(details);

        panel.add(center, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createTrackerItem(
        String title, JLabel value, Color background, Color accent
    ) {
        JPanel item = new JPanel(new BorderLayout(0, 4));
        item.setBackground(background);
        // coloured bar on the left side
        item.setBorder(new CompoundBorder(
            new MatteBorder(0, 5, 0, 0, accent),
            new EmptyBorder(9, 12, 9, 10)
        ));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 13));
        heading.setForeground(TEXT);

        value.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        value.setForeground(accent);

        item.add(heading, BorderLayout.NORTH);
        item.add(value, BorderLayout.CENTER);
        return item;
    }

    // ---------------------------------------------------------
    // DONUT CHART
    // ---------------------------------------------------------
    class DonutChart extends JPanel {
        private int attended;
        private int registered;

        DonutChart(int attended, int registered) {
            this.attended = attended;
            this.registered = registered;
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(180, 220));
        }

        public void setValues(int attended, int registered) {
            this.attended = attended;
            this.registered = registered;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int size = Math.min(getWidth(), getHeight()) - 35;
            if (size < 20) {
                g2.dispose();
                return;
            }

            int x = (getWidth() - size) / 2;
            int y = (getHeight() - size) / 2;

            // Light ring (full circle)
            g2.setStroke(new BasicStroke(
                18, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND
            ));
            g2.setColor(new Color(218, 234, 250));
            g2.draw(new Arc2D.Double(x, y, size, size, 0, 360, Arc2D.OPEN));

            // Blue ring (attended part)
            double angle = registered <= 0
                ? 0
                : 360.0 * attended / registered;
            if (angle > 0) {
                g2.setColor(BLUE);
                g2.draw(new Arc2D.Double(
                    x, y, size, size, 90, -angle, Arc2D.OPEN
                ));
            }

            // Text in the middle
            g2.setColor(NAVY);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 24));
            String value = attended + "/" + registered;
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(
                value,
                (getWidth() - fm.stringWidth(value)) / 2,
                getHeight() / 2 + 2
            );

            g2.setColor(TEXT);
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            String label = "Attended";
            fm = g2.getFontMetrics();
            g2.drawString(
                label,
                (getWidth() - fm.stringWidth(label)) / 2,
                getHeight() / 2 + 23
            );

            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // RECENT ACTIVITIES
    // ---------------------------------------------------------
    private JPanel createRecentActivitiesPanel() {
        JPanel panel = createWhitePanel();
        panel.setLayout(new BorderLayout(10, 12));

        JLabel title = new JLabel("Recent Activities");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(NAVY);

        JButton refresh = new JButton("Refresh");
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 11));
        refresh.setForeground(Color.WHITE);
        refresh.setBackground(BLUE);
        refresh.setOpaque(true);
        refresh.setBorderPainted(false);
        refresh.setFocusPainted(false);
        refresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        refresh.setBorder(new EmptyBorder(6, 14, 6, 14));
        refresh.addActionListener(e -> refreshRecentActivities());

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(refresh, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        recentList = new JPanel();
        recentList.setBackground(Color.WHITE);
        recentList.setLayout(new BoxLayout(recentList, BoxLayout.Y_AXIS));

        JScrollPane scroll = new JScrollPane(recentList);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private void refreshRecentActivities() {
        if (recentList == null || studentId <= 0) return;

        recentList.removeAll();

        String sql =
            "SELECT * FROM (" +
            " SELECT 'Registration' AS ITEM_TYPE, a.NAME AS ITEM_NAME, " +
            "        r.REGISTRATION_DATE AS ITEM_DATE " +
            " FROM REGISTRATION r JOIN ACTIVITY a " +
            " ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            " WHERE r.STUDENT_ID = ? " +
            " UNION ALL " +
            " SELECT 'Achievement' AS ITEM_TYPE, rec.TITLE AS ITEM_NAME, " +
            "        NVL(rec.ACHIEVEMENT_DATE, SYSDATE) AS ITEM_DATE " +
            " FROM STUDENT_RECORD rec " +
            " WHERE rec.STUDENT_ID = ? " +
            " AND rec.VERIFICATION_STATUS = 'APPROVED' " +
            ") ORDER BY ITEM_DATE DESC";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setInt(2, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;

                while (rs.next() && count < 8) {
                    String type = rs.getString("ITEM_TYPE");
                    String name = rs.getString("ITEM_NAME");
                    Date date = rs.getTimestamp("ITEM_DATE");

                    String dateText = date == null ? ""
                        : new SimpleDateFormat("MMMM dd, yyyy").format(date);

                    Color accent = new Color(35, 115, 210);
                    String symbol = "\u25A3";

                    if ("Achievement".equals(type)) {
                        accent = new Color(145, 75, 205);
                        symbol = "\u2605";
                    }

                    addRecentItem(
                        recentList, symbol, type + ": " + name, dateText, accent
                    );
                    count++;
                }

                if (count == 0) {
                    JLabel empty = new JLabel("No recent activities found.");
                    empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    empty.setForeground(Color.GRAY);
                    empty.setBorder(new EmptyBorder(20, 5, 0, 0));
                    recentList.add(empty);
                }
            }

        } catch (SQLException ex) {
            recentList.add(new JLabel("Unable to load recent activities."));
            ex.printStackTrace();
        }

        recentList.revalidate();
        recentList.repaint();
    }

    private void addRecentItem(
        JPanel parent, String symbol, String activity, String date, Color accent
    ) {
        JPanel item = new JPanel(new BorderLayout(12, 0));
        item.setBackground(Color.WHITE);
        item.setBorder(new EmptyBorder(10, 5, 10, 5));
        item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setOpaque(true);
        icon.setBackground(lighten(accent));
        icon.setForeground(accent);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 18));
        icon.setPreferredSize(new Dimension(40, 40));

        // Keep the icon square (do not stretch it)
        JPanel iconHolder = new JPanel(new GridBagLayout());
        iconHolder.setOpaque(false);
        iconHolder.add(icon);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));

        JLabel name = new JLabel(activity);
        name.setFont(new Font("Segoe UI", Font.BOLD, 12));
        name.setForeground(TEXT);

        JLabel dateLabel = new JLabel(date);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dateLabel.setForeground(Color.GRAY);

        text.add(name);
        text.add(Box.createVerticalStrut(4));
        text.add(dateLabel);

        item.add(iconHolder, BorderLayout.WEST);
        item.add(text, BorderLayout.CENTER);

        parent.add(item);
        parent.add(new JSeparator());
    }

    // ---------------------------------------------------------
    // DATABASE COUNTS
    // ---------------------------------------------------------
    private int getCount(String sql) throws SQLException {
        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);
        }
        return 0;
    }

    private int getStudentCount(String sql, int id) throws SQLException {
        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private void loadDashboardData() {
        if (studentId <= 0) return;

        try {
            String upcomingSql =
                "SELECT COUNT(*) FROM ACTIVITY " +
                "WHERE STATUS = 'ACTIVE' AND APPROVAL_STATUS = 'APPROVED' " +
                "AND START_DATE >= TRUNC(SYSDATE)";

            String registeredSql =
                "SELECT COUNT(*) FROM REGISTRATION " +
                "WHERE STUDENT_ID = ? " +
                "AND REGISTRATION_STATUS <> 'CANCELLED'";

            String achievementsSql =
                "SELECT COUNT(*) FROM STUDENT_RECORD " +
                "WHERE STUDENT_ID = ? AND VERIFICATION_STATUS = 'APPROVED'";

            upcomingValue.setText(String.valueOf(getCount(upcomingSql)));
            registeredValue.setText(String.valueOf(
                getStudentCount(registeredSql, studentId)
            ));
            achievementsValue.setText(String.valueOf(
                getStudentCount(achievementsSql, studentId)
            ));

            loadParticipationData();
            refreshRecentActivities();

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

    private void loadParticipationData() throws SQLException {
        String monthCondition =
            " AND a.START_DATE >= TRUNC(SYSDATE, 'MM') " +
            " AND a.START_DATE < ADD_MONTHS(TRUNC(SYSDATE, 'MM'), 1) ";

        String registeredSql =
            "SELECT COUNT(*) FROM REGISTRATION r " +
            "JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "WHERE r.STUDENT_ID = ? " +
            "AND r.REGISTRATION_STATUS <> 'CANCELLED' " +
            monthCondition;

        String attendedSql =
            "SELECT COUNT(*) FROM REGISTRATION r " +
            "JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "WHERE r.STUDENT_ID = ? " +
            "AND r.REGISTRATION_STATUS = 'COMPLETED' " +
            monthCondition;

        int registered = getStudentCount(registeredSql, studentId);
        int attended = getStudentCount(attendedSql, studentId);

        participationChart.setValues(attended, registered);

        eventsValue.setText(attended + " attended");
        hackathonsValue.setText(getCategoryAttendance("HACKATHON") + " attended");
        workshopsValue.setText(getCategoryAttendance("WORKSHOP") + " attended");
        competitionsValue.setText(getCategoryAttendance("COMPETITION") + " attended");
    }

    private int getCategoryAttendance(String category) throws SQLException {
        String sql =
            "SELECT COUNT(*) FROM REGISTRATION r " +
            "JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "WHERE r.STUDENT_ID = ? " +
            "AND r.REGISTRATION_STATUS = 'COMPLETED' " +
            "AND a.CATEGORY = ? " +
            "AND a.START_DATE >= TRUNC(SYSDATE, 'MM') " +
            "AND a.START_DATE < ADD_MONTHS(TRUNC(SYSDATE, 'MM'), 1)";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setString(2, category);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    // White card with a soft rounded border
    private JPanel createWhitePanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(15, 18, 15, 18)
        ));
        return panel;
    }

    // ---------------------------------------------------------
    // TESTING
    // ---------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new StudentDashboard("John Doe", 1)
        );
    }
}
