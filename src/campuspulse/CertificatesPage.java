package campuspulse;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.*;
import java.util.Date;

/*
 * CertificatesPage
 * ----------------
 * VERIFICATION of the certificates uploaded by the students.
 *
 *   Student uploads a certificate  ->  status PENDING (only the student
 *   and the admin can see it)  ->  the IE Faculty opens "Review" and
 *   approves or rejects it  ->  only APPROVED certificates count as the
 *   student's achievements (dashboard, achievements count).
 *
 * Search box + status filter (Pending / Approved / Rejected / All) +
 * Search + Download All  and a table
 * (S.No, Student Name, Activity, Certificate, Issued Date, Status, Action).
 *
 * Open it with:  new CertificatesPage(name, userId);
 *
 * Certificates are read from the STUDENT_RECORD table:
 *   RECORD_ID, STUDENT_ID, ACTIVITY_ID, TITLE, ACHIEVEMENT_DATE,
 *   CERTIFICATE_PATH, VERIFICATION_STATUS, VERIFIED_BY, VERIFIED_DATE,
 *   REMARKS
 * Only the records that have a CERTIFICATE_PATH are shown.
 *
 * Only the IE Faculty can approve or reject (checked again in decide()).
 */
public class CertificatesPage extends AdminPage {

    private SearchBox searchField;
    private JComboBox<String> statusBox;

    // The columns that can be clicked (the first column is 0)
    private final int DOWNLOAD_COLUMN = 3;
    private final int ACTION_COLUMN = 6;

    // Every row in allRows looks like this:
    //   0 student name   1 activity   2 "Download" (just a text)
    //   3 issued date    4 status     5 "Review" or "Details" (just a text)
    //   6 certificate file path
    //   7 record id  <- last item
    public CertificatesPage(String username, int adminId) {
        super(username, adminId, "Certificates", "★", "Certificates");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        searchField = new SearchBox("Search by Name or Activity...");
        searchField.addActionListener(e -> loadData());   // Enter key

        statusBox = new JComboBox<String>(new String[] {
            "Pending", "Approved", "Rejected", "All"
        });
        statusBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        statusBox.setForeground(TEXT);
        statusBox.setBackground(Color.WHITE);
        statusBox.setBorder(new EmptyBorder(0, 0, 0, 0));
        statusBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        statusBox.addActionListener(e -> loadData());

        JPanel filters = new JPanel(new GridLayout(1, 2, 12, 0));
        filters.setOpaque(false);
        filters.setPreferredSize(new Dimension(560, 46));
        filters.add(createRoundBox(searchField));
        filters.add(createRoundBox(statusBox));

        JPanel filterHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterHolder.setOpaque(false);
        filterHolder.add(filters);

        JButton searchButton = createButton("Search", BLUE);
        searchButton.addActionListener(e -> loadData());

        JButton downloadAll = createButton("↓  Download All", NAVY);
        downloadAll.addActionListener(e -> downloadAllCertificates());

        JPanel toolbar = createToolbar(filterHolder, searchButton, downloadAll);

        createTable(new String[] {
            "S.No", "Student Name", "Activity", "Certificate",
            "Issued Date", "Status", "Action"
        });
        setColumnWidths(70, 210, 220, 150, 150, 130, 130);
        table.getColumnModel().getColumn(DOWNLOAD_COLUMN)
             .setCellRenderer(new DownloadRenderer());
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(ACTION_COLUMN)
             .setCellRenderer(new ReviewRenderer());

        // Click on "Download" or "Review" in a row
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());
                if (row < 0) return;

                Object[] data = getRowData(row);
                if (data == null) return;

                if (col == DOWNLOAD_COLUMN) {
                    downloadOne(data);
                } else if (col == ACTION_COLUMN) {
                    reviewCertificate(data);
                }
            }
        });

        // Hand cursor above the clickable labels
        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                boolean clickable =
                    col == DOWNLOAD_COLUMN || col == ACTION_COLUMN;
                table.setCursor(clickable
                    ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    // The light blue "Download" label inside the table
    private class DownloadRenderer implements TableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
            cell.setBackground(
                isSelected ? table.getSelectionBackground() : Color.WHITE
            );
            cell.add(new StatusLabel("↓  Download", LIGHT_BLUE, BLUE));
            return cell;
        }
    }

    // "Review" (dark blue) for a pending certificate,
    // "Details" (light blue) for one that is already decided
    private class ReviewRenderer implements TableCellRenderer {
        public Component getTableCellRendererComponent(
            JTable table, Object value, boolean isSelected,
            boolean hasFocus, int row, int column
        ) {
            String text = value == null ? "" : value.toString();
            boolean review = text.equals("Review");

            JPanel cell = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
            cell.setBackground(
                isSelected ? table.getSelectionBackground() : Color.WHITE
            );
            cell.add(new StatusLabel(text,
                review ? BLUE : LIGHT_BLUE,
                review ? Color.WHITE : BLUE));
            return cell;
        }
    }

    // ---------------------------------------------------------
    // READ
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        String search = "%" + searchField.getText().trim().toUpperCase() + "%";
        String filter = (String) statusBox.getSelectedItem();
        boolean filterByStatus = filter != null && !filter.equals("All");

        // If a record has no activity, its TITLE is shown instead
        String sql =
            "SELECT r.RECORD_ID, u.NAME AS STUDENT_NAME, " +
            "       NVL(a.NAME, r.TITLE) AS ACT_NAME, " +
            "       r.ACHIEVEMENT_DATE, r.CERTIFICATE_PATH, " +
            "       r.VERIFICATION_STATUS " +
            "FROM STUDENT_RECORD r " +
            "JOIN USERS u ON r.STUDENT_ID = u.USER_ID " +
            "LEFT JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "LEFT JOIN STUDENT_DETAILS s ON s.USER_ID = r.STUDENT_ID " +
            "WHERE r.CERTIFICATE_PATH IS NOT NULL " +
            "AND (UPPER(u.NAME) LIKE ? " +
            "     OR UPPER(NVL(a.NAME, r.TITLE)) LIKE ?) " +
            (filterByStatus ? "AND r.VERIFICATION_STATUS = ? " : "") +
            // an IE Faculty sees only the students of his / her department
            (role.hasDepartment()
                ? "AND UPPER(TRIM(s.DEPARTMENT)) = UPPER(TRIM(?)) " : "") +
            // the ones waiting for a decision come first
            "ORDER BY CASE r.VERIFICATION_STATUS " +
            "         WHEN 'PENDING' THEN 0 ELSE 1 END, " +
            "         r.ACHIEVEMENT_DATE DESC NULLS LAST, r.RECORD_ID DESC";

        allRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);
            int next = 3;
            if (filterByStatus) {
                ps.setString(next++, filter.toUpperCase());
            }
            if (role.hasDepartment()) {
                ps.setString(next++, role.department);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date issued = rs.getTimestamp("ACHIEVEMENT_DATE");
                    String status = capitalize(rs.getString("VERIFICATION_STATUS"));

                    allRows.add(new Object[] {
                        rs.getString("STUDENT_NAME"),
                        rs.getString("ACT_NAME"),
                        "Download",
                        issued == null ? "" : formatDate(issued),
                        status,
                        "Pending".equals(status) ? "Review" : "Details",
                        rs.getString("CERTIFICATE_PATH"),
                        rs.getInt("RECORD_ID")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load certificates.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        showPage(1);
    }

    // ---------------------------------------------------------
    // REVIEW  (approve / reject)
    // ---------------------------------------------------------

    // Everything the review window shows about one certificate
    private static class Detail {
        String student, registerNumber, department;
        String title, type, activity, description;
        Date date;
        String path, status, remarks, verifier;
        Date verifiedDate;
    }

    private Detail loadDetail(int recordId) {
        String sql =
            "SELECT r.RECORD_TYPE, r.TITLE, r.DESCRIPTION, " +
            "       r.ACHIEVEMENT_DATE, r.CERTIFICATE_PATH, " +
            "       r.VERIFICATION_STATUS, r.REMARKS, r.VERIFIED_DATE, " +
            "       u.NAME AS STUDENT_NAME, s.REGISTER_NUMBER, s.DEPARTMENT, " +
            "       a.NAME AS ACT_NAME, v.NAME AS VERIFIER " +
            "FROM STUDENT_RECORD r " +
            "JOIN USERS u ON r.STUDENT_ID = u.USER_ID " +
            "LEFT JOIN STUDENT_DETAILS s ON s.USER_ID = r.STUDENT_ID " +
            "LEFT JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            "LEFT JOIN USERS v ON r.VERIFIED_BY = v.USER_ID " +
            "WHERE r.RECORD_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, recordId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                Detail d = new Detail();
                d.student = rs.getString("STUDENT_NAME");
                d.registerNumber = rs.getString("REGISTER_NUMBER");
                d.department = rs.getString("DEPARTMENT");
                d.title = rs.getString("TITLE");
                d.type = rs.getString("RECORD_TYPE");
                d.activity = rs.getString("ACT_NAME");
                d.description = rs.getString("DESCRIPTION");
                d.date = rs.getTimestamp("ACHIEVEMENT_DATE");
                d.path = rs.getString("CERTIFICATE_PATH");
                d.status = rs.getString("VERIFICATION_STATUS");
                d.remarks = rs.getString("REMARKS");
                d.verifier = rs.getString("VERIFIER");
                d.verifiedDate = rs.getTimestamp("VERIFIED_DATE");
                return d;
            }

        } catch (SQLException ex) {
            showError("Unable to open the certificate.\n" + ex.getMessage());
            ex.printStackTrace();
            return null;
        }
    }

    private void reviewCertificate(Object[] data) {
        int recordId = getId(data);

        Detail d = loadDetail(recordId);
        if (d == null) {
            showInfo("This certificate no longer exists.");
            loadData();
            return;
        }

        File file = resolveFile(d.path);
        boolean fileFound = file != null && file.isFile();
        boolean pending = "PENDING".equals(d.status);
        boolean canDecide = pending && role.canVerifyCertificates();

        // ----- the window: picture on the left, details on the right -----
        JPanel panel = new JPanel(new BorderLayout(18, 0));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(createPreview(file, fileFound), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setPreferredSize(new Dimension(360, 300));

        addLine(info, "Student", d.student);
        addLine(info, "Register No.", d.registerNumber);
        addLine(info, "Department", shortDepartment(d.department));
        addLine(info, "Title", d.title);
        addLine(info, "Type", capitalize(d.type));
        addLine(info, "Activity", d.activity);
        addLine(info, "Date", d.date == null ? "" : formatDate(d.date));
        addLine(info, "Description", d.description);
        addLine(info, "Status", capitalize(d.status));

        if (!pending) {
            addLine(info, "Decided by", d.verifier);
            addLine(info, "Decided on",
                d.verifiedDate == null ? "" : formatDate(d.verifiedDate));
            addLine(info, "Remarks", d.remarks);
        }

        JButton open = createButton("Open File", BLUE);
        open.setEnabled(fileFound);
        open.addActionListener(e -> openFile(file));
        JPanel openHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        openHolder.setOpaque(false);
        openHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        openHolder.add(open);
        info.add(openHolder);

        if (canDecide && !fileFound) {
            JLabel warning = new JLabel("<html><font color='#BE2828'>The "
                + "certificate file was not found, so it cannot be "
                + "approved.</font></html>");
            warning.setAlignmentX(Component.LEFT_ALIGNMENT);
            info.add(warning);
        }
        panel.add(info, BorderLayout.CENTER);

        // ----- the buttons -----
        Object[] options;
        if (canDecide && fileFound) {
            options = new Object[] { "Approve", "Reject", "Close" };
        } else if (canDecide) {
            options = new Object[] { "Reject", "Close" };
        } else {
            options = new Object[] { "Close" };
        }

        int choice = JOptionPane.showOptionDialog(
            this, panel, "Certificate - " + d.student,
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, options, options[options.length - 1]
        );
        if (choice < 0) return;

        String picked = String.valueOf(options[choice]);

        if (picked.equals("Approve")) {
            decide(recordId, true, null);
        } else if (picked.equals("Reject")) {
            String reason = askRejectReason();
            if (reason != null) {
                decide(recordId, false, reason);
            }
        }
    }

    // The student sees this text, so it cannot stay empty
    private String askRejectReason() {
        while (true) {
            String reason = JOptionPane.showInputDialog(
                this,
                "Reason for rejecting (the student will see this):",
                "Reject Certificate", JOptionPane.QUESTION_MESSAGE
            );
            if (reason == null) return null;   // cancelled

            reason = reason.trim();
            if (reason.isEmpty()) {
                showError("Please write the reason.");
            } else if (reason.length() > 500) {
                showError("The reason can have at most 500 characters.");
            } else {
                return reason;
            }
        }
    }

    // Saves the decision.  Only a PENDING certificate can be decided.
    private void decide(int recordId, boolean approve, String remarks) {
        if (!role.canVerifyCertificates()) {
            showError("Only the IE Faculty can verify certificates.");
            return;
        }

        String sql =
            "UPDATE STUDENT_RECORD SET VERIFICATION_STATUS = ?, " +
            "VERIFIED_BY = ?, VERIFIED_DATE = SYSDATE, REMARKS = ? " +
            "WHERE RECORD_ID = ? AND VERIFICATION_STATUS = 'PENDING' " +
            // the student must belong to this IE Faculty's department
            (role.hasDepartment()
                ? "AND EXISTS (SELECT 1 FROM STUDENT_DETAILS s " +
                  "WHERE s.USER_ID = STUDENT_RECORD.STUDENT_ID " +
                  "AND UPPER(TRIM(s.DEPARTMENT)) = UPPER(TRIM(?)))" : "");

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, approve ? "APPROVED" : "REJECTED");
            ps.setInt(2, adminId);
            if (remarks == null) {
                ps.setNull(3, Types.VARCHAR);
            } else {
                ps.setString(3, remarks);
            }
            ps.setInt(4, recordId);
            if (role.hasDepartment()) {
                ps.setString(5, role.department);
            }

            if (ps.executeUpdate() == 0) {
                showInfo("This certificate was already decided, "
                    + "the student has deleted it, or the student is not "
                    + "in your department.");
            } else if (approve) {
                showInfo("Certificate approved.\n"
                    + "It is now a verified achievement of the student.");
            } else {
                showInfo("Certificate rejected.\n"
                    + "The student can see your reason.");
            }

        } catch (SQLException ex) {
            showError("Unable to save the decision.\n" + ex.getMessage());
            ex.printStackTrace();
            return;
        }

        loadData();
    }

    // The picture of the certificate (or a short text for a PDF)
    private JComponent createPreview(File file, boolean fileFound) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(238, 244, 252));
        label.setBorder(new LineBorder(LINE, 1));
        label.setPreferredSize(new Dimension(330, 300));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT);

        if (!fileFound) {
            label.setText("Certificate file not found");
            return label;
        }

        String name = file.getName().toLowerCase();
        boolean image = name.endsWith(".png") || name.endsWith(".jpg")
            || name.endsWith(".jpeg") || name.endsWith(".gif");

        if (image) {
            try {
                BufferedImage picture = ImageIO.read(file);
                if (picture != null) {
                    double scale = Math.min(310.0 / picture.getWidth(),
                                            280.0 / picture.getHeight());
                    int w = Math.max(1, (int) (picture.getWidth() * scale));
                    int h = Math.max(1, (int) (picture.getHeight() * scale));
                    label.setIcon(new ImageIcon(
                        picture.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
                    return label;
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }

        label.setText("<html><div style='text-align:center'>"
            + "This file cannot be previewed here.<br>"
            + "Use \"Open File\" to read it.</div></html>");
        return label;
    }

    private void addLine(JPanel panel, String label, String value) {
        String text = (value == null || value.trim().isEmpty())
            ? "-" : value.trim();

        JLabel line = new JLabel("<html><div style='width:330px'><b>"
            + escape(label) + ":</b> " + escape(text) + "</div></html>");
        line.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        line.setForeground(TEXT);
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        line.setBorder(new EmptyBorder(3, 0, 3, 0));
        panel.add(line);
    }

    private String escape(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;")
                    .replace(">", "&gt;");
    }

    private void openFile(File file) {
        try {
            if (!Desktop.isDesktopSupported()
                    || !Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                throw new UnsupportedOperationException(
                    "Opening files is not supported.");
            }
            Desktop.getDesktop().open(file);
        } catch (Exception ex) {
            showError("Unable to open the file.\n" + ex.getMessage());
        }
    }

    // The path in the database is either complete or relative to the
    // project folder (like "certificates/student3_...pdf")
    private File resolveFile(String path) {
        if (path == null || path.trim().isEmpty()) return null;

        File file = new File(path.trim());
        if (!file.isAbsolute()) {
            file = new File(System.getProperty("user.dir"), path.trim());
        }
        return file;
    }

    // ---------------------------------------------------------
    // DOWNLOAD
    // ---------------------------------------------------------

    // One certificate (the row that was clicked)
    private void downloadOne(Object[] data) {
        File original = resolveFile(String.valueOf(data[6]));

        if (original == null || !original.isFile()) {
            showError("The certificate file could not be found:\n"
                + data[6]);
            return;
        }

        File file = chooseSaveFile(makeFileName(
            String.valueOf(data[0]), String.valueOf(data[1]),
            getExtension(original)));
        if (file == null) return;

        try {
            Files.copy(original.toPath(), file.toPath(),
                       StandardCopyOption.REPLACE_EXISTING);
            showInfo("Certificate saved:\n" + file.getAbsolutePath());
        } catch (IOException ex) {
            showError("Unable to save the certificate.\n" + ex.getMessage());
        }
    }

    // All APPROVED certificates that are in the table now (after searching)
    private void downloadAllCertificates() {
        int approved = 0;
        for (Object[] data : allRows) {
            if ("Approved".equals(data[4])) approved++;
        }
        if (approved == 0) {
            showInfo("There are no approved certificates to download.\n"
                + "Only approved certificates can be downloaded together.");
            return;
        }

        // Ask for a folder
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a folder for the certificates");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File folder = chooser.getSelectedFile();

        int saved = 0;
        int missing = 0;
        try {
            for (Object[] data : allRows) {
                if (!"Approved".equals(data[4])) continue;

                File original = resolveFile(String.valueOf(data[6]));
                if (original == null || !original.isFile()) {
                    missing++;
                    continue;
                }

                // the record number keeps two files of one student apart
                File target = new File(folder,
                    getId(data) + "_" + makeFileName(
                        String.valueOf(data[0]), String.valueOf(data[1]),
                        getExtension(original)));
                Files.copy(original.toPath(), target.toPath(),
                           StandardCopyOption.REPLACE_EXISTING);
                saved++;
            }

            String message = saved + " certificates saved in:\n"
                + folder.getAbsolutePath();
            if (missing > 0) {
                message += "\n\n" + missing + " could not be saved because "
                    + "the file was not found.";
            }
            showInfo(message);

        } catch (IOException ex) {
            showError("Unable to save the certificates.\n" + ex.getMessage());
        }
    }

    // ".pdf" / ".png" ... (whatever the real file is)
    private String getExtension(File original) {
        String name = original.getName();
        int dot = name.lastIndexOf('.');
        return dot == -1 ? "" : name.substring(dot);
    }

    // Ravi Kumar + Tech Fest + .pdf  ->  Ravi_Kumar_Tech_Fest.pdf
    private String makeFileName(String student, String activity, String extension) {
        String name = student + "_" + activity;
        return name.replaceAll("[^A-Za-z0-9]+", "_") + extension;
    }
}
