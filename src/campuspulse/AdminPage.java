package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;

/*
 * AdminPage
 * ---------
 * The common part of every admin page:
 *   - the navy sidebar and the white top bar
 *   - rounded boxes and buttons
 *   - a styled table with page numbers (1 2 3 >)
 *
 * StudentsPage, OfficeBearersPage, RegistrationsPage and
 * CertificatesPage all "extend" this class, so each of them only
 * contains the things that are special for that page.
 *
 * HOW THE TABLE DATA WORKS (important, but simple):
 *   allRows holds one Object[] for every row.
 *   The LAST item of every Object[] is the database ID (hidden).
 *   The items before it are shown in the table, starting from the
 *   2nd column (the 1st column "S.No" is added automatically).
 */
public abstract class AdminPage extends JFrame {

    protected final String username;
    protected final int adminId;
    protected final String activeMenu;

    // HOD / IE Faculty / Faculty In-charge (decides the menu and the rights)
    protected final AdminRole role;

    // Colours (same as the dashboard)
    protected final Color NAVY = new Color(9, 42, 80);
    protected final Color BLUE = new Color(35, 105, 190);
    protected final Color BG = new Color(244, 248, 253);
    protected final Color TEXT = new Color(20, 53, 95);
    protected final Color LINE = new Color(215, 228, 245);
    protected final Color LIGHT_BLUE = new Color(222, 239, 255);

    // How many rows are shown on one page of the table
    protected final int ROWS_PER_PAGE = 5;

    // The white area under the top bar. Every page puts its content here.
    protected JPanel contentHolder;

    // The table of the page
    protected DefaultTableModel tableModel;
    protected JTable table;
    protected JPanel paginationPanel;

    // All rows of the table (all pages together)
    protected ArrayList<Object[]> allRows = new ArrayList<Object[]>();
    protected int currentPage = 1;

    protected AdminPage(
        String username, int adminId,
        String pageTitle, String symbol, String activeMenu
    ) {
        this.username = username;
        this.adminId = adminId;
        this.activeMenu = activeMenu;
        this.role = AdminRole.load(adminId);

        setTitle("CampusPulse - " + pageTitle);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(BG);
        main.add(createTopBar(pageTitle, symbol), BorderLayout.NORTH);

        contentHolder = new JPanel(new BorderLayout());
        contentHolder.setBackground(BG);
        contentHolder.setBorder(new EmptyBorder(20, 24, 20, 24));
        main.add(contentHolder, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);
    }

    // Every page must say how it reads its data from the database
    protected abstract void loadData();

    // Pages that have Edit / Delete icons override these two methods
    protected void editRow(Object[] data) { }

    protected void deleteRow(Object[] data) { }

    // ---------------------------------------------------------
    // OPENING OTHER PAGES  (used by the sidebar buttons)
    // -------------------------------------------------------
    public static void openPage(
    	    JFrame current, String name, String username, int adminId
    	) {
    	    JFrame next = null;

    	    // Each category (HOD / IE Faculty / Faculty In-charge) can open
    	    // only the pages of its own menu
    	    if (!AdminRole.load(adminId).canOpen(name)) {
    	        JOptionPane.showMessageDialog(
    	            current, "You do not have access to " + name + ".",
    	            "CampusPulse", JOptionPane.WARNING_MESSAGE
    	        );
    	        return;
    	    }

    	    if (name.equals("Dashboard")) {
    	        next = new AdminDashboard(username, adminId);
    	    } else if (name.equals("Students")) {
    	        next = new StudentsPage(username, adminId);
    	    } else if (name.equals("Office Bearers")) {
    	        next = new OfficeBearersPage(username, adminId);
    	    } else if (name.equals("Manage Activities")) {
    	        next = new ManageActivities(username, adminId);
    	    } else if (name.equals("Club Approvals")) {
    	        next = new ClubApprovalsPage(username, adminId);
    	    } else if (name.equals("Registrations")) {
    	        next = new RegistrationsPage(username, adminId);
    	    } else if (name.equals("Certificates")) {
    	        next = new CertificatesPage(username, adminId);
    	    } else if (name.equals("My Profile")) {
    	        next = new AdminProfile(username, adminId);
    	    }
    	    
    	    if (next == null) {
    	        JOptionPane.showMessageDialog(
    	            current, name + " page is not connected yet.",
    	            "CampusPulse", JOptionPane.INFORMATION_MESSAGE
    	        );
    	        return;
    	    }

    	    next.setVisible(true);   // show the new page first
    	    current.dispose();       // then close the old one
    	}
    // ---------------------------------------------------------
    // ROUND SHAPES
    // ---------------------------------------------------------

    // A panel whose background is a rounded box
    protected static class RoundPanel extends JPanel {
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
    protected static class RoundButton extends JButton {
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
            super.paintComponent(g);   // draws the text on top
        }
    }

    // A small rounded label (used for "Registered", "Download" ...)
    protected static class StatusLabel extends JLabel {
        private final Color fill;

        StatusLabel(String text, Color fill, Color textColor) {
            super(text);
            this.fill = fill;
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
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
            super.paintComponent(g);
        }
    }

    // The small blue (edit) and red (delete) squares in the Actions column
    protected static class ActionIcon extends JLabel {
        private final Color fill;

        ActionIcon(String symbol, Color fill) {
            super(symbol, SwingConstants.CENTER);
            this.fill = fill;
            setFont(new Font("Segoe UI Symbol", Font.BOLD, 14));
            setForeground(Color.WHITE);
            setPreferredSize(new Dimension(30, 30));
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // A text box that shows grey hint text while it is empty
    protected class SearchBox extends JTextField {
        private final String hint;

        SearchBox(String hint) {
            this.hint = hint;
            setOpaque(false);
            setBorder(null);
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setForeground(TEXT);
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(
                    RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_ON
                );
                g2.setFont(getFont());
                g2.setColor(new Color(130, 150, 175));
                FontMetrics fm = g2.getFontMetrics();
                int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                g2.drawString(hint, getInsets().left, y);
                g2.dispose();
            }
        }
    }

    // ---------------------------------------------------------
    // SMALL HELPERS
    // ---------------------------------------------------------

    // Rounded button used above the tables (Search, Add ...)
    protected JButton createButton(String text, Color color) {
        JButton button = new RoundButton(text, 24);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(color);
        button.setBorder(new EmptyBorder(13, 24, 13, 24));
        return button;
    }

    // White rounded box with a thin outline (holds a text box / combo box)
    protected JPanel createRoundBox(JComponent inside) {
        JPanel box = new RoundPanel(new BorderLayout(), Color.WHITE, 22);
        box.setBorder(new RoundBorder(new Color(190, 210, 235), 22));
        box.setPreferredSize(new Dimension(100, 46));
        box.add(inside, BorderLayout.CENTER);
        return box;
    }

    // The row above the table: leftPart fills the space, buttons on the right
    protected JPanel createToolbar(JComponent leftPart, JButton... buttons) {
        JPanel toolbar = new JPanel(new BorderLayout(14, 0));
        toolbar.setOpaque(false);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        for (JButton button : buttons) {
            right.add(button);
        }

        toolbar.add(leftPart, BorderLayout.CENTER);
        toolbar.add(right, BorderLayout.EAST);
        return toolbar;
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(
            this, message, "CampusPulse", JOptionPane.ERROR_MESSAGE
        );
    }

    protected void showInfo(String message) {
        JOptionPane.showMessageDialog(
            this, message, "CampusPulse", JOptionPane.INFORMATION_MESSAGE
        );
    }

    protected boolean confirmDelete(String what) {
        int option = JOptionPane.showConfirmDialog(
            this, "Do you really want to delete " + what + "?",
            "Delete", JOptionPane.YES_NO_OPTION
        );
        return option == JOptionPane.YES_OPTION;
    }

    // Shows a small form (label + text box in every line).
    // Returns true when the person pressed OK.
    protected boolean showForm(
        String title, String[] labels, JTextField[] fields
    ) {
        JPanel form = new JPanel(new GridLayout(labels.length, 2, 10, 10));
        for (int i = 0; i < labels.length; i++) {
            form.add(new JLabel(labels[i]));
            form.add(fields[i]);
        }
        int result = JOptionPane.showConfirmDialog(
            this, form, title,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE
        );
        return result == JOptionPane.OK_OPTION;
    }

    protected String formatDate(Date date) {
        if (date == null) return "";
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }

    // REGISTERED -> Registered
    protected String capitalize(String text) {
        if (text == null || text.length() < 2) return text;
        return text.substring(0, 1).toUpperCase()
             + text.substring(1).toLowerCase();
    }

    // The ID is always the last item of a row
    protected int getId(Object[] data) {
        return (Integer) data[data.length - 1];
    }

    // ---------------------------------------------------------
    // HELPERS FOR THE USERS TABLE
    // ---------------------------------------------------------

    // The next free USER_ID
    // (USERS.USER_ID is not automatic in your table, so we count it)
    protected int getNextUserId(Connection con) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT NVL(MAX(USER_ID), 0) + 1 FROM USERS");
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    // Turns a password into the text stored in USERS.PASSWORD_HASH.
    // IMPORTANT: this must be the SAME method your Register / Login code
    // uses. This one is SHA-256. If yours is different, change it here
    // (only here) and every page will use it.
    protected String makePasswordHash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] bytes = digest.digest(password.getBytes("UTF-8"));

            StringBuilder hex = new StringBuilder();
            for (byte b : bytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException | java.io.UnsupportedEncodingException ex) {
            throw new RuntimeException(ex);
        }
    }

    // Runs several "DELETE ... WHERE something = ?" lines for one ID.
    // Put the child tables first and USERS last.
    protected void runDeletes(Connection con, String[] sqls, int id)
            throws SQLException {
        for (String sql : sqls) {
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }
        }
    }

    // Computer Science -> CSE, Electronics and Communication -> ECE ...
    protected String shortDepartment(String full) {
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
            return d;
        }
        return full.trim();
    }

    // ---------------------------------------------------------
    // FILES (used by Export and Download)
    // ---------------------------------------------------------
    protected File chooseSaveFile(String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            return chooser.getSelectedFile();
        }
        return null;
    }

    private String csv(Object value) {
        String text = (value == null) ? "" : value.toString();
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }

    // Saves the given rows as a .csv file (opens in Excel)
    protected void saveCsv(String defaultName, ArrayList<Object[]> rows) {
        File file = chooseSaveFile(defaultName);
        if (file == null) return;

        int columns = tableModel.getColumnCount();

        try (PrintWriter out = new PrintWriter(file)) {
            // first line: column names
            StringBuilder line = new StringBuilder();
            for (int c = 0; c < columns; c++) {
                if (c > 0) line.append(",");
                line.append(csv(tableModel.getColumnName(c)));
            }
            out.println(line);

            // one line for every row
            for (int i = 0; i < rows.size(); i++) {
                Object[] data = rows.get(i);
                line = new StringBuilder();
                line.append(i + 1);   // S.No
                for (int c = 0; c < columns - 1; c++) {
                    line.append(",");
                    line.append(csv(data[c]));
                }
                out.println(line);
            }
            showInfo("File saved:\n" + file.getAbsolutePath());

        } catch (IOException ex) {
            showError("Unable to save the file.\n" + ex.getMessage());
        }
    }

    // ---------------------------------------------------------
    // IMAGE LOADING (same as the dashboard)
    // ---------------------------------------------------------
    private ImageIcon loadWhiteIcon(String path, int size) {
        URL imageURL = getClass().getResource(path);
        if (imageURL == null) {
            return null;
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

        // Menu names and their image files (null = use a small symbol)
        // The menu depends on the category of the admin
        String[] names = role.menu();

        for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            JButton button = createMenuButton(
                name, AdminRole.iconFor(name), name.equals(activeMenu)
            );
            button.addActionListener(e -> {
                if (name.equals(activeMenu)) {
                    loadData();   // same page: just reload it
                } else {
                    openPage(this, name, username, adminId);
                }
            });
            menu.add(button);
            menu.add(Box.createVerticalStrut(8));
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
                this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION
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

    private JButton createMenuButton(
        String name, String iconPath, boolean selected
    ) {
        JButton button = new RoundButton("", 18);
        button.setLayout(new BorderLayout(13, 0));
        button.setBackground(selected ? new Color(39, 105, 180) : NAVY);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        button.setPreferredSize(new Dimension(240, 48));

        // Rounded outline using your RoundBorder class
        Color outline = selected ? new Color(110, 165, 230) : NAVY;
        button.setBorder(new RoundBorder(outline, 18));
        button.setBorderPainted(true);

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

    // ---------------------------------------------------------
    // TOP BAR: page title on the left, date + avatar on the right
    // ---------------------------------------------------------
    private JPanel createTopBar(String pageTitle, String symbol) {
        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setPreferredSize(new Dimension(0, 70));
        top.setBorder(new CompoundBorder(
            new MatteBorder(0, 0, 1, 0, LINE),
            new EmptyBorder(8, 25, 8, 25)
        ));

        JLabel icon = new JLabel(symbol);
        icon.setFont(new Font("Segoe UI Symbol", Font.BOLD, 26));
        icon.setForeground(BLUE);

        JLabel title = new JLabel(pageTitle);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(NAVY);

        JPanel titleBox = new JPanel(new BorderLayout(12, 0));
        titleBox.setOpaque(false);
        titleBox.add(icon, BorderLayout.WEST);
        titleBox.add(title, BorderLayout.CENTER);

        // Right side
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
    // THE TABLE
    // ---------------------------------------------------------

    // Creates the styled table with the given column names
    protected JTable createTable(String[] columns) {
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(52);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // only thin lines between the rows (like the reference)
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);

        table.setSelectionBackground(new Color(236, 245, 255));
        table.setSelectionForeground(TEXT);

        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 46));
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());

        table.setDefaultRenderer(Object.class, new CellRenderer());
        return table;
    }

    // Sets the width of every column, e.g. setColumnWidths(60, 200, 200)
    protected void setColumnWidths(int... widths) {
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    // White rounded card that holds the table and the page numbers
    protected JPanel createTableCard() {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);

        paginationPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 10));
        paginationPanel.setOpaque(false);

        JPanel card = new RoundPanel(new BorderLayout(), Color.WHITE, 26);
        card.setBorder(new RoundBorder(LINE, 26));
        card.add(scroll, BorderLayout.CENTER);
        card.add(paginationPanel, BorderLayout.SOUTH);
        return card;
    }

    protected int getTotalPages() {
        int pages = (int) Math.ceil((double) allRows.size() / ROWS_PER_PAGE);
        return Math.max(pages, 1);
    }

    // Shows one page (5 rows) of allRows in the table
    protected void showPage(int page) {
        int totalPages = getTotalPages();
        if (page > totalPages) page = totalPages;
        if (page < 1) page = 1;
        currentPage = page;

        tableModel.setRowCount(0);

        int columns = tableModel.getColumnCount();
        int start = (page - 1) * ROWS_PER_PAGE;
        int end = Math.min(start + ROWS_PER_PAGE, allRows.size());

        for (int i = start; i < end; i++) {
            Object[] data = allRows.get(i);

            Object[] shown = new Object[columns];
            shown[0] = i + 1;                       // S.No
            for (int c = 0; c < columns - 1; c++) {
                shown[c + 1] = data[c];             // the other columns
            }
            tableModel.addRow(shown);
        }

        buildPagination();
    }

    // The data of the row that is clicked (row number on the screen)
    protected Object[] getRowData(int rowOnPage) {
        int index = (currentPage - 1) * ROWS_PER_PAGE + rowOnPage;
        if (index >= 0 && index < allRows.size()) {
            return allRows.get(index);
        }
        return null;
    }

    // Page numbers:  <  1  2  3  >
    private void buildPagination() {
        paginationPanel.removeAll();

        int total = getTotalPages();

        if (currentPage > 1) {
            paginationPanel.add(createPageButton("<", currentPage - 1, false));
        }

        // show at most 5 numbers around the current page
        int start = Math.max(1, currentPage - 2);
        int end = Math.min(total, start + 4);
        start = Math.max(1, end - 4);

        for (int p = start; p <= end; p++) {
            paginationPanel.add(
                createPageButton(String.valueOf(p), p, p == currentPage)
            );
        }

        if (currentPage < total) {
            paginationPanel.add(createPageButton(">", currentPage + 1, false));
        }

        paginationPanel.revalidate();
        paginationPanel.repaint();
    }

    private JButton createPageButton(String text, int page, boolean selected) {
        JButton button = new RoundButton(text, 12);
        button.setPreferredSize(new Dimension(36, 36));
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(selected ? BLUE : LIGHT_BLUE);
        button.setForeground(selected ? Color.WHITE : TEXT);
        button.setBorder(new EmptyBorder(0, 0, 0, 0));
        button.addActionListener(e -> showPage(page));
        return button;
    }

    // ---------------------------------------------------------
    // EDIT / DELETE ICONS IN THE LAST COLUMN
    // ---------------------------------------------------------

    // Makes the blue (edit) and red (delete) squares clickable.
    // "column" is the number of the Actions column (the first is 0).
    protected void addActionClicks(final int column) {
        // each icon is 30 wide: edit is at x = 8..38, delete at x = 46..76
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0 || col != column) return;

                int x = e.getX() - table.getCellRect(row, col, false).x;
                Object[] data = getRowData(row);
                if (data == null) return;

                if (x >= 8 && x <= 38) {
                    editRow(data);
                } else if (x >= 46 && x <= 76) {
                    deleteRow(data);
                }
            }
        });

        // hand cursor while the mouse is above an icon
        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                boolean overIcon = false;

                if (row >= 0 && col == column) {
                    int x = e.getX() - table.getCellRect(row, col, false).x;
                    overIcon = (x >= 8 && x <= 38) || (x >= 46 && x <= 76);
                }
                table.setCursor(overIcon
                    ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });
    }

    // ---------------------------------------------------------
    // CELL DRAWING
    // ---------------------------------------------------------

    // The header row (column names)
    protected class HeaderRenderer extends DefaultTableCellRenderer {
        HeaderRenderer() {
            setOpaque(true);
            setBackground(new Color(238, 244, 252));
            setForeground(NAVY);
            setFont(new Font("Segoe UI", Font.BOLD, 14));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new CompoundBorder(
                new MatteBorder(0, 0, 1, 0, LINE),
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

    // Normal cells (text with a little space on the left)
    protected class CellRenderer extends DefaultTableCellRenderer {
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

    // The blue (edit) and red (delete) icons
    protected class ActionsRenderer implements TableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 11));
            cell.setBackground(
                isSelected ? table.getSelectionBackground() : Color.WHITE
            );
            cell.add(new ActionIcon("\u270E", new Color(35, 120, 230)));
            cell.add(new ActionIcon("\u2716", new Color(230, 50, 50)));
            return cell;
        }
    }

    // The coloured Status label: Registered = green, Pending = orange ...
    protected class StatusRenderer implements TableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            String status = (value == null) ? "" : value.toString();

            // Default: grey
            Color fill = new Color(230, 233, 238);
            Color textColor = new Color(90, 100, 115);

            if (status.equals("Registered")
                    || status.equals("Approved")
                    || status.equals("Active")) {       // green
                fill = new Color(208, 244, 222);
                textColor = new Color(20, 130, 70);
            } else if (status.equals("Pending")) {      // orange
                fill = new Color(255, 236, 210);
                textColor = new Color(200, 105, 10);
            } else if (status.equals("Completed")) {    // blue
                fill = new Color(214, 232, 255);
                textColor = new Color(30, 90, 175);
            } else if (status.equals("Cancelled")
                    || status.equals("Rejected")) {     // red
                fill = new Color(255, 223, 223);
                textColor = new Color(190, 40, 40);
            }

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
            cell.setBackground(
                isSelected ? table.getSelectionBackground() : Color.WHITE
            );
            cell.add(new StatusLabel(status, fill, textColor));
            return cell;
        }
    }
}
