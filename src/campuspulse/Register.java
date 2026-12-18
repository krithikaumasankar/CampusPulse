package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.*;
import java.util.List;
import java.time.LocalDate;
import java.time.DateTimeException;

public class Register extends JFrame implements ActionListener {

    private JPanel mainPanel;
    private JPanel bannerPanel;
    private JPanel registerCard;
    private JPanel rolePanel;
    private JPanel formPanel;
    private JPanel buttonPanel;

    private JButton studentButton;
    private JButton officeBearerButton;
    private JButton adminButton;

    private JButton registerButton;
    private JButton backButton;

    private String selectedRole = "Student";

    private final Map<String, JComponent> fields =
            new LinkedHashMap<>();

    /*
     * Stores the checkboxes used for Interests and Skills.
     * This allows the user to select multiple options.
     */
    private final Map<String, List<JCheckBox>> checkBoxGroups =
            new LinkedHashMap<>();

    // Date of Birth dropdowns
    private JComboBox<String> dayCombo;
    private JComboBox<String> monthCombo;
    private JComboBox<String> yearCombo;

    // ---------------------------------------------------------
    // COLORS
    // ---------------------------------------------------------
    private final Color navy = new Color(18, 48, 82);
    private final Color white = Color.WHITE;
    private final Color gray = new Color(90, 90, 90);

    private final Color primaryBlue = new Color(0, 95, 175);
    private final Color headingBlue = new Color(40, 70, 150);
    private final Color brandBlue = new Color(10, 48, 100);
    private final Color cardColor = new Color(240, 248, 255);
    private final Color labelColor = new Color(230, 230, 230);

    private final Font headingFont =
            new Font("Arial", Font.BOLD, 28);

    private final Font normalFont =
            new Font("Arial", Font.PLAIN, 13);

    private final Font buttonFont =
            new Font("Arial", Font.BOLD, 16);

    // ---------------------------------------------------------
    // CONSTRUCTOR
    // ---------------------------------------------------------
    public Register() {

        setTitle("CampusPulse - Registration");
        setSize(1200, 800);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // -----------------------------------------------------
        // BACKGROUND
        // -----------------------------------------------------
        BackgroundPanel background =
                new BackgroundPanel("src/images/background.png");

        background.setLayout(new BorderLayout());

        // -----------------------------------------------------
        // MAIN PANEL
        // -----------------------------------------------------
        mainPanel = new JPanel(new BorderLayout());

        /*
         * Main panel is transparent so that the
         * background image remains visible.
         */
        mainPanel.setOpaque(false);

        mainPanel.setBorder(
                new EmptyBorder(0, 35, 25, 35)
        );

        // -----------------------------------------------------
        // BANNER
        // -----------------------------------------------------
        createBanner();

        // -----------------------------------------------------
        // REGISTER CARD
        // -----------------------------------------------------
        registerCard = new JPanel(new BorderLayout(10, 10));

        registerCard.setBackground(cardColor);
        registerCard.setOpaque(true);

        registerCard.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(100, 100, 200), 2, true),
                        new EmptyBorder(12, 22, 12, 22)
                ));

        // ROLE PANEL
        createRolePanel();

        // FORM PANEL
        formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(true);
        formPanel.setBackground(Color.WHITE);

        // SCROLL PANE
        JScrollPane scrollPane = new JScrollPane(formPanel);

        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.setVerticalScrollBarPolicy(
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
        );

        // -----------------------------------------------------
        // BUTTON PANEL
        // -----------------------------------------------------
        createButtonPanel();

        // -----------------------------------------------------
        // ADD TO REGISTER CARD
        // -----------------------------------------------------
        registerCard.add(rolePanel, BorderLayout.NORTH);
        registerCard.add(scrollPane, BorderLayout.CENTER);
        registerCard.add(buttonPanel, BorderLayout.SOUTH);

        // -----------------------------------------------------
        // MAIN PANEL
        // -----------------------------------------------------
        mainPanel.add(bannerPanel, BorderLayout.NORTH);
        mainPanel.add(registerCard, BorderLayout.CENTER);

        background.add(mainPanel, BorderLayout.CENTER);

        setContentPane(background);

        // -----------------------------------------------------
        // DEFAULT FORM
        // -----------------------------------------------------
        updateRoleForm("Student");

        setVisible(true);
    }

    // =========================================================
    // CREATE BANNER
    // =========================================================
    private void createBanner() {

        bannerPanel = new JPanel();
        bannerPanel.setOpaque(false);

        bannerPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 40, 8, 40)
        );

        JLabel title = new JLabel(
                "Create Your CampusPulse Account"
        );

        title.setFont(headingFont);
        title.setForeground(headingBlue);

        JLabel subtitle = new JLabel(
                "Register once and manage your campus opportunities and achievements"
        );

        subtitle.setFont(normalFont);
        subtitle.setForeground(brandBlue);

        JPanel titleBox = new JPanel();

        titleBox.setOpaque(false);

        titleBox.setLayout(
                new BoxLayout(titleBox, BoxLayout.Y_AXIS)
        );

        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(3));
        titleBox.add(subtitle);

        bannerPanel.add(titleBox);
    }

    // =========================================================
    // CREATE ROLE PANEL
    // =========================================================
    private void createRolePanel() {

        rolePanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 20, 3)
        );

        rolePanel.setOpaque(false);

        studentButton = createRoleButton("Student");

        officeBearerButton =
                createRoleButton("Office Bearer");

        adminButton = createRoleButton("Admin");

        rolePanel.add(studentButton);
        rolePanel.add(officeBearerButton);
        rolePanel.add(adminButton);
    }

    // =========================================================
    // CREATE ROLE BUTTON
    // =========================================================
    private JButton createRoleButton(String text) {

        JButton button = new JButton(text);

        button.setFont(buttonFont);
        button.setPreferredSize(new Dimension(145, 36));
        button.setBackground(Color.WHITE);
        button.setForeground(primaryBlue);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(true);
        button.addActionListener(this);

        return button;
    }

    // =========================================================
    // CREATE BUTTON PANEL
    // =========================================================
    private void createButtonPanel() {

        buttonPanel = new JPanel(
                new FlowLayout(FlowLayout.CENTER, 18, 7)
        );

        buttonPanel.setOpaque(false);

        registerButton = new JButton("Register");
        registerButton.setFont(buttonFont);
        registerButton.setPreferredSize(
                new Dimension(145, 40)
        );

        registerButton.setBackground(primaryBlue);
        registerButton.setForeground(Color.WHITE);
        registerButton.setFocusPainted(false);
        registerButton.setOpaque(true);
        registerButton.addActionListener(this);

        backButton = new JButton("Back to Login");

        backButton.setFont(buttonFont);

        backButton.setPreferredSize(
                new Dimension(145, 40)
        );

        backButton.setBackground(primaryBlue);
        backButton.setForeground(Color.WHITE);
        backButton.setFocusPainted(false);
        backButton.setOpaque(true);
        backButton.addActionListener(this);

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);
    }

    // =========================================================
    // UPDATE ROLE FORM
    // =========================================================
    private void updateRoleForm(String role) {

        selectedRole = role;

        fields.clear();
        checkBoxGroups.clear();
        formPanel.removeAll();

        // Reset DOB dropdown references whenever the form changes.
        dayCombo = null;
        monthCombo = null;
        yearCombo = null;

        // -----------------------------------------------------
        // STUDENT
        // -----------------------------------------------------
        if (role.equals("Student")) {

            addTextField("Name");
            addTextField("Register Number");
            addTextField("Email");
            addTextField("Contact Number");

            addGenderField();
            addDateOfBirthField();

            addDegreeField();
            addDepartmentField();

            addComboField(
                    "Study Year",
                    new String[]{
                            "Select",
                            "1st Year",
                            "2nd Year",
                            "3rd Year",
                            "4th Year"
                    }
            );

            addCheckBoxField(
                    "Interests",
                    new String[]{
                            "Coding",
                            "Web Development",
                            "App Development",
                            "Artificial Intelligence",
                            "Cyber Security",
                            "Data Science",
                            "Cloud Computing",
                            "UI/UX Design",
                            "IoT",
                            "Hackathons",
                            "Sports",
                            "Drawing",
                            "Music"
                    }
            );

            addCheckBoxField(
                    "Skills",
                    new String[]{
                            "Java",
                            "Python",
                            "C",
                            "C++",
                            "SQL",
                            "HTML",
                            "CSS",
                            "JavaScript",
                            "Git",
                            "Communication",
                            "Leadership",
                            "Problem Solving"
                    }
            );

            addTextField("City");
            addTextField("State");

            // Password and Confirm Password are side-by-side.
            addPasswordField("Password");
            addPasswordField("Confirm Password");

            // Security Question and Answer are side-by-side.
            addSecurityQuestion();
            addTextField("Security Answer");
        }

        // -----------------------------------------------------
        // OFFICE BEARER
        // -----------------------------------------------------
        else if (role.equals("Office Bearer")) {

            addTextField("Name");
            addTextField("Register Number");
            addTextField("Email");
            addTextField("Contact Number");

            addGenderField();
            addDateOfBirthField();

            addDegreeField();
            addDepartmentField();

            addComboField(
                    "Study Year",
                    new String[]{
                            "Select",
                            "1st Year",
                            "2nd Year",
                            "3rd Year",
                            "4th Year"
                    }
            );

            addCheckBoxField(
                    "Interests",
                    new String[]{
                            "Coding",
                            "Web Development",
                            "App Development",
                            "Artificial Intelligence",
                            "Cyber Security",
                            "Data Science",
                            "Cloud Computing",
                            "UI/UX Design",
                            "IoT",
                            "Hackathons",
                            "Sports",
                            "Drawing",
                            "Music"
                    }
            );

            addCheckBoxField(
                    "Skills",
                    new String[]{
                            "Java",
                            "Python",
                            "C",
                            "C++",
                            "SQL",
                            "HTML",
                            "CSS",
                            "JavaScript",
                            "Git",
                            "Communication",
                            "Leadership",
                            "Problem Solving"
                    }
            );

            addTextField("City");
            addTextField("State");

            // A list (not free typing) so the name always matches the
            // club pages and the Faculty In-charge of that club
            addComboField("Club / Organization",
                    clubChoices("Select Club / Organization"));
            addTextField("Position");

            addPasswordField("Password");
            addPasswordField("Confirm Password");

            addSecurityQuestion();
            addTextField("Security Answer");
        }

        // -----------------------------------------------------
        // ADMIN
        // -----------------------------------------------------
        else {

            addTextField("Name");
            addTextField("Staff ID");
            addTextField("Email");
            addTextField("Contact Number");

            addGenderField();

            // Admin also gets a Department dropdown.
            addDepartmentField();

            // The category decides what this admin can do:
            //   HOD / IE Faculty / Faculty In-charge  (see AdminRole)
            addComboField("Designation", new String[] {
                "Select Designation",
                AdminRole.LABEL_HOD,
                AdminRole.LABEL_IE_FACULTY,
                AdminRole.LABEL_FACULTY_INCHARGE
            });

            // Only a Faculty In-charge needs a club
            addComboField("Club In-charge", clubChoices("Not applicable"));

            addTextField("Years of Experience");

            addPasswordField("Password");
            addPasswordField("Confirm Password");

            addSecurityQuestion();
            addTextField("Security Answer");

            // Admin Access Code remains the final field.
            addTextField("Admin Access Code");
        }

        formPanel.revalidate();
        formPanel.repaint();

        updateRoleButtonColors();
    }

    // =========================================================
    // ADD COMPONENT TO FORM
    // =========================================================
    private void addFormComponent(JComponent component) {

        int componentNumber =
                formPanel.getComponentCount();

        int column = componentNumber % 2;
        int row = componentNumber / 2;

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.gridx = column;
        gbc.gridy = row;
        gbc.weightx = 1.0;
        gbc.weighty = 0;

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.NORTH;

        gbc.insets = new Insets(3, 8, 3, 8);

        formPanel.add(component, gbc);
    }

    // =========================================================
    // ADD TEXT FIELD
    // =========================================================
    private void addTextField(String label) {

        JTextField field = new JTextField();

        field.setFont(new Font("Arial", Font.PLAIN, 14));

        field.setPreferredSize(new Dimension(245, 30));

        fields.put(label, field);

        addFormComponent(
                createFieldPanel(label, field)
        );
    }

    // =========================================================
    // ADD PASSWORD FIELD
    // =========================================================
    private void addPasswordField(String label) {

        JPasswordField field = new JPasswordField();

        field.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        field.setPreferredSize(new Dimension(245, 30));

        fields.put(label, field);

        addFormComponent(
                createFieldPanel(label, field)
        );
    }

    // =========================================================
    // ADD COMBO BOX
    // =========================================================
    private void addComboField(
            String label,
            String[] values
    ) {

        JComboBox<String> combo =
                new JComboBox<>(values);

        combo.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        combo.setPreferredSize(new Dimension(245, 30));

        fields.put(label, combo);

        addFormComponent(
                createFieldPanel(label, combo)
        );
    }

    // =========================================================
    // CLUB NAMES FOR A DROPDOWN (first item is the hint)
    // =========================================================
    private String[] clubChoices(String firstItem) {

        List<ClubData.Club> all = ClubData.getAll();

        String[] names = new String[all.size() + 1];
        names[0] = firstItem;

        for (int i = 0; i < all.size(); i++) {
            names[i + 1] = all.get(i).name;
        }
        return names;
    }

    // =========================================================
    // ADD DEGREE DROPDOWN
    // =========================================================
    private void addDegreeField() {

        addComboField(
                "Degree",
                new String[]{
                        "Select Degree",
                        "B.E.",
                        "B.Tech.",
                        "M.E.",
                        "M.Tech.",
                        "MBA",
                        "MCA",
                        "Other"
                }
        );
    }

    // =========================================================
    // ADD DEPARTMENT DROPDOWN
    // =========================================================
    private void addDepartmentField() {

        addComboField(
                "Department",
                new String[]{
                        "Select Department",
                        "Computer Science and Engineering",
                        "Information Technology",
                        "Electronics and Communication Engineering",
                        "Electrical and Electronics Engineering",
                        "Mechanical Engineering",
                        "Civil Engineering",
                        "Artificial Intelligence and Data Science",
                        "Other"
                }
        );
    }

    // =========================================================
    // ADD DATE OF BIRTH DROPDOWNS
    // =========================================================
    private void addDateOfBirthField() {

        JPanel dobPanel = new JPanel(
                new GridLayout(1, 3, 5, 0)
        );

        dobPanel.setOpaque(false);

        // Day dropdown
        String[] days = new String[32];
        days[0] = "Day";

        for (int i = 1; i <= 31; i++) {
            days[i] = String.valueOf(i);
        }

        dayCombo = new JComboBox<>(days);

        // Month dropdown
        String[] months = {
                "Month",
                "January",
                "February",
                "March",
                "April",
                "May",
                "June",
                "July",
                "August",
                "September",
                "October",
                "November",
                "December"
        };

        monthCombo = new JComboBox<>(months);

        // Year dropdown: current year down to 1970
        int currentYear = LocalDate.now().getYear();

        String[] years = new String[currentYear - 1970 + 2];

        years[0] = "Year";

        int index = 1;

        for (int year = currentYear; year >= 1970; year--) {
            years[index++] = String.valueOf(year);
        }

        yearCombo = new JComboBox<>(years);

        Font dobFont = new Font("Arial", Font.PLAIN, 13);
        dayCombo.setFont(dobFont);
        monthCombo.setFont(dobFont);
        yearCombo.setFont(dobFont);

        dayCombo.setPreferredSize(new Dimension(75, 30));
        monthCombo.setPreferredSize(new Dimension(100, 30));
        yearCombo.setPreferredSize(new Dimension(80, 30));

        dobPanel.add(dayCombo);
        dobPanel.add(monthCombo);
        dobPanel.add(yearCombo);

        /*
         * Store the three dropdowns in the fields map.
         * This allows validation to check all selections.
         */
        fields.put("Date of Birth Day", dayCombo);
        fields.put("Date of Birth Month", monthCombo);
        fields.put("Date of Birth Year", yearCombo);

        addFormComponent(
                createFieldPanel("Date of Birth", dobPanel)
        );
    }

    // =========================================================
    // GET DATE OF BIRTH
    // =========================================================
    private java.sql.Date getDateOfBirth() {

        int day = Integer.parseInt(
                (String) dayCombo.getSelectedItem()
        );

        int month = monthCombo.getSelectedIndex();

        int year = Integer.parseInt(
                (String) yearCombo.getSelectedItem()
        );

        /*
         * LocalDate checks whether the date is valid.
         * For example, it rejects 31 February.
         */
        LocalDate dob = LocalDate.of(year, month, day);

        return java.sql.Date.valueOf(dob);
    }

    // =========================================================
    // ADD GENDER RADIO BUTTONS
    // =========================================================
    private void addGenderField() {

        JPanel genderPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 5, 0)
        );

        genderPanel.setOpaque(false);

        JRadioButton male = new JRadioButton("Male");
        JRadioButton female = new JRadioButton("Female");
        JRadioButton other = new JRadioButton("Other");

        male.setOpaque(false);
        female.setOpaque(false);
        other.setOpaque(false);

        Font genderFont =
                new Font("Arial", Font.PLAIN, 13);

        male.setFont(genderFont);
        female.setFont(genderFont);
        other.setFont(genderFont);

        ButtonGroup genderGroup = new ButtonGroup();

        genderGroup.add(male);
        genderGroup.add(female);
        genderGroup.add(other);

        genderPanel.add(male);
        genderPanel.add(female);
        genderPanel.add(other);

        fields.put("Male", male);
        fields.put("Female", female);
        fields.put("Other", other);

        addFormComponent(
                createFieldPanel("Gender", genderPanel)
        );
    }

    // =========================================================
    // GET GENDER
    // =========================================================
    private String getGender() {

        JRadioButton male =
                (JRadioButton) fields.get("Male");

        JRadioButton female =
                (JRadioButton) fields.get("Female");

        JRadioButton other =
                (JRadioButton) fields.get("Other");

        if (male.isSelected()) {
            return "Male";
        }

        if (female.isSelected()) {
            return "Female";
        }

        if (other.isSelected()) {
            return "Other";
        }

        return "";
    }

    // =========================================================
    // ADD INTERESTS / SKILLS CHECKBOXES
    // =========================================================
    private void addCheckBoxField(
            String label,
            String[] values
    ) {

        JPanel checkPanel = new JPanel(
                new GridLayout(0, 2, 4, 1)
        );

        checkPanel.setOpaque(false);

        List<JCheckBox> boxes = new ArrayList<>();

        for (String value : values) {

            JCheckBox checkBox = new JCheckBox(value);

            checkBox.setOpaque(false);

            checkBox.setFont(
                    new Font("Arial", Font.PLAIN, 12)
            );

            boxes.add(checkBox);
            checkPanel.add(checkBox);
        }

        checkBoxGroups.put(label, boxes);

        JScrollPane scrollPane = new JScrollPane(checkPanel);

        scrollPane.setPreferredSize(new Dimension(245, 78));

        scrollPane.setBorder(
                BorderFactory.createLineBorder(
                        new Color(190, 200, 210)
                )
        );

        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);

        addFormComponent(
                createFieldPanel(label, scrollPane)
        );
    }

    // =========================================================
    // GET SELECTED CHECKBOX VALUES
    // =========================================================
    private List<String> getSelectedCheckBoxValues(
            String label
    ) {

        List<String> selected = new ArrayList<>();

        List<JCheckBox> boxes = checkBoxGroups.get(label);

        if (boxes != null) {

            for (JCheckBox box : boxes) {

                if (box.isSelected()) {
                    selected.add(box.getText());
                }
            }
        }

        return selected;
    }

    // =========================================================
    // ADD SECURITY QUESTION
    // =========================================================
    private void addSecurityQuestion() {

        addComboField(
                "Security Question",
                new String[]{
                        "Select",
                        "What is your favourite color?",
                        "What is your favourite food?",
                        "What is your favourite place?",
                        "What was your childhood nickname?"
                }
        );
    }

    // =========================================================
    // CREATE FIELD PANEL
    // =========================================================
    private JPanel createFieldPanel(
            String label,
            JComponent component
    ) {

        JPanel panel = new JPanel(
                new BorderLayout(4, 2)
        );

        panel.setOpaque(false);

        JLabel labelText = new JLabel(label);

        labelText.setFont(new Font("Arial", Font.BOLD, 13));
        labelText.setForeground(headingBlue);

        panel.add(labelText, BorderLayout.NORTH);
        panel.add(component, BorderLayout.CENTER);

        return panel;
    }

    // =========================================================
    // GET TEXT
    // =========================================================
    private String getText(String label) {

        JComponent component = fields.get(label);

        if (component instanceof JTextField) {

            return ((JTextField) component)
                    .getText()
                    .trim();
        }

        /*
         * Degree and Department are now combo boxes.
         * This allows the existing saving code to read them.
         */
        if (component instanceof JComboBox<?>) {

            Object value =
                    ((JComboBox<?>) component).getSelectedItem();

            return value == null ? "" : value.toString();
        }

        return "";
    }

    // =========================================================
    // GET PASSWORD
    // =========================================================
    private String getPassword(String label) {

        return new String(
                ((JPasswordField) fields.get(label))
                        .getPassword()
        );
    }

    // =========================================================
    // GET COMBO VALUE
    // =========================================================
    private String getComboValue(String label) {

        return (String) ((JComboBox<?>)
                fields.get(label)).getSelectedItem();
    }

    // =========================================================
    // VALIDATE FORM
    // =========================================================
    private boolean validateForm() {

        // -----------------------------------------------------
        // TEXT FIELDS
        // -----------------------------------------------------
        for (Map.Entry<String, JComponent> entry :
                fields.entrySet()) {

            String label = entry.getKey();
            JComponent component = entry.getValue();

            if (component instanceof JTextField) {

                String value =
                        ((JTextField) component)
                                .getText()
                                .trim();

                if (value.isEmpty()) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Please enter " + label + ".",
                            "Missing Information",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return false;
                }
            }
        }

        // -----------------------------------------------------
        // GENDER
        // -----------------------------------------------------
        if (getGender().isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please select your gender.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        // -----------------------------------------------------
        // COMBO BOXES
        // -----------------------------------------------------
        for (Map.Entry<String, JComponent> entry :
                fields.entrySet()) {

            if (entry.getValue() instanceof JComboBox<?>) {

                String label = entry.getKey();
                String value = getComboValue(label);

                if (value == null || value.startsWith("Select")
                        || value.equals("Day")
                        || value.equals("Month")
                        || value.equals("Year")) {

                    String message;

                    if (label.startsWith("Date of Birth")) {
                        message =
                                "Please select your complete Date of Birth.";
                    } else {
                        message = "Please select " + label + ".";
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            message,
                            "Missing Information",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return false;
                }
            }
        }

        // -----------------------------------------------------
        // DATE OF BIRTH
        // Validate DOB only for Student and Office Bearer.
        // The Admin form does not contain DOB dropdowns.
        // -----------------------------------------------------
        if (selectedRole.equals("Student")
                || selectedRole.equals("Office Bearer")) {

            try {

                LocalDate dob = getDateOfBirth().toLocalDate();

                if (dob.isAfter(LocalDate.now())) {

                    JOptionPane.showMessageDialog(
                            this,
                            "Date of Birth cannot be in the future.",
                            "Invalid Date",
                            JOptionPane.WARNING_MESSAGE
                    );

                    return false;
                }

            } catch (DateTimeException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select a valid Date of Birth.",
                        "Invalid Date",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }
        }

        // -----------------------------------------------------
        // PASSWORD
        // -----------------------------------------------------
        String password = getPassword("Password");

        String confirmPassword =
                getPassword("Confirm Password");

        // Password must contain uppercase, lowercase,
        // number, special character, and at least 8 characters.
        String passwordPattern =
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)"
                + "(?=.*[@#$%^&+=!]).{8,}$";

        if (!password.matches(passwordPattern)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Password must contain:\n"
                    + "- At least 8 characters\n"
                    + "- One uppercase letter\n"
                    + "- One lowercase letter\n"
                    + "- One number\n"
                    + "- One special character (@#$%^&+=!)",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        if (!password.equals(confirmPassword)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        // -----------------------------------------------------
        // EMAIL
        // Accept only Gmail addresses in the expected format.
        // This checks the format, not whether the account exists.
        // -----------------------------------------------------
        String email = getText("Email").trim();

        String emailPattern =
                "^[A-Za-z0-9._%+-]+@gmail\\.com$";

        if (!email.matches(emailPattern)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid Gmail address.\n"
                    + "Example: yourname@gmail.com",
                    "Invalid Gmail",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        // -----------------------------------------------------
        // YEARS OF EXPERIENCE
        // Admin experience must be a non-negative whole number.
        // -----------------------------------------------------
        if (selectedRole.equals("Admin")) {

            // A Faculty In-charge must say which club
            if (AdminRole.LABEL_FACULTY_INCHARGE.equals(getText("Designation"))
                    && getText("Club In-charge").equals("Not applicable")) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select the club you are in charge of.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }

            String experience = getText("Years of Experience");

            try {

                int years = Integer.parseInt(experience);

                if (years < 0) {
                    throw new NumberFormatException();
                }

            } catch (NumberFormatException ex) {

                JOptionPane.showMessageDialog(
                        this,
                        "Years of Experience must be a valid "
                        + "non-negative whole number.",
                        "Invalid Experience",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }
        }

        // -----------------------------------------------------
        // INTERESTS AND SKILLS
        // -----------------------------------------------------
        if (selectedRole.equals("Student")
                || selectedRole.equals("Office Bearer")) {

            if (getSelectedCheckBoxValues("Interests").isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select at least one interest.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }

            // -------------------------------------------------
            // SKILLS
            // -------------------------------------------------
            if (getSelectedCheckBoxValues("Skills").isEmpty()) {

                JOptionPane.showMessageDialog(
                        this,
                        "Please select at least one skill.",
                        "Missing Information",
                        JOptionPane.WARNING_MESSAGE
                );

                return false;
            }
        }

        // -----------------------------------------------------
        // ADMIN ACCESS CODE
        // -----------------------------------------------------
        if (selectedRole.equals("Admin")) {

            String enteredCode = getText("Admin Access Code");

            String correctCode =
                    System.getenv("CAMPUSPULSE_ADMIN_CODE");

            if (correctCode == null) {

                JOptionPane.showMessageDialog(
                        this,
                        "Admin registration is not configured.",
                        "Registration Error",
                        JOptionPane.ERROR_MESSAGE
                );

                return false;
            }

            if (!enteredCode.equals(correctCode)) {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid Admin Access Code.",
                        "Access Denied",
                        JOptionPane.ERROR_MESSAGE
                );

                return false;
            }
        }

        return true;
    }

    // =========================================================
    // REGISTER USER
    // =========================================================

	private void registerUser() {
	
	    if (!validateForm()) {
	        return;
	    }
	
	    String name = getText("Name");
	    String email = getText("Email");
	    String contact = getText("Contact Number");
	
	    String password = getPassword("Password");
	    String hashedPassword = PasswordUtil.hash(password);
	
	    String securityQuestion =
	            getComboValue("Security Question");
	
	    String securityAnswer = getText("Security Answer");
	
	    try (Connection con = DBCConnection.getConnection()) {
	
	        // 1. Check duplicate Email
	        if (emailExists(con, email)) {
	
	            JOptionPane.showMessageDialog(
	                    this,
	                    "This email address is already registered. Please use another email.",
	                    "Duplicate Email",
	                    JOptionPane.WARNING_MESSAGE
	            );
	
	            return;
	        }
	
	        
	     // Check duplicate Mobile Number
	        if (mobileNumberExists(con, contact)) {

	            JOptionPane.showMessageDialog(
	                    this,
	                    "This Mobile Number is already registered. Please use another number.",
	                    "Duplicate Mobile Number",
	                    JOptionPane.WARNING_MESSAGE
	            );

	            return;
	        }
	        // 2. Check duplicate Register Number
	        if (selectedRole.equals("Student")
	                || selectedRole.equals("Office Bearer")) {
	
	            String registerNumber = getText("Register Number");
	
	            if (registerNumberExists(con, registerNumber)) {
	
	                JOptionPane.showMessageDialog(
	                        this,
	                        "This Register Number is already registered. "
	                        + "Please check your Register Number.",
	                        "Duplicate Register Number",
	                        JOptionPane.WARNING_MESSAGE
	                );
	
	                return;
	            }
	        }
	
	        // 3. Start transaction
	        con.setAutoCommit(false);
	
	        try {
	
	            int userId = saveUserAccount(
	                    con,
	                    name,
	                    email,
	                    hashedPassword,
	                    contact,
	                    selectedRole,
	                    securityQuestion,
	                    securityAnswer
	            );
	
	            // 4. Save role-specific details
	            saveRoleDetails(con, userId);
	
	            // 5. Commit transaction
	            con.commit();
	
	            JOptionPane.showMessageDialog(
	                    this,
	                    "Registration successful!\nYou can now login.",
	                    "Success",
	                    JOptionPane.INFORMATION_MESSAGE
	            );
	
	            dispose();
	            new Login();
	
	        } catch (Exception ex) {
	
	            con.rollback();
	            ex.printStackTrace();
	            throw ex;
	        }
	
	    } catch (Exception ex) {
	
	        ex.printStackTrace();
	
	        JOptionPane.showMessageDialog(
	                this,
	                "Registration failed.\n\n" + ex.getMessage(),
	                "Registration Error",
	                JOptionPane.ERROR_MESSAGE
	        );
	    }
	}
	
	
	    
	    private boolean emailExists(Connection con, String email)
	            throws SQLException {
	
	        String sql = "SELECT COUNT(*) FROM USERS WHERE LOWER(EMAIL) = LOWER(?)";
	
	        try (PreparedStatement ps = con.prepareStatement(sql)) {
	            ps.setString(1, email.trim());
	
	            try (ResultSet rs = ps.executeQuery()) {
	                if (rs.next()) {
	                    return rs.getInt(1) > 0;
	                }
	            }
	        }
	
	        return false;
	    }
    
    

	private boolean mobileNumberExists(Connection con, String contact)
	        throws SQLException {
	
	    String sql = "SELECT COUNT(*) FROM USERS WHERE PHONE = ?";
	
	    try (PreparedStatement ps = con.prepareStatement(sql)) {
	
	        ps.setString(1, contact.trim());
	
	        try (ResultSet rs = ps.executeQuery()) {
	
	            if (rs.next()) {
	                return rs.getInt(1) > 0;
	            }
	        }
	    }
	
	    return false;
	}

    // =========================================================
    // SAVE USER ACCOUNT
    // =========================================================
	
	private int saveUserAccount(
	        Connection con,
	        String name,
	        String email,
	        String password,
	        String phone,
	        String role,
	        String securityQuestion,
	        String securityAnswer
	) throws SQLException {
	
	    String sql =
	            "INSERT INTO USERS "
	            + "(NAME, EMAIL, PASSWORD_HASH, PHONE, ROLE, "
	            + "SECURITY_QUESTION, SECURITY_ANSWER) "
	            + "VALUES (?, ?, ?, ?, ?, ?, ?)";
	
	    try (PreparedStatement ps = con.prepareStatement(
	            sql, new String[]{"USER_ID"})) {
	
	        ps.setString(1, name);
	        ps.setString(2, email);
	        ps.setString(3, password);
	        ps.setString(4, phone);
	        ps.setString(5, role.toUpperCase().replace(" ", "_"));
	        ps.setString(6, securityQuestion);
	        ps.setString(7, securityAnswer);
	
	        ps.executeUpdate();
	
	        try (ResultSet rs = ps.getGeneratedKeys()) {
	
	            if (rs.next()) {
	            	return rs.getInt(1);
	            }
	        }
	    }
	
	    throw new SQLException("Unable to retrieve generated User ID.");
	}

    // =========================================================
    // SAVE ROLE DETAILS
    // =========================================================
    private void saveRoleDetails(
            Connection con,
            int userId
    ) throws SQLException {

        if (selectedRole.equals("Student")) {

            saveStudentDetails(con, userId, false);

        } else if (selectedRole.equals("Office Bearer")) {

            saveStudentDetails(con, userId, true);

        } else {

            saveAdminDetails(con, userId);
        }
    }

    // =========================================================
    // SAVE STUDENT / OFFICE BEARER
    // =========================================================
    private void saveStudentDetails(
            Connection con,
            int userId,
            boolean officeBearer
    ) throws SQLException {

        String studentSql =
                "INSERT INTO STUDENT_DETAILS "
                + "(USER_ID, REGISTER_NUMBER, DEGREE, "
                + "DEPARTMENT, STUDY_YEAR, GENDER, DOB, "
                + "CITY, STATE) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                studentSql, new String[]{"USER_ID"})) {
            ps.setInt(1, userId);
            ps.setString(2, getText("Register Number"));
            ps.setString(3, getText("Degree"));
            ps.setString(4, getText("Department"));
            ps.setString(5, getComboValue("Study Year"));
            ps.setString(6, getGender());

            // DOB is stored using Oracle DATE.
            ps.setDate(7, getDateOfBirth());

            ps.setString(8, getText("City"));
            ps.setString(9, getText("State"));

            ps.executeUpdate();
        }

        // -----------------------------------------------------
        // SAVE INTERESTS
        // -----------------------------------------------------
        saveStudentListValues(
                con,
                userId,
                "STUDENT_INTERESTS",
                "INTEREST",
                getSelectedCheckBoxValues("Interests")
        );

        // -----------------------------------------------------
        // SAVE SKILLS
        // -----------------------------------------------------
        saveStudentListValues(
                con,
                userId,
                "STUDENT_SKILLS",
                "SKILL",
                getSelectedCheckBoxValues("Skills")
        );

        // -----------------------------------------------------
        // OFFICE BEARER DETAILS
        // -----------------------------------------------------
        if (officeBearer) {

            String officeSql =
                    "INSERT INTO OFFICE_BEARER_DETAILS "
                    + "(USER_ID, REGISTER_NUMBER, DEGREE, "
                    + "DEPARTMENT, STUDY_YEAR, GENDER, DOB, "
                    + "CITY, STATE, CLUB_NAME, DESIGNATION) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement ps = con.prepareStatement(officeSql)) {

                ps.setInt(1, userId);
                ps.setString(2, getText("Register Number"));
                ps.setString(3, getText("Degree"));
                ps.setString(4, getText("Department"));
                ps.setString(5, getComboValue("Study Year"));
                ps.setString(6, getGender());

                // Save the selected DOB as an SQL DATE.
                ps.setDate(7, getDateOfBirth());

                ps.setString(8, getText("City"));
                ps.setString(9, getText("State"));
                ps.setString(10, getText("Club / Organization"));
                ps.setString(11, getText("Position"));

                ps.executeUpdate();
            }
        }
    }

    // =========================================================
    // SAVE INTERESTS / SKILLS
    // =========================================================
    private void saveStudentListValues(
            Connection con,
            int userId,
            String tableName,
            String columnName,
            List<String> values
    ) throws SQLException {

        String sql =
                "INSERT INTO " + tableName
                + " (USER_ID, " + columnName + ") VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            for (String value : values) {

                ps.setInt(1, userId);
                ps.setString(2, value);
                ps.addBatch();
            }

            ps.executeBatch();
        }
    }

    // =========================================================
    // SAVE ADMIN DETAILS
    // =========================================================
    private void saveAdminDetails(
            Connection con,
            int userId
    ) throws SQLException {

        String sql =
                "INSERT INTO ADMIN_DETAILS "
                + "(USER_ID, STAFF_ID, DEPARTMENT, "
                + "DESIGNATION, GENDER, EXPERIENCE, CLUB_NAME) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, getText("Staff ID"));
            ps.setString(3, getText("Department"));
            // stored as a code: HOD, IE_FACULTY or FACULTY_INCHARGE
            String code = AdminRole.codeForLabel(getText("Designation"));
            ps.setString(4, code);
            ps.setString(5, getGender());

            ps.setInt(
                    6,
                    Integer.parseInt(
                            getText("Years of Experience")
                    )
            );

            // the club is kept only for a Faculty In-charge
            if (AdminRole.FACULTY_INCHARGE.equals(code)) {
                ps.setString(7, getText("Club In-charge"));
            } else {
                ps.setNull(7, Types.VARCHAR);
            }

            ps.executeUpdate();
        }
    }

   
    private void updateRoleButtonColors() {

        studentButton.setBackground(Color.WHITE);
        officeBearerButton.setBackground(Color.WHITE);
        adminButton.setBackground(Color.WHITE);

        studentButton.setForeground(primaryBlue);
        officeBearerButton.setForeground(primaryBlue);
        adminButton.setForeground(primaryBlue);

        studentButton.setOpaque(true);
        officeBearerButton.setOpaque(true);
        adminButton.setOpaque(true);

        if (selectedRole.equals("Student")) {

            studentButton.setBackground(primaryBlue);
            studentButton.setForeground(Color.WHITE);

        } else if (selectedRole.equals("Office Bearer")) {

            officeBearerButton.setBackground(primaryBlue);
            officeBearerButton.setForeground(Color.WHITE);

        } else {

            adminButton.setBackground(primaryBlue);
            adminButton.setForeground(Color.WHITE);
        }
    }

    // =========================================================
    // ACTION PERFORMED
    // =========================================================
    @Override
    public void actionPerformed(ActionEvent e) {

        Object source = e.getSource();

        if (source == studentButton) {

            updateRoleForm("Student");

        } else if (source == officeBearerButton) {

            updateRoleForm("Office Bearer");

        } else if (source == adminButton) {

            updateRoleForm("Admin");

        } else if (source == registerButton) {

            registerUser();

        } else if (source == backButton) {

            dispose();
            new Login();
        }
    }
    
    private boolean registerNumberExists(Connection con, String registerNumber)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM STUDENT_DETAILS "
                   + "WHERE REGISTER_NUMBER = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, registerNumber.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // =========================================================
    // MAIN
    // =========================================================
    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                () -> new Register()
        );
    }
}