package campuspulse;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends JFrame implements ActionListener {

    // Variables used by actionPerformed()
    JTextField userField;
    JPasswordField passField;
    JButton loginBtn, regBtn;
    JLabel forgotLabel;

    private static final Color DARK_BLUE = new Color(10, 48, 100);
    private static final Color BLUE      = new Color(0, 95, 175);

    // Holds the result of the DB check (filled on a background thread)
    private static class LoginResult {
        boolean matched;
        String role;
        String name;
        int userId;
    }

    // NEW: eye icon that toggles password visibility
    private static class EyeToggle extends JComponent {

        private boolean visiblePassword = false;
        private boolean hover = false;

        EyeToggle(Runnable onToggle) {
            setPreferredSize(new Dimension(28, 22));
            setCursor(new Cursor(Cursor.HAND_CURSOR));
            setToolTipText("Show / hide password");

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    visiblePassword = !visiblePassword;
                    onToggle.run();
                    repaint();
                }
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }
                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }
            });
        }

        boolean isPasswordVisible() {
            return visiblePassword;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL,
                    RenderingHints.VALUE_STROKE_PURE);

            Color c = hover ? new Color(0, 95, 175) : new Color(110, 125, 150);
            g2.setColor(c);
            g2.setStroke(new BasicStroke(1.8f,
                    BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            double w = getWidth();
            double h = getHeight();
            double cx = w / 2.0;
            double cy = h / 2.0;
            double halfW = 10;   // half width of the eye
            double halfH = 6.5;  // half height of the eye

            // Eye outline (almond shape)
            Path2D eye = new Path2D.Double();
            eye.moveTo(cx - halfW, cy);
            eye.quadTo(cx, cy - halfH * 2, cx + halfW, cy);
            eye.quadTo(cx, cy + halfH * 2, cx - halfW, cy);
            eye.closePath();
            g2.draw(eye);

            // Pupil
            double r = 3.2;
            g2.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));

            // Slash when the password is hidden
            if (!visiblePassword) {
                g2.setStroke(new BasicStroke(2f,
                        BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine((int) (cx - 8), (int) (cy + 8),
                            (int) (cx + 8), (int) (cy - 8));
            }

            g2.dispose();
        }
    }

    Login() {

        // FRAME
        setTitle("CampusPulse - Login");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // MAIN PANEL (background image)
        BackgroundPanel main = new BackgroundPanel("src/images/background.png");
        main.setLayout(new BorderLayout());
        add(main);

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createEmptyBorder(22, 35, 18, 35));
        main.add(header, BorderLayout.NORTH);

        // LEFT SIDE - GRADUATION HAT LOGO + CAMPUSPULSE BRANDING (no background)
        JPanel brand = new JPanel();
        brand.setLayout(new BoxLayout(brand, BoxLayout.X_AXIS));
        brand.setOpaque(false);

        GradCapLogo capLogo = new GradCapLogo(84);
        capLogo.setAlignmentY(Component.CENTER_ALIGNMENT);

        JPanel textBox = new JPanel();
        textBox.setLayout(new BoxLayout(textBox, BoxLayout.Y_AXIS));
        textBox.setOpaque(false);
        textBox.setAlignmentY(Component.CENTER_ALIGNMENT);

        JLabel titleLabel = new JLabel("CampusPulse");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(DARK_BLUE);

        JLabel tagLabel = new JLabel("Campus Opportunity and Achievement Management System");
        tagLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        tagLabel.setForeground(DARK_BLUE);

        textBox.add(titleLabel);
        textBox.add(Box.createVerticalStrut(5));
        textBox.add(tagLabel);

        brand.add(capLogo);
        brand.add(Box.createHorizontalStrut(14));
        brand.add(textBox);

        header.add(brand, BorderLayout.WEST);

        // RIGHT SIDE - COLLEGE LOGO AND NAME (no background)
        JPanel college = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        college.setOpaque(false);

        ImageIcon collegeIcon = new ImageIcon("src/images/LOGO (2).png");
        Image logoImg = collegeIcon.getImage().getScaledInstance(75, 75, Image.SCALE_SMOOTH);
        JLabel logo = new JLabel(new ImageIcon(logoImg));

        JLabel collegeName = new JLabel(
            "<html><b>MEPCO SCHLENK<br>ENGINEERING COLLEGE</b></html>");
        collegeName.setFont(new Font("Segoe UI", Font.BOLD, 19));
        collegeName.setForeground(BLUE);

        college.add(logo);
        college.add(collegeName);

        header.add(college, BorderLayout.EAST);

        // LOGIN CARD
        RoundedPanel card = new RoundedPanel(30,
                new Color(255, 255, 255, 225), new Color(180, 200, 235), true);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel loginTitle = new JLabel("Welcome Back");
        loginTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        loginTitle.setForeground(DARK_BLUE);
        loginTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(loginTitle);

        card.add(Box.createVerticalStrut(6));

        JLabel welcome = new JLabel("Sign in to continue to CampusPulse");
        welcome.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        welcome.setForeground(new Color(90, 105, 130));
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(welcome);

        card.add(Box.createVerticalStrut(28));

        // USERNAME + PASSWORD (rounded inputs with icons)
        userField = new JTextField();

        // NEW: password field with the eye icon placed inside its right edge
        final char defaultEcho = '\u2022';
        final EyeToggle[] eyeRef = new EyeToggle[1];

        passField = new JPasswordField() {
            @Override
            public void doLayout() {
                super.doLayout();
                EyeToggle eye = eyeRef[0];
                if (eye != null) {
                    Dimension d = eye.getPreferredSize();
                    eye.setBounds(getWidth() - d.width - 10,
                                  (getHeight() - d.height) / 2,
                                  d.width, d.height);
                }
            }
        };
        passField.setEchoChar(defaultEcho);

        eyeRef[0] = new EyeToggle(() ->
            passField.setEchoChar(
                eyeRef[0].isPasswordVisible() ? (char) 0 : defaultEcho)
        );
        passField.setLayout(null);
        passField.add(eyeRef[0]);

        RoundedInput userBox = new RoundedInput(userField, "\uD83D\uDC64"); // 👤
        RoundedInput passBox = new RoundedInput(passField, "\uD83D\uDD12"); // 🔒

        // NEW: keep typed text from running under the eye icon
        passField.setBorder(BorderFactory.createCompoundBorder(
                passField.getBorder(),
                new EmptyBorder(0, 0, 0, 32)));

        userBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        passBox.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(userBox);
        card.add(Box.createVerticalStrut(14));
        card.add(passBox);

        card.add(Box.createVerticalStrut(14));

        // FORGOT PASSWORD (underline on hover)
        forgotLabel = new JLabel("Forgot Password?");
        forgotLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        forgotLabel.setForeground(BLUE);
        forgotLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        forgotLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        forgotLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                new ForgotPassword().setVisible(true);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                forgotLabel.setText("<html><u>Forgot Password?</u></html>");
            }
            @Override
            public void mouseExited(MouseEvent e) {
                forgotLabel.setText("Forgot Password?");
            }
        });
        card.add(forgotLabel);

        card.add(Box.createVerticalStrut(20));

        // LOGIN BUTTON
        loginBtn = new RoundedButton("Login", BLUE, false);
        loginBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        loginBtn.setPreferredSize(new Dimension(320, 44));
        loginBtn.setMaximumSize(new Dimension(320, 44));
        loginBtn.addActionListener(this);
        card.add(loginBtn);

        card.add(Box.createVerticalStrut(16));

        // DIVIDER WITH "or"
        JPanel divider = new JPanel(new GridBagLayout());
        divider.setOpaque(false);
        divider.setMaximumSize(new Dimension(320, 20));
        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1;
        divider.add(new JSeparator(), gc);
        gc.weightx = 0;
        gc.insets = new Insets(0, 10, 0, 10);
        JLabel orLabel = new JLabel("or");
        orLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        orLabel.setForeground(new Color(120, 135, 160));
        divider.add(orLabel, gc);
        gc.weightx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        divider.add(new JSeparator(), gc);
        divider.setAlignmentX(Component.CENTER_ALIGNMENT);
        card.add(divider);

        card.add(Box.createVerticalStrut(16));

        // REGISTER BUTTON (outline style)
        regBtn = new RoundedButton("Create an Account", BLUE, true);
        regBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        regBtn.setPreferredSize(new Dimension(320, 44));
        regBtn.setMaximumSize(new Dimension(320, 44));
        regBtn.addActionListener(this);
        card.add(regBtn);

        // Center the card
        JPanel cardBox = new JPanel(new GridBagLayout());
        cardBox.setOpaque(false);
        cardBox.add(card);
        main.add(cardBox, BorderLayout.CENTER);

        // Press Enter anywhere = Login
        getRootPane().setDefaultButton(loginBtn);

        setVisible(true);
    }

    // addActionListener(this) = "Who should listen?"
    // actionPerformed() = "What should happen?"
    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource() == regBtn) {
            new Register().setVisible(true);
            return;
        }

        if (e.getSource() == loginBtn) {
            attemptLogin();
        }
    }

    private void attemptLogin() {

        final String user = userField.getText().trim();
        final String pass = new String(passField.getPassword());

        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Please enter both username and password.",
                "Missing Details",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Disable the button while checking so the UI doesn't freeze or double-submit
        loginBtn.setEnabled(false);
        loginBtn.setText("Signing in...");

        new SwingWorker<LoginResult, Void>() {

            // Runs on a background thread (DB + password hashing)
            @Override
            protected LoginResult doInBackground() throws Exception {

                // The user can type the email, the full name, or the name
                // alone.  A faculty is stored as "Dr. S. Arun", so the title
                // and the initial are removed before comparing: "arun"
                // logs in "Dr. S. Arun".
                String sql = "SELECT USER_ID, NAME, EMAIL, PASSWORD_HASH, ROLE "
                        + "FROM USERS WHERE LOWER(NAME) = LOWER(?) "
                        + "OR LOWER(REGEXP_REPLACE(NAME, "
                        + "'^Dr\\.[[:space:]]+([A-Za-z]\\.[[:space:]]+)?', '', "
                        + "1, 1, 'i')) = LOWER(?) "
                        + "OR LOWER(EMAIL) = LOWER(?)";

                try (Connection con = DBCConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, user);
                    ps.setString(2, user);
                    ps.setString(3, user);

                    try (ResultSet rs = ps.executeQuery()) {
                        LoginResult r = new LoginResult();

                        // Several people can have the same name, so the
                        // account whose password matches is the one used
                        while (rs.next()) {
                            String storedHash = rs.getString("PASSWORD_HASH");

                            if (PasswordUtil.verify(pass, storedHash)) {
                                r.role   = rs.getString("ROLE");
                                r.name   = rs.getString("NAME");
                                r.userId = rs.getInt("USER_ID");
                                r.matched = true;
                                break;
                            }
                        }
                        return r;
                    }
                }
            }

            // Runs back on the Swing thread
            @Override
            protected void done() {
                loginBtn.setEnabled(true);
                loginBtn.setText("Login");

                try {
                    handleResult(get(), user);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                        Login.this,
                        "Unable to connect to the database. Please try again.",
                        "Database Error",
                        JOptionPane.ERROR_MESSAGE
                    );
                    ex.printStackTrace();
                }
            }
        }.execute();
    }

    private void handleResult(LoginResult r, String user) {

        // Same message whether the user is missing or the password is wrong
        if (r == null || !r.matched) {
            JOptionPane.showMessageDialog(
                this,
                "Invalid username or password.",
                "Login Failed",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        JOptionPane.showMessageDialog(this, "Login successful!");
        dispose();

        if ("STUDENT".equals(r.role)) {
            new StudentDashboard(user, r.userId);
        } else if ("OFFICE_BEARER".equals(r.role)) {
            // Office Bearers use the same dashboard as students.
            // StudentDashboard checks the role and shows the Manage Club menu.
            new StudentDashboard(user, r.userId);
        } else if ("ADMIN".equals(r.role)) {
            new AdminDashboard(r.name, r.userId);
        } else {
            JOptionPane.showMessageDialog(
                null,
                "Unknown account role.",
                "Login Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(Login::new);
    }
}