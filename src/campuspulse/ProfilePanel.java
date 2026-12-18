package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/*
 * ProfilePanel
 * ------------
 * One profile screen for Student, Office Bearer and Admin.
 * It reads the person's ROLE from the USERS table and shows the right fields.
 *
 * Use it inside any page:   add(new ProfilePanel(this, userId), BorderLayout.CENTER);
 *
 * Editable by the user : phone (all), city / state / study year /
 *                        interests / skills (student, office bearer),
 *                        designation / experience (admin)
 * Read-only            : name, email, register number, department, club ...
 *                        (only the admin can change those)
 */
public class ProfilePanel extends JPanel {

    private final JFrame owner;
    private final int userId;

    private static final Color NAVY = new Color(9, 42, 80);
    private static final Color BLUE = new Color(35, 105, 190);
    private static final Color TEXT = new Color(20, 53, 95);
    private static final Color GRAY = new Color(110, 125, 145);
    private static final Color LINE = new Color(215, 228, 245);
    private static final Color LIGHT_BLUE = new Color(222, 239, 255);

    private final String[] interestOptions = {
        "Coding", "Web Development", "App Development", "Artificial Intelligence",
        "Cyber Security", "Data Science", "Cloud Computing", "UI/UX Design",
        "IoT", "Hackathons", "Sports", "Drawing", "Music"
    };
    private final String[] skillOptions = {
        "Java", "Python", "C", "C++", "SQL", "HTML", "CSS", "JavaScript",
        "Git", "Communication", "Leadership", "Problem Solving"
    };
    private final String[] yearOptions = {
        "1st Year", "2nd Year", "3rd Year", "4th Year"
    };

    // STUDENT, OFFICE_BEARER or ADMIN (read from USERS.ROLE)
    private String role = "";

    // All text values read from the database (key -> value)
    private final Map<String, String> data = new HashMap<String, String>();
    private List<String> interests = new ArrayList<String>();
    private List<String> skills = new ArrayList<String>();

    // The text boxes (key -> box) and the keys the user may edit
    private final Map<String, JTextField> fields = new HashMap<String, JTextField>();
    private final List<String> editableKeys = new ArrayList<String>();

    private JComboBox<String> yearCombo;
    private JPanel interestChips, skillChips;
    private JButton changeInterests, changeSkills;
    private JButton editButton, saveButton, cancelButton;
    private JLabel nameLabel, subLabel;
    private Avatar avatar;

    public ProfilePanel(JFrame owner, int userId) {
        this.owner = owner;
        this.userId = userId;

        setOpaque(false);
        setLayout(new BorderLayout());

        readFromDatabase();

        if (role.isEmpty()) {
            JLabel message = new JLabel("Profile not found.", SwingConstants.CENTER);
            message.setFont(new Font("Segoe UI", Font.BOLD, 18));
            message.setForeground(TEXT);
            add(message, BorderLayout.CENTER);
            return;
        }

        buildScreen();
        fillValues();
        setEditing(false);
    }

    private boolean isAdmin() {
        return role.equals("ADMIN");
    }

    private boolean isBearer() {
        return role.equals("OFFICE_BEARER");
    }

    // ---------------------------------------------------------
    // SMALL SHAPES
    // ---------------------------------------------------------

    // White rounded box with a thin outline
    private static class Card extends JPanel {
        Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(new EmptyBorder(18, 24, 20, 24));
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(Color.WHITE);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 22, 22);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Small rounded label (role badge, interest chips)
    private static class Pill extends JLabel {
        private final Color fill;

        Pill(String text, Color fill, Color textColor) {
            super(text, SwingConstants.CENTER);
            this.fill = fill;
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setBorder(new EmptyBorder(6, 14, 6, 14));
            setOpaque(false);
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(),
                             getHeight(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    // Blue circle with the first letter of the name
    private static class Avatar extends JComponent {
        private String letter = "?";

        Avatar() {
            setPreferredSize(new Dimension(96, 96));
        }

        void setLetter(String text) {
            letter = text;
            repaint();
        }

        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(BLUE);
            g2.fillOval(0, 0, getWidth(), getHeight());

            g2.setColor(Color.WHITE);
            g2.setFont(new Font("Segoe UI", Font.BOLD, 40));
            FontMetrics fm = g2.getFontMetrics();
            int x = (getWidth() - fm.stringWidth(letter)) / 2;
            int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(letter, x, y);
            g2.dispose();
        }
    }

    // ---------------------------------------------------------
    // BUILDING THE SCREEN
    // ---------------------------------------------------------
    private void buildScreen() {
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(0, 0, 10, 10));

        content.add(createHeader());
        content.add(Box.createVerticalStrut(16));

        // Contact (everyone)
        JPanel contact = createGrid();
        addField(contact, "Email Address", "email", false);
        addField(contact, "Phone Number", "phone", true);
        content.add(createSection("Contact Information", contact));
        content.add(Box.createVerticalStrut(16));

        if (isAdmin()) {
            JPanel personal = createGrid();
            addField(personal, "Gender", "gender", false);
            content.add(createSection("Personal Information", personal));
            content.add(Box.createVerticalStrut(16));

            JPanel work = createGrid();
            addField(work, "Staff ID", "staffId", false);
            addField(work, "Department", "department", false);
            // read-only: the designation decides the rights of the admin
            addField(work, "Designation", "designation", false);
            addField(work, "Years of Experience", "experience", true);
            content.add(createSection("Work Information", work));

        } else {
            JPanel personal = createGrid();
            addField(personal, "Gender", "gender", false);
            addField(personal, "Date of Birth", "dob", false);
            addField(personal, "City", "city", true);
            addField(personal, "State", "state", true);
            content.add(createSection("Personal Information", personal));
            content.add(Box.createVerticalStrut(16));

            JPanel academic = createGrid();
            addField(academic, "Register Number", "register", false);
            addField(academic, "Degree", "degree", false);
            addField(academic, "Department", "department", false);
            yearCombo = new JComboBox<String>(yearOptions);
            yearCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            yearCombo.setBackground(Color.WHITE);
            academic.add(labelled("Study Year", yearCombo));
            content.add(createSection("Academic Information", academic));
            content.add(Box.createVerticalStrut(16));

            if (isBearer()) {
                JPanel club = createGrid();
                addField(club, "Club / Organization", "club", false);
                addField(club, "Position", "position", false);
                content.add(createSection("Club Information", club));
                content.add(Box.createVerticalStrut(16));
            }

            content.add(createSection("Interests & Skills", createChipsArea()));
        }

        // The wrapper keeps the cards at their normal height
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.add(content, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(wrapper);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // Top card: avatar, name, role badge, subtitle and the buttons
    private JPanel createHeader() {
        JPanel card = new Card(new BorderLayout(22, 0));
        card.setBorder(new EmptyBorder(22, 26, 22, 26));

        avatar = new Avatar();
        JPanel avatarHolder = new JPanel(new GridBagLayout());
        avatarHolder.setOpaque(false);
        avatarHolder.add(avatar);

        nameLabel = new JLabel(" ");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        nameLabel.setForeground(NAVY);
        nameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        String roleName = isAdmin() ? "Admin"
                        : isBearer() ? "Office Bearer" : "Student";
        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        badgeRow.add(new Pill(roleName, BLUE, Color.WHITE));
        badgeRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        subLabel = new JLabel(" ");
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subLabel.setForeground(GRAY);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        text.add(Box.createVerticalGlue());
        text.add(nameLabel);
        text.add(Box.createVerticalStrut(8));
        text.add(badgeRow);
        text.add(Box.createVerticalStrut(10));
        text.add(subLabel);
        text.add(Box.createVerticalGlue());

        editButton = makeButton("Edit Profile", true);
        saveButton = makeButton("Save Changes", true);
        cancelButton = makeButton("Cancel", false);

        editButton.addActionListener(e -> setEditing(true));
        saveButton.addActionListener(e -> save());
        cancelButton.addActionListener(e -> reloadAll());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        buttons.add(cancelButton);
        buttons.add(saveButton);
        buttons.add(editButton);

        JPanel buttonHolder = new JPanel(new GridBagLayout());
        buttonHolder.setOpaque(false);
        buttonHolder.add(buttons);

        card.add(avatarHolder, BorderLayout.WEST);
        card.add(text, BorderLayout.CENTER);
        card.add(buttonHolder, BorderLayout.EAST);
        return card;
    }

    // Interests and Skills shown as small chips
    private JPanel createChipsArea() {
        interestChips = new JPanel(new GridLayout(0, 4, 8, 8));
        interestChips.setOpaque(false);
        skillChips = new JPanel(new GridLayout(0, 4, 8, 8));
        skillChips.setOpaque(false);

        changeInterests = makeButton("Change", false);
        changeInterests.addActionListener(e -> {
            List<String> chosen = chooseValues(
                "Choose your interests", interestOptions, interests);
            if (chosen != null) {
                interests = chosen;
                showChips(interestChips, interests);
            }
        });

        changeSkills = makeButton("Change", false);
        changeSkills.addActionListener(e -> {
            List<String> chosen = chooseValues(
                "Choose your skills", skillOptions, skills);
            if (chosen != null) {
                skills = chosen;
                showChips(skillChips, skills);
            }
        });

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.add(chipHeader("Interests", changeInterests));
        body.add(Box.createVerticalStrut(8));
        body.add(interestChips);
        body.add(Box.createVerticalStrut(18));
        body.add(chipHeader("Skills", changeSkills));
        body.add(Box.createVerticalStrut(8));
        body.add(skillChips);
        return body;
    }

    private JPanel chipHeader(String title, JButton button) {
        JLabel label = new JLabel(title);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT);

        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.add(label, BorderLayout.WEST);
        row.add(button, BorderLayout.EAST);
        return row;
    }

    private void showChips(JPanel panel, List<String> values) {
        panel.removeAll();
        if (values.isEmpty()) {
            JLabel none = new JLabel("Nothing selected");
            none.setForeground(GRAY);
            panel.add(none);
        }
        for (String value : values) {
            panel.add(new Pill(value, LIGHT_BLUE, BLUE));
        }
        panel.revalidate();
        panel.repaint();
    }

    // ---------------------------------------------------------
    // BUILDING BLOCKS
    // ---------------------------------------------------------

    // A white card with a title and the given body
    private JPanel createSection(String title, JComponent body) {
        JPanel card = new Card(new BorderLayout(0, 14));

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 17));
        heading.setForeground(NAVY);
        heading.setBorder(new MatteBorder(0, 0, 1, 0, LINE));
        heading.setPreferredSize(new Dimension(100, 34));

        card.add(heading, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // Two columns of "label above box"
    private JPanel createGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 28, 14));
        grid.setOpaque(false);
        return grid;
    }

    private void addField(JPanel grid, String label, String key, boolean editable) {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(TEXT);
        fields.put(key, field);
        if (editable) editableKeys.add(key);
        grid.add(labelled(label, field));
    }

    private JPanel labelled(String label, JComponent component) {
        JLabel text = new JLabel(label);
        text.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        text.setForeground(GRAY);

        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        panel.add(text, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);
        return panel;
    }

    private JButton makeButton(String text, boolean primary) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (primary) {
            button.setBackground(BLUE);
            button.setForeground(Color.WHITE);
            button.setBorder(new EmptyBorder(10, 22, 10, 22));
        } else {
            button.setBackground(Color.WHITE);
            button.setForeground(BLUE);
            button.setBorder(new CompoundBorder(
                new LineBorder(BLUE, 1, true),
                new EmptyBorder(9, 21, 9, 21)));
        }
        return button;
    }

    private void styleField(JTextField field, boolean editable) {
        field.setEditable(editable);
        field.setBackground(editable ? Color.WHITE : new Color(247, 250, 254));
        field.setBorder(new CompoundBorder(
            new LineBorder(editable ? BLUE : LINE, 1, true),
            new EmptyBorder(8, 10, 8, 10)));
    }

    // ---------------------------------------------------------
    // SHOWING THE VALUES
    // ---------------------------------------------------------
    private void fillValues() {
        String name = data.get("name") == null ? "" : data.get("name");
        nameLabel.setText(name);
        avatar.setLetter(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        subLabel.setText(buildSubtitle());

        for (Map.Entry<String, JTextField> entry : fields.entrySet()) {
            entry.getValue().setText(dash(data.get(entry.getKey())));
        }

        if (yearCombo != null) selectYear(data.get("year"));

        if (interestChips != null) {
            showChips(interestChips, interests);
            showChips(skillChips, skills);
        }
    }

    private String buildSubtitle() {
        String dot = "   \u2022   ";
        if (isAdmin()) {
            return "Staff ID: " + dash(data.get("staffId"))
                 + dot + dash(data.get("designation"));
        }
        if (isBearer()) {
            return dash(data.get("club")) + " - " + dash(data.get("position"))
                 + dot + "Register No: " + dash(data.get("register"));
        }
        return "Register No: " + dash(data.get("register"))
             + dot + dash(data.get("degree")) + " " + dash(data.get("department"))
             + dot + dash(data.get("year"));
    }

    private void selectYear(String year) {
        if (year == null || year.trim().isEmpty()) return;

        for (int i = 0; i < yearCombo.getItemCount(); i++) {
            if (yearCombo.getItemAt(i).equalsIgnoreCase(year.trim())) {
                yearCombo.setSelectedIndex(i);
                return;
            }
        }
        // an unusual value stored in the database is still shown
        yearCombo.addItem(year.trim());
        yearCombo.setSelectedItem(year.trim());
    }

    // Edit mode on / off
    private void setEditing(boolean on) {
        for (Map.Entry<String, JTextField> entry : fields.entrySet()) {
            styleField(entry.getValue(),
                       on && editableKeys.contains(entry.getKey()));
        }
        if (yearCombo != null) yearCombo.setEnabled(on);
        if (changeInterests != null) {
            changeInterests.setVisible(on);
            changeSkills.setVisible(on);
        }
        editButton.setVisible(!on);
        saveButton.setVisible(on);
        cancelButton.setVisible(on);
    }

    // Throw away the changes and read the database again
    private void reloadAll() {
        readFromDatabase();
        fillValues();
        setEditing(false);
    }

    // ---------------------------------------------------------
    // READING THE DATABASE
    // ---------------------------------------------------------
    private void readFromDatabase() {
        data.clear();

        try (Connection con = DBCConnection.getConnection()) {

            // 1) the login record (everyone has one)
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT NAME, EMAIL, PHONE, ROLE FROM USERS " +
                    "WHERE USER_ID = ?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    data.put("name", rs.getString("NAME"));
                    data.put("email", rs.getString("EMAIL"));
                    data.put("phone", rs.getString("PHONE"));
                    role = rs.getString("ROLE") == null ? "" : rs.getString("ROLE");
                }
            }

            if (isAdmin()) {
                // 2a) admin details
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT STAFF_ID, DEPARTMENT, DESIGNATION, GENDER, " +
                        "EXPERIENCE, CLUB_NAME FROM ADMIN_DETAILS " +
                        "WHERE USER_ID = ?")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            data.put("staffId", rs.getString("STAFF_ID"));
                            data.put("department", rs.getString("DEPARTMENT"));
                            // HOD / IE Faculty / Faculty In-charge - club
                            data.put("designation", new AdminRole(
                                AdminRole.normaliseCode(rs.getString("DESIGNATION")),
                                rs.getString("CLUB_NAME")).label());
                            data.put("gender", rs.getString("GENDER"));
                            data.put("experience", rs.getString("EXPERIENCE"));
                        }
                    }
                }

            } else {
                // 2b) student details (office bearers have these too)
                try (PreparedStatement ps = con.prepareStatement(
                        "SELECT REGISTER_NUMBER, DEGREE, DEPARTMENT, " +
                        "STUDY_YEAR, GENDER, DOB, CITY, STATE " +
                        "FROM STUDENT_DETAILS WHERE USER_ID = ?")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            data.put("register", rs.getString("REGISTER_NUMBER"));
                            data.put("degree", rs.getString("DEGREE"));
                            data.put("department", rs.getString("DEPARTMENT"));
                            data.put("year", rs.getString("STUDY_YEAR"));
                            data.put("gender", rs.getString("GENDER"));
                            data.put("city", rs.getString("CITY"));
                            data.put("state", rs.getString("STATE"));

                            java.sql.Date dob = rs.getDate("DOB");
                            data.put("dob", dob == null ? ""
                                : new SimpleDateFormat("dd MMM yyyy").format(dob));
                        }
                    }
                }

                // 3) club and position (office bearer only)
                if (isBearer()) {
                    try (PreparedStatement ps = con.prepareStatement(
                            "SELECT CLUB_NAME, DESIGNATION " +
                            "FROM OFFICE_BEARER_DETAILS WHERE USER_ID = ?")) {
                        ps.setInt(1, userId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                data.put("club", rs.getString("CLUB_NAME"));
                                data.put("position", rs.getString("DESIGNATION"));
                            }
                        }
                    }
                }

                interests = readList(con, "STUDENT_INTERESTS", "INTEREST");
                skills = readList(con, "STUDENT_SKILLS", "SKILL");
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(owner,
                "Could not load the profile.\n" + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private List<String> readList(Connection con, String table, String column)
            throws SQLException {
        List<String> values = new ArrayList<String>();
        String sql = "SELECT " + column + " FROM " + table +
                     " WHERE USER_ID = ? ORDER BY " + column;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    values.add(rs.getString(1));
                }
            }
        }
        return values;
    }

    // ---------------------------------------------------------
    // SAVING
    // ---------------------------------------------------------
    private void save() {
        // ----- check what was typed -----
        String phone = fields.get("phone").getText().trim();
        if (!phone.matches("[0-9+\\- ]{7,20}")) {
            warn("Please enter a valid phone number (7 to 20 digits).");
            return;
        }

        String city = "", state = "", year = "", designation = "";
        int experience = 0;

        if (isAdmin()) {
            try {
                experience = Integer.parseInt(
                    fields.get("experience").getText().trim());
                if (experience < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                warn("Years of Experience must be a whole number (0 or more).");
                return;
            }
        } else {
            city = fields.get("city").getText().trim();
            state = fields.get("state").getText().trim();
            year = (String) yearCombo.getSelectedItem();

            if (city.isEmpty() || city.equals("-")) {
                warn("Please enter your city.");
                return;
            }
            if (state.isEmpty() || state.equals("-")) {
                warn("Please enter your state.");
                return;
            }
            if (interests.isEmpty()) {
                warn("Please choose at least one interest.");
                return;
            }
            if (skills.isEmpty()) {
                warn("Please choose at least one skill.");
                return;
            }
        }

        // ----- save everything together -----
        try (Connection con = DBCConnection.getConnection()) {

            if (phoneUsedByAnother(con, phone)) {
                warn("This phone number is already used by another account.");
                return;
            }

            con.setAutoCommit(false);

            try {
                update(con, "UPDATE USERS SET PHONE = ? WHERE USER_ID = ?",
                       phone, userId);

                if (isAdmin()) {
                    // the designation is not changed here (see above)
                    update(con, "UPDATE ADMIN_DETAILS SET EXPERIENCE = ? " +
                           "WHERE USER_ID = ?",
                           experience, userId);
                } else {
                    update(con, "UPDATE STUDENT_DETAILS SET STUDY_YEAR = ?, " +
                           "CITY = ?, STATE = ? WHERE USER_ID = ?",
                           year, city, state, userId);

                    if (isBearer()) {
                        update(con, "UPDATE OFFICE_BEARER_DETAILS SET " +
                               "STUDY_YEAR = ?, CITY = ?, STATE = ? " +
                               "WHERE USER_ID = ?",
                               year, city, state, userId);
                    }

                    replaceList(con, "STUDENT_INTERESTS", "INTEREST", interests);
                    replaceList(con, "STUDENT_SKILLS", "SKILL", skills);
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();   // undo everything if one step failed
                throw ex;
            }

            JOptionPane.showMessageDialog(owner,
                "Your profile has been updated successfully.",
                "Profile Saved", JOptionPane.INFORMATION_MESSAGE);

            reloadAll();

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(owner,
                "Your changes could not be saved.\n" + ex.getMessage(),
                "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Runs one UPDATE. The values fill the ? marks in order.
    private void update(Connection con, String sql, Object... values)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            ps.executeUpdate();
        }
    }

    private boolean phoneUsedByAnother(Connection con, String phone)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM USERS WHERE PHONE = ? AND USER_ID <> ?")) {
            ps.setString(1, phone);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    // Deletes the old interests / skills and inserts the new ones
    private void replaceList(Connection con, String table, String column,
                             List<String> values) throws SQLException {
        update(con, "DELETE FROM " + table + " WHERE USER_ID = ?", userId);

        try (PreparedStatement ps = con.prepareStatement(
                "INSERT INTO " + table + " (USER_ID, " + column + ") VALUES (?, ?)")) {
            for (String value : values) {
                ps.setInt(1, userId);
                ps.setString(2, value);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ---------------------------------------------------------
    // HELPERS
    // ---------------------------------------------------------

    // A small window with check boxes to pick interests / skills
    private List<String> chooseValues(String title, String[] options,
                                      List<String> current) {
        Set<String> all = new LinkedHashSet<String>();
        for (String option : options) all.add(option);
        all.addAll(current);

        JPanel panel = new JPanel(new GridLayout(0, 3, 12, 6));
        List<JCheckBox> boxes = new ArrayList<JCheckBox>();

        for (String option : all) {
            JCheckBox box = new JCheckBox(option);
            box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            box.setSelected(current.contains(option));
            boxes.add(box);
            panel.add(box);
        }

        int choice = JOptionPane.showConfirmDialog(owner, panel, title,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return null;

        List<String> chosen = new ArrayList<String>();
        for (JCheckBox box : boxes) {
            if (box.isSelected()) chosen.add(box.getText());
        }

        if (chosen.isEmpty()) {
            warn("Please select at least one option.");
            return null;
        }
        return chosen;
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(owner, message,
            "Please check", JOptionPane.WARNING_MESSAGE);
    }

    // empty or null -> "-"
    private String dash(String value) {
        return (value == null || value.trim().isEmpty()) ? "-" : value.trim();
    }
}