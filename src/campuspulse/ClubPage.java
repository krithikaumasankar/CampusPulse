package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.io.File;
import java.net.URI;
import java.sql.*;
import java.text.SimpleDateFormat;

/**
 * Page 2: ONE page used for EVERY club.
 * Only the club name (and the notices / events read from the database)
 * change. Open it with:
 *     new ClubPage(username, studentId, "IEEE Students Chapter");
 *
 * The page shows:  club header, About, Latest Notices, Upcoming Activities.
 */
public class ClubPage extends JFrame {

    private final String username;
    private final int studentId;
    private final ClubData.Club club;

    // Colours (same as the Student Dashboard)
    private final Color NAVY = new Color(9, 42, 80);
    private final Color BLUE = new Color(35, 105, 190);
    private final Color BG = new Color(244, 248, 253);
    private final Color TEXT = new Color(20, 53, 95);
    private final Color LINE = new Color(215, 228, 245);

    // Panels whose rows are filled from the database
    private JPanel noticeList;
    private JPanel eventList;

    public ClubPage(String username, int studentId, String clubName) {
        this.username = username;
        this.studentId = studentId;

        // Find the club details. If the name is unknown, make a simple one.
        ClubData.Club found = ClubData.find(clubName);
        if (found == null) {
            found = new ClubData.Club(clubName, ClubData.CO_CURRICULAR, "");
        }
        this.club = found;

        setTitle("CampusPulse - " + club.name);
        setSize(1550, 920);
        setMinimumSize(new Dimension(1200, 750));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);   // full screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new CampusSidebar(this, username, studentId, "Clubs & Organizations"),
            BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        loadNoticesAndEvents();

        setVisible(true);
    }

    // A panel whose height is never stretched more than its content needs
    // (this keeps the cards from growing on a big screen)
    class Section extends JPanel {
        Section(LayoutManager layout) {
            super(layout);
        }

        public Dimension getMaximumSize() {
            return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
        }
    }

    // Blue gradient background for the club header
    class GradientPanel extends JPanel {
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(
                0, 0, NAVY, getWidth(), 0, new Color(35, 105, 190)
            ));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // MAIN CONTENT
    // ---------------------------------------------------------
    private JPanel createMainContent() {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);

        // The club header sits where the college photo used to be
        main.add(createClubHeader(), BorderLayout.NORTH);

        JPanel body = new JPanel();
        body.setBackground(BG);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(15, 18, 18, 18));

        body.add(createBackRow());
        body.add(Box.createVerticalStrut(14));
        body.add(createAboutCard());
        body.add(Box.createVerticalStrut(16));
        body.add(createNoticesCard());
        body.add(Box.createVerticalStrut(16));
        body.add(createEventsCard());

        JScrollPane scroll = new JScrollPane(body);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        return main;
    }

    // ---------------------------------------------------------
    // CLUB HEADER (logo, name, category, tagline)
    // ---------------------------------------------------------
    private JPanel createClubHeader() {
        GradientPanel header = new GradientPanel();
        header.setLayout(new BorderLayout(26, 0));
        header.setPreferredSize(new Dimension(0, 170));
        header.setBorder(new EmptyBorder(0, 40, 0, 40));

        // Round white logo with the club letters
        ClubData.LogoPanel logo = new ClubData.LogoPanel(
            ClubData.getInitials(club.name), 110, true, Color.WHITE, NAVY
        );
        JPanel logoHolder = new JPanel(new GridBagLayout());
        logoHolder.setOpaque(false);
        logoHolder.add(logo);

        // Club name + category badge
        JLabel name = new JLabel(club.name);
        name.setFont(new Font("Segoe UI", Font.BOLD, 34));
        name.setForeground(Color.WHITE);

        JLabel badge = new JLabel(club.category.toUpperCase());
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(NAVY);
        badge.setBackground(new Color(225, 240, 255));
        badge.setOpaque(true);
        badge.setBorder(new EmptyBorder(4, 10, 4, 10));

        JPanel nameRow = new JPanel();
        nameRow.setLayout(new BoxLayout(nameRow, BoxLayout.X_AXIS));
        nameRow.setOpaque(false);
        nameRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        nameRow.add(name);
        nameRow.add(Box.createHorizontalStrut(14));
        nameRow.add(badge);

        JLabel tagline = new JLabel(club.tagline);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tagline.setForeground(new Color(205, 226, 250));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel textBox = new JPanel();
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        textBox.setOpaque(false);
        textBox.add(nameRow);
        textBox.add(Box.createVerticalStrut(10));
        textBox.add(tagline);

        JPanel textHolder = new JPanel(new GridBagLayout());
        textHolder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        textHolder.add(textBox, c);

        header.add(logoHolder, BorderLayout.WEST);
        header.add(textHolder, BorderLayout.CENTER);
        return header;
    }

    // "Back to Club Directory" button
    private JPanel createBackRow() {
        JButton back = createButton("\u2190  Back to Club Directory", false);
        back.setFont(new Font("Segoe UI", Font.BOLD, 13));
        back.addActionListener(e -> {
            dispose();
            new ClubsOrganizations(username, studentId);
        });

        Section row = new Section(new FlowLayout(FlowLayout.LEFT, 0, 0));
        row.setOpaque(false);
        row.add(back);
        return row;
    }

    // ---------------------------------------------------------
    // ABOUT THE CLUB
    // ---------------------------------------------------------
    private JPanel createAboutCard() {
        JPanel card = createCard();

        JLabel title = new JLabel("About the Club");
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));
        title.setForeground(NAVY);

        JTextArea about = new JTextArea(loadAboutText());
        about.setEditable(false);
        about.setOpaque(false);
        about.setLineWrap(true);
        about.setWrapStyleWord(true);
        about.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        about.setForeground(TEXT);

        card.add(title, BorderLayout.NORTH);
        card.add(about, BorderLayout.CENTER);
        return card;
    }

    // Reads the description from the CLUB table. If it is missing, use a default text.
    private String loadAboutText() {
        String sql = "SELECT DESCRIPTION FROM CLUB WHERE CLUB_NAME = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, club.name);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String text = rs.getString(1);
                    if (text != null && !text.trim().isEmpty()) return text;
                }
            }
        } catch (SQLException ex) {
            System.out.println("Could not read club description: " + ex.getMessage());
        }

        return club.name + " is a " + club.category.toLowerCase()
             + " club of our college. Join us to take part in workshops, "
             + "competitions and events organised throughout the year.";
    }

    // ---------------------------------------------------------
    // LATEST NOTICES
    // ---------------------------------------------------------
    private JPanel createNoticesCard() {
        JPanel card = createCard();

        JButton viewAll = createLinkButton("View All  \u2192");
        viewAll.addActionListener(e -> showAllNotices());
        card.add(createSectionHeader("Latest Notices", viewAll), BorderLayout.NORTH);

        noticeList = new JPanel();
        noticeList.setLayout(new BoxLayout(noticeList, BoxLayout.Y_AXIS));
        noticeList.setOpaque(false);
        card.add(noticeList, BorderLayout.CENTER);

        return card;
    }

    // Adds notice rows into "target". limit = how many rows at most.
    private void fillNotices(JPanel target, int limit) {
        target.removeAll();

        String sql =
            "SELECT * FROM (" +
            " SELECT TITLE, FILE_PATH, POSTED_DATE FROM CLUB_NOTICE " +
            " WHERE CLUB_NAME = ? AND APPROVAL_STATUS = 'APPROVED' " +
            " ORDER BY POSTED_DATE DESC, NOTICE_ID DESC" +
            ") WHERE ROWNUM <= ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, club.name);
            ps.setInt(2, limit);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    target.add(createNoticeRow(
                        rs.getString("TITLE"),
                        rs.getString("FILE_PATH"),
                        rs.getTimestamp("POSTED_DATE")
                    ));
                    target.add(Box.createVerticalStrut(8));
                    count++;
                }
                if (count == 0) {
                    target.add(createMessageRow("No notices have been posted yet."));
                }
            }
        } catch (SQLException ex) {
            target.add(createMessageRow("Unable to load notices."));
            ex.printStackTrace();
        }

        target.revalidate();
        target.repaint();
    }

    // One notice: file icon, title, posted date and a "View" button
    private JPanel createNoticeRow(String title, String filePath,
                                   java.util.Date postedDate) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(new Color(246, 250, 255));
        row.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        row.setPreferredSize(new Dimension(0, 72));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));

        // File type icon (PDF, DOCX, LINK ...)
        String tag = getFileTag(filePath);
        boolean isPdf = tag.equals("PDF");
        ClubData.LogoPanel fileIcon = new ClubData.LogoPanel(
            tag, 46, false,
            isPdf ? new Color(255, 232, 232) : new Color(222, 239, 255),
            isPdf ? new Color(210, 50, 50) : BLUE
        );
        JPanel iconHolder = new JPanel(new GridBagLayout());
        iconHolder.setOpaque(false);
        iconHolder.add(fileIcon);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        titleLabel.setForeground(NAVY);

        String dateText = postedDate == null ? ""
            : "Posted on: " + new SimpleDateFormat("dd MMM yyyy").format(postedDate);
        JLabel dateLabel = new JLabel(dateText);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 3));
        textBox.setOpaque(false);
        textBox.add(titleLabel);
        textBox.add(dateLabel);

        JPanel textHolder = new JPanel(new GridBagLayout());
        textHolder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        textHolder.add(textBox, c);

        JButton view = createButton("View", true);
        view.addActionListener(e -> openFileOrLink(filePath));
        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(view);

        row.add(iconHolder, BorderLayout.WEST);
        row.add(textHolder, BorderLayout.CENTER);
        row.add(buttonHolder, BorderLayout.EAST);
        return row;
    }

    // ---------------------------------------------------------
    // UPCOMING ACTIVITIES
    // ---------------------------------------------------------
    private JPanel createEventsCard() {
        JPanel card = createCard();

        JButton viewAll = createLinkButton("View All  \u2192");
        viewAll.addActionListener(e -> showAllEvents());
        card.add(createSectionHeader("Upcoming Activities", viewAll), BorderLayout.NORTH);

        eventList = new JPanel();
        eventList.setLayout(new BoxLayout(eventList, BoxLayout.Y_AXIS));
        eventList.setOpaque(false);
        card.add(eventList, BorderLayout.CENTER);

        return card;
    }

    // Adds upcoming activity rows into "target"
    private void fillEvents(JPanel target, int limit) {
        target.removeAll();

        String sql =
            "SELECT * FROM (" +
            " SELECT a.ACTIVITY_ID, a.NAME, a.START_DATE, a.VENUE, " +
            "        a.ATTACHMENT_PATH, a.EXTERNAL_URL, a.DEADLINE, " +
            "        (SELECT COUNT(*) FROM REGISTRATION r " +
            "          WHERE r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "          AND r.STUDENT_ID = ? " +
            "          AND r.REGISTRATION_STATUS <> 'CANCELLED') AS ALREADY_REG " +
            " FROM ACTIVITY a " +
            " WHERE a.CLUB_NAME = ? AND a.STATUS = 'ACTIVE' " +
            " AND a.APPROVAL_STATUS = 'APPROVED' " +
            " AND a.START_DATE >= TRUNC(SYSDATE) " +
            " ORDER BY a.START_DATE" +
            ") WHERE ROWNUM <= ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);
            ps.setString(2, club.name);
            ps.setInt(3, limit);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    target.add(createEventRow(
                        rs.getString("NAME"),
                        rs.getTimestamp("START_DATE"),
                        rs.getString("VENUE"),
                        rs.getString("ATTACHMENT_PATH"),
                        rs.getString("EXTERNAL_URL"),
                        rs.getInt("ACTIVITY_ID"),
                        rs.getTimestamp("DEADLINE"),
                        rs.getInt("ALREADY_REG") > 0
                    ));
                    target.add(Box.createVerticalStrut(8));
                    count++;
                }
                if (count == 0) {
                    target.add(createMessageRow("No upcoming activities right now."));
                }
            }
        } catch (SQLException ex) {
            target.add(createMessageRow("Unable to load activities."));
            ex.printStackTrace();
        }

        target.revalidate();
        target.repaint();
    }

    // One activity: date box, title, date + venue, and its notice / link buttons
    private JPanel createEventRow(String title, java.util.Date eventDate,
                                  String venue, String noticeFile, String linkUrl,
                                  int activityId, java.util.Date deadline,
                                  boolean alreadyRegistered) {
        JPanel row = new JPanel(new BorderLayout(14, 0));
        row.setBackground(new Color(240, 247, 255));
        row.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(8, 12, 8, 12)
        ));
        row.setPreferredSize(new Dimension(0, 76));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 76));

        // Day number inside a blue box
        String day = eventDate == null ? "--"
            : new SimpleDateFormat("dd").format(eventDate);
        ClubData.LogoPanel dateBox = new ClubData.LogoPanel(
            day, 50, false, BLUE, Color.WHITE
        );
        JPanel dateHolder = new JPanel(new GridBagLayout());
        dateHolder.setOpaque(false);
        dateHolder.add(dateBox);

        // Title + "15 November 2026  |  Seminar Hall"
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 15));
        titleLabel.setForeground(NAVY);

        String details = eventDate == null ? ""
            : new SimpleDateFormat("dd MMMM yyyy").format(eventDate);
        if (venue != null && !venue.trim().isEmpty()) {
            details += "   |   " + venue;
        }
        JLabel detailLabel = new JLabel(details);
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detailLabel.setForeground(Color.GRAY);

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 3));
        textBox.setOpaque(false);
        textBox.add(titleLabel);
        textBox.add(detailLabel);

        JPanel textHolder = new JPanel(new GridBagLayout());
        textHolder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.anchor = GridBagConstraints.WEST;
        textHolder.add(textBox, c);

        // Right side: "Upcoming" badge + Notice button + Link button
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);

        JLabel status = new JLabel("Upcoming", SwingConstants.CENTER);
        status.setFont(new Font("Segoe UI", Font.BOLD, 12));
        status.setForeground(new Color(20, 130, 80));
        status.setBackground(new Color(200, 245, 220));
        status.setOpaque(true);
        status.setBorder(new EmptyBorder(6, 14, 6, 14));
        buttons.add(status);

        // 1) uploaded notice (only if one was uploaded)
        if (noticeFile != null && !noticeFile.trim().isEmpty()) {
            JButton notice = createButton("Notice", true);
            notice.addActionListener(e -> openFileOrLink(noticeFile));
            buttons.add(notice);
        }
        // 2) link, e.g. competition registration link (only if there is one)
        if (linkUrl != null && !linkUrl.trim().isEmpty()) {
            JButton link = createButton("Link", false);
            link.addActionListener(e -> openFileOrLink(linkUrl));
            buttons.add(link);
        }

        // 3) Register (the same rules as in Opportunities & Activities)
        if (alreadyRegistered) {
            buttons.add(createPill("Registered  \u2713",
                new Color(20, 130, 80), new Color(200, 245, 220)));
        } else if (RegistrationHelper.isDeadlineOver(deadline)) {
            buttons.add(createPill("Registration closed",
                new Color(110, 110, 110), new Color(232, 235, 240)));
        } else {
            JButton register = createButton("Register", true);
            register.addActionListener(e -> {
                if (RegistrationHelper.register(
                        this, studentId, activityId, title, deadline)) {
                    // show "Registered" in place of the button
                    buttons.remove(register);
                    buttons.add(createPill("Registered  \u2713",
                        new Color(20, 130, 80), new Color(200, 245, 220)));
                    buttons.revalidate();
                    buttons.repaint();
                }
            });
            buttons.add(register);
        }

        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(buttons);

        row.add(dateHolder, BorderLayout.WEST);
        row.add(textHolder, BorderLayout.CENTER);
        row.add(buttonHolder, BorderLayout.EAST);
        return row;
    }

    // ---------------------------------------------------------
    // LOAD DATA / "VIEW ALL" WINDOWS
    // ---------------------------------------------------------
    private void loadNoticesAndEvents() {
        fillNotices(noticeList, 2);   // page shows only the 2 latest notices
        fillEvents(eventList, 2);     // and the 2 nearest activities
    }

    // "View All" of Latest Notices -> shows the notices alone
    private void showAllNotices() {
        JPanel list = createDialogList();
        fillNotices(list, 1000);
        openListDialog("Notices - " + club.name, list);
    }

    // "View All" of Upcoming Activities -> shows only the activity notices / links
    private void showAllEvents() {
        JPanel list = createDialogList();
        fillEvents(list, 1000);
        openListDialog("Upcoming Activities - " + club.name, list);
    }

    private JPanel createDialogList() {
        JPanel list = new JPanel();
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));
        list.setBackground(Color.WHITE);
        list.setBorder(new EmptyBorder(14, 14, 14, 14));
        return list;
    }

    private void openListDialog(String title, JPanel list) {
        JDialog dialog = new JDialog(this, title, true);
        JScrollPane scroll = new JScrollPane(list);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(14);
        dialog.add(scroll);
        dialog.setSize(780, 520);
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ---------------------------------------------------------
    // OPEN A NOTICE FILE OR A WEB LINK
    // ---------------------------------------------------------
    private void openFileOrLink(String path) {
        if (path == null || path.trim().isEmpty()) return;
        path = path.trim();

        try {
            if (!Desktop.isDesktopSupported()) {
                showError("Opening files is not supported on this computer.");
                return;
            }

            String lower = path.toLowerCase();
            if (lower.startsWith("http://") || lower.startsWith("https://")) {
                Desktop.getDesktop().browse(new URI(path));
            } else if (lower.startsWith("www.")) {
                Desktop.getDesktop().browse(new URI("https://" + path));
            } else {
                File file = new File(path);
                if (!file.exists()) {
                    showError("File not found:\n" + path);
                    return;
                }
                Desktop.getDesktop().open(file);
            }
        } catch (Exception ex) {
            showError("Unable to open:\n" + path + "\n\n" + ex.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "CampusPulse",
                JOptionPane.WARNING_MESSAGE);
    }

    // PDF, DOCX, LINK ... shown inside the small file icon
    private String getFileTag(String path) {
        if (path == null) return "FILE";
        String lower = path.trim().toLowerCase();
        if (lower.startsWith("http") || lower.startsWith("www.")) return "LINK";

        int dot = lower.lastIndexOf('.');
        if (dot < 0 || dot == lower.length() - 1) return "FILE";

        String ext = lower.substring(dot + 1).toUpperCase();
        return ext.length() > 4 ? "FILE" : ext;
    }

    // ---------------------------------------------------------
    // SMALL BUILDING BLOCKS
    // ---------------------------------------------------------

    // White card with a soft rounded border
    private Section createCard() {
        Section card = new Section(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(16, 20, 16, 20)
        ));
        return card;
    }

    // Title on the left, "View All" on the right
    private JPanel createSectionHeader(String titleText, JButton rightButton) {
        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(NAVY);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(title, BorderLayout.WEST);
        header.add(rightButton, BorderLayout.EAST);
        return header;
    }

    // A small coloured label such as "Registered"
    private JLabel createPill(String text, Color textColor, Color fill) {
        JLabel pill = new JLabel(text, SwingConstants.CENTER);
        pill.setFont(new Font("Segoe UI", Font.BOLD, 12));
        pill.setForeground(textColor);
        pill.setBackground(fill);
        pill.setOpaque(true);
        pill.setBorder(new EmptyBorder(6, 14, 6, 14));
        return pill;
    }

    // Text-only blue button (like "View all" on the dashboard)
    private JButton createLinkButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(BLUE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }

    // filled = true  -> blue button with white text
    // filled = false -> white button with a blue border
    private JButton createButton(String text, boolean filled) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (filled) {
            button.setBackground(BLUE);
            button.setForeground(Color.WHITE);
            button.setBorder(new EmptyBorder(9, 22, 9, 22));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(BLUE);
            button.setBorder(new CompoundBorder(
                new LineBorder(BLUE, 1, true),
                new EmptyBorder(8, 20, 8, 20)
            ));
        }
        return button;
    }

    // A grey line of text such as "No notices have been posted yet."
    private JPanel createMessageRow(String message) {
        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        label.setForeground(Color.GRAY);

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 8));
        row.setOpaque(false);
        row.add(label);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        return row;
    }

    // ---------------------------------------------------------
    // TESTING
    // ---------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new ClubPage("John Doe", 1, "IEEE Students Chapter")
        );
    }
}
