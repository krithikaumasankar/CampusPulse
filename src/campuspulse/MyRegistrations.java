package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.net.URL;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MyRegistrations extends JFrame {

    private String username;
    private int studentId;

    private JPanel registrationsPanel;
    private JTextField searchField;
    private JLabel countLabel;

    private JButton allButton, upcomingButton, pastButton;

    // ALL, UPCOMING or PAST
    private String selectedFilter = "ALL";

    // All registrations of this student (read once from the database)
    private List<RegistrationItem> registrations = new ArrayList<>();

    // Colours (same as the Opportunities page)
    private final Color navy = new Color(18, 48, 90);
    private final Color textGray = new Color(100, 115, 135);
    private final Color lightBlue = new Color(225, 238, 252);
    private final Color pageBackground = new Color(244, 248, 253);
    private final Color buttonBlue = new Color(8, 102, 178);
    private final Color lineColor = new Color(215, 228, 245);

    public MyRegistrations(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        initializePage();
        loadRegistrations();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    // =========================================================
    // PAGE LAYOUT
    // =========================================================
    private void initializePage() {
        setTitle("CampusPulse - My Registrations");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setSize(1400, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Shared left menu (same on every page)
        add(new CampusSidebar(this, username, studentId, "My Registrations"),
            BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(pageBackground);
        add(main, BorderLayout.CENTER);

        main.add(createTopBar(), BorderLayout.NORTH);

        // ---------- Filter buttons, count and search box ----------
        JPanel filterBar = new JPanel(new BorderLayout());
        filterBar.setBackground(pageBackground);
        filterBar.setBorder(new EmptyBorder(0, 8, 0, 8));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        buttonPanel.setBackground(pageBackground);

        allButton = createFilterButton("All Registrations", "ALL");
        upcomingButton = createFilterButton("Upcoming Registrations", "UPCOMING");
        pastButton = createFilterButton("Past Registrations", "PAST");

        buttonPanel.add(allButton);
        buttonPanel.add(upcomingButton);
        buttonPanel.add(pastButton);
        filterBar.add(buttonPanel, BorderLayout.WEST);

        countLabel = new JLabel("Loading registrations...");
        countLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        countLabel.setForeground(navy);
        filterBar.add(countLabel, BorderLayout.EAST);

        // Filter buttons on top, search bar below them
        JPanel browsingPanel = new JPanel(new BorderLayout(0, 10));
        browsingPanel.setBackground(pageBackground);
        browsingPanel.add(filterBar, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new BorderLayout(12, 0));
        searchPanel.setBackground(pageBackground);
        searchPanel.setBorder(new EmptyBorder(0, 8, 0, 8));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setToolTipText("Search by registration name");
        searchField.setBorder(new CompoundBorder(
            new LineBorder(new Color(200, 211, 226), 1, true),
            new EmptyBorder(10, 12, 10, 12)
        ));

        JButton searchButton = new JButton("Search");
        stylePrimaryButton(searchButton);
        searchButton.addActionListener(e -> displayRegistrations());
        searchField.addActionListener(e -> displayRegistrations());

        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        browsingPanel.add(searchPanel, BorderLayout.CENTER);

        // ---------- The list of registration cards ----------
        registrationsPanel = new JPanel();
        registrationsPanel.setLayout(
            new BoxLayout(registrationsPanel, BoxLayout.Y_AXIS)
        );
        registrationsPanel.setBackground(pageBackground);
        registrationsPanel.setBorder(new EmptyBorder(8, 8, 8, 8));

        // Box around the list. It grows with the cards (no scroll bar of its own).
        JPanel listBox = new JPanel(new BorderLayout());
        listBox.setBackground(pageBackground);
        listBox.setBorder(new LineBorder(lineColor, 1, true));
        listBox.add(registrationsPanel, BorderLayout.NORTH);

        // ---------- The whole page scrolls together ----------
        // (banner, buttons, search box and the list are placed one under the other)
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(pageBackground);
        column.add(createHero("My Registrations",
                "View the activities you have", "registered for."));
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

        JLabel welcomeSub = new JLabel("View your registered activities");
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
    // CoverImagePanel draws the photo exactly like the Dashboard banner.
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
    // FILTER BUTTONS
    // =========================================================
    private JButton createFilterButton(String label, String filter) {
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
            selectedFilter = filter;
            updateFilterButtonStyles();
            displayRegistrations();
        });
        return button;
    }

    private void updateFilterButtonStyles() {
        JButton[] buttons = {allButton, upcomingButton, pastButton};
        String[] filters = {"ALL", "UPCOMING", "PAST"};

        for (int i = 0; i < buttons.length; i++) {
            boolean selected = filters[i].equals(selectedFilter);
            buttons[i].setBackground(selected ? buttonBlue : Color.WHITE);
            buttons[i].setForeground(selected ? Color.WHITE : navy);
        }
    }

    // =========================================================
    // READ REGISTRATIONS FROM ORACLE
    // =========================================================
    private void loadRegistrations() {
        registrations.clear();

        if (studentId <= 0) {
            updateFilterButtonStyles();
            registrationsPanel.removeAll();
            showMessageCard("Student ID is missing. Please open this page "
                + "from your logged-in student dashboard.");
            countLabel.setText("0 registrations");
            registrationsPanel.revalidate();
            registrationsPanel.repaint();
            return;
        }

        String sql = "SELECT r.REGISTRATION_ID, r.REGISTRATION_STATUS, "
            + "r.REGISTRATION_DATE, a.ACTIVITY_ID, a.NAME, a.CATEGORY, "
            + "a.DESCRIPTION, a.START_DATE, a.DEADLINE, a.VENUE, a.ORGANIZER "
            + "FROM REGISTRATION r "
            + "JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID "
            + "WHERE r.STUDENT_ID = ? "
            + "ORDER BY a.START_DATE NULLS LAST, a.NAME";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RegistrationItem item = new RegistrationItem();
                    item.registrationId = rs.getInt("REGISTRATION_ID");
                    item.activityId = rs.getInt("ACTIVITY_ID");
                    item.name = rs.getString("NAME");
                    item.category = rs.getString("CATEGORY");
                    item.description = rs.getString("DESCRIPTION");
                    item.startDate = rs.getDate("START_DATE");
                    item.deadline = rs.getDate("DEADLINE");
                    item.venue = rs.getString("VENUE");
                    item.organizer = rs.getString("ORGANIZER");
                    item.registrationStatus = rs.getString("REGISTRATION_STATUS");
                    item.registrationDate = rs.getDate("REGISTRATION_DATE");
                    registrations.add(item);
                }
            }

            updateFilterButtonStyles();
            displayRegistrations();

        } catch (SQLException ex) {
            ex.printStackTrace();
            registrationsPanel.removeAll();
            showMessageCard("Could not load registrations. Please check your "
                + "database connection and table names.");
            countLabel.setText("Unable to load registrations");
            registrationsPanel.revalidate();
            registrationsPanel.repaint();
        }
    }

    // Shows only the registrations that match the filter and the search text
    private void displayRegistrations() {
        registrationsPanel.removeAll();
        String searchText = searchField.getText().trim().toLowerCase();
        int count = 0;

        for (RegistrationItem item : registrations) {

            boolean filterMatches = true;
            if (selectedFilter.equals("UPCOMING")) {
                filterMatches = isUpcoming(item);
            } else if (selectedFilter.equals("PAST")) {
                filterMatches = !isUpcoming(item);
            }

            String name = item.name == null ? "" : item.name;
            boolean searchMatches = name.toLowerCase().contains(searchText);

            if (filterMatches && searchMatches) {
                registrationsPanel.add(createRegistrationCard(item));
                registrationsPanel.add(Box.createVerticalStrut(10));
                count++;
            }
        }

        if (count == 0) {
            if (selectedFilter.equals("UPCOMING")) {
                showMessageCard("You have no upcoming registrations yet.");
            } else if (selectedFilter.equals("PAST")) {
                showMessageCard("You have no past registrations yet.");
            } else {
                showMessageCard("You have not registered for any activities yet.");
            }
        }

        countLabel.setText(count + (count == 1 ? " registration" : " registrations"));
        registrationsPanel.revalidate();
        registrationsPanel.repaint();
    }

    // Upcoming = not completed/cancelled and the start date is today or later
    private boolean isUpcoming(RegistrationItem item) {
        String status = item.registrationStatus == null
            ? "" : item.registrationStatus.trim().toUpperCase();

        if (status.equals("COMPLETED") || status.equals("CANCELLED")) {
            return false;
        }
        if (item.startDate == null) {
            return true;
        }

        LocalDate start = item.startDate.toLocalDate();
        return !start.isBefore(LocalDate.now());
    }

    // =========================================================
    // ONE REGISTRATION CARD
    // =========================================================
    private JPanel createRegistrationCard(RegistrationItem item) {
        JPanel card = new JPanel(new BorderLayout(15, 5));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(205, 218, 235), 1, true),
            new EmptyBorder(15, 17, 15, 17)));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 140));

        // Picture on the left
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        imageLabel.setPreferredSize(new Dimension(115, 95));
        imageLabel.setOpaque(true);
        imageLabel.setBackground(new Color(238, 244, 252));

        ImageIcon icon = loadScaledIcon(getCategoryImage(item.category), 90, 80);
        if (icon != null) {
            imageLabel.setIcon(icon);
        } else {
            // No image file found: show a big emoji instead
            imageLabel.setText(getCategoryEmoji(item.category));
            imageLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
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

        JLabel categoryLabel = new JLabel(formatCategory(item.category));
        categoryLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        categoryLabel.setForeground(getCategoryTextColor(item.category));
        categoryLabel.setBackground(getCategoryBackground(item.category));
        categoryLabel.setOpaque(true);
        categoryLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        categoryLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String venueText = item.venue == null || item.venue.trim().isEmpty()
            ? "Venue not announced" : item.venue;
        JLabel dateLabel = new JLabel(
            "\uD83D\uDCC5  " + formatDate(item.startDate)
            + "        \uD83D\uDCCD  " + venueText
        );
        dateLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        dateLabel.setForeground(navy);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        informationPanel.add(Box.createVerticalGlue());
        informationPanel.add(nameLabel);
        informationPanel.add(Box.createVerticalStrut(8));
        informationPanel.add(categoryLabel);
        informationPanel.add(Box.createVerticalStrut(8));
        informationPanel.add(dateLabel);
        informationPanel.add(Box.createVerticalGlue());
        card.add(informationPanel, BorderLayout.CENTER);

        // Status badge and button on the right
        JPanel actionsPanel = new JPanel();
        actionsPanel.setLayout(new BoxLayout(actionsPanel, BoxLayout.Y_AXIS));
        actionsPanel.setBackground(Color.WHITE);

        JLabel statusLabel = new JLabel(
            "\u2714  " + formatStatus(item.registrationStatus),
            SwingConstants.CENTER
        );
        statusLabel.setFont(new Font("Segoe UI Symbol", Font.BOLD, 13));
        statusLabel.setOpaque(true);
        statusLabel.setBackground(getStatusBackground(item.registrationStatus));
        statusLabel.setForeground(getStatusTextColor(item.registrationStatus));
        statusLabel.setBorder(new EmptyBorder(7, 12, 7, 12));
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setMaximumSize(new Dimension(130, 34));

        JButton detailsButton = new JButton("View Details");
        stylePrimaryButton(detailsButton);
        detailsButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        detailsButton.setMaximumSize(new Dimension(130, 38));
        detailsButton.addActionListener(e -> showDetails(item));

        actionsPanel.add(Box.createVerticalGlue());
        actionsPanel.add(statusLabel);
        actionsPanel.add(Box.createVerticalStrut(10));
        actionsPanel.add(detailsButton);
        actionsPanel.add(Box.createVerticalGlue());
        card.add(actionsPanel, BorderLayout.EAST);

        return card;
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

    // Message shown when there is nothing to display
    private void showMessageCard(String message) {
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(textGray);
        label.setBorder(new EmptyBorder(25, 10, 0, 0));
        registrationsPanel.add(label);
    }

    // =========================================================
    // VIEW DETAILS DIALOG
    // =========================================================
    private void showDetails(RegistrationItem item) {
        JPanel detailsPanel = new JPanel();
        detailsPanel.setLayout(new BoxLayout(detailsPanel, BoxLayout.Y_AXIS));
        detailsPanel.setBorder(new EmptyBorder(15, 18, 15, 18));
        detailsPanel.setBackground(new Color(240, 247, 255));

        JLabel headingLabel = new JLabel("Registration Details");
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
        addDetail(detailsPanel, "Deadline", formatDate(item.deadline));
        addDetail(detailsPanel, "Venue", item.venue);
        addDetail(detailsPanel, "Organizer", item.organizer);
        addDetail(detailsPanel, "Registration status",
            formatStatus(item.registrationStatus));
        addDetail(detailsPanel, "Registered on",
            formatDate(item.registrationDate));

        JScrollPane detailsScrollPane = new JScrollPane(detailsPanel);
        detailsScrollPane.setPreferredSize(new Dimension(500, 370));
        detailsScrollPane.setBorder(new LineBorder(new Color(190, 207, 229), 1));

        JOptionPane.showMessageDialog(
            this, detailsScrollPane, "CampusPulse - Registration Details",
            JOptionPane.PLAIN_MESSAGE);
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
    // SMALL HELPER METHODS
    // =========================================================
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

    // Makes different spellings of a category look the same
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

    // Used only when the category picture is missing
    private String getCategoryEmoji(String category) {
        switch (normalizeCategory(category)) {
            case "HACKATHON": return "\uD83D\uDCBB";
            case "WORKSHOP": return "\uD83C\uDF93";
            case "COMPETITION": return "\uD83C\uDFC6";
            case "INTERNSHIP": return "\uD83D\uDCBC";
            case "COLLEGE EVENT": return "\uD83C\uDF89";
            case "COURSE": return "\uD83D\uDCDA";
            default: return "\uD83D\uDCC5";
        }
    }

    private String formatCategory(String category) {
        if (category == null || category.trim().isEmpty()) return "Activity";
        return category.replace('_', ' ');
    }

    private String formatDate(Date date) {
        if (date == null) return "Not announced";
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }

    // "REGISTERED" becomes "Registered"
    private String formatStatus(String status) {
        if (status == null || status.trim().isEmpty()) return "Unknown";
        String value = status.trim().toLowerCase();
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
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

    // Status badge colours: green = registered, blue = completed, red = cancelled
    private Color getStatusBackground(String status) {
        String value = status == null ? "" : status.trim().toUpperCase();
        if (value.equals("COMPLETED")) return new Color(219, 234, 254);
        if (value.equals("CANCELLED")) return new Color(254, 226, 226);
        return new Color(220, 252, 231);
    }

    private Color getStatusTextColor(String status) {
        String value = status == null ? "" : status.trim().toUpperCase();
        if (value.equals("COMPLETED")) return new Color(29, 78, 216);
        if (value.equals("CANCELLED")) return new Color(185, 28, 28);
        return new Color(4, 120, 87);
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

    // Stores the data of one registration
    private static class RegistrationItem {
        int registrationId;
        int activityId;
        String name;
        String category;
        String description;
        Date startDate;
        Date deadline;
        Date registrationDate;
        String venue;
        String organizer;
        String registrationStatus;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MyRegistrations("Test Student", 1);
        });
    }
}
