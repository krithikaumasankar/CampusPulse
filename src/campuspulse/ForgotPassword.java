
package campuspulse;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.sql.*;

public class ForgotPassword extends JFrame {
	

    private JPanel mainPanel;
    private JPanel cardPanel;

    private JTextField emailField;
    private JLabel questionLabel;
    private JTextField answerField;

    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;

    private JCheckBox showPasswordCheckBox;

    private JButton verifyEmailButton;
    private JButton verifyAnswerButton;
    private JButton resetButton;
    private JButton backButton;

    private int userId = -1;
    private boolean answerVerified = false;

    private final Color navy = new Color(18, 48, 82);
    private final Color primaryBlue = new Color(0, 95, 175);
    private final Color headingBlue = new Color(40, 70, 150);
    private final Color backgroundBlue = new Color(225, 239, 255);
    private final Color cardColor = Color.WHITE;
    private final Color borderColor = new Color(190, 207, 228);

    private final Font headingFont =
            new Font("Arial", Font.BOLD, 28);

    private final Font labelFont =
            new Font("Arial", Font.BOLD, 15);

    private final Font inputFont =
            new Font("Arial", Font.PLAIN, 16);

    private final Font buttonFont =
            new Font("Arial", Font.BOLD, 15);

    public ForgotPassword() {

        setTitle("CampusPulse - Forgot Password");
        setSize(680, 780);
        setMinimumSize(new Dimension(620, 680));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);

        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(backgroundBlue);
        mainPanel.setBorder(
                new EmptyBorder(20, 25, 20, 25)
        );

        cardPanel = new JPanel(new GridBagLayout());
        cardPanel.setBackground(cardColor);

        cardPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(borderColor, 2, true),
                        new EmptyBorder(25, 35, 25, 35)
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 5, 6, 5);

        // HEADER

        JLabel brandLabel = new JLabel(
                "CAMPUSPULSE",
                SwingConstants.CENTER
        );

        brandLabel.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        brandLabel.setForeground(primaryBlue);
        cardPanel.add(brandLabel, gbc);

        gbc.gridy++;

        gbc.gridy++;

        JLabel titleLabel = new JLabel(
                "Reset Your Password",
                SwingConstants.CENTER
        );

        titleLabel.setFont(headingFont);
        titleLabel.setForeground(navy);
        cardPanel.add(titleLabel, gbc);

        gbc.gridy++;

        JLabel subtitleLabel = new JLabel(
                "Verify your identity to recover your account.",
                SwingConstants.CENTER
        );

        subtitleLabel.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        subtitleLabel.setForeground(Color.DARK_GRAY);
        cardPanel.add(subtitleLabel, gbc);

        gbc.gridy++;
        gbc.insets = new Insets(14, 5, 14, 5);

        JSeparator separator = new JSeparator();
        cardPanel.add(separator, gbc);

        gbc.insets = new Insets(6, 5, 6, 5);

        // EMAIL FIELD

        addLabel("1. Registered Email", gbc);

        emailField = new JTextField();
        styleInput(emailField);
        addComponent(emailField, gbc);

        verifyEmailButton = createButton("Verify Email");
        verifyEmailButton.addActionListener(
                e -> verifyEmail()
        );

        addComponent(verifyEmailButton, gbc);

        // SECURITY QUESTION

        addLabel("2. Security Question", gbc);

        questionLabel = new JLabel(
                "Enter your registered email first."
        );

        questionLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        questionLabel.setForeground(navy);
        questionLabel.setOpaque(true);
        questionLabel.setBackground(
                new Color(235, 243, 255)
        );

        questionLabel.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(180, 200, 225), 1
                        ),
                        new EmptyBorder(12, 12, 12, 12)
                )
        );

        questionLabel.setPreferredSize(
                new Dimension(440, 55)
        );

        addComponent(questionLabel, gbc);

        addLabel("Security Answer", gbc);

        answerField = new JTextField();
        styleInput(answerField);
        answerField.setEnabled(false);
        addComponent(answerField, gbc);

        verifyAnswerButton =
                createButton("Verify Security Answer");

        verifyAnswerButton.setEnabled(false);
        verifyAnswerButton.addActionListener(
                e -> verifyAnswer()
        );

        addComponent(verifyAnswerButton, gbc);

        // NEW PASSWORD

        addLabel("3. New Password", gbc);

        newPasswordField = new JPasswordField();
        styleInput(newPasswordField);
        newPasswordField.setEnabled(false);
        addComponent(newPasswordField, gbc);

        addLabel("Confirm New Password", gbc);

        confirmPasswordField = new JPasswordField();
        styleInput(confirmPasswordField);
        confirmPasswordField.setEnabled(false);
        addComponent(confirmPasswordField, gbc);

        showPasswordCheckBox =
                new JCheckBox("Show passwords");

        showPasswordCheckBox.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        showPasswordCheckBox.setForeground(navy);
        showPasswordCheckBox.setOpaque(false);
        showPasswordCheckBox.setEnabled(false);

        showPasswordCheckBox.addActionListener(e -> {
            char echo = showPasswordCheckBox.isSelected()
                    ? (char) 0
                    : '\u2022';

            newPasswordField.setEchoChar(echo);
            confirmPasswordField.setEchoChar(echo);
        });

        addComponent(showPasswordCheckBox, gbc);

        resetButton = createButton("Reset Password");
        resetButton.setEnabled(false);
        resetButton.addActionListener(
                e -> resetPassword()
        );

        addComponent(resetButton, gbc);

        backButton = createButton("Back to Login");

        backButton.setBackground(navy);
        backButton.addActionListener(
                e -> dispose()
        );

        addComponent(backButton, gbc);

        mainPanel.add(cardPanel);

        JScrollPane scrollPane = new JScrollPane(mainPanel);

        scrollPane.setBorder(null);
        scrollPane.setHorizontalScrollBarPolicy(
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
        );

        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        setContentPane(scrollPane);
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ADD LABEL

    private void addLabel(
            String text,
            GridBagConstraints gbc) {

        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(9, 5, 4, 5);

        JLabel label = new JLabel(text);
        label.setFont(labelFont);
        label.setForeground(headingBlue);

        cardPanel.add(label, gbc);
    }

    // ADD COMPONENT

    private void addComponent(
            JComponent component,
            GridBagConstraints gbc) {

        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 5, 7, 5);

        cardPanel.add(component, gbc);
    }

    // STYLE INPUT

    private void styleInput(JComponent component) {

        component.setFont(inputFont);
        component.setPreferredSize(
                new Dimension(440, 42)
        );

        component.setForeground(navy);
        component.setBackground(Color.WHITE);

        component.setBorder(
                BorderFactory.createCompoundBorder(
                        new LineBorder(
                                new Color(155, 180, 210), 1
                        ),
                        new EmptyBorder(5, 10, 5, 10)
                )
        );
    }

    // CREATE BUTTON

    private JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(buttonFont);
        button.setPreferredSize(
                new Dimension(440, 44)
        );

        button.setBackground(primaryBlue);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);

        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        return button;
    }

    // VERIFY EMAIL

    private void verifyEmail() {

        String email = emailField.getText().trim();

        if (email.isEmpty()) {

            showMessage(
                    "Please enter your registered email.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        userId = -1;
        answerVerified = false;

        answerField.setText("");
        answerField.setEnabled(false);

        newPasswordField.setText("");
        confirmPasswordField.setText("");

        newPasswordField.setEnabled(false);
        confirmPasswordField.setEnabled(false);

        verifyAnswerButton.setEnabled(false);
        resetButton.setEnabled(false);
        showPasswordCheckBox.setEnabled(false);

        questionLabel.setText(
                "Checking registered email..."
        );

        String sql =
                "SELECT USER_ID, SECURITY_QUESTION "
                + "FROM USERS "
                + "WHERE LOWER(EMAIL) = LOWER(?)";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String question =
                            rs.getString("SECURITY_QUESTION");

                    if (question == null
                            || question.trim().isEmpty()) {

                        questionLabel.setText(
                                "No security question is configured."
                        );

                        showMessage(
                                "This account has no security question.",
                                "Account Error",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    userId = rs.getInt("USER_ID");

                    questionLabel.setText(
                            "<html><div style='width:390px;'>"
                            + question
                            + "</div></html>"
                    );

                    answerField.setEnabled(true);
                    verifyAnswerButton.setEnabled(true);

                    showMessage(
                            "Account found. Answer your security question.",
                            "Email Verified",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    questionLabel.setText(
                            "No account found for this email."
                    );

                    showMessage(
                            "No account found with this email address.",
                            "Account Not Found",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            questionLabel.setText(
                    "Unable to retrieve security question."
            );

            showMessage(
                    "Unable to connect to the database.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // VERIFY SECURITY ANSWER

    private void verifyAnswer() {

        if (userId == -1) {

            showMessage(
                    "Please verify your email first.",
                    "Verification Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String answer = answerField.getText().trim();

        if (answer.isEmpty()) {

            showMessage(
                    "Please enter your security answer.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        answerVerified = false;
        resetButton.setEnabled(false);

        newPasswordField.setEnabled(false);
        confirmPasswordField.setEnabled(false);
        showPasswordCheckBox.setEnabled(false);

        String sql =
                "SELECT SECURITY_ANSWER "
                + "FROM USERS WHERE USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedAnswer =
                            rs.getString("SECURITY_ANSWER");

                    if (storedAnswer != null
                            && storedAnswer.trim()
                                    .equalsIgnoreCase(answer)) {

                        answerVerified = true;

                        newPasswordField.setEnabled(true);
                        confirmPasswordField.setEnabled(true);

                        showPasswordCheckBox.setEnabled(true);
                        resetButton.setEnabled(true);

                        showMessage(
                                "Security answer verified successfully.",
                                "Verification Successful",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                    } else {

                        showMessage(
                                "Incorrect security answer. Try again.",
                                "Verification Failed",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }

                } else {

                    showMessage(
                            "Account not found.",
                            "Verification Failed",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            showMessage(
                    "Unable to verify your security answer.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // RESET PASSWORD

    private void resetPassword() {

        if (!answerVerified || userId == -1) {

            showMessage(
                    "Please verify your security answer first.",
                    "Verification Required",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String newPassword =
                new String(newPasswordField.getPassword());

        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (newPassword.isEmpty()
                || confirmPassword.isEmpty()) {

            showMessage(
                    "Please fill in both password fields.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String passwordPattern =
                "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)"
                + "(?=.*[@#$%^&+=!]).{8,}$";

        if (!newPassword.matches(passwordPattern)) {

            showMessage(
                    "Password must contain:\n"
                    + "- At least 8 characters\n"
                    + "- One uppercase letter\n"
                    + "- One lowercase letter\n"
                    + "- One number\n"
                    + "- One special character (@#$%^&+=!)",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            showMessage(
                    "Passwords do not match.",
                    "Invalid Password",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        String hashedPassword =
                PasswordUtil.hash(newPassword);

        String sql =
                "UPDATE USERS "
                + "SET PASSWORD_HASH = ? "
                + "WHERE USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);
            ps.setInt(2, userId);

            int updatedRows = ps.executeUpdate();

            if (updatedRows == 1) {

                answerVerified = false;
                userId = -1;

                showMessage(
                        "Your password has been reset successfully!\n"
                        + "You can now log in using your new password.",
                        "Password Reset Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                dispose();

            } else {

                showMessage(
                        "Password could not be updated.",
                        "Reset Failed",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            showMessage(
                    "Unable to update your password.",
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DISPLAY MESSAGE

    private void showMessage(
            String message,
            String title,
            int messageType) {

        JOptionPane.showMessageDialog(
                this,
                message,
                title,
                messageType
        );
    }

    // MAIN

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                ForgotPassword::new
        );
    }
}
