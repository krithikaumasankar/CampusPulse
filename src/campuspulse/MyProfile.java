package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * My Profile page.
 *
 * Layout:
 *   - left menu (CampusSidebar, shared by all pages)
 *   - top bar + banner
 *   - LEFT card  : photo, name, register number and the Edit / Save / Cancel buttons
 *   - RIGHT side : sections (Contact, Academic, Personal, Interests, Skills)
 *
 * The page has two modes:
 *   - view mode : everything is read-only
 *   - edit mode : phone, study year, city, state, interests and skills can be changed
 */
public class MyProfile extends JFrame {

    private String username;
    private int studentId;

    // ---------- Things shown on the page ----------
    private JLabel avatarLabel;
    private JLabel nameLabel;
    private JLabel registerLabel;
    private JLabel courseLabel;

    private JTextField emailField, phoneField, degreeField, departmentField;
    private JTextField genderField, dobField, cityField, stateField;
    private JComboBox<String> yearCombo;

    private JPanel interestsChips, skillsChips;           // the small coloured tags
    private JButton changeInterestsButton, changeSkillsButton;
    private JButton editButton, saveButton, cancelButton;
    private JLabel editBanner;                            // yellow hint, only in edit mode

    // ---------- Data read from the database ----------
    private String gender = "";
    private List<String> interests = new ArrayList<>();
    private List<String> skills = new ArrayList<>();
    private boolean editing = false;

    // The choices students saw in the Register page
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

    // Footer text. This is plain text, change it whenever you like.
    private final String WEATHER_TEXT = "☁  32°C   Mostly cloudy";

    // Colours (same as the other pages)
    private final Color navy = new Color(18, 48, 90);
    private final Color textGray = new Color(100, 115, 135);
    private final Color lightBlue = new Color(225, 238, 252);
    private final Color pageBackground = new Color(244, 248, 253);
    private final Color buttonBlue = new Color(8, 102, 178);
    private final Color lineColor = new Color(215, 228, 245);
    private final Color cardBorder = new Color(205, 218, 235);
    private final Color fieldBackground = new Color(246, 249, 253);

    public MyProfile(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        initializePage();   // 1) build the screen
        loadProfile();      // 2) fill it with data from the database
        setEditing(false);  // 3) start in view mode

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    // =========================================================
    // PAGE LAYOUT
    // =========================================================
    private void initializePage() {
        setTitle("CampusPulse - My Profile");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setSize(1400, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Shared left menu (same on every page)
        add(new CampusSidebar(this, username, studentId, "My Profile"),
            BorderLayout.WEST);
        add(createFooter(), BorderLayout.SOUTH);

        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(pageBackground);
        add(main, BorderLayout.CENTER);

        main.add(createTopBar(), BorderLayout.NORTH);

        JPanel content = new JPanel(new BorderLayout(0, 14));
        content.setBackground(pageBackground);
        content.setBorder(new EmptyBorder(15, 18, 15, 18));
        main.add(content, BorderLayout.CENTER);

        // Banner on top
        content.add(createHero("My Profile", "View and update your personal details"),
            BorderLayout.NORTH);

        // Below the banner: profile card on the left, details on the right
        JPanel body = new JPanel(new BorderLayout(18, 0));
        body.setBackground(pageBackground);
        body.add(createProfileCard(), BorderLayout.WEST);
        body.add(createDetailsArea(), BorderLayout.CENTER);
        content.add(body, BorderLayout.CENTER);
    }

    // =========================================================
    // LEFT CARD: PHOTO, NAME AND BUTTONS
    // =========================================================
    private JPanel createProfileCard() {
        JPanel card = new ProfileCard();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(310, 0));
        // 40 pixels on top so the photo overlaps the blue band
        card.setBorder(new EmptyBorder(40, 20, 22, 20));

        avatarLabel = new JLabel();
        avatarLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        avatarLabel.setIcon(loadAvatar(""));

        nameLabel = new JLabel("Loading...");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        nameLabel.setForeground(navy);
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        registerLabel = new ChipLabel("Register No: -",
            new Color(222, 239, 255), new Color(30, 100, 190));
        registerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        courseLabel = new JLabel(" ", SwingConstants.CENTER);
        courseLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        courseLabel.setForeground(textGray);
        courseLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Three buttons: only the right ones are visible (see setEditing)
        editButton = new RoundedButton("Edit Profile", buttonBlue, false);
        editButton.addActionListener(e -> setEditing(true));

        saveButton = new RoundedButton("Save Changes", new Color(22, 150, 100), false);
        saveButton.addActionListener(e -> saveProfile());

        cancelButton = new RoundedButton("Cancel", new Color(120, 135, 160), true);
        cancelButton.addActionListener(e -> {
            loadProfile();        // bring back the saved values
            setEditing(false);
        });

        for (JButton button : new JButton[] {editButton, saveButton, cancelButton}) {
            button.setAlignmentX(Component.CENTER_ALIGNMENT);
            button.setPreferredSize(new Dimension(200, 44));
            button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }

        card.add(avatarLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(nameLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(registerLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(courseLabel);
        card.add(Box.createVerticalGlue());
        card.add(editButton);
        card.add(saveButton);
        card.add(Box.createVerticalStrut(10));
        card.add(cancelButton);

        return card;
    }

    // White rounded card with a blue band at the top
    private class ProfileCard extends JPanel {

        ProfileCard() {
            setOpaque(false);   // we paint the background ourselves
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            Shape cardShape = new RoundRectangle2D.Double(0, 0, w - 1, h - 1, 24, 24);

            // white card
            g2.setColor(Color.WHITE);
            g2.fill(cardShape);

            // blue band at the top (only inside the card shape)
            g2.setClip(cardShape);
            g2.setPaint(new GradientPaint(0, 0, new Color(9, 42, 80),
                w, 110, new Color(35, 120, 205)));
            g2.fillRect(0, 0, w, 110);
            g2.setClip(null);

            // thin border
            g2.setColor(cardBorder);
            g2.draw(cardShape);
            g2.dispose();
        }
    }

    // A small coloured tag (used for register number, interests and skills)
    private static class ChipLabel extends JLabel {

        private final Color chipColor;

        ChipLabel(String text, Color chipColor, Color textColor) {
            super(text, SwingConstants.CENTER);
            this.chipColor = chipColor;
            setForeground(textColor);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setOpaque(false);
            setBorder(new EmptyBorder(7, 14, 7, 14));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(chipColor);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
            g2.dispose();
            super.paintComponent(g);   // draws the text
        }
    }

    // =========================================================
    // RIGHT SIDE: DETAIL SECTIONS
    // =========================================================
    private JScrollPane createDetailsArea() {

        // ---------- Create the text boxes ----------
        emailField = createValueField();
        phoneField = createValueField();
        degreeField = createValueField();
        departmentField = createValueField();
        genderField = createValueField();
        dobField = createValueField();
        cityField = createValueField();
        stateField = createValueField();

        yearCombo = new JComboBox<>(yearOptions);
        yearCombo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        yearCombo.setBackground(Color.WHITE);
        yearCombo.setPreferredSize(new Dimension(100, 40));

        // Tag areas for interests and skills (5 tags in each row)
        interestsChips = new JPanel(new GridLayout(0, 5, 10, 10));
        interestsChips.setOpaque(false);
        skillsChips = new JPanel(new GridLayout(0, 5, 10, 10));
        skillsChips.setOpaque(false);

        // "Change" buttons (only visible in edit mode)
        changeInterestsButton = createChangeButton();
        changeInterestsButton.addActionListener(e -> {
            List<String> chosen = chooseValues("Choose your interests",
                interestOptions, interests);
            if (chosen != null) {
                interests = chosen;
                showChips(interestsChips, interests,
                    new Color(222, 239, 255), new Color(30, 100, 190));
            }
        });

        changeSkillsButton = createChangeButton();
        changeSkillsButton.addActionListener(e -> {
            List<String> chosen = chooseValues("Choose your skills",
                skillOptions, skills);
            if (chosen != null) {
                skills = chosen;
                showChips(skillsChips, skills,
                    new Color(220, 248, 235), new Color(20, 130, 85));
            }
        });

        // ---------- Yellow hint shown only while editing ----------
        editBanner = new JLabel("You are editing your profile. You can change your phone, "
            + "study year, city, state, interests and skills.");
        editBanner.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        editBanner.setForeground(new Color(140, 95, 0));
        editBanner.setOpaque(true);
        editBanner.setBackground(new Color(255, 247, 225));
        editBanner.setBorder(new CompoundBorder(
            new LineBorder(new Color(240, 215, 150), 1, true),
            new EmptyBorder(10, 14, 10, 14)));
        editBanner.setAlignmentX(Component.LEFT_ALIGNMENT);
        editBanner.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));

        // ---------- Section 1: Contact ----------
        JPanel contactGrid = createGrid();
        contactGrid.add(createField("Email Address", emailField));
        contactGrid.add(createField("Phone Number", phoneField));
        JPanel contactSection = createSection("Contact Information",
            new Color(35, 115, 210), contactGrid, null);

        // ---------- Section 2: Academic ----------
        JPanel academicGrid = createGrid();
        academicGrid.add(createField("Degree", degreeField));
        academicGrid.add(createField("Department", departmentField));
        academicGrid.add(createField("Study Year", yearCombo));
        JPanel academicSection = createSection("Academic Details",
            new Color(30, 165, 110), academicGrid, null);

        // ---------- Section 3: Personal ----------
        JPanel personalGrid = createGrid();
        personalGrid.add(createField("Gender", genderField));
        personalGrid.add(createField("Date of Birth", dobField));
        personalGrid.add(createField("City", cityField));
        personalGrid.add(createField("State", stateField));
        JPanel personalSection = createSection("Personal Details",
            new Color(145, 80, 200), personalGrid, null);

        // ---------- Section 4 and 5: Interests and Skills ----------
        JPanel interestsSection = createSection("Interests",
            new Color(235, 125, 45), interestsChips, changeInterestsButton);
        JPanel skillsSection = createSection("Skills",
            new Color(225, 75, 105), skillsChips, changeSkillsButton);

        // ---------- Put all sections one below the other ----------
        JPanel column = new JPanel();
        column.setLayout(new BoxLayout(column, BoxLayout.Y_AXIS));
        column.setBackground(pageBackground);

        column.add(editBanner);
        column.add(Box.createVerticalStrut(12));
        column.add(contactSection);
        column.add(Box.createVerticalStrut(14));
        column.add(academicSection);
        column.add(Box.createVerticalStrut(14));
        column.add(personalSection);
        column.add(Box.createVerticalStrut(14));
        column.add(interestsSection);
        column.add(Box.createVerticalStrut(14));
        column.add(skillsSection);

        // NORTH keeps every section at its own height
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(pageBackground);
        wrapper.setBorder(new EmptyBorder(0, 0, 0, 6));
        wrapper.add(column, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(pageBackground);
        return scrollPane;
    }

    // A white card with a coloured title. The body goes in the middle,
    // and an optional button (like "Change") goes at the top right.
    private JPanel createSection(String title, Color accent,
                                 JComponent body, JButton actionButton) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(cardBorder, 1, true),
            new EmptyBorder(16, 22, 20, 22)
        ));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 17));
        titleLabel.setForeground(navy);
        // thin coloured bar on the left of the title
        titleLabel.setBorder(new CompoundBorder(
            new MatteBorder(0, 4, 0, 0, accent),
            new EmptyBorder(3, 10, 3, 0)));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(titleLabel, BorderLayout.WEST);
        if (actionButton != null) {
            header.add(actionButton, BorderLayout.EAST);
        }

        card.add(header, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);
        return card;
    }

    // Two columns of fields
    private JPanel createGrid() {
        JPanel grid = new JPanel(new GridLayout(0, 2, 24, 14));
        grid.setOpaque(false);
        return grid;
    }

    // Small grey label on top, the value box below it
    private JPanel createField(String labelText, JComponent valueComponent) {
        JPanel field = new JPanel(new BorderLayout(0, 5));
        field.setOpaque(false);

        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(textGray);

        field.add(label, BorderLayout.NORTH);
        field.add(valueComponent, BorderLayout.CENTER);
        return field;
    }

    // Shows the interests / skills as small coloured tags
    private void showChips(JPanel panel, List<String> values,
                           Color background, Color textColor) {
        panel.removeAll();

        if (values.isEmpty()) {
            JLabel none = new JLabel("Nothing added yet");
            none.setFont(new Font("Segoe UI", Font.ITALIC, 13));
            none.setForeground(textGray);
            panel.add(none);
        } else {
            for (String value : values) {
                panel.add(new ChipLabel(value, background, textColor));
            }
        }

        panel.revalidate();
        panel.repaint();
    }

    // =========================================================
    // READ THE PROFILE FROM ORACLE
    // =========================================================
    private void loadProfile() {
        if (studentId <= 0) {
            nameLabel.setText("Student ID missing");
            JOptionPane.showMessageDialog(this,
                "The student's USER_ID was not supplied.\n"
                + "Please open this page from the student dashboard.",
                "Student ID Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sql = "SELECT u.NAME, u.EMAIL, u.PHONE, s.REGISTER_NUMBER, "
            + "s.DEGREE, s.DEPARTMENT, s.STUDY_YEAR, s.GENDER, s.DOB, "
            + "s.CITY, s.STATE "
            + "FROM USERS u JOIN STUDENT_DETAILS s ON u.USER_ID = s.USER_ID "
            + "WHERE u.USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    nameLabel.setText("Profile not found");
                    return;
                }

                String name = rs.getString("NAME");
                String registerNumber = rs.getString("REGISTER_NUMBER");
                String degree = rs.getString("DEGREE");
                String department = rs.getString("DEPARTMENT");
                String studyYear = rs.getString("STUDY_YEAR");
                gender = rs.getString("GENDER") == null ? "" : rs.getString("GENDER");
                java.sql.Date dob = rs.getDate("DOB");

                // Left card
                nameLabel.setText(name);
                registerLabel.setText("Register No: " + valueOrDash(registerNumber));
                courseLabel.setText("<html><table width='230'><tr>"
                    + "<td align='center'>"
                    + escapeHtml(valueOrDash(degree)) + " - "
                    + escapeHtml(valueOrDash(department))
                    + "<br>(" + escapeHtml(valueOrDash(studyYear)) + ")"
                    + "</td></tr></table></html>");
                avatarLabel.setIcon(loadAvatar(gender));

                // Right side
                emailField.setText(valueOrDash(rs.getString("EMAIL")));
                phoneField.setText(valueOrDash(rs.getString("PHONE")));
                degreeField.setText(valueOrDash(degree));
                departmentField.setText(valueOrDash(department));
                genderField.setText(valueOrDash(gender));
                dobField.setText(dob == null ? "-"
                    : new SimpleDateFormat("dd MMM yyyy").format(dob));
                cityField.setText(valueOrDash(rs.getString("CITY")));
                stateField.setText(valueOrDash(rs.getString("STATE")));
                selectYear(studyYear);
            }

            interests = readList(con, "STUDENT_INTERESTS", "INTEREST");
            skills = readList(con, "STUDENT_SKILLS", "SKILL");
            showChips(interestsChips, interests,
                new Color(222, 239, 255), new Color(30, 100, 190));
            showChips(skillsChips, skills,
                new Color(220, 248, 235), new Color(20, 130, 85));

        } catch (SQLException ex) {
            ex.printStackTrace();
            nameLabel.setText("Unable to load profile");
            JOptionPane.showMessageDialog(this,
                "Could not load your profile.\n"
                + "Please check your database connection and tables.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Reads all values (interests or skills) of this student
    private List<String> readList(Connection con, String table, String column)
            throws SQLException {
        List<String> values = new ArrayList<>();
        String sql = "SELECT " + column + " FROM " + table
            + " WHERE USER_ID = ? ORDER BY " + column;

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    values.add(rs.getString(1));
                }
            }
        }
        return values;
    }

    // Shows the saved study year in the drop-down
    private void selectYear(String studyYear) {
        if (studyYear == null || studyYear.trim().isEmpty()) return;

        boolean found = false;
        for (int i = 0; i < yearCombo.getItemCount(); i++) {
            if (yearCombo.getItemAt(i).equalsIgnoreCase(studyYear.trim())) {
                yearCombo.setSelectedIndex(i);
                found = true;
            }
        }
        // An unusual value stored in the database is still shown
        if (!found) {
            yearCombo.addItem(studyYear.trim());
            yearCombo.setSelectedItem(studyYear.trim());
        }
    }

    // =========================================================
    // SAVE CHANGES
    // =========================================================
    private void saveProfile() {
        String phone = phoneField.getText().trim();
        String city = cityField.getText().trim();
        String state = stateField.getText().trim();
        String studyYear = (String) yearCombo.getSelectedItem();

        // ---------- Check what the student typed ----------
        if (phone.equals("-") || !phone.matches("[0-9+\\- ]{7,20}")) {
            showWarning("Please enter a valid phone number "
                + "(numbers only, 7 to 20 characters).");
            return;
        }
        if (city.isEmpty() || city.equals("-")) {
            showWarning("Please enter your city.");
            return;
        }
        if (state.isEmpty() || state.equals("-")) {
            showWarning("Please enter your state.");
            return;
        }
        if (interests.isEmpty()) {
            showWarning("Please choose at least one interest.");
            return;
        }
        if (skills.isEmpty()) {
            showWarning("Please choose at least one skill.");
            return;
        }

        // ---------- Save everything together ----------
        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE USERS SET PHONE = ? WHERE USER_ID = ?")) {
                    ps.setString(1, phone);
                    ps.setInt(2, studentId);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE STUDENT_DETAILS SET STUDY_YEAR = ?, CITY = ?, "
                    + "STATE = ? WHERE USER_ID = ?")) {
                    ps.setString(1, studyYear);
                    ps.setString(2, city);
                    ps.setString(3, state);
                    ps.setInt(4, studentId);
                    ps.executeUpdate();
                }

                replaceList(con, "STUDENT_INTERESTS", "INTEREST", interests);
                replaceList(con, "STUDENT_SKILLS", "SKILL", skills);

                con.commit();

            } catch (SQLException ex) {
                con.rollback();   // undo everything if one step failed
                throw ex;
            }

            JOptionPane.showMessageDialog(this,
                "Your profile has been updated successfully.",
                "Profile Saved", JOptionPane.INFORMATION_MESSAGE);

            loadProfile();
            setEditing(false);

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "Your changes could not be saved.\n"
                + "Please check your database connection and try again.",
                "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Deletes the old interests/skills and inserts the new ones
    private void replaceList(Connection con, String table, String column,
                             List<String> values) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
            "DELETE FROM " + table + " WHERE USER_ID = ?")) {
            ps.setInt(1, studentId);
            ps.executeUpdate();
        }

        try (PreparedStatement ps = con.prepareStatement(
            "INSERT INTO " + table + " (USER_ID, " + column + ") VALUES (?, ?)")) {
            for (String value : values) {
                ps.setInt(1, studentId);
                ps.setString(2, value);
                ps.executeUpdate();
            }
        }
    }

    // =========================================================
    // EDIT MODE ON / OFF
    // =========================================================
    private void setEditing(boolean on) {
        editing = on;

        // Only these three text boxes can be typed in
        styleField(phoneField, on);
        styleField(cityField, on);
        styleField(stateField, on);
        yearCombo.setEnabled(on);

        // Show or hide the buttons
        changeInterestsButton.setVisible(on);
        changeSkillsButton.setVisible(on);
        editBanner.setVisible(on);

        editButton.setVisible(!on);
        saveButton.setVisible(on);
        cancelButton.setVisible(on);
    }

    // Grey box when read-only, white box with a blue border when editable
    private void styleField(JTextField field, boolean editable) {
        field.setEditable(editable);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setForeground(navy);

        if (editable) {
            field.setBackground(Color.WHITE);
            field.setBorder(new CompoundBorder(
                new LineBorder(buttonBlue, 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        } else {
            field.setBackground(fieldBackground);
            field.setBorder(new CompoundBorder(
                new LineBorder(lineColor, 1, true),
                new EmptyBorder(9, 12, 9, 12)));
        }
    }

    // A small window with check boxes to pick interests / skills
    private List<String> chooseValues(String title, String[] options,
                                      List<String> current) {
        // Options + anything already saved that is not in the list
        Set<String> allOptions = new LinkedHashSet<>();
        for (String option : options) allOptions.add(option);
        allOptions.addAll(current);

        JPanel panel = new JPanel(new GridLayout(0, 3, 12, 6));
        List<JCheckBox> boxes = new ArrayList<>();

        for (String option : allOptions) {
            JCheckBox box = new JCheckBox(option);
            box.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            box.setSelected(current.contains(option));
            boxes.add(box);
            panel.add(box);
        }

        int choice = JOptionPane.showConfirmDialog(this, panel, title,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return null;

        List<String> chosen = new ArrayList<>();
        for (JCheckBox box : boxes) {
            if (box.isSelected()) chosen.add(box.getText());
        }

        if (chosen.isEmpty()) {
            showWarning("Please select at least one option.");
            return null;
        }
        return chosen;
    }

    // =========================================================
    // PROFILE PICTURE (boy / girl icon, shown in a circle)
    // =========================================================
    // Put boy_avatar.png and girl_avatar.png inside your /images folder.
    private ImageIcon loadAvatar(String gender) {
        int size = 130;
        String path = null;

        if (gender != null && gender.equalsIgnoreCase("Male")) {
            path = "/images/boy_avatar.png";
        } else if (gender != null && gender.equalsIgnoreCase("Female")) {
            path = "/images/girl_avatar.png";
        }

        if (path != null) {
            URL imageURL = getClass().getResource(path);
            if (imageURL != null) {
                return makeRoundAvatar(new ImageIcon(imageURL).getImage(), size);
            }
            System.out.println("Image not found: " + path);
        }

        // No picture available: use a simple grey person
        return makeRoundAvatar(drawDefaultPicture(size), size);
    }

    // Cuts the picture into a circle and adds a white ring around it
    private ImageIcon makeRoundAvatar(Image picture, int size) {
        int ring = 5;
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
            RenderingHints.VALUE_INTERPOLATION_BICUBIC);

        // white ring
        g.setColor(Color.WHITE);
        g.fillOval(0, 0, size, size);

        // the picture, cut to a circle inside the ring
        int inner = size - 2 * ring;
        g.setClip(new Ellipse2D.Float(ring, ring, inner, inner));
        g.drawImage(picture, ring, ring, inner, inner, null);

        g.dispose();
        return new ImageIcon(img);
    }

    // A simple grey person on a light blue background
    private BufferedImage drawDefaultPicture(int size) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g.setColor(new Color(190, 222, 250));
        g.fillRect(0, 0, size, size);

        g.setColor(new Color(110, 140, 180));
        g.fillOval(size * 3 / 10, size / 5, size * 4 / 10, size * 4 / 10);   // head
        g.fillOval(size / 8, size * 11 / 20, size * 3 / 4, size * 3 / 4);     // body
        g.dispose();
        return img;
    }

    // =========================================================
    // TOP BAR, BANNER AND FOOTER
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

        JLabel welcomeSub = new JLabel("Manage your personal information");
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

    // Banner with the college photo (same look as the Dashboard banner)
    private JPanel createHero(String title, String line) {
        CoverImagePanel hero = new CoverImagePanel(
            "/images/convention_center.png", "MEPCO SCHLENK ENGINEERING COLLEGE"
        );
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 160));
        hero.setMinimumSize(new Dimension(0, 160));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));

        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, buttonBlue),
            new EmptyBorder(16, 22, 16, 28)
        ));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(navy);

        JLabel lineLabel = new JLabel(line);
        lineLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lineLabel.setForeground(navy);

        box.add(titleLabel);
        box.add(Box.createVerticalStrut(8));
        box.add(lineLabel);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(24, 24, 24, 0));
        left.add(box, BorderLayout.WEST);
        hero.add(left, BorderLayout.WEST);

        return hero;
    }

    // Bottom bar across the whole window
    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setBackground(lightBlue);
        footer.setBorder(new CompoundBorder(
            new MatteBorder(1, 0, 0, 0, lineColor),
            new EmptyBorder(8, 18, 8, 18)
        ));

        JLabel weather = new JLabel(WEATHER_TEXT);
        weather.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 12));
        weather.setForeground(navy);

        JLabel brand = new JLabel("CampusPulse");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 13));
        brand.setForeground(navy);

        footer.add(weather, BorderLayout.WEST);
        footer.add(brand, BorderLayout.EAST);
        return footer;
    }

    // =========================================================
    // SMALL HELPER METHODS
    // =========================================================
    // A read-only text box (grey look). styleField() changes it in edit mode.
    private JTextField createValueField() {
        JTextField field = new JTextField();
        styleField(field, false);
        return field;
    }

    // The small outline "Change" button next to Interests / Skills
    private JButton createChangeButton() {
        JButton button = new RoundedButton("Change", buttonBlue, true);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setPreferredSize(new Dimension(100, 34));
        button.setVisible(false);   // only shown while editing
        return button;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Please check", JOptionPane.WARNING_MESSAGE);
    }

    private String valueOrDash(String value) {
        return value == null || value.trim().isEmpty() ? "-" : value.trim();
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

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MyProfile("Test Student", 1);
        });
    }
}
