package campuspulse;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/**
 * Page 2: form to add a new activity, or edit an existing one.
 *
 *   new AddActivity(parent, null)  -> Add mode
 *   new AddActivity(parent, 5)     -> Edit mode for ACTIVITY_ID 5
 */
public class AddActivity extends JDialog {

    private static final Color NAVY = new Color(20, 55, 105);
    private static final Color BLUE = new Color(55, 120, 205);
    private static final Color BACKGROUND = new Color(240, 247, 255);

    private final ManageActivities parent;
    private final Integer activityId;   // null = add mode

    private JTextField idField, nameField;
    private JComboBox<String> categoryBox;
    private JTextField startDateField, deadlineField, venueField;
    private JTextField organizerField, urlField;
    private JTextArea descriptionArea;
    private JComboBox<String> statusBox;

    public AddActivity(ManageActivities parent, Integer activityId) {

        super(parent, true);   // modal: blocks the list until closed
        this.parent = parent;
        this.activityId = activityId;

        boolean editMode = activityId != null;

        setTitle(editMode ? "CampusPulse - Edit Activity"
                          : "CampusPulse - Add Activity");
        setSize(900, 600);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        getContentPane().setBackground(BACKGROUND);

        // ---------- HEADER ----------
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel heading = new JLabel(editMode ? "Edit Activity" : "Add Activity");
        heading.setFont(new Font("Arial", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);
        header.add(heading, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // ---------- FORM ----------
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(190, 215, 245)),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)));

        idField = new JTextField(15);
        nameField = new JTextField(15);
        // Only the categories that the ACTIVITY table allows
        categoryBox = new JComboBox<>(new String[]{
            "HACKATHON", "WORKSHOP", "COMPETITION",
            "INTERNSHIP", "COLLEGE EVENT", "COURSE"
        });
        startDateField = new JTextField(15);
        deadlineField = new JTextField(15);
        venueField = new JTextField(15);
        organizerField = new JTextField(15);
        urlField = new JTextField(15);

        descriptionArea = new JTextArea(4, 15);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);

        // Only the statuses that the ACTIVITY table allows
        statusBox = new JComboBox<>(
                new String[]{"ACTIVE", "CLOSED", "CANCELLED"});

        // Activity ID is given by the database: shown, never typed.
        idField.setEditable(false);

        int row = 0;
        addFormField(form, "Activity ID:", idField, 0, row);
        addFormField(form, "Activity Name:", nameField, 1, row++);

        addFormField(form, "Category:", categoryBox, 0, row);
        addFormField(form, "Venue:", venueField, 1, row++);

        addFormField(form, "Start Date (yyyy-MM-dd):", startDateField, 0, row);
        addFormField(form, "Deadline (yyyy-MM-dd):", deadlineField, 1, row++);

        addFormField(form, "Organizer:", organizerField, 0, row);
        addFormField(form, "External URL:", urlField, 1, row++);

        addFormField(form, "Status:", statusBox, 0, row);

        JLabel descriptionLabel = new JLabel("Description:");
        descriptionLabel.setFont(new Font("Arial", Font.BOLD, 13));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.gridx = 2;
        gbc.gridy = row;
        form.add(descriptionLabel, gbc);

        gbc.gridx = 3;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        form.add(new JScrollPane(descriptionArea), gbc);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(BACKGROUND);
        center.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        center.add(form, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        // ---------- BUTTONS ----------
        JButton saveButton = makeButton(
                editMode ? "Update Activity" : "Save Activity", BLUE);
        JButton clearButton = makeButton(
                "Clear Form", new Color(95, 110, 130));
        JButton cancelButton = makeButton(
                "Cancel", new Color(190, 60, 60));

        saveButton.addActionListener(e -> {
            if (editMode) {
                updateActivity();
            } else {
                addActivity();
            }
        });
        clearButton.addActionListener(e -> clearForm());
        cancelButton.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        buttons.setBackground(new Color(225, 239, 255));
        buttons.add(saveButton);
        if (!editMode) {
            buttons.add(clearButton);
        }
        buttons.add(cancelButton);
        add(buttons, BorderLayout.SOUTH);

        // ---------- INITIAL DATA ----------
        if (editMode) {
            loadActivity();
        } else {
            idField.setText("(automatic)");
        }

        setVisible(true);
    }

    private void addFormField(JPanel panel, String text,
                              JComponent component, int column, int row) {

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = column * 2;
        gbc.gridy = row;

        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 13));
        panel.add(label, gbc);

        gbc.gridx = column * 2 + 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;
        panel.add(component, gbc);
    }

    // Same look as the buttons of the other pages
    private static JButton makeButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        return button;
    }

    // ---------- LOAD (edit mode) ----------
    private void loadActivity() {

        String sql = "SELECT NAME, CATEGORY, DESCRIPTION, DEADLINE, START_DATE, "
                + "VENUE, ORGANIZER, EXTERNAL_URL, STATUS "
                + "FROM ACTIVITY WHERE ACTIVITY_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setInt(1, activityId);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    idField.setText(String.valueOf(activityId));
                    nameField.setText(nullSafe(rs.getString("NAME")));
                    categoryBox.setSelectedItem(rs.getString("CATEGORY"));
                    descriptionArea.setText(nullSafe(rs.getString("DESCRIPTION")));
                    deadlineField.setText(nullSafe(rs.getDate("DEADLINE")));
                    startDateField.setText(nullSafe(rs.getDate("START_DATE")));
                    venueField.setText(nullSafe(rs.getString("VENUE")));
                    organizerField.setText(nullSafe(rs.getString("ORGANIZER")));
                    urlField.setText(nullSafe(rs.getString("EXTERNAL_URL")));
                    statusBox.setSelectedItem(rs.getString("STATUS"));
                }
            }

        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ---------- ADD ----------
    private void addActivity() {

        // ACTIVITY_ID is created by the database (identity column).
        // An activity added by the admin is posted at once (APPROVED is
        // the default); only Office Bearer requests wait for approval.
        String sql = "INSERT INTO ACTIVITY "
                + "(NAME, CATEGORY, DESCRIPTION, DEADLINE, "
                + "START_DATE, VENUE, ORGANIZER, EXTERNAL_URL, STATUS) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        if (!inputIsValid()) {
            return;
        }

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText().trim());
            pst.setString(2, categoryBox.getSelectedItem().toString());
            pst.setString(3, descriptionArea.getText().trim());
            pst.setDate(4, parseDate(deadlineField.getText()));
            pst.setDate(5, parseDate(startDateField.getText()));
            pst.setString(6, venueField.getText().trim());
            pst.setString(7, organizerField.getText().trim());
            pst.setString(8, urlField.getText().trim());
            pst.setString(9, statusBox.getSelectedItem().toString());

            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Activity added successfully!");
            parent.loadData();
            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ---------- UPDATE ----------
    private void updateActivity() {

        String sql = "UPDATE ACTIVITY SET NAME = ?, CATEGORY = ?, "
                + "DESCRIPTION = ?, DEADLINE = ?, START_DATE = ?, "
                + "VENUE = ?, ORGANIZER = ?, EXTERNAL_URL = ?, STATUS = ? "
                + "WHERE ACTIVITY_ID = ?";

        if (!inputIsValid()) {
            return;
        }

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement pst = con.prepareStatement(sql)) {

            pst.setString(1, nameField.getText().trim());
            pst.setString(2, categoryBox.getSelectedItem().toString());
            pst.setString(3, descriptionArea.getText().trim());
            pst.setDate(4, parseDate(deadlineField.getText()));
            pst.setDate(5, parseDate(startDateField.getText()));
            pst.setString(6, venueField.getText().trim());
            pst.setString(7, organizerField.getText().trim());
            pst.setString(8, urlField.getText().trim());
            pst.setString(9, statusBox.getSelectedItem().toString());
            pst.setInt(10, activityId);

            if (pst.executeUpdate() > 0) {
                JOptionPane.showMessageDialog(this,
                        "Activity updated successfully!");
                parent.loadData();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Activity ID not found.");
            }

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            showError(ex);
        }
    }

    // ---------- HELPERS ----------
    private void clearForm() {
        nameField.setText("");
        categoryBox.setSelectedIndex(0);
        descriptionArea.setText("");
        startDateField.setText("");
        deadlineField.setText("");
        venueField.setText("");
        organizerField.setText("");
        urlField.setText("");
        statusBox.setSelectedIndex(0);
    }

    // Checks the form before anything is saved.
    // Shows a message and returns false when something is wrong.
    private boolean inputIsValid() {
        String name = nameField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Activity name is required.");
            return false;
        }
        if (name.length() > 150) {
            JOptionPane.showMessageDialog(this,
                    "The activity name can have at most 150 characters.");
            return false;
        }
        if (descriptionArea.getText().trim().length() > 1000) {
            JOptionPane.showMessageDialog(this,
                    "The description can have at most 1000 characters.");
            return false;
        }

        try {
            java.sql.Date start = parseDate(startDateField.getText());
            java.sql.Date deadline = parseDate(deadlineField.getText());

            // the last day to register cannot be after the activity starts
            if (start != null && deadline != null && deadline.after(start)) {
                JOptionPane.showMessageDialog(this,
                        "The deadline cannot be after the start date.");
                return false;
            }
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return false;
        }
        return true;
    }

    // Enter dates in yyyy-MM-dd format, for example 2026-12-05.
    private java.sql.Date parseDate(String value) {

        String text = value.trim();

        if (text.isEmpty()) {
            return null;
        }

        try {
            return java.sql.Date.valueOf(java.time.LocalDate.parse(text));
        } catch (java.time.format.DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Invalid date: " + text
                    + "\nUse the format yyyy-MM-dd, for example 2026-12-05.");
        }
    }

    private String nullSafe(Object value) {
        return value == null ? "" : value.toString();
    }

    private void showError(SQLException ex) {
        JOptionPane.showMessageDialog(this,
                "Database error:\n" + ex.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
    }
}
