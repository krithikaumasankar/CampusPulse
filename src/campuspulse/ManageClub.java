package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.datatransfer.DataFlavor;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.table.DefaultTableModel;

/*
 * ManageClub (only for Office Bearers)
 * ------------------------------------
 * The page has these parts, from top to bottom:
 *   1. Banner          : college photo, page title and "Your club" badge
 *   2. Statistics      : how many activities / notices your club has posted
 *   3. Upload cards    : drop or choose a photo -> a small window asks for
 *                        the details -> saved in ACTIVITY / CLUB_NOTICE
 *   4. Recent cards    : the newest image of YOUR club + "View All"
 *
 * The club name is read from OFFICE_BEARER_DETAILS (never typed).
 */
public class ManageClub extends JFrame {

    private final String username;
    private final int studentId;

    // Colours
    private static final Color NAVY = new Color(9, 42, 80);
    private static final Color BLUE = new Color(35, 105, 190);
    private static final Color BG = new Color(244, 248, 253);
    private static final Color TEXT = new Color(20, 53, 95);
    private static final Color LINE = new Color(205, 220, 240);
    private static final Color LIGHT = new Color(222, 236, 255);
    private static final Color GREEN = new Color(20, 165, 105);
    private static final Color PURPLE = new Color(145, 75, 205);
    private static final Color ORANGE = new Color(235, 125, 45);

    // Folder where the uploaded images are saved
    private final String NOTICE_FOLDER = "C:/CampusPulse/notices";

    // Club of the logged-in Office Bearer (read from the database)
    private String clubName = "";
    private String designation = "";

    // Parts of the page that change after the database is read
    private DropZone activityZone;
    private DropZone noticeZone;
    private ImagePanel activityPreview;
    private ImagePanel noticePreview;
    private final JLabel activitiesCount = new JLabel("0");
    private final JLabel noticesCount = new JLabel("0");
    private final JLabel upcomingCount = new JLabel("0");
    private final JLabel pendingCount = new JLabel("0");
    private DefaultTableModel requestsModel;

    public ManageClub(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        loadClubInfo();

        setTitle("CampusPulse - Manage Club");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        // Shared left menu (Office Bearers see "Manage Club" in it)
        add(new CampusSidebar(this, username, studentId, "Manage Club"),
            BorderLayout.WEST);
        add(createRightSide(), BorderLayout.CENTER);

        if (clubName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No club is linked to your account.\n"
                + "Please ask the admin to set your club.",
                "Club Not Found", JOptionPane.WARNING_MESSAGE);
        } else {
            refreshPreviews();
        }

        setVisible(true);
    }

    // ---------------------------------------------------------
    // READ THE CLUB OF THE OFFICE BEARER
    // ---------------------------------------------------------
    private void loadClubInfo() {
        String sql = "SELECT CLUB_NAME, DESIGNATION " +
                     "FROM OFFICE_BEARER_DETAILS WHERE USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String club = rs.getString("CLUB_NAME");
                    String post = rs.getString("DESIGNATION");
                    if (club != null) clubName = club.trim();
                    if (post != null) designation = post.trim();
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // ---------------------------------------------------------
    // SMALL HELPER SHAPES
    // ---------------------------------------------------------

    // A panel with a rounded background and a rounded outline.
    // Its children are cut at the round corners (so a header strip
    // inside it also gets the round top corners).
    static class RoundPanel extends JPanel {
        private final Color border;
        private final int radius;

        RoundPanel(LayoutManager layout, Color fill, Color border, int radius) {
            super(layout);
            this.border = border;
            this.radius = radius;
            setBackground(fill);
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                             radius, radius);
            g2.dispose();
            super.paintComponent(g);
        }

        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setClip(new RoundRectangle2D.Float(
                0, 0, getWidth() - 1, getHeight() - 1, radius, radius));
            super.paintChildren(g2);
            g2.dispose();

            // outline drawn last so the children never cover it
            if (border != null) {
                Graphics2D o = (Graphics2D) g.create();
                o.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                   RenderingHints.VALUE_ANTIALIAS_ON);
                o.setColor(border);
                o.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1,
                                radius, radius);
                o.dispose();
            }
        }
    }

    // A coloured rounded square with a white line icon inside
    // (the icon names are the ones used by the side menu: calendar, clipboard, star ...)
    static class IconBadge extends JComponent {
        private final Color color;
        private final MenuIcon icon;
        private final int size;

        IconBadge(String iconType, Color color, int size) {
            this.color = color;
            this.size = size;
            this.icon = new MenuIcon(iconType, size / 2, Color.WHITE);
            Dimension d = new Dimension(size, size);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillRoundRect(0, 0, size, size, size / 3, size / 3);
            icon.paintIcon(this, g2, (size - size / 2) / 2, (size - size / 2) / 2);
            g2.dispose();
        }
    }

    // The big "upload" picture shown in the drop boxes (circle + arrow)
    static class UploadIcon extends JComponent {

        UploadIcon() {
            Dimension d = new Dimension(84, 84);
            setPreferredSize(d);
            setMinimumSize(d);
            setMaximumSize(d);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            // light blue circle
            g2.setColor(LIGHT);
            g2.fillOval(0, 0, 84, 84);

            // blue arrow pointing up, standing on a tray
            g2.setColor(BLUE);
            g2.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND,
                                         BasicStroke.JOIN_ROUND));
            g2.drawLine(42, 50, 42, 24);                 // arrow shaft
            g2.drawLine(42, 24, 32, 34);                 // left side of the head
            g2.drawLine(42, 24, 52, 34);                 // right side of the head
            g2.drawPolyline(new int[] {26, 26, 58, 58},  // the tray
                            new int[] {50, 60, 60, 50}, 4);
            g2.dispose();
        }
    }

    // Blue rounded button with text
    private JButton createBlueButton(String text, int width, int height) {
        JButton button = new RoundedButton(text, BLUE, false);
        button.setPreferredSize(new Dimension(width, height));
        button.setMaximumSize(new Dimension(width, height));
        return button;
    }

    // ---------------------------------------------------------
    // RIGHT SIDE: top bar + scrolling page
    // ---------------------------------------------------------
    private JPanel createRightSide() {
        JPanel right = new JPanel(new BorderLayout());
        right.setBackground(BG);
        right.add(createTopBar(), BorderLayout.NORTH);   // stays fixed

        // Everything below the top bar, one part under the other
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(BG);
        column.add(createHero());
        column.add(Box.createVerticalStrut(18));
        column.add(createStatsRow());
        column.add(Box.createVerticalStrut(18));
        column.add(createUploadRow());
        column.add(Box.createVerticalStrut(18));
        column.add(createRecentRow());
        column.add(Box.createVerticalStrut(18));
        column.add(createRequestsCard());

        // NORTH keeps every part at its own height; the page scrolls if needed
        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(BG);
        holder.setBorder(new EmptyBorder(15, 18, 18, 18));
        holder.add(column, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(holder);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(
            JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(BG);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        right.add(scroll, BorderLayout.CENTER);
        return right;
    }

    // White top bar, same as the dashboard
    private JPanel createTopBar() {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 70));
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(8, 25, 8, 25)));

        JLabel pageTitle = new JLabel("Manage Club");
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        pageTitle.setForeground(NAVY);

        JLabel dateLabel = new JLabel(
            new SimpleDateFormat("EEEE, dd MMMM yyyy").format(new Date()));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);

        JPanel titleBox = new JPanel(new GridLayout(2, 1));
        titleBox.setOpaque(false);
        titleBox.add(pageTitle);
        titleBox.add(dateLabel);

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

        JLabel roleLabel = new JLabel("Office Bearer");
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
    // 1. BANNER (college photo + title + club badge)
    // ---------------------------------------------------------
    private JPanel createHero() {
        // CoverImagePanel draws the photo exactly like the Dashboard banner
        CoverImagePanel hero = new CoverImagePanel(
            "/images/convention_center.png", "MEPCO SCHLENK ENGINEERING COLLEGE");
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 200));
        hero.setMinimumSize(new Dimension(0, 200));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        // White title box on the left
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, BLUE),
            new EmptyBorder(18, 22, 18, 28)));

        JLabel title = new JLabel("Manage Club");
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(NAVY);

        JLabel line1 = new JLabel("Send club activities and notices");
        line1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        line1.setForeground(TEXT);

        JLabel line2 = new JLabel("They are posted after approval.");
        line2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        line2.setForeground(TEXT);

        box.add(title);
        box.add(Box.createVerticalStrut(8));
        box.add(line1);
        box.add(line2);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(28, 24, 28, 0));
        left.add(box, BorderLayout.WEST);
        hero.add(left, BorderLayout.WEST);

        // "Your club" badge on the right
        JLabel small = new JLabel("YOUR CLUB");
        small.setFont(new Font("Segoe UI", Font.BOLD, 11));
        small.setForeground(Color.GRAY);

        JLabel club = new JLabel(clubName.isEmpty() ? "No club linked" : clubName);
        club.setFont(new Font("Segoe UI", Font.BOLD, 22));
        club.setForeground(NAVY);

        JLabel post = new JLabel(designation.isEmpty() ? " " : designation);
        post.setFont(new Font("Segoe UI", Font.BOLD, 13));
        post.setForeground(BLUE);

        JPanel badgeText = new JPanel();
        badgeText.setLayout(new BoxLayout(badgeText, BoxLayout.Y_AXIS));
        badgeText.setOpaque(false);
        badgeText.setBorder(new EmptyBorder(12, 22, 12, 22));
        badgeText.add(small);
        badgeText.add(Box.createVerticalStrut(2));
        badgeText.add(club);
        badgeText.add(Box.createVerticalStrut(2));
        badgeText.add(post);

        JPanel badge = new RoundPanel(new BorderLayout(),
            new Color(255, 255, 255, 230), null, 20);
        badge.add(badgeText, BorderLayout.CENTER);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(24, 0, 0, 24));
        right.add(badge);
        hero.add(right, BorderLayout.EAST);

        return hero;
    }

    // ---------------------------------------------------------
    // 2. STATISTICS (three small cards)
    // ---------------------------------------------------------
    private JPanel createStatsRow() {
        JPanel row = new JPanel(new GridLayout(1, 4, 16, 0));
        row.setBackground(BG);
        row.setPreferredSize(new Dimension(0, 105));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        row.add(createStatCard("calendar", "Activities Posted", activitiesCount,
            new Color(218, 237, 255), BLUE));
        row.add(createStatCard("clipboard", "Notices Posted", noticesCount,
            new Color(218, 247, 230), GREEN));
        row.add(createStatCard("star", "Upcoming Activities", upcomingCount,
            new Color(239, 226, 255), PURPLE));
        row.add(createStatCard("sliders", "Awaiting Approval", pendingCount,
            new Color(255, 236, 210), ORANGE));
        return row;
    }

    private JPanel createStatCard(String iconType, String title, JLabel valueLabel,
                                  Color background, Color accent) {
        JPanel card = new JPanel(new BorderLayout(14, 0));
        card.setBackground(background);
        // coloured line at the bottom of the card
        card.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 4, 0, accent),
            new EmptyBorder(14, 18, 10, 14)));

        IconBadge badge = new IconBadge(iconType, accent, 52);

        JPanel badgeHolder = new JPanel(new GridBagLayout());   // keeps the badge square
        badgeHolder.setOpaque(false);
        badgeHolder.add(badge);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        heading.setForeground(TEXT);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(NAVY);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(heading);
        text.add(valueLabel);

        card.add(badgeHolder, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    // Counts the rows of this club (the SQL has one ? for the club name)
    private int getCount(String sql) {
        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clubName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0;
    }

    private void refreshStats() {
        activitiesCount.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM ACTIVITY WHERE CLUB_NAME = ? "
            + "AND APPROVAL_STATUS = 'APPROVED'")));
        noticesCount.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM CLUB_NOTICE WHERE CLUB_NAME = ? "
            + "AND APPROVAL_STATUS = 'APPROVED'")));
        upcomingCount.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM ACTIVITY WHERE CLUB_NAME = ? "
            + "AND APPROVAL_STATUS = 'APPROVED' "
            + "AND START_DATE >= TRUNC(SYSDATE)")));
        pendingCount.setText(String.valueOf(getCount(
            "SELECT COUNT(*) FROM CLUB_APPROVAL WHERE CLUB_NAME = ? "
            + "AND FINAL_STATUS = 'PENDING'")));
    }

    // ---------------------------------------------------------
    // 3. UPLOAD CARDS
    // ---------------------------------------------------------
    private JPanel createUploadRow() {
        // Choosing a photo opens the details window
        activityZone = new DropZone("Upload Activity Photo",
                                    photo -> askActivityDetails(photo));
        noticeZone = new DropZone("Upload Notice Image",
                                  image -> askNoticeTitle(image));

        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setBackground(BG);
        row.setPreferredSize(new Dimension(0, 340));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 340));

        row.add(createUploadCard("Activities",
            "Workshops, competitions, hackathons and events",
            "calendar", BLUE, activityZone));
        row.add(createUploadCard("Notices",
            "Winners, results and general announcements",
            "clipboard", GREEN, noticeZone));
        return row;
    }

    // White rounded card: light heading strip + the dashed upload box
    private JPanel createUploadCard(String title, String subtitle,
                                    String iconType, Color accent, DropZone zone) {
        JPanel card = new RoundPanel(new BorderLayout(), Color.WHITE, LINE, 22);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 21));
        heading.setForeground(NAVY);

        JLabel sub = new JLabel(subtitle);
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT);

        JPanel text = new JPanel(new GridLayout(2, 1));
        text.setOpaque(false);
        text.add(heading);
        text.add(sub);

        JPanel header = new JPanel(new BorderLayout(14, 0));
        header.setBackground(LIGHT);
        header.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(12, 16, 12, 16)));
        header.add(new IconBadge(iconType, accent, 44), BorderLayout.WEST);
        header.add(text, BorderLayout.CENTER);

        JPanel body = new JPanel(new BorderLayout());
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(14, 16, 16, 16));
        body.add(zone, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // ---------------------------------------------------------
    // DROP ZONE (dashed box: drag and drop OR Choose File)
    // ---------------------------------------------------------
    class DropZone extends JPanel {
        private final JLabel fileLabel;
        private final Consumer<File> onChosen;   // what to do after a photo is chosen
        private boolean hover = false;           // true while the mouse is over the box

        DropZone(String title, Consumer<File> onChosen) {
            this.onChosen = onChosen;

            setOpaque(false);
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setBorder(new EmptyBorder(10, 10, 10, 10));

            UploadIcon icon = new UploadIcon();
            icon.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel titleLabel = new JLabel(title);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 19));
            titleLabel.setForeground(NAVY);
            titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            JLabel hint = new JLabel("Drag and drop an image here, or");
            hint.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            hint.setForeground(TEXT);
            hint.setAlignmentX(Component.CENTER_ALIGNMENT);

            JButton choose = createBlueButton("Choose File", 150, 42);
            choose.setAlignmentX(Component.CENTER_ALIGNMENT);
            choose.addActionListener(e -> chooseFile());

            JLabel formats = new JLabel("Supported formats: JPG, PNG");
            formats.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            formats.setForeground(Color.GRAY);
            formats.setAlignmentX(Component.CENTER_ALIGNMENT);

            fileLabel = new JLabel(" ");
            fileLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
            fileLabel.setForeground(BLUE);
            fileLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

            add(Box.createVerticalGlue());
            add(icon);
            add(Box.createVerticalStrut(8));
            add(titleLabel);
            add(Box.createVerticalStrut(4));
            add(hint);
            add(Box.createVerticalStrut(10));
            add(choose);
            add(Box.createVerticalStrut(10));
            add(formats);
            add(Box.createVerticalStrut(2));
            add(fileLabel);
            add(Box.createVerticalGlue());

            // Light blue background while the mouse is over the box
            addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                public void mouseExited(MouseEvent e) {
                    // moving onto the button inside the box does not count as leaving
                    hover = contains(e.getPoint());
                    repaint();
                }
            });

            // Drag and drop: accepts files dropped on this box
            setTransferHandler(new TransferHandler() {
                public boolean canImport(TransferHandler.TransferSupport support) {
                    return support.isDataFlavorSupported(
                        DataFlavor.javaFileListFlavor);
                }

                @SuppressWarnings("unchecked")
                public boolean importData(TransferHandler.TransferSupport support) {
                    try {
                        List<File> files = (List<File>) support
                            .getTransferable()
                            .getTransferData(DataFlavor.javaFileListFlavor);
                        if (files.size() > 0) {
                            acceptFile(files.get(0));
                        }
                        return true;
                    } catch (Exception ex) {
                        return false;
                    }
                }
            });
        }

        private void chooseFile() {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter(
                "Images (JPG, PNG)", "jpg", "jpeg", "png"));
            if (chooser.showOpenDialog(ManageClub.this)
                    == JFileChooser.APPROVE_OPTION) {
                acceptFile(chooser.getSelectedFile());
            }
        }

        // Checks the file, remembers it and tells the page
        private void acceptFile(File chosen) {
            if (!isImageFile(chosen)) {
                JOptionPane.showMessageDialog(ManageClub.this,
                    "Please choose a JPG or PNG image.",
                    "Wrong File Type", JOptionPane.WARNING_MESSAGE);
                return;
            }
            fileLabel.setText("Selected: " + chosen.getName());
            onChosen.accept(chosen);
        }

        void clear() {
            fileLabel.setText(" ");
        }

        // Draws the background tint and the dashed blue border
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);

            if (hover) {
                g2.setColor(new Color(240, 247, 255));
                g2.fillRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            }

            float[] dash = {6f, 5f};
            g2.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_BUTT,
                BasicStroke.JOIN_MITER, 10f, dash, 0f));
            g2.setColor(BLUE);
            g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
            g2.dispose();
        }
    }

    private boolean isImageFile(File f) {
        String name = f.getName().toLowerCase();
        return name.endsWith(".jpg") || name.endsWith(".jpeg")
            || name.endsWith(".png");
    }

    // ---------------------------------------------------------
    // THE SMALL WINDOWS THAT ASK FOR THE DETAILS
    // ---------------------------------------------------------

    // A small preview of the chosen photo (shown at the top of the windows)
    private JLabel createPhotoPreview(File photo) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(320, 150));
        label.setOpaque(true);
        label.setBackground(new Color(240, 246, 253));
        label.setBorder(new LineBorder(LINE, 1, true));

        Image image = new ImageIcon(photo.getPath()).getImage();
        int w = image.getWidth(null);
        int h = image.getHeight(null);

        if (w > 0 && h > 0) {
            double scale = Math.min(300.0 / w, 140.0 / h);   // fit inside the box
            int newW = Math.max(1, (int) (w * scale));
            int newH = Math.max(1, (int) (h * scale));
            label.setIcon(new ImageIcon(
                image.getScaledInstance(newW, newH, Image.SCALE_SMOOTH)));
        }
        return label;
    }

    // Activity: name, category, start date, venue, link
    private void askActivityDetails(File photo) {
        if (clubName.isEmpty()) {
            showWarning("No club is linked to your account.");
            activityZone.clear();
            return;
        }

        JTextField name = new JTextField(22);
        JComboBox<String> category = new JComboBox<String>(new String[] {
            "Workshop", "Competition", "Hackathon", "College Event"
        });
        JTextField date = new JTextField(
            new SimpleDateFormat("dd-MM-yyyy").format(new Date()));
        JTextField venue = new JTextField();
        JTextField link = new JTextField();

        JPanel fields = new JPanel(new GridLayout(0, 2, 10, 10));
        fields.add(new JLabel("Activity Name"));
        fields.add(name);
        fields.add(new JLabel("Category"));
        fields.add(category);
        fields.add(new JLabel("Start Date (DD-MM-YYYY)"));
        fields.add(date);
        fields.add(new JLabel("Venue"));
        fields.add(venue);
        fields.add(new JLabel("Registration Link (optional)"));
        fields.add(link);

        // photo preview on top, the fields below it
        JPanel form = new JPanel(new BorderLayout(0, 14));
        form.add(createPhotoPreview(photo), BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form,
                "Activity Details", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                activityZone.clear();   // cancelled: forget the photo
                return;
            }

            if (name.getText().trim().isEmpty()
                    || date.getText().trim().isEmpty()
                    || venue.getText().trim().isEmpty()) {
                showWarning("Please fill Activity Name, Start Date and Venue.");
                continue;   // show the window again with the same values
            }

            Date startDate;
            try {
                SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
                format.setLenient(false);
                startDate = format.parse(date.getText().trim());
            } catch (ParseException ex) {
                showWarning("Start Date must look like 15-11-2026 (DD-MM-YYYY).");
                continue;
            }

            String linkText = link.getText().trim();
            if (!linkText.isEmpty() && !linkText.startsWith("http://")
                    && !linkText.startsWith("https://")) {
                showWarning("The registration link must start with http:// or https://");
                continue;
            }

            saveActivity(photo, name.getText().trim(),
                ((String) category.getSelectedItem()).toUpperCase(),
                startDate, venue.getText().trim(), linkText);
            return;
        }
    }

    // Notice: only the title
    private void askNoticeTitle(File image) {
        if (clubName.isEmpty()) {
            showWarning("No club is linked to your account.");
            noticeZone.clear();
            return;
        }

        JTextField title = new JTextField(24);

        JLabel hint = new JLabel("<html><div style='width:280px'>Use notices only "
            + "for general announcements: winners, results, meeting notices. "
            + "Workshops and competitions go under Activities.</div></html>");
        hint.setForeground(Color.GRAY);

        JPanel fields = new JPanel(new GridLayout(0, 1, 0, 8));
        fields.add(new JLabel("Notice Title"));
        fields.add(title);
        fields.add(hint);

        JPanel form = new JPanel(new BorderLayout(0, 14));
        form.add(createPhotoPreview(image), BorderLayout.NORTH);
        form.add(fields, BorderLayout.CENTER);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this, form,
                "Notice Details", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                noticeZone.clear();
                return;
            }

            if (title.getText().trim().isEmpty()) {
                showWarning("Please enter the notice title.");
                continue;
            }

            saveNotice(image, title.getText().trim());
            return;
        }
    }

    // ---------------------------------------------------------
    // SAVING
    // ---------------------------------------------------------

    // Copies the chosen image into C:/CampusPulse/notices/
    // and returns the path (with forward slashes) to store in the database.
    private String copyToNoticeFolder(File chosen) throws IOException {
        File folder = new File(NOTICE_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String newName = System.currentTimeMillis() + "_"
            + chosen.getName().replace(" ", "_");

        File target = new File(folder, newName);
        Files.copy(chosen.toPath(), target.toPath(),
                   StandardCopyOption.REPLACE_EXISTING);
        return target.getPath().replace("\\", "/");
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Manage Club",
                                      JOptionPane.WARNING_MESSAGE);
    }

    // An Office Bearer cannot post directly.  The activity is saved as
    // PENDING and a request goes to the Faculty In-charge of the club and
    // to the HOD.  Students see it only after BOTH have approved it.
    private void saveActivity(File photo, String name, String category,
                              Date startDate, String venue, String link) {
        if (!approversExist()) return;

        String sql =
            "INSERT INTO ACTIVITY (NAME, CATEGORY, START_DATE, VENUE, " +
            "ORGANIZER, EXTERNAL_URL, STATUS, ATTACHMENT_PATH, " +
            "ATTACHMENT_TYPE, CLUB_NAME, APPROVAL_STATUS) " +
            "VALUES (?, ?, ?, ?, ?, ?, 'ACTIVE', ?, 'IMAGE', ?, 'PENDING')";

        String savedPath = null;

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                savedPath = copyToNoticeFolder(photo);
                int newId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, new String[] { "ACTIVITY_ID" })) {

                    ps.setString(1, name);
                    ps.setString(2, category);
                    ps.setDate(3, new java.sql.Date(startDate.getTime()));
                    ps.setString(4, venue);
                    ps.setString(5, clubName);          // organizer = the club
                    if (link.isEmpty()) {
                        ps.setNull(6, Types.VARCHAR);   // link is optional
                    } else {
                        ps.setString(6, link);
                    }
                    ps.setString(7, savedPath);
                    ps.setString(8, clubName);          // always the OB's own club
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("The new activity has no ID.");
                        }
                        newId = keys.getInt(1);
                    }
                }

                ClubApproval.submit(con, ClubApproval.TYPE_ACTIVITY,
                                    newId, clubName, name, studentId);
                con.commit();

            } catch (SQLException | IOException ex) {
                con.rollback();
                if (savedPath != null) new File(savedPath).delete();
                throw ex;
            }

            JOptionPane.showMessageDialog(this,
                "Your activity has been sent for approval.\n"
                + "It will be posted after the Faculty In-charge and the "
                + "HOD both approve it.\nYou can follow it under "
                + "\"Requests & Approval Status\" below.",
                "Sent for Approval", JOptionPane.INFORMATION_MESSAGE);

            activityZone.clear();
            refreshPreviews();

        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to send the activity.\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // Same for a notice
    private void saveNotice(File image, String title) {
        if (!approversExist()) return;

        String sql = "INSERT INTO CLUB_NOTICE (CLUB_NAME, TITLE, FILE_PATH, "
                   + "APPROVAL_STATUS) VALUES (?, ?, ?, 'PENDING')";

        String savedPath = null;

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                savedPath = copyToNoticeFolder(image);
                int newId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, new String[] { "NOTICE_ID" })) {

                    ps.setString(1, clubName);   // always the OB's own club
                    ps.setString(2, title);
                    ps.setString(3, savedPath);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("The new notice has no ID.");
                        }
                        newId = keys.getInt(1);
                    }
                }

                ClubApproval.submit(con, ClubApproval.TYPE_NOTICE,
                                    newId, clubName, title, studentId);
                con.commit();

            } catch (SQLException | IOException ex) {
                con.rollback();
                if (savedPath != null) new File(savedPath).delete();
                throw ex;
            }

            JOptionPane.showMessageDialog(this,
                "Your notice has been sent for approval.\n"
                + "It will be posted after the Faculty In-charge and the "
                + "HOD both approve it.\nYou can follow it under "
                + "\"Requests & Approval Status\" below.",
                "Sent for Approval", JOptionPane.INFORMATION_MESSAGE);

            noticeZone.clear();
            refreshPreviews();

        } catch (SQLException | IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to send the notice.\n" + ex.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }

    // A request needs a Faculty In-charge (of this club) and a HOD.
    // If one of them is not registered the request would wait for ever,
    // so the Office Bearer is told before anything is saved.
    private boolean approversExist() {
        String incharge = "SELECT COUNT(*) FROM ADMIN_DETAILS "
            + "WHERE DESIGNATION = 'FACULTY_INCHARGE' "
            + "AND UPPER(TRIM(CLUB_NAME)) = UPPER(TRIM(?))";
        String hod = "SELECT COUNT(*) FROM ADMIN_DETAILS "
            + "WHERE DESIGNATION = 'HOD' AND ? IS NOT NULL";

        try (Connection con = DBCConnection.getConnection()) {
            if (count(con, incharge, clubName) == 0) {
                showWarning("No Faculty In-charge is registered for "
                    + clubName + " yet.\nPlease ask the admin to add one, "
                    + "then send your request again.");
                return false;
            }
            if (count(con, hod, clubName) == 0) {
                showWarning("No HOD is registered yet.\n"
                    + "Please ask the admin to add one, then send your "
                    + "request again.");
                return false;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            showWarning("Unable to check the approvers.\n" + ex.getMessage());
            return false;
        }
        return true;
    }

    private int count(Connection con, String sql, String value)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // ---------------------------------------------------------
    // 4. RECENT CARDS (newest image of this club + View All)
    // ---------------------------------------------------------
    private JPanel createRecentRow() {
        JPanel row = new JPanel(new GridLayout(1, 2, 20, 0));
        row.setBackground(BG);
        row.setPreferredSize(new Dimension(0, 280));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 280));

        row.add(createRecentCard("Recent Activities", "calendar", BLUE, true));
        row.add(createRecentCard("Recent Notices", "clipboard", GREEN, false));
        return row;
    }

    private JPanel createRecentCard(String titleText, String iconType,
                                    Color accent, boolean isActivity) {
        JPanel card = new RoundPanel(new BorderLayout(0, 10), Color.WHITE, LINE, 22);
        card.setBorder(new EmptyBorder(14, 16, 16, 16));

        JLabel title = new JLabel(titleText);
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(NAVY);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        left.setOpaque(false);
        left.add(new IconBadge(iconType, accent, 34));
        left.add(title);

        JButton viewAll = new JButton("View All  \u2192");
        viewAll.setFont(new Font("Segoe UI", Font.BOLD, 13));
        viewAll.setForeground(BLUE);
        viewAll.setContentAreaFilled(false);
        viewAll.setBorderPainted(false);
        viewAll.setFocusPainted(false);
        viewAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        viewAll.addActionListener(e -> showAll(isActivity));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(left, BorderLayout.WEST);
        header.add(viewAll, BorderLayout.EAST);

        ImagePanel preview = new ImagePanel();
        if (isActivity) activityPreview = preview;
        else noticePreview = preview;

        card.add(header, BorderLayout.NORTH);
        card.add(preview, BorderLayout.CENTER);
        return card;
    }

    // Shows one image, scaled to fill the box. Click = open the file.
    class ImagePanel extends JPanel {
        private Image image;
        private String path;
        private String caption = "";
        private String dateText = "";
        private String emptyText = "";
        private String emptyHint = "";

        ImagePanel() {
            setOpaque(false);
            addMouseListener(new MouseAdapter() {
                public void mouseClicked(MouseEvent e) {
                    if (path != null) openFile(path);
                }
            });
        }

        // a null "newPath" means: nothing to show yet
        void show(String newPath, String caption, String dateText,
                  String emptyText, String emptyHint) {
            this.path = null;
            this.image = null;
            this.caption = caption == null ? "" : caption;
            this.dateText = dateText == null ? "" : dateText;
            this.emptyText = emptyText;
            this.emptyHint = emptyHint;

            if (newPath != null) {
                if (new File(newPath).exists()) {
                    this.image = new ImageIcon(newPath).getImage();
                    this.path = newPath;
                } else {
                    this.emptyText = "The image file was not found.";
                    this.emptyHint = newPath;
                }
            }
            setCursor(this.path == null ? Cursor.getDefaultCursor()
                                        : new Cursor(Cursor.HAND_CURSOR));
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                                RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int w = getWidth();
            int h = getHeight();
            g2.setClip(new RoundRectangle2D.Float(0, 0, w, h, 16, 16));

            // Nothing to show: a soft box with two lines of text
            if (image == null || image.getWidth(null) <= 0) {
                g2.setColor(new Color(240, 246, 253));
                g2.fillRect(0, 0, w, h);

                g2.setColor(Color.GRAY);
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 15));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(emptyText, (w - fm.stringWidth(emptyText)) / 2, h / 2);

                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                fm = g2.getFontMetrics();
                g2.drawString(emptyHint, (w - fm.stringWidth(emptyHint)) / 2, h / 2 + 22);
                g2.dispose();
                return;
            }

            // scale so the picture covers the whole box (centre is kept)
            int iw = image.getWidth(null);
            int ih = image.getHeight(null);
            double scale = Math.max((double) w / iw, (double) h / ih);
            int dw = (int) (iw * scale);
            int dh = (int) (ih * scale);
            g2.drawImage(image, (w - dw) / 2, (h - dh) / 2, dw, dh, null);

            // dark strip at the bottom with the title and the date
            if (!caption.isEmpty()) {
                g2.setColor(new Color(0, 0, 0, 140));
                g2.fillRect(0, h - 52, w, 52);

                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
                g2.drawString(caption, 14, h - 29);

                g2.setColor(new Color(215, 228, 245));
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g2.drawString(dateText, 14, h - 10);
            }
            g2.dispose();
        }
    }

    // Reads the newest row of THIS club and shows it in the preview boxes
    private void refreshPreviews() {
        String[] activity = loadLatest(true);
        String[] notice = loadLatest(false);

        activityPreview.show(
            activity == null ? null : activity[1],
            activity == null ? "" : activity[0],
            activity == null ? "" : activity[2],
            "No activities added yet.",
            "Upload a photo above and it will show here.");

        noticePreview.show(
            notice == null ? null : notice[1],
            notice == null ? "" : notice[0],
            notice == null ? "" : notice[2],
            "No notices posted yet.",
            "Upload an image above and it will show here.");

        refreshStats();
        refreshRequests();
    }

    // returns { title, path, dateText } of the newest row, or null
    private String[] loadLatest(boolean isActivity) {
        String sql = isActivity
            ? "SELECT NAME, ATTACHMENT_PATH, START_DATE FROM ACTIVITY " +
              "WHERE CLUB_NAME = ? AND APPROVAL_STATUS = 'APPROVED' " +
              "ORDER BY ACTIVITY_ID DESC"
            : "SELECT TITLE, FILE_PATH, POSTED_DATE FROM CLUB_NOTICE " +
              "WHERE CLUB_NAME = ? AND APPROVAL_STATUS = 'APPROVED' " +
              "ORDER BY NOTICE_ID DESC";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clubName);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Date date = rs.getTimestamp(3);
                    String dateText = date == null ? ""
                        : (isActivity ? "Date: " : "Posted: ")
                          + new SimpleDateFormat("dd MMM yyyy").format(date);
                    return new String[] {
                        rs.getString(1), rs.getString(2), dateText };
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return null;
    }

    // ---------------------------------------------------------
    // 5. REQUESTS AND THEIR APPROVAL STATUS
    // ---------------------------------------------------------
    private JPanel createRequestsCard() {
        JPanel card = new RoundPanel(new BorderLayout(0, 10), Color.WHITE, LINE, 22);
        card.setBorder(new EmptyBorder(14, 16, 16, 16));
        card.setPreferredSize(new Dimension(0, 320));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 320));

        JLabel title = new JLabel("Requests & Approval Status");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(NAVY);

        JLabel sub = new JLabel("An activity or notice is posted only after "
            + "the Faculty In-charge and the HOD have both approved it.");
        sub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sub.setForeground(TEXT);

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 3));
        header.setOpaque(false);
        header.add(title);
        header.add(sub);

        requestsModel = new DefaultTableModel(new String[] {
            "Type", "Title", "Sent on", "Faculty In-charge", "HOD",
            "Result", "Remarks"
        }, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable requests = new JTable(requestsModel);
        requests.setRowHeight(30);
        requests.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        requests.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        requests.getTableHeader().setReorderingAllowed(false);
        requests.getColumnModel().getColumn(1).setPreferredWidth(220);
        requests.getColumnModel().getColumn(6).setPreferredWidth(260);

        JScrollPane scroll = new JScrollPane(requests);
        scroll.setBorder(new LineBorder(LINE, 1));
        scroll.getViewport().setBackground(Color.WHITE);

        card.add(header, BorderLayout.NORTH);
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    // The newest 20 requests of this club
    private void refreshRequests() {
        if (requestsModel == null) return;
        requestsModel.setRowCount(0);

        String sql =
            "SELECT REQUEST_TYPE, TITLE, REQUESTED_DATE, INCHARGE_STATUS, " +
            "HOD_STATUS, FINAL_STATUS, INCHARGE_REMARKS, HOD_REMARKS " +
            "FROM CLUB_APPROVAL WHERE CLUB_NAME = ? " +
            "ORDER BY REQUESTED_DATE DESC, REQUEST_ID DESC " +
            "FETCH FIRST 20 ROWS ONLY";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clubName);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sent = rs.getTimestamp("REQUESTED_DATE");

                    String remarks = "";
                    String r1 = rs.getString("INCHARGE_REMARKS");
                    String r2 = rs.getString("HOD_REMARKS");
                    if (r1 != null && !r1.trim().isEmpty()) {
                        remarks += "In-charge: " + r1.trim();
                    }
                    if (r2 != null && !r2.trim().isEmpty()) {
                        remarks += (remarks.isEmpty() ? "" : "   ")
                                 + "HOD: " + r2.trim();
                    }

                    requestsModel.addRow(new Object[] {
                        nice(rs.getString("REQUEST_TYPE")),
                        rs.getString("TITLE"),
                        sent == null ? "" : new SimpleDateFormat(
                            "dd MMM yyyy").format(sent),
                        nice(rs.getString("INCHARGE_STATUS")),
                        nice(rs.getString("HOD_STATUS")),
                        nice(rs.getString("FINAL_STATUS")),
                        remarks
                    });
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    // APPROVED -> Approved
    private String nice(String text) {
        if (text == null || text.isEmpty()) return "";
        return text.substring(0, 1).toUpperCase()
             + text.substring(1).toLowerCase();
    }

    // ---------------------------------------------------------
    // "VIEW ALL" WINDOW
    // ---------------------------------------------------------
    private void showAll(boolean isActivity) {
        JPanel list = new JPanel();
        list.setBackground(Color.WHITE);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        fillList(list, isActivity);

        JScrollPane scroll = new JScrollPane(list);
        scroll.setPreferredSize(new Dimension(620, 420));
        scroll.getVerticalScrollBar().setUnitIncrement(12);

        JOptionPane.showMessageDialog(this, scroll,
            isActivity ? "All Activities" : "All Notices",
            JOptionPane.PLAIN_MESSAGE);
    }

    private void fillList(JPanel target, boolean isActivity) {
        String sql;
        String datePrefix;

        if (isActivity) {
            sql = "SELECT NAME AS ITEM_TITLE, START_DATE AS ITEM_DATE, " +
                  "ATTACHMENT_PATH AS ITEM_PATH FROM ACTIVITY " +
                  "WHERE CLUB_NAME = ? AND APPROVAL_STATUS = 'APPROVED' " +
                  "ORDER BY ACTIVITY_ID DESC";
            datePrefix = "Date: ";
        } else {
            sql = "SELECT TITLE AS ITEM_TITLE, POSTED_DATE AS ITEM_DATE, " +
                  "FILE_PATH AS ITEM_PATH FROM CLUB_NOTICE " +
                  "WHERE CLUB_NAME = ? AND APPROVAL_STATUS = 'APPROVED' " +
                  "ORDER BY NOTICE_ID DESC";
            datePrefix = "Posted: ";
        }

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, clubName);

            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;

                while (rs.next()) {
                    Date date = rs.getTimestamp("ITEM_DATE");
                    String dateText = date == null ? ""
                        : new SimpleDateFormat("dd MMM yyyy").format(date);

                    target.add(createRow(rs.getString("ITEM_TITLE"),
                        datePrefix + dateText, rs.getString("ITEM_PATH")));
                    count++;
                }

                if (count == 0) {
                    JLabel empty = new JLabel(isActivity
                        ? "No activities added yet." : "No notices posted yet.");
                    empty.setFont(new Font("Segoe UI", Font.ITALIC, 13));
                    empty.setForeground(Color.GRAY);
                    empty.setBorder(new EmptyBorder(15, 5, 0, 0));
                    target.add(empty);
                }
            }

        } catch (SQLException ex) {
            target.add(new JLabel("Unable to load the list."));
            ex.printStackTrace();
        }
    }

    // One row: small picture + title + date + View button
    private JPanel createRow(String title, String dateText, String path) {
        JPanel row = new JPanel(new BorderLayout(12, 0));
        row.setBackground(Color.WHITE);
        row.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(8, 4, 8, 4)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 95));

        JLabel nameLabel = new JLabel(title);
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        nameLabel.setForeground(TEXT);

        JLabel dateLabel = new JLabel(dateText);
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        dateLabel.setForeground(Color.GRAY);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 4));
        text.setOpaque(false);
        text.add(nameLabel);
        text.add(dateLabel);

        JButton view = createBlueButton("View", 90, 36);
        view.addActionListener(e -> openFile(path));

        JPanel viewHolder = new JPanel(new GridBagLayout());
        viewHolder.setOpaque(false);
        viewHolder.add(view);

        row.add(createThumbnail(path), BorderLayout.WEST);
        row.add(text, BorderLayout.CENTER);
        row.add(viewHolder, BorderLayout.EAST);
        return row;
    }

    private JLabel createThumbnail(String path) {
        JLabel label = new JLabel("No image", SwingConstants.CENTER);
        label.setPreferredSize(new Dimension(110, 70));
        label.setOpaque(true);
        label.setBackground(BG);
        label.setForeground(Color.GRAY);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        if (path != null) {
            File f = new File(path);
            if (f.exists() && isImageFile(f)) {
                Image img = new ImageIcon(path).getImage()
                    .getScaledInstance(110, 70, Image.SCALE_SMOOTH);
                label.setText("");
                label.setIcon(new ImageIcon(img));
            }
        }
        return label;
    }

    // Opens the saved image with the default program of the computer
    private void openFile(String path) {
        if (path == null || path.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No file is attached.",
                "Manage Club", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        File f = new File(path);
        if (!f.exists()) {
            JOptionPane.showMessageDialog(this, "File not found:\n" + path,
                "File not found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Desktop.getDesktop().open(f);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Unable to open the file.",
                "Manage Club", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------------------------------------------------------
    // TESTING
    // ---------------------------------------------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ManageClub("mohan", 1));
    }
}
