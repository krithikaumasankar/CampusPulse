package campuspulse;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

public class AchievementsCertificates extends JFrame {

    private String username;
    private int studentId;

    // The area that holds all certificate cards
    private JPanel cardsWrapper;
    private JButton uploadButton;

    // All achievements of this student (read from the database)
    private List<RecordItem> records = new ArrayList<>();

    // Footer text. This is plain text, change it whenever you like.
    private final String WEATHER_TEXT = "☁  32°C   Mostly cloudy";

    // Colours (same as the other pages)
    private final Color navy = new Color(18, 48, 90);
    private final Color textGray = new Color(100, 115, 135);
    private final Color lightBlue = new Color(225, 238, 252);
    private final Color pageBackground = new Color(244, 248, 253);
    private final Color buttonBlue = new Color(8, 102, 178);
    private final Color deleteRed = new Color(190, 35, 35);
    private final Color lineColor = new Color(215, 228, 245);

    public AchievementsCertificates(String username, int studentId) {
        this.username = username;
        this.studentId = studentId;

        initializePage();
        loadRecords();

        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setVisible(true);
    }

    // =========================================================
    // PAGE LAYOUT
    // =========================================================
    private void initializePage() {
        setTitle("CampusPulse - Achievements & Certificates");
        setIconImage(GradCapLogo.toImage(64, false));   // graduation cap as window icon
        setSize(1400, 850);
        setMinimumSize(new Dimension(1100, 700));
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Shared left menu (same on every page)
        add(new CampusSidebar(this, username, studentId, "Achievements & Certificates"),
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

        content.add(
            createHero("Achievements & Certificates",
                "Your achievements, certificates",
                "and accomplishments"),
            BorderLayout.NORTH
        );

        // ---------- Scrollable area with the certificate cards ----------
        cardsWrapper = new JPanel(new BorderLayout());
        cardsWrapper.setBackground(pageBackground);
        cardsWrapper.setBorder(new EmptyBorder(12, 12, 12, 12));

        JScrollPane scrollPane = new JScrollPane(cardsWrapper);
        scrollPane.setBorder(new LineBorder(lineColor, 1, true));
        scrollPane.setHorizontalScrollBarPolicy(
            ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        scrollPane.getViewport().setBackground(pageBackground);
        content.add(scrollPane, BorderLayout.CENTER);
    }

    // =========================================================
    // READ ACHIEVEMENTS FROM ORACLE
    // =========================================================
    private void loadRecords() {
        records.clear();

        if (studentId <= 0) {
            showMessage("Student ID is missing. Please open this page "
                + "from your logged-in student dashboard.");
            return;
        }

        String sql = "SELECT rec.RECORD_ID, rec.RECORD_TYPE, rec.TITLE, "
            + "rec.DESCRIPTION, rec.ACHIEVEMENT_DATE, rec.CERTIFICATE_PATH, "
            + "rec.VERIFICATION_STATUS, rec.REMARKS, "
            + "a.NAME AS ACTIVITY_NAME "
            + "FROM STUDENT_RECORD rec "
            + "LEFT JOIN ACTIVITY a ON rec.ACTIVITY_ID = a.ACTIVITY_ID "
            + "WHERE rec.STUDENT_ID = ? "
            + "ORDER BY rec.ACHIEVEMENT_DATE DESC NULLS LAST, rec.RECORD_ID DESC";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    RecordItem item = new RecordItem();
                    item.id = rs.getInt("RECORD_ID");
                    item.type = rs.getString("RECORD_TYPE");
                    item.title = rs.getString("TITLE");
                    item.description = rs.getString("DESCRIPTION");
                    item.date = rs.getDate("ACHIEVEMENT_DATE");
                    item.certificatePath = rs.getString("CERTIFICATE_PATH");
                    item.status = rs.getString("VERIFICATION_STATUS");
                    item.remarks = rs.getString("REMARKS");
                    item.activityName = rs.getString("ACTIVITY_NAME");
                    records.add(item);
                }
            }

            displayRecords();

        } catch (SQLException ex) {
            ex.printStackTrace();
            showMessage("Could not load your achievements. Please check your "
                + "database connection and STUDENT_RECORD table.");
        }
    }

    // Draws one card for every achievement (2 cards in each row)
    private void displayRecords() {
        cardsWrapper.removeAll();

        if (records.isEmpty()) {
            showMessage("You have no certificates yet. Click "
                + "\"Upload Certificate\" to add your first one. "
                + "The admin verifies every upload.");
            return;
        }

        JPanel grid = new JPanel(new GridLayout(0, 2, 18, 18));
        grid.setBackground(pageBackground);

        for (RecordItem item : records) {
            grid.add(createRecordCard(item));
        }

        cardsWrapper.add(grid, BorderLayout.NORTH);
        cardsWrapper.revalidate();
        cardsWrapper.repaint();
    }

    // A message instead of cards (empty list or error)
    private void showMessage(String message) {
        cardsWrapper.removeAll();

        JLabel label = new JLabel(message);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        label.setForeground(textGray);
        label.setBorder(new EmptyBorder(25, 10, 0, 0));
        cardsWrapper.add(label, BorderLayout.NORTH);

        cardsWrapper.revalidate();
        cardsWrapper.repaint();
    }

    // =========================================================
    // ONE CERTIFICATE CARD
    // =========================================================
    private JPanel createRecordCard(RecordItem item) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
            new LineBorder(new Color(205, 218, 235), 1, true),
            new EmptyBorder(14, 16, 14, 16)));
        card.setPreferredSize(new Dimension(300, 395));

        // Picture of the certificate
        card.add(createThumbnail(item), BorderLayout.NORTH);

        // Title, subtitle and date in the middle
        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel("<html><table width='260'><tr>"
            + "<td align='center'>"
            + escapeHtml(item.title == null ? "Untitled" : item.title)
            + "</td></tr></table></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(navy);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String subtitle = formatType(item.type);
        if (item.activityName != null && !item.activityName.trim().isEmpty()) {
            subtitle = subtitle + "  |  " + item.activityName;
        }
        JLabel subtitleLabel = new JLabel("<html><table width='260'><tr>"
            + "<td align='center'>" + escapeHtml(subtitle)
            + "</td></tr></table></html>", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitleLabel.setForeground(textGray);
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel dateLabel = new JLabel("📅  " + formatDate(item.date),
            SwingConstants.CENTER);
        dateLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        dateLabel.setForeground(navy);
        dateLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        info.add(Box.createVerticalGlue());
        info.add(titleLabel);
        info.add(Box.createVerticalStrut(5));
        info.add(subtitleLabel);
        info.add(Box.createVerticalStrut(8));
        info.add(dateLabel);
        info.add(Box.createVerticalStrut(8));
        info.add(createStatusLabel(item));
        info.add(Box.createVerticalGlue());
        card.add(info, BorderLayout.CENTER);

        // View, Download and Delete buttons
        JPanel buttons = new JPanel(new GridLayout(1, 3, 8, 0));
        buttons.setBackground(Color.WHITE);

        JButton viewButton = createOutlineButton("👁  View", buttonBlue);
        viewButton.addActionListener(e -> viewCertificate(item));

        JButton downloadButton = createOutlineButton("⬇  Download", buttonBlue);
        downloadButton.addActionListener(e -> downloadCertificate(item));

        JButton deleteButton = createOutlineButton("\uD83D\uDDD1  Delete", deleteRed);
        deleteButton.addActionListener(e -> deleteCertificate(item));

        buttons.add(viewButton);
        buttons.add(downloadButton);
        buttons.add(deleteButton);
        card.add(buttons, BorderLayout.SOUTH);

        return card;
    }

    // "Verified" / "Waiting for verification" / "Rejected" (+ the reason).
    // Only a verified certificate counts as an achievement.
    private JLabel createStatusLabel(RecordItem item) {
        String status = item.status == null ? "PENDING" : item.status;

        String text;
        Color color;
        if (status.equals("APPROVED")) {
            text = "✔  Verified by admin";
            color = new Color(20, 130, 70);
        } else if (status.equals("REJECTED")) {
            text = "✖  Rejected";
            color = new Color(190, 40, 40);
            if (item.remarks != null && !item.remarks.trim().isEmpty()) {
                text += " - " + item.remarks.trim();
            }
        } else {
            text = "⏳  Waiting for admin verification";
            color = new Color(200, 105, 10);
        }

        JLabel label = new JLabel("<html><table width='260'><tr>"
            + "<td align='center'>" + escapeHtml(text)
            + "</td></tr></table></html>", SwingConstants.CENTER);
        label.setFont(new Font("Segoe UI Emoji", Font.BOLD, 12));
        label.setForeground(color);
        label.setAlignmentX(Component.CENTER_ALIGNMENT);
        return label;
    }

    // Shows the certificate picture, or a simple picture if it is a PDF
    private JLabel createThumbnail(RecordItem item) {
        JLabel label = new JLabel();
        label.setHorizontalAlignment(SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(238, 244, 252));
        label.setPreferredSize(new Dimension(100, 175));
        label.setBorder(new LineBorder(lineColor, 1));

        File file = resolveFile(item.certificatePath);

        // 1) The file is an image: show a small copy of it
        if (file != null && file.exists() && isImageFile(file.getName())) {
            try {
                BufferedImage image = ImageIO.read(file);
                if (image != null) {
                    double scale = Math.min(440.0 / image.getWidth(),
                        160.0 / image.getHeight());
                    int w = Math.max(1, (int) (image.getWidth() * scale));
                    int h = Math.max(1, (int) (image.getHeight() * scale));
                    label.setIcon(new ImageIcon(
                        image.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
                    return label;
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        // 2) No picture available: show a symbol with a short text
        String symbol = "🏅";
        String text = "No certificate file attached";

        if (file != null && !file.exists()) {
            symbol = "⚠";
            text = "Certificate file not found";
        } else if (file != null && file.getName().toLowerCase().endsWith(".pdf")) {
            symbol = "📄";
            text = "PDF certificate";
        }

        label.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 13));
        label.setForeground(textGray);
        label.setText("<html><div style='text-align:center'>"
            + "<span style='font-size:40px'>" + symbol + "</span><br>"
            + text + "</div></html>");
        return label;
    }

    // =========================================================
    // VIEW, DOWNLOAD AND DELETE
    // =========================================================
    private void viewCertificate(RecordItem item) {
        File file = resolveFile(item.certificatePath);

        // No file attached: show the saved details instead
        if (file == null) {
            showDetails(item);
            return;
        }

        if (!file.exists()) {
            JOptionPane.showMessageDialog(this,
                "The certificate file could not be found:\n" + file.getAbsolutePath(),
                "File Not Found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            if (!Desktop.isDesktopSupported()
                || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new UnsupportedOperationException("Opening files is not supported.");
            }
            Desktop.getDesktop().open(file);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                "Unable to open the certificate.\n" + ex.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void downloadCertificate(RecordItem item) {
        File source = resolveFile(item.certificatePath);

        if (source == null || !source.exists()) {
            JOptionPane.showMessageDialog(this,
                "There is no certificate file to download for this record.",
                "No File", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Suggest the original file name (without our student prefix)
        String suggestedName = source.getName().replaceFirst("^student\\d+_\\d+_", "");

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save certificate as");
        chooser.setSelectedFile(new File(suggestedName));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;

        File target = chooser.getSelectedFile();

        if (target.exists()) {
            int answer = JOptionPane.showConfirmDialog(this,
                "A file with this name already exists. Replace it?",
                "Replace File", JOptionPane.YES_NO_OPTION);
            if (answer != JOptionPane.YES_OPTION) return;
        }

        try {
            Files.copy(source.toPath(), target.toPath(),
                StandardCopyOption.REPLACE_EXISTING);
            JOptionPane.showMessageDialog(this,
                "Certificate saved to:\n" + target.getAbsolutePath(),
                "Download Complete", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "The certificate could not be saved.\n" + ex.getMessage(),
                "Download Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Deletes one record (and its uploaded file) after the student confirms
    private void deleteCertificate(RecordItem item) {
        String shownTitle = (item.title == null || item.title.trim().isEmpty())
            ? "this record" : "\"" + item.title + "\"";

        int answer = JOptionPane.showConfirmDialog(this,
            "Do you want to delete " + shownTitle + "?\n"
            + "The record and its uploaded certificate file will be removed.\n"
            + "This cannot be undone.",
            "Delete Certificate",
            JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (answer != JOptionPane.YES_OPTION) return;

        // The student ID in the query makes sure students can only delete their own records
        String sql = "DELETE FROM STUDENT_RECORD WHERE RECORD_ID = ? AND STUDENT_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, item.id);
            ps.setInt(2, studentId);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                JOptionPane.showMessageDialog(this,
                    "This record was not found. It may already be deleted.",
                    "Not Found", JOptionPane.WARNING_MESSAGE);
                loadRecords();
                return;
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "The record could not be deleted.\n"
                + "Please check your database connection and try again.",
                "Delete Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // The database row is gone, now remove the uploaded file as well
        deleteCertificateFile(item.certificatePath);

        JOptionPane.showMessageDialog(this,
            "The certificate has been deleted.",
            "Deleted", JOptionPane.INFORMATION_MESSAGE);

        loadRecords();   // refresh the cards
    }

    // Removes the copied file, but only if it is inside the "certificates"
    // folder and was uploaded by this student (so no other file is ever touched)
    private void deleteCertificateFile(String path) {
        File file = resolveFile(path);
        if (file == null || !file.exists()) return;

        try {
            File certificatesFolder =
                new File(System.getProperty("user.dir"), "certificates").getCanonicalFile();
            File parentFolder = file.getCanonicalFile().getParentFile();

            boolean insideFolder = certificatesFolder.equals(parentFolder);
            boolean uploadedByStudent = file.getName().startsWith("student" + studentId + "_");

            if (insideFolder && uploadedByStudent) {
                file.delete();
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    // Small window with the details of one record
    private void showDetails(RecordItem item) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(new EmptyBorder(15, 18, 15, 18));
        panel.setBackground(new Color(240, 247, 255));

        JLabel heading = new JLabel("Achievement Details");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(navy);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(heading);
        panel.add(Box.createVerticalStrut(12));

        addDetail(panel, "Title", item.title);
        addDetail(panel, "Type", formatType(item.type));
        addDetail(panel, "Related activity", item.activityName);
        addDetail(panel, "Date", formatDate(item.date));
        addDetail(panel, "Description", item.description);
        addDetail(panel, "Certificate file", "No certificate file attached");

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.setPreferredSize(new Dimension(480, 330));
        scrollPane.setBorder(new LineBorder(new Color(190, 207, 229), 1));

        JOptionPane.showMessageDialog(this, scrollPane,
            "CampusPulse - Achievement Details", JOptionPane.PLAIN_MESSAGE);
    }

    private void addDetail(JPanel panel, String label, String value) {
        JLabel detailLabel = new JLabel("<html><table width='400'><tr><td><b>"
            + escapeHtml(label) + ":</b> "
            + escapeHtml(value == null || value.trim().isEmpty()
            ? "Not provided" : value) + "</td></tr></table></html>");
        detailLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        detailLabel.setForeground(navy);
        detailLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        detailLabel.setBorder(new EmptyBorder(6, 0, 6, 0));
        panel.add(detailLabel);
    }

    // =========================================================
    // UPLOAD A NEW CERTIFICATE
    // =========================================================
    private void showUploadDialog() {
        if (studentId <= 0) {
            showWarning("The student's USER_ID was not supplied.\n"
                + "Please open this page from the student dashboard.");
            return;
        }

        // ---------- The form fields ----------
        JTextField titleField = new JTextField(24);

        JComboBox<String> typeCombo = new JComboBox<>(new String[]{
            "Certificate", "Achievement", "Participation", "Winner"
        });

        // Activities this student registered for (optional link)
        List<ActivityChoice> choices = loadActivityChoices();
        JComboBox<ActivityChoice> activityCombo = new JComboBox<>(
            choices.toArray(new ActivityChoice[0]));

        JTextField dateField = new JTextField(
            new SimpleDateFormat("dd-MM-yyyy").format(new java.util.Date()));

        JTextArea descriptionArea = new JTextArea(3, 24);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane descriptionScroll = new JScrollPane(descriptionArea);

        JTextField fileField = new JTextField(16);
        fileField.setEditable(false);
        JButton browseButton = new JButton("Browse...");

        // The chosen file is kept here
        final File[] selectedFile = new File[1];

        browseButton.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Choose your certificate");
            chooser.setFileFilter(new FileNameExtensionFilter(
                "Certificate files (PDF, PNG, JPG)", "pdf", "png", "jpg", "jpeg"));

            if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                selectedFile[0] = chooser.getSelectedFile();
                fileField.setText(selectedFile[0].getName());
            }
        });

        JPanel fileRow = new JPanel(new BorderLayout(8, 0));
        fileRow.add(fileField, BorderLayout.CENTER);
        fileRow.add(browseButton, BorderLayout.EAST);

        // ---------- Put the fields into a form ----------
        JPanel form = new JPanel(new GridBagLayout());
        addFormRow(form, 0, "Title *", titleField);
        addFormRow(form, 1, "Type", typeCombo);
        addFormRow(form, 2, "Related activity", activityCombo);
        addFormRow(form, 3, "Date * (dd-MM-yyyy)", dateField);
        addFormRow(form, 4, "Description", descriptionScroll);
        addFormRow(form, 5, "Certificate file", fileRow);

        // ---------- Show it again until everything is correct ----------
        while (true) {
            int choice = JOptionPane.showConfirmDialog(this, form,
                "Upload Certificate", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

            if (choice != JOptionPane.OK_OPTION) return;

            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();

            if (title.isEmpty()) {
                showWarning("Please enter a title.");
                continue;
            }
            if (title.length() > 150) {
                showWarning("The title can have at most 150 characters.");
                continue;
            }
            if (description.length() > 1000) {
                showWarning("The description can have at most 1000 characters.");
                continue;
            }

            // Date must be written like 25-10-2026 and cannot be in the future
            java.util.Date parsedDate;
            try {
                SimpleDateFormat format = new SimpleDateFormat("dd-MM-yyyy");
                format.setLenient(false);
                parsedDate = format.parse(dateField.getText().trim());
            } catch (ParseException ex) {
                showWarning("Please enter the date like 25-10-2026.");
                continue;
            }
            if (parsedDate.after(new java.util.Date())) {
                showWarning("The date cannot be in the future.");
                continue;
            }

            // File must be a PDF or an image of at most 10 MB
            File file = selectedFile[0];
            if (file == null) {
                showWarning("Please choose the certificate file.\n"
                    + "The admin needs it to verify your certificate.");
                continue;
            }
            {
                String name = file.getName().toLowerCase();
                if (!(name.endsWith(".pdf") || isImageFile(name))) {
                    showWarning("Please choose a PDF, PNG or JPG file.");
                    continue;
                }
                if (file.length() > 10L * 1024 * 1024) {
                    showWarning("The file is too large. Please choose a file under 10 MB.");
                    continue;
                }
            }

            ActivityChoice activity = (ActivityChoice) activityCombo.getSelectedItem();
            Integer activityId = (activity == null || activity.id <= 0)
                ? null : Integer.valueOf(activity.id);

            String type = ((String) typeCombo.getSelectedItem()).toUpperCase();

            boolean saved = saveRecord(title, type, activityId, description,
                new java.sql.Date(parsedDate.getTime()), file);

            if (saved) return;
        }
    }

    // Copies the file into the "certificates" folder and saves a row
    private boolean saveRecord(String title, String type, Integer activityId,
                               String description, java.sql.Date date, File file) {
        File copiedFile = null;
        String savedPath = null;

        try {
            // 1) Keep a copy of the certificate inside the project folder
            if (file != null) {
                File folder = new File(System.getProperty("user.dir"), "certificates");
                if (!folder.exists() && !folder.mkdirs()) {
                    throw new IOException("Could not create the certificates folder.");
                }

                String cleanName = file.getName().replaceAll("[^A-Za-z0-9._-]", "_");
                String newName = "student" + studentId + "_"
                    + System.currentTimeMillis() + "_" + cleanName;

                copiedFile = new File(folder, newName);
                Files.copy(file.toPath(), copiedFile.toPath(),
                    StandardCopyOption.REPLACE_EXISTING);
                savedPath = "certificates/" + newName;
            }

            // 2) Save the record in the database
            String sql = "INSERT INTO STUDENT_RECORD (STUDENT_ID, ACTIVITY_ID, "
                + "RECORD_TYPE, TITLE, DESCRIPTION, ACHIEVEMENT_DATE, "
                + "CERTIFICATE_PATH, VERIFICATION_STATUS) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, 'PENDING')";

            try (Connection con = DBCConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setInt(1, studentId);
                if (activityId == null) {
                    ps.setNull(2, Types.NUMERIC);
                } else {
                    ps.setInt(2, activityId);
                }
                ps.setString(3, type);
                ps.setString(4, title);
                ps.setString(5, description.isEmpty() ? null : description);
                ps.setDate(6, date);
                ps.setString(7, savedPath);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(this,
                "Your certificate has been uploaded and sent to the admin "
                + "for verification.\nIt will show as verified (and count "
                + "as an achievement) after the admin approves it.",
                "Sent for Verification", JOptionPane.INFORMATION_MESSAGE);

            loadRecords();
            return true;

        } catch (IOException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this,
                "The certificate file could not be copied.\n" + ex.getMessage(),
                "File Error", JOptionPane.ERROR_MESSAGE);
            return false;

        } catch (SQLException ex) {
            ex.printStackTrace();
            // The database failed, so remove the copy we just made
            if (copiedFile != null) {
                copiedFile.delete();
            }
            JOptionPane.showMessageDialog(this,
                "The certificate could not be saved.\n"
                + "Please check your database connection and STUDENT_RECORD table.",
                "Database Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // The activities this student has registered for
    private List<ActivityChoice> loadActivityChoices() {
        List<ActivityChoice> choices = new ArrayList<>();
        choices.add(new ActivityChoice(-1, "None (not linked to an activity)"));

        String sql = "SELECT a.ACTIVITY_ID, a.NAME "
            + "FROM REGISTRATION r JOIN ACTIVITY a "
            + "ON r.ACTIVITY_ID = a.ACTIVITY_ID "
            + "WHERE r.STUDENT_ID = ? AND r.REGISTRATION_STATUS <> 'CANCELLED' "
            + "ORDER BY a.NAME";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    choices.add(new ActivityChoice(
                        rs.getInt("ACTIVITY_ID"), rs.getString("NAME")));
                }
            }

        } catch (SQLException ex) {
            ex.printStackTrace();   // the list will just contain "None"
        }
        return choices;
    }

    // One line of the upload form: label on the left, field on the right
    private void addFormRow(JPanel panel, int row, String label, JComponent field) {
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridy = row;
        gc.anchor = GridBagConstraints.NORTHWEST;
        gc.insets = new Insets(6, 4, 6, 12);

        JLabel labelComponent = new JLabel(label);
        labelComponent.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelComponent.setForeground(navy);
        panel.add(labelComponent, gc);

        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(6, 0, 6, 4);
        panel.add(field, gc);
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

        JLabel welcomeSub = new JLabel("Track your achievements");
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

    // Banner with the college photo, a white title box, the college name
    // and the Upload Certificate button.
    // CoverImagePanel draws the photo exactly like the Dashboard banner.
    private JPanel createHero(String title, String line1, String line2) {
        CoverImagePanel hero = new CoverImagePanel(
            "/images/convention_center.png", "MEPCO SCHLENK ENGINEERING COLLEGE"
        );
        hero.setLayout(new BorderLayout());
        hero.setPreferredSize(new Dimension(0, 210));
        hero.setMinimumSize(new Dimension(0, 210));
        hero.setMaximumSize(new Dimension(Integer.MAX_VALUE, 210));

        // White title box (trophy + title)
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Color.WHITE);
        box.setBorder(new CompoundBorder(
            new MatteBorder(0, 6, 0, 0, buttonBlue),
            new EmptyBorder(18, 22, 18, 28)
        ));

        JLabel trophy = new JLabel("🏆");
        trophy.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        titleLabel.setForeground(navy);

        JPanel titleRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        titleRow.setOpaque(false);
        titleRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        titleRow.add(trophy);
        titleRow.add(titleLabel);

        JLabel text1 = new JLabel(line1);
        text1.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text1.setForeground(navy);

        JLabel text2 = new JLabel(line2);
        text2.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        text2.setForeground(navy);

        box.add(titleRow);
        box.add(Box.createVerticalStrut(8));
        box.add(text1);
        box.add(text2);

        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);
        left.setBorder(new EmptyBorder(30, 24, 30, 0));
        left.add(box, BorderLayout.WEST);
        hero.add(left, BorderLayout.WEST);

        // College name at the top right, Upload button below it
        uploadButton = new JButton("+  Upload Certificate");
        uploadButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        uploadButton.setForeground(Color.WHITE);
        uploadButton.setBackground(buttonBlue);
        uploadButton.setOpaque(true);
        uploadButton.setContentAreaFilled(true);
        uploadButton.setBorderPainted(false);
        uploadButton.setFocusPainted(false);
        uploadButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        uploadButton.setBorder(new EmptyBorder(11, 20, 11, 20));
        uploadButton.setAlignmentX(Component.RIGHT_ALIGNMENT);
        uploadButton.setMaximumSize(uploadButton.getPreferredSize());
        uploadButton.addActionListener(e -> showUploadDialog());

        JPanel collegeBox = createCollegeBox();
        collegeBox.setAlignmentX(Component.RIGHT_ALIGNMENT);
        collegeBox.setMaximumSize(collegeBox.getPreferredSize());

        JPanel right = new JPanel();
        right.setLayout(new BoxLayout(right, BoxLayout.Y_AXIS));
        right.setOpaque(false);
        right.setBorder(new EmptyBorder(15, 0, 18, 20));
        right.add(collegeBox);
        right.add(Box.createVerticalGlue());
        right.add(uploadButton);
        hero.add(right, BorderLayout.EAST);

        return hero;
    }

    // Small see-through white box with the college logo and name.
    // Optional: save your logo as /images/college_logo.png
    private JPanel createCollegeBox() {
        JPanel box = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(new Color(255, 255, 255, 215));
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                super.paintComponent(g);
            }
        };
        box.setOpaque(false);

        JLabel text = new JLabel("<html><b>MEPCO SCHLENK</b><br>"
            + "<span style='font-size:9px'>ENGINEERING COLLEGE</span></html>");
        text.setFont(new Font("Segoe UI", Font.BOLD, 13));
        text.setForeground(buttonBlue);

        URL logoURL = getClass().getResource("/images/college_logo.png");
        if (logoURL != null) {
            Image logo = new ImageIcon(logoURL).getImage()
                .getScaledInstance(40, 40, Image.SCALE_SMOOTH);
            text.setIcon(new ImageIcon(logo));
            text.setIconTextGap(8);
        }

        box.add(text);
        return box;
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
    // Outline button in any colour (blue for View/Download, red for Delete)
    private JButton createOutlineButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI Emoji", Font.BOLD, 13));
        button.setForeground(color);
        button.setBackground(Color.WHITE);
        button.setOpaque(true);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new CompoundBorder(
            new LineBorder(color, 1, true),
            new EmptyBorder(9, 10, 9, 10)
        ));
        return button;
    }

    // Turns the path stored in the database into a File.
    // Returns null when the record has no file.
    private File resolveFile(String path) {
        if (path == null || path.trim().isEmpty()) return null;

        File file = new File(path.trim());
        if (!file.isAbsolute()) {
            file = new File(System.getProperty("user.dir"), path.trim());
        }
        return file;
    }

    private boolean isImageFile(String fileName) {
        String name = fileName.toLowerCase();
        return name.endsWith(".png") || name.endsWith(".jpg")
            || name.endsWith(".jpeg") || name.endsWith(".gif");
    }

    // "CERTIFICATE" becomes "Certificate"
    private String formatType(String type) {
        if (type == null || type.trim().isEmpty()) return "Achievement";
        String value = type.trim().replace('_', ' ').toLowerCase();
        return Character.toUpperCase(value.charAt(0)) + value.substring(1);
    }

    private String formatDate(java.sql.Date date) {
        if (date == null) return "Date not given";
        return new SimpleDateFormat("dd MMM yyyy").format(date);
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message,
            "Please check", JOptionPane.WARNING_MESSAGE);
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

    // Stores the data of one achievement / certificate
    private static class RecordItem {
        int id;
        String type;
        String title;
        String description;
        java.sql.Date date;
        String certificatePath;
        String status;      // PENDING, APPROVED or REJECTED (set by the admin)
        String remarks;     // the reason, when the admin rejected it
        String activityName;
    }

    // One entry of the "Related activity" drop-down
    private static class ActivityChoice {
        int id;
        String name;

        ActivityChoice(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new AchievementsCertificates("Test Student", 1);
        });
    }
}
