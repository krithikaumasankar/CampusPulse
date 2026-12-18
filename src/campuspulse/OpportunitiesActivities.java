package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.net.URI;
import java.net.URL;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class OpportunitiesActivities extends JFrame {

    private String username;
    private int studentId;

    private JPanel opportunityListPanel;
    private JTextField searchField;
    private JLabel resultLabel;

    private JButton allButton, hackathonsButton, workshopsButton;
    private JButton competitionsButton, internshipsButton, eventsButton;
    private JButton coursesButton;

    private String selectedCategory = "ALL";
    private List<ActivityItem> activities = new ArrayList<>();

    // Colours
    private final Color navy = new Color(18, 48, 90);
    private final Color textGray = new Color(100, 115, 135);
    private final Color lightBlue = new Color(225, 238, 252);
    private final Color pageBackground = new Color(244, 248, 253);
    private final Color buttonBlue = new Color(8, 102, 178);
    private final Color lineColor = new Color(215, 228, 245);

    public OpportunitiesActivities(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        initializePage();
        loadActivities();

        setVisible(true);
    }

    public OpportunitiesActivities(String username) {
        this(username, -1);
    }

    // =========================================================
    // PAGE LAYOUT
    // =========================================================
    private void initializePage() {
        setTitle("CampusPulse - Opportunities & Activities");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setSize(1400, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Left side menu (shared by all pages) and right side content
        add(new CampusSidebar(this, username, studentId, "Opportunities & Activities"),
            BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(pageBackground);
        add(main, BorderLayout.CENTER);

        main.add(createTopBar(), BorderLayout.NORTH);

        // ---------- Category buttons, search box and result count ----------
        JPanel browsingPanel = new JPanel(new BorderLayout(0, 10));
        browsingPanel.setBackground(pageBackground);

        JPanel categoryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        categoryPanel.setBackground(pageBackground);

        allButton = createCategoryButton("All", "ALL");
        hackathonsButton = createCategoryButton("Hackathons", "HACKATHON");
        workshopsButton = createCategoryButton("Workshops", "WORKSHOP");
        competitionsButton = createCategoryButton("Competitions", "COMPETITION");
        internshipsButton = createCategoryButton("Internships", "INTERNSHIP");
        eventsButton = createCategoryButton("College Events", "COLLEGE EVENT");
        coursesButton = createCategoryButton("Courses", "COURSE");

        categoryPanel.add(allButton);
        categoryPanel.add(hackathonsButton);
        categoryPanel.add(workshopsButton);
        categoryPanel.add(competitionsButton);
        categoryPanel.add(internshipsButton);
        categoryPanel.add(eventsButton);
        categoryPanel.add(coursesButton);
        browsingPanel.add(categoryPanel, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setBackground(pageBackground);
        searchPanel.setBorder(new EmptyBorder(0, 8, 0, 8));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Search by opportunity name");
        searchField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 211, 226), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));

        JButton searchButton = new JButton("Search");
        stylePrimaryButton(searchButton);
        searchButton.addActionListener(e -> displayActivities());
        searchField.addActionListener(e -> displayActivities());

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        browsingPanel.add(searchPanel, BorderLayout.CENTER);

        resultLabel = new JLabel("Loading opportunities...");
        resultLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        resultLabel.setForeground(textGray);
        resultLabel.setBorder(new EmptyBorder(0, 8, 0, 8));
        browsingPanel.add(resultLabel, BorderLayout.SOUTH);

        // ---------- The list of opportunity cards ----------
        opportunityListPanel = new JPanel();
        opportunityListPanel.setLayout(
            new BoxLayout(opportunityListPanel, BoxLayout.Y_AXIS)
        );
        opportunityListPanel.setBackground(pageBackground);
        opportunityListPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Box around the list. It grows with the cards (no scroll bar of its own).
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBackground(pageBackground);
        listBox.setBorder(new LineBorder(lineColor, 1, true));
        listBox.add(opportunityListPanel, BorderLayout.NORTH);

        // ---------- The whole page scrolls together ----------
        // (banner, buttons, search box and the list are placed one under the other)
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(pageBackground);
        column.add(createHero("Opportunities & Activities",
                "Explore hackathons, workshops,", "internships and more"));
        column.add(Box.createVerticalStrut(12));
        column.add(browsingPanel);
        column.add(Box.createVerticalStrut(12));
        column.add(listBox);

        // NORTH keeps every part at its own height; the page scrolls if it is taller
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(pageBackground);
        holder.setBorder(new EmptyBorder(15, 18, 15, 18));
        holder.add(column, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(holder);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(20);
        scrollPane.getViewport().setBackground(pageBackground);
        main.add(scrollPane, BorderLayout.CENTER);
    }

    // =========================================================
    // TOP BAR AND BANNER
    // =========================================================
    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 70));
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, lineColor),
            new EmptyBorder(8, 25, 8, 25)
        ));

        JLabel tagline = new JLabel("Personalized Opportunity & Achievement Hub");
        tagline.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tagline.setForeground(navy);

        JLabel welcome = new JLabel("Welcome, " + username + "!");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcome.setForeground(navy);
        welcome.setHorizontalAlignment(SwingConstants.RIGHT);

        JLabel welcomeSub = new JLabel("Find your next opportunity");
        welcomeSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        welcomeSub.setForeground(textGray);
        welcomeSub.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel rightBox = new JPanel(new GridLayout(2, 1));
        rightBox.setOpaque(false);
        rightBox.add(welcome);
        rightBox.add(welcomeSub);

        top.add(tagline, BorderLayout.WEST);
        top.add(rightBox, BorderLayout.EAST);
        return top;
    }

    // Banner with the college photo and a white title box on top.
    // Uses CoverImagePanel, so the photo fills the banner exactly like
    // on the Student Dashboard (centre-cropped, never stretched).
    private JPanel createHero(String title, String line1, String line2) {
        CoverImagePanel hero = new CoverImagePanel(
            "/images/convention_center.png", "MEPCO SCHLENK ENGINEERING COLLEGE"
        );
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 210));
        hero.setMinimumSize(new Dimension(0, 210));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, buttonBlue),
            new EmptyBorder(18, 22, 18, 28)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(navy);

        JLabel text1 = new JLabel(line1);
        text1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text1.setForeground(navy);

        JLabel text2 = new JLabel(line2);
        text2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text2.setForeground(navy);

        box.add(titleLabel);
        box.add(Box.createVerticalStrut(8));
        box.add(text1);
        box.add(text2);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(30, 24, 30, 0));
        left.add(box, BorderLayout.WEST);

        hero.add(left, BorderLayout.WEST);
        return hero;
    }

    // =========================================================
    // BUTTONS
    // =========================================================
    private JButton createCategoryButton(String label, String category) {
        JButton button = new JButton(label);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBackground(Color.WHITE);
        button.setForeground(navy);
        button.setBorder(new CompoundBorder(
            new LineBorder(new Color(190, 207, 229), 1, true),
            new EmptyBorder(9, 14, 9, 14)
        ));

        button.addActionListener(e -> {
            selectedCategory = category;
            updateCategoryButtonStyles();
            displayActivities();
        });
        return button;
    }

    private void updateCategoryButtonStyles() {
        JButton[] buttons = {allButton, hackathonsButton, workshopsButton,
            competitionsButton, internshipsButton, eventsButton, coursesButton};
        String[] categories = {"ALL", "HACKATHON", "WORKSHOP", "COMPETITION",
            "INTERNSHIP", "COLLEGE EVENT", "COURSE"};

        for (int i = 0; i < buttons.length; i++) {
            boolean selected = categories[i].equals(selectedCategory);
            buttons[i].setBackground(selected ? buttonBlue : Color.WHITE);
            buttons[i].setForeground(selected ? Color.WHITE : navy);
        }
    }

    private void stylePrimaryButton(JButton button) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(buttonBlue);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(10, 18, 10, 18));
    }

    // =========================================================
    // READ OPPORTUNITIES FROM ORACLE
    // =========================================================
    private void loadActivities() {
        activities.clear();

        String sql = "SELECT ACTIVITY_ID, NAME, CATEGORY, DESCRIPTION, " +
            "DEADLINE, START_DATE, VENUE, ORGANIZER, EXTERNAL_URL, " +
            "STATUS, ATTACHMENT_PATH, ATTACHMENT_TYPE, CLUB_NAME " +
            "FROM ACTIVITY WHERE UPPER(STATUS) = 'ACTIVE' " +
            // club activities appear only after the Faculty In-charge
            // and the HOD have approved them
            "AND APPROVAL_STATUS = 'APPROVED' " +
            "ORDER BY START_DATE NULLS LAST, NAME";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ActivityItem item = new ActivityItem();
                item.id = rs.getInt("ACTIVITY_ID");
                item.name = rs.getString("NAME");
                item.category = rs.getString("CATEGORY");
                item.description = rs.getString("DESCRIPTION");
                item.deadline = rs.getDate("DEADLINE");
                item.startDate = rs.getDate("START_DATE");
                item.venue = rs.getString("VENUE");
                item.organizer = rs.getString("ORGANIZER");
                item.externalUrl = rs.getString("EXTERNAL_URL");
                item.status = rs.getString("STATUS");
                item.attachmentPath = rs.getString("ATTACHMENT_PATH");
                item.attachmentType = rs.getString("ATTACHMENT_TYPE");
                item.clubName = rs.getString("CLUB_NAME");
                activities.add(item);
            }

            updateCategoryButtonStyles();
            displayActivities();

        } catch (SQLException ex) {
            opportunityListPanel.removeAll();
            JLabel errorLabel = new JLabel(
                "<html><b>Unable to load opportunities.</b><br>" +
                "Please check your database connection and ACTIVITY table.</html>");
            errorLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            errorLabel.setForeground(new Color(170, 45, 45));
            errorLabel.setBorder(new EmptyBorder(20, 10, 20, 10));
            opportunityListPanel.add(errorLabel);
            opportunityListPanel.revalidate();
            opportunityListPanel.repaint();
            resultLabel.setText("Database connection failed.");
            ex.printStackTrace();
        }
    }

    private void displayActivities() {
        opportunityListPanel.removeAll();
        String searchText = searchField.getText().trim().toLowerCase();
        int count = 0;

        for (ActivityItem item : activities) {
            boolean categoryMatches = selectedCategory.equals("ALL")
                || normalizeCategory(item.category).equals(selectedCategory);
            String name = item.name == null ? "" : item.name;
            String description = item.description == null ? "" : item.description;
            boolean searchMatches = name.toLowerCase().contains(searchText)
                || description.toLowerCase().contains(searchText);

            if (categoryMatches && searchMatches) {
                opportunityListPanel.add(createOpportunityCard(item));
                opportunityListPanel.add(Box.createVerticalStrut(12));
                count++;
            }
        }

        if (count == 0) {
            JLabel emptyLabel = new JLabel(
                "No opportunities found. Try another category or search term.");
            emptyLabel.setFont(new Font("Segoe UI", Font.PLAIN, 15));
            emptyLabel.setForeground(textGray);
            emptyLabel.setBorder(new EmptyBorder(25, 10, 0, 0));
            opportunityListPanel.add(emptyLabel);
        }

        resultLabel.setText(count + " opportunity/opportunities found");
        opportunityListPanel.revalidate();
        opportunityListPanel.repaint();
    }

    private String normalizeCategory(String category) {
        if (category == null) return "";

        String value = category.trim().toUpperCase()
            .replace('_', ' ').replace('-', ' ');

        if (value.equals("HACKATHONS")) return "HACKATHON";
        if (value.equals("WORKSHOPS") || value.equals("SEMINAR")
            || value.equals("SEMINARS")) return "WORKSHOP";
        if (value.equals("COMPETITIONS")) return "COMPETITION";
        if (value.equals("INTERNSHIPS") || value.equals("CAREERS")) return "INTERNSHIP";
        if (value.equals("COLLEGE EVENTS") || value.equals("EVENT")) return "COLLEGE EVENT";
        if (value.equals("COURSES")) return "COURSE";
        return value;
    }

    // =========================================================
    // ONE OPPORTUNITY CARD
    // =========================================================
    private JPanel createOpportunityCard(ActivityItem item) {
        JPanel card = new JPanel(new BorderLayout(15, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(205, 218, 235), 1, true),
            new EmptyBorder(15, 17, 15, 17)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 175));

        // Picture on the left
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(115, 105));
        ImageIcon icon = loadScaledIcon(getCategoryImage(item.category), 105, 95);

        if (icon != null) {
            imageLabel.setIcon(icon);
        } else {
            imageLabel.setText(formatCategory(item.category));
            imageLabel.setForeground(navy);
            imageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        }
        card.add(imageLabel, BorderLayout.WEST);

        // Details in the middle
        JPanel informationPanel = new JPanel();
        informationPanel.setLayout(new BoxLayout(informationPanel, BoxLayout.Y_AXIS));
        informationPanel.setBackground(Color.WHITE);

        JLabel nameLabel = new JLabel(item.name == null ? "Untitled" : item.name);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        nameLabel.setForeground(navy);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String badgeText = formatCategory(item.category);
        if (item.clubName != null && !item.clubName.trim().isEmpty()) {
            badgeText += "   |   " + item.clubName.trim();
        }
        JLabel categoryLabel = new JLabel(badgeText);
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(getCategoryTextColor(item.category));
        categoryLabel.setBackground(getCategoryBackground(item.category));
        categoryLabel.setOpaque(true);
        categoryLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String description = item.description == null || item.description.trim().isEmpty()
            ? "No description provided." : item.description.trim();
        if (description.length() > 115) {
            description = description.substring(0, 112) + "...";
        }

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        descriptionLabel.setForeground(textGray);
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String venueText = item.venue == null || item.venue.trim().isEmpty()
            ? "Not announced" : item.venue;
        JLabel deadlineLabel = new JLabel(
            "Deadline: " + formatDate(item.deadline) + "        Venue: " + venueText
        );
        deadlineLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        deadlineLabel.setForeground(getDeadlineColor(item.deadline));
        deadlineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        informationPanel.add(nameLabel);
        informationPanel.add(Box.createVerticalStrut(7));
        informationPanel.add(categoryLabel);
        informationPanel.add(Box.createVerticalStrut(7));
        informationPanel.add(descriptionLabel);
        informationPanel.add(Box.createVerticalStrut(7));
        informationPanel.add(deadlineLabel);
        card.add(informationPanel, BorderLayout.CENTER);

        // Buttons on the right
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(Color.WHITE);

        JButton detailsButton = new JButton("View Details");
        stylePrimaryButton(detailsButton);
        detailsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailsButton.setMaximumSize(new Dimension(130, 38));
        detailsButton.addActionListener(e -> showActivityDetails(item));

        JButton registerButton = new JButton("Register");
        registerButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        registerButton.setForeground(buttonBlue);
        registerButton.setBackground(Color.WHITE);
        registerButton.setOpaque(true);
        registerButton.setFocusPainted(false);
        registerButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        registerButton.setBorder(new CompoundBorder(
            new LineBorder(buttonBlue, 1, true),
            new EmptyBorder(8, 15, 8, 15)
        ));
        registerButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        registerButton.setMaximumSize(new Dimension(130, 38));
        registerButton.addActionListener(e -> registerForActivity(item));

        actionsPanel.add(Box.createVerticalGlue());
        actionsPanel.add(detailsButton);
        actionsPanel.add(Box.createVerticalStrut(8));
        actionsPanel.add(registerButton);
        actionsPanel.add(Box.createVerticalGlue());
        card.add(actionsPanel, BorderLayout.EAST);

        return card;
    }

    // Category badge colours
    private Color getCategoryBackground(String category) {
        String value = normalizeCategory(category);
        if (value.equals("COURSE")) return new Color(219, 234, 254);
        if (value.equals("HACKATHON")) return new Color(209, 250, 229);
        if (value.equals("WORKSHOP")) return new Color(243, 232, 255);
        if (value.equals("COMPETITION")) return new Color(255, 237, 213);
        if (value.equals("INTERNSHIP")) return new Color(207, 250, 254);
        if (value.equals("COLLEGE EVENT")) return new Color(252, 231, 243);
        return lightBlue;
    }

    private Color getCategoryTextColor(String category) {
        String value = normalizeCategory(category);
        if (value.equals("COURSE")) return new Color(29, 78, 216);
        if (value.equals("HACKATHON")) return new Color(4, 120, 87);
        if (value.equals("WORKSHOP")) return new Color(126, 34, 206);
        if (value.equals("COMPETITION")) return new Color(194, 65, 12);
        if (value.equals("INTERNSHIP")) return new Color(14, 116, 144);
        if (value.equals("COLLEGE EVENT")) return new Color(190, 24, 93);
        return navy;
    }

    // Deadline colour: red = 3 days or less, amber = 4-7 days,
    // green = more than 7 days, grey = already over
    private Color getDeadlineColor(Date deadline) {
        if (deadline == null) return textGray;

        Calendar today = Calendar.getInstance();
        today.set(Calendar.HOUR_OF_DAY, 0);
        today.set(Calendar.MINUTE, 0);
        today.set(Calendar.SECOND, 0);
        today.set(Calendar.MILLISECOND, 0);

        Calendar deadlineDate = Calendar.getInstance();
        deadlineDate.setTime(deadline);
        deadlineDate.set(Calendar.HOUR_OF_DAY, 0);
        deadlineDate.set(Calendar.MINUTE, 0);
        deadlineDate.set(Calendar.SECOND, 0);
        deadlineDate.set(Calendar.MILLISECOND, 0);

        long daysLeft = (deadlineDate.getTimeInMillis() - today.getTimeInMillis())
            / (24 * 60 * 60 * 1000);

        if (daysLeft < 0) return new Color(100, 100, 100);
        if (daysLeft <= 3) return new Color(190, 35, 35);
        if (daysLeft <= 7) return new Color(180, 110, 0);
        return new Color(30, 130, 75);
    }

    private String getCategoryImage(String category) {
        switch (normalizeCategory(category)) {
            case "HACKATHON": return "hackathons.png";
            case "WORKSHOP": return "workshops.png";
            case "COMPETITION": return "competitions.png";
            case "INTERNSHIP": return "internships.png";
            case "COLLEGE EVENT": return "college_events.png";
            case "COURSE": return "courses.png";
            default: return "header.png";
        }
    }

    private String formatCategory(String category) {
        if (category == null || category.trim().isEmpty()) return "Opportunity";
        return category.replace('_', ' ');
    }

    private String formatDate(Date date) {
        if (date == null) return "Not specified";
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }

    // =========================================================
    // VIEW DETAILS DIALOG
    // =========================================================
    private void showActivityDetails(ActivityItem item) {
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBorder(new EmptyBorder(15, 18, 15, 18));
        detailsPanel.setBackground(new Color(240, 247, 255));

        JLabel headingLabel = new JLabel("Opportunity Details");
        headingLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        headingLabel.setForeground(navy);
        headingLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel nameLabel = new JLabel(escapeHtml(item.name));
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        nameLabel.setForeground(navy);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel categoryLabel = new JLabel(formatCategory(item.category));
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(getCategoryTextColor(item.category));
        categoryLabel.setBackground(getCategoryBackground(item.category));
        categoryLabel.setOpaque(true);
        categoryLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        detailsPanel.add(headingLabel);
        detailsPanel.add(Box.createVerticalStrut(10));
        detailsPanel.add(nameLabel);
        detailsPanel.add(Box.createVerticalStrut(7));
        detailsPanel.add(categoryLabel);
        detailsPanel.add(Box.createVerticalStrut(12));

        addDetail(detailsPanel, "Description", item.description);
        addDetail(detailsPanel, "Start date", formatDate(item.startDate));

        JLabel deadlineLabel = new JLabel("<html><b>Deadline:</b> "
            + escapeHtml(formatDate(item.deadline)) + "</html>");
        deadlineLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        deadlineLabel.setForeground(getDeadlineColor(item.deadline));
        deadlineLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        deadlineLabel.setBorder(new EmptyBorder(7, 0, 7, 0));
        detailsPanel.add(deadlineLabel);

        addDetail(detailsPanel, "Venue", item.venue);
        addDetail(detailsPanel, "Organizer", item.organizer);
        if (item.clubName != null && !item.clubName.trim().isEmpty()) {
            addDetail(detailsPanel, "Club", item.clubName);
        }
        addDetail(detailsPanel, "Status", item.status);

        JScrollPane detailsScrollPane = new JScrollPane(detailsPanel);
        detailsScrollPane.setPreferredSize(new Dimension(500, 370));
        detailsScrollPane.setBorder(new LineBorder(new Color(190, 207, 229), 1));

        Object[] options = {"Visit Official Website", "Open Notice", "Close"};
        int choice = JOptionPane.showOptionDialog(
            this, detailsScrollPane, "CampusPulse - Opportunity Details",
            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
            null, options, options[2]);

        if (choice == 0) {
            openExternalWebsite(item.externalUrl);
        } else if (choice == 1) {
            openAttachment(item.attachmentPath);
        }
    }

    private void addDetail(JPanel panel, String label, String value) {
        JLabel detailLabel = new JLabel("<html><b>" + escapeHtml(label) + ":</b> "
            + escapeHtml(value == null || value.trim().isEmpty()
            ? "Not provided" : value) + "</html>");
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailLabel.setForeground(navy);
        detailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailLabel.setBorder(new EmptyBorder(7, 0, 7, 0));
        panel.add(detailLabel);
    }

    // =========================================================
    // REGISTER THE LOGGED-IN STUDENT
    // =========================================================
    private void registerForActivity(ActivityItem item) {
        // Same rules and messages as the Register button of a club page
        RegistrationHelper.register(
            this, studentId, item.id, item.name, item.deadline);
    }

    private void openExternalWebsite(String url) {
        if (url == null || url.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "An official website link has not been provided.");
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                throw new UnsupportedOperationException(
                    "Browser opening is not supported.");
            }

            URI uri = new URI(url.trim());
            if (!"https".equalsIgnoreCase(uri.getScheme())
                && !"http".equalsIgnoreCase(uri.getScheme())) {
                JOptionPane.showMessageDialog(this,
                    "Only HTTP or HTTPS website links are allowed.");
                return;
            }
            Desktop.getDesktop().browse(uri);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to open the website.\n" + ex.getMessage(),
                "Website Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAttachment(String attachmentPath) {
        if (attachmentPath == null || attachmentPath.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No notice or poster has been uploaded for this opportunity.");
            return;
        }

        try {
            File file = new File(attachmentPath);
            if (!file.isAbsolute()) {
                file = new File(System.getProperty("user.dir"), attachmentPath);
            }

            if (!file.exists() || !file.isFile()) {
                JOptionPane.showMessageDialog(this,
                    "The notice file could not be found:\n" + file.getAbsolutePath());
                return;
            }

            if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new UnsupportedOperationException(
                    "Opening files is not supported.");
            }
            Desktop.getDesktop().open(file);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to open the notice.\n" + ex.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private ImageIcon loadScaledIcon(String fileName, int width, int height) {
        URL imageURL = getClass().getResource("/images/" + fileName);
        if (imageURL == null) {
            System.out.println("Image not found: " + fileName);
            return null;
        }

        ImageIcon originalIcon = new ImageIcon(imageURL);
        Image scaledImage = originalIcon.getImage().getScaledInstance(
            width, height, Image.SCALE_SMOOTH);
        return new ImageIcon(scaledImage);
    }

    // Replaces special characters so text is safe inside <html> labels
    private String escapeHtml(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }

    // Stores the data of one opportunity
    private static class ActivityItem {
        int id;
        String name;
        String category;
        String description;
        Date deadline;
        Date startDate;
        String venue;
        String organizer;
        String externalUrl;
        String status;
        String attachmentPath;
        String attachmentType;
        String clubName;     // set for the activities of a club
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new OpportunitiesActivities("Test Student", 1);
        });
    }
}
