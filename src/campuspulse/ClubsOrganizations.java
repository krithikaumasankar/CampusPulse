package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.*;
import java.net.URL;
import java.sql.*;
import java.util.Calendar;
import java.util.List;

/**
 * Page 1: Clubs & Organizations (the club directory).
 * Shows every club as a card. "View Club" opens ClubPage.
 */
public class ClubsOrganizations extends JFrame {

    private final String username;
    private final int studentId;

    // Colours (same as the Student Dashboard)
    private final Color NAVY = new Color(9, 42, 80);
    private final Color BLUE = new Color(35, 105, 190);
    private final Color BG = new Color(244, 248, 253);
    private final Color TEXT = new Color(20, 53, 95);
    private final Color LINE = new Color(215, 228, 245);

    private static final int CARD_HEIGHT = 92;

    // The category filter: "All", "Co-Curricular" or "Extra-Curricular"
    private String selectedCategory = "All";

    private JButton allButton;
    private JButton coButton;
    private JButton extraButton;
    private JTextField searchField;
    private JPanel clubGrid;
    private JLabel showingLabel;

    public ClubsOrganizations(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        setTitle("CampusPulse - Club Interactive Space");
        setSize(1550, 920);
        setMinimumSize(new Dimension(1200, 750));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);   // full screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        add(new CampusSidebar(this, username, studentId, "Clubs & Organizations"),
            BorderLayout.WEST);
        add(createMainContent(), BorderLayout.CENTER);

        setVisible(true);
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
        content.add(Box.createVerticalStrut(16));
        content.add(createStatistics());
        content.add(Box.createVerticalStrut(16));
        content.add(createFilterRow());
        content.add(Box.createVerticalStrut(18));
        content.add(createClubsHeader());
        content.add(Box.createVerticalStrut(10));
        content.add(createClubGrid());

        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        main.add(scroll, BorderLayout.CENTER);

        // Fill the grid with club cards now that everything exists
        refreshClubList();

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

        JLabel title = new JLabel("Personalized Opportunity & Achievement Hub");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(NAVY);

        JLabel welcome = new JLabel("Welcome, " + username + "!", SwingConstants.RIGHT);
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcome.setForeground(NAVY);

        JLabel hint = new JLabel("Find your next opportunity", SwingConstants.RIGHT);
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        hint.setForeground(Color.GRAY);

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        right.add(welcome);
        right.add(hint);

        top.add(title, BorderLayout.WEST);
        top.add(right, BorderLayout.EAST);
        return top;
    }

    // ---------------------------------------------------------
    // HERO BANNER (college photo + white title box)
    // ---------------------------------------------------------
    private JPanel createHeroBanner() {
        HeroPanel hero = new HeroPanel();
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 210));
        hero.setMinimumSize(new Dimension(0, 210));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, BLUE),
            new EmptyBorder(18, 26, 18, 40)
        ));

        JLabel title = new JLabel("Club Interactive Space");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(NAVY);

        JLabel line1 = new JLabel("Explore clubs, participate in activities");
        line1.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        line1.setForeground(TEXT);

        JLabel line2 = new JLabel("and be a part of our vibrant community.");
        line2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        line2.setForeground(TEXT);

        box.add(title);
        box.add(Box.createVerticalStrut(10));
        box.add(line1);
        box.add(line2);

        JPanel left = new JPanel(new GridBagLayout());   // keeps the box centred vertically
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(0, 22, 0, 0));
        left.add(box);

        hero.add(left, BorderLayout.WEST);
        return hero;
    }

    // Draws the college photo so it always fills the banner
    class HeroPanel extends JPanel {
        private Image collegeImage;

        HeroPanel() {
            URL imageURL = getClass().getResource("/images/convention_center.png");
            if (imageURL != null) {
                collegeImage = new ImageIcon(imageURL).getImage();
            }
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();

            if (collegeImage != null) {
                int imageWidth = collegeImage.getWidth(this);
                int imageHeight = collegeImage.getHeight(this);

                if (imageWidth > 0 && imageHeight > 0) {
                    double scale = Math.max(
                        (double) getWidth() / imageWidth,
                        (double) getHeight() / imageHeight
                    );
                    int scaledWidth = (int) (imageWidth * scale);
                    int scaledHeight = (int) (imageHeight * scale);
                    int x = (getWidth() - scaledWidth) / 2;
                    int y = (getHeight() - scaledHeight) / 2;

                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                            RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.drawImage(collegeImage, x, y, scaledWidth, scaledHeight, this);
                }
            } else {
                g2.setColor(new Color(190, 220, 245));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // STATISTICS CARDS
    // ---------------------------------------------------------
    private JPanel createStatistics() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 16, 0));
        cards.setBackground(BG);
        cards.setPreferredSize(new Dimension(0, 100));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        cards.add(createStatCard(
            "\u263A", String.valueOf(ClubData.getAll().size()), "Total Clubs",
            new Color(218, 237, 255), new Color(30, 110, 205)
        ));
        cards.add(createStatCard(
            "\u25A3", String.valueOf(countActivitiesThisSemester()),
            "Activities This Semester",
            new Color(218, 247, 230), new Color(20, 165, 105)
        ));
        cards.add(createStatCard(
            "\u2691", String.valueOf(countNewNotices()), "New Notices",
            new Color(239, 226, 255), new Color(145, 75, 205)
        ));
        return cards;
    }

    private JPanel createStatCard(String symbol, String number, String label,
                                  Color background, Color accent) {
        JPanel card = new JPanel(new BorderLayout(18, 0));
        card.setBackground(background);
        card.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 4, 0, accent),
            new EmptyBorder(12, 20, 8, 16)
        ));

        JLabel icon = new JLabel(symbol, SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 26));
        icon.setForeground(Color.WHITE);
        icon.setOpaque(true);
        icon.setBackground(accent);
        icon.setPreferredSize(new Dimension(56, 56));

        JPanel iconHolder = new JPanel(new GridBagLayout());   // keeps icon square
        iconHolder.setOpaque(false);
        iconHolder.add(icon);

        JLabel value = new JLabel(number);
        value.setFont(new Font("Segoe UI", Font.BOLD, 32));
        value.setForeground(NAVY);

        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text.setForeground(TEXT);

        JPanel textBox = new JPanel(new GridLayout(2, 1));
        textBox.setOpaque(false);
        textBox.add(value);
        textBox.add(text);

        card.add(iconHolder, BorderLayout.WEST);
        card.add(textBox, BorderLayout.CENTER);
        return card;
    }

    // Club activities that fall in the current semester (Jan-Jun or Jul-Dec)
    private int countActivitiesThisSemester() {
        Calendar start = Calendar.getInstance();
        Calendar end = Calendar.getInstance();
        int year = start.get(Calendar.YEAR);

        if (start.get(Calendar.MONTH) >= Calendar.JULY) {
            start.set(year, Calendar.JULY, 1, 0, 0, 0);
            end.set(year + 1, Calendar.JANUARY, 1, 0, 0, 0);
        } else {
            start.set(year, Calendar.JANUARY, 1, 0, 0, 0);
            end.set(year, Calendar.JULY, 1, 0, 0, 0);
        }

        String sql = "SELECT COUNT(*) FROM ACTIVITY " +
                     "WHERE CLUB_NAME IS NOT NULL " +
                     "AND APPROVAL_STATUS = 'APPROVED' " +
                     "AND START_DATE >= ? AND START_DATE < ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, new java.sql.Date(start.getTimeInMillis()));
            ps.setDate(2, new java.sql.Date(end.getTimeInMillis()));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ex) {
            System.out.println("Could not count club activities: " + ex.getMessage());
        }
        return 0;
    }

    // Notices posted in the last 7 days
    private int countNewNotices() {
        String sql = "SELECT COUNT(*) FROM CLUB_NOTICE "
                   + "WHERE APPROVAL_STATUS = 'APPROVED' "
                   + "AND POSTED_DATE >= SYSDATE - 7";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) return rs.getInt(1);

        } catch (SQLException ex) {
            System.out.println("Could not count notices: " + ex.getMessage());
        }
        return 0;
    }

    // ---------------------------------------------------------
    // FILTER BUTTONS + SEARCH BOX
    // ---------------------------------------------------------
    private JPanel createFilterRow() {
        JPanel row = new JPanel(new BorderLayout());
        row.setBackground(BG);
        row.setPreferredSize(new Dimension(0, 46));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));

        allButton = new JButton("All Clubs");
        coButton = new JButton("Co-Curricular");
        extraButton = new JButton("Extra-Curricular");

        allButton.addActionListener(e -> selectCategory("All"));
        coButton.addActionListener(e -> selectCategory(ClubData.CO_CURRICULAR));
        extraButton.addActionListener(e -> selectCategory(ClubData.EXTRA_CURRICULAR));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttons.setOpaque(false);
        buttons.add(allButton);
        buttons.add(coButton);
        buttons.add(extraButton);

        // Search box with a grey hint text
        searchField = new JTextField() {
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(Color.GRAY);
                    g2.setFont(getFont());
                    g2.drawString("Search clubs by name...",
                            getInsets().left,
                            (getHeight() + g2.getFontMetrics().getAscent()) / 2 - 2);
                    g2.dispose();
                }
            }
        };
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.setPreferredSize(new Dimension(380, 44));
        searchField.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(4, 14, 4, 14)
        ));
        searchField.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { searchField.repaint(); }
            public void focusLost(FocusEvent e) { searchField.repaint(); }
        });
        // Re-filter the clubs every time the text changes
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refreshClubList(); }
            public void removeUpdate(DocumentEvent e) { refreshClubList(); }
            public void changedUpdate(DocumentEvent e) { refreshClubList(); }
        });

        row.add(buttons, BorderLayout.WEST);
        row.add(searchField, BorderLayout.EAST);

        updateFilterButtons();
        return row;
    }

    private void selectCategory(String category) {
        selectedCategory = category;
        updateFilterButtons();
        refreshClubList();
    }

    private void updateFilterButtons() {
        styleFilterButton(allButton, selectedCategory.equals("All"));
        styleFilterButton(coButton, selectedCategory.equals(ClubData.CO_CURRICULAR));
        styleFilterButton(extraButton, selectedCategory.equals(ClubData.EXTRA_CURRICULAR));
    }

    private void styleFilterButton(JButton button, boolean active) {
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(button.getText().length() * 9 + 50, 44));

        if (active) {
            button.setBackground(BLUE);
            button.setForeground(Color.WHITE);
            button.setBorder(new LineBorder(BLUE, 1, true));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(BLUE);
            button.setBorder(new LineBorder(LINE, 1, true));
        }
    }

    // ---------------------------------------------------------
    // "OUR CLUBS" LIST
    // ---------------------------------------------------------
    private JPanel createClubsHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(BG);
        header.setPreferredSize(new Dimension(0, 30));
        header.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));

        JLabel title = new JLabel("Our Clubs");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(NAVY);
        title.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, BLUE),
            new EmptyBorder(0, 10, 0, 0)
        ));

        showingLabel = new JLabel("");
        showingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        showingLabel.setForeground(TEXT);

        header.add(title, BorderLayout.WEST);
        header.add(showingLabel, BorderLayout.EAST);
        return header;
    }

    private JPanel createClubGrid() {
        clubGrid = new JPanel(new GridLayout(0, 2, 16, 14));   // 2 cards per row
        clubGrid.setBackground(BG);
        return clubGrid;
    }

    // Rebuilds the cards using the selected category and the search text
    private void refreshClubList() {
        clubGrid.removeAll();

        String search = searchField.getText().trim().toLowerCase();
        List<ClubData.Club> allClubs = ClubData.getAll();
        int shown = 0;

        for (ClubData.Club club : allClubs) {
            boolean categoryOk = selectedCategory.equals("All")
                    || club.category.equals(selectedCategory);
            boolean nameOk = search.isEmpty()
                    || club.name.toLowerCase().contains(search);

            if (categoryOk && nameOk) {
                clubGrid.add(createClubCard(club));
                shown++;
            }
        }

        if (shown == 0) {
            JLabel empty = new JLabel("No clubs found.");
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 14));
            empty.setForeground(Color.GRAY);
            clubGrid.add(empty);
        }

        // Tell the layout how tall the grid must be
        int rows = (Math.max(shown, 1) + 1) / 2;
        int height = rows * CARD_HEIGHT + (rows - 1) * 14;
        clubGrid.setPreferredSize(new Dimension(0, height));
        clubGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, height));

        showingLabel.setText("Showing " + shown + " of " + allClubs.size() + " clubs");

        clubGrid.revalidate();
        clubGrid.repaint();
    }

    private JPanel createClubCard(ClubData.Club club) {
        Color accent = ClubData.getColor(club.name);

        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(LINE, 1, true),
            new EmptyBorder(12, 12, 12, 16)
        ));
        card.setPreferredSize(new Dimension(0, CARD_HEIGHT));

        // Logo
        ClubData.LogoPanel logo = new ClubData.LogoPanel(
            ClubData.getInitials(club.name), 64, false,
            ClubData.lighten(accent), accent
        );
        JPanel logoHolder = new JPanel(new GridBagLayout());
        logoHolder.setOpaque(false);
        logoHolder.add(logo);

        // Name + category badge, and the tagline below
        JLabel name = new JLabel(club.name);
        name.setFont(new Font("Segoe UI", Font.BOLD, 16));
        name.setForeground(NAVY);

        JLabel badge = createBadge(club.category);

        JPanel nameRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nameRow.setOpaque(false);
        nameRow.add(name);
        nameRow.add(badge);

        JLabel tagline = new JLabel(club.tagline);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tagline.setForeground(TEXT);
        tagline.setBorder(new EmptyBorder(0, 8, 0, 0));

        JPanel textBox = new JPanel(new GridLayout(2, 1, 0, 4));
        textBox.setOpaque(false);
        textBox.add(nameRow);
        textBox.add(tagline);

        JPanel textHolder = new JPanel(new GridBagLayout());
        textHolder.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        textHolder.add(textBox, c);

        // View Club button
        JButton view = new JButton("View Club \u2192");
        view.setFont(new Font("Segoe UI", Font.BOLD, 13));
        view.setForeground(Color.WHITE);
        view.setBackground(BLUE);
        view.setOpaque(true);
        view.setBorderPainted(false);
        view.setFocusPainted(false);
        view.setCursor(new Cursor(Cursor.HAND_CURSOR));
        view.setPreferredSize(new Dimension(130, 40));
        view.addActionListener(e -> openClub(club.name));

        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(view);

        card.add(logoHolder, BorderLayout.WEST);
        card.add(textHolder, BorderLayout.CENTER);
        card.add(buttonHolder, BorderLayout.EAST);
        return card;
    }

    // Small rounded "CO-CURRICULAR" / "EXTRA-CURRICULAR" label
    private JLabel createBadge(String category) {
        boolean co = category.equals(ClubData.CO_CURRICULAR);
        Color fg = co ? new Color(35, 105, 190) : new Color(125, 60, 190);
        Color bg = co ? new Color(225, 240, 255) : new Color(242, 231, 255);

        JLabel badge = new JLabel(category.toUpperCase());
        badge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badge.setForeground(fg);
        badge.setBackground(bg);
        badge.setOpaque(true);
        badge.setBorder(new CompoundBorder(
            new LineBorder(fg, 1, true),
            new EmptyBorder(2, 8, 2, 8)
        ));
        return badge;
    }

    // ---------------------------------------------------------
    // OPEN THE CLUB PAGE
    // ---------------------------------------------------------
    private void openClub(String clubName) {
        dispose();
        new ClubPage(username, studentId, clubName);
    }

    // ---------------------------------------------------------
    // TESTING
    // ---------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new ClubsOrganizations("John Doe", 1)
        );
    }
}
