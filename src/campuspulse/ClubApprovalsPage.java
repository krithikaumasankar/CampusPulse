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
import java.sql.*;
import java.util.Date;

/*
 * ClubApprovalsPage
 * -----------------
 * The page of the HOD and of the Faculty In-charge of a club.
 *
 * An Office Bearer sends an activity or a notice of the club.  It is
 * posted for the students only after BOTH
 *     - the Faculty In-charge of that club, and
 *     - the HOD
 * have approved it.  If one of them rejects it, it is rejected.
 *
 *   Faculty In-charge  : sees only the requests of his / her own club
 *   HOD                : sees the requests of all clubs
 *
 * Filter  +  Search  and a table
 * (S.No, Club, Type, Title, Requested By, In-charge, HOD, Action).
 * "Review" opens the picture and the details with Approve / Reject.
 *
 * Open it with:  new ClubApprovalsPage(name, userId);
 *
 * Tables and columns used:
 *   CLUB_APPROVAL  -> REQUEST_ID, REQUEST_TYPE, REF_ID, CLUB_NAME, TITLE,
 *                     REQUESTED_BY, INCHARGE_STATUS, HOD_STATUS,
 *                     FINAL_STATUS ...
 *   ACTIVITY       -> NAME, CATEGORY, START_DATE, VENUE, ATTACHMENT_PATH
 *   CLUB_NOTICE    -> TITLE, FILE_PATH, POSTED_DATE
 */
public class ClubApprovalsPage extends AdminPage {

    private SearchBox searchField;
    private JComboBox<String> filterBox;

    private static final String F_WAITING = "Waiting for my decision";
    private static final String F_APPROVED = "Approved";
    private static final String F_REJECTED = "Rejected";
    private static final String F_ALL = "All requests";

    private final int ACTION_COLUMN = 7;

    // Every row in allRows looks like this:
    //   0 club   1 type (Activity / Notice)   2 title   3 requested by
    //   4 in-charge status   5 HOD status   6 "Review" or "Details"
    //   7 request id  <- last item
    public ClubApprovalsPage(String username, int adminId) {
        super(username, adminId, "Club Approvals", "\u2714", "Club Approvals");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        searchField = new SearchBox("Search by Club or Title...");
        searchField.addActionListener(e -> loadData());   // Enter key

        filterBox = new JComboBox<String>(new String[] {
            F_WAITING, F_APPROVED, F_REJECTED, F_ALL
        });
        filterBox.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        filterBox.setForeground(TEXT);
        filterBox.setBackground(Color.WHITE);
        filterBox.setBorder(new EmptyBorder(0, 0, 0, 0));
        filterBox.setCursor(new Cursor(Cursor.HAND_CURSOR));
        filterBox.addActionListener(e -> loadData());

        JPanel filters = new JPanel(new GridLayout(1, 2, 12, 0));
        filters.setOpaque(false);
        filters.setPreferredSize(new Dimension(620, 46));
        filters.add(createRoundBox(searchField));
        filters.add(createRoundBox(filterBox));

        JPanel filterHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterHolder.setOpaque(false);
        filterHolder.add(filters);

        JButton searchButton = createButton("Search", BLUE);
        searchButton.addActionListener(e -> loadData());

        JPanel toolbar = createToolbar(filterHolder, searchButton);

        createTable(new String[] {
            "S.No", "Club", "Type", "Title", "Requested By",
            "In-charge", "HOD", "Action"
        });
        setColumnWidths(70, 200, 100, 240, 170, 120, 120, 120);
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(6)
             .setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(ACTION_COLUMN)
             .setCellRenderer(new ReviewRenderer());

        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.rowAtPoint(e.getPoint());
                int col = table.columnAtPoint(e.getPoint());

                if (row >= 0 && col == ACTION_COLUMN) {
                    Object[] data = getRowData(row);
                    if (data != null) reviewRequest(getId(data));
                }
            }
        });

        table.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseMoved(MouseEvent e) {
                int col = table.columnAtPoint(e.getPoint());
                table.setCursor(col == ACTION_COLUMN
                    ? new Cursor(Cursor.HAND_CURSOR) : Cursor.getDefaultCursor());
            }
        });

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    // "Review" (dark blue) when it waits for me, otherwise "Details"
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

    // Which half of CLUB_APPROVAL belongs to the person who is logged in
    private String myColumn() {
        return role.isIncharge() ? "INCHARGE_STATUS" : "HOD_STATUS";
    }

    // ---------------------------------------------------------
    // READ
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        if (!role.canApproveClubRequests()) {
            showError("Only the HOD and the Faculty In-charge can open "
                + "this page.");
            return;
        }

        String search = "%" + searchField.getText().trim().toUpperCase() + "%";
        String filter = (String) filterBox.getSelectedItem();

        StringBuilder sql = new StringBuilder(
            "SELECT c.REQUEST_ID, c.CLUB_NAME, c.REQUEST_TYPE, c.TITLE, " +
            "       u.NAME AS REQUESTER, c.INCHARGE_STATUS, c.HOD_STATUS, " +
            "       c.FINAL_STATUS " +
            "FROM CLUB_APPROVAL c " +
            "LEFT JOIN USERS u ON c.REQUESTED_BY = u.USER_ID " +
            "WHERE (UPPER(c.CLUB_NAME) LIKE ? OR UPPER(c.TITLE) LIKE ?) ");

        // A Faculty In-charge sees only his / her own club
        if (role.isIncharge()) {
            sql.append("AND UPPER(TRIM(c.CLUB_NAME)) = UPPER(TRIM(?)) ");
        }

        if (F_WAITING.equals(filter)) {
            sql.append("AND c.FINAL_STATUS = 'PENDING' AND c.")
               .append(myColumn()).append(" = 'PENDING' ");
        } else if (F_APPROVED.equals(filter)) {
            sql.append("AND c.FINAL_STATUS = 'APPROVED' ");
        } else if (F_REJECTED.equals(filter)) {
            sql.append("AND c.FINAL_STATUS = 'REJECTED' ");
        }

        sql.append("ORDER BY c.REQUESTED_DATE DESC, c.REQUEST_ID DESC");

        allRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            ps.setString(1, search);
            ps.setString(2, search);
            if (role.isIncharge()) {
                ps.setString(3, role.clubName);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String mine = role.isIncharge()
                        ? rs.getString("INCHARGE_STATUS")
                        : rs.getString("HOD_STATUS");
                    boolean waiting = "PENDING".equals(mine)
                        && "PENDING".equals(rs.getString("FINAL_STATUS"));

                    allRows.add(new Object[] {
                        rs.getString("CLUB_NAME"),
                        capitalize(rs.getString("REQUEST_TYPE")),
                        rs.getString("TITLE"),
                        rs.getString("REQUESTER"),
                        capitalize(rs.getString("INCHARGE_STATUS")),
                        capitalize(rs.getString("HOD_STATUS")),
                        waiting ? "Review" : "Details",
                        rs.getInt("REQUEST_ID")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load the requests.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        showPage(1);
    }

    // ---------------------------------------------------------
    // REVIEW WINDOW
    // ---------------------------------------------------------

    // Everything the review window shows about one request
    private static class Detail {
        String type, club, title, requester;
        Date requestedDate;
        String inchargeStatus, inchargeBy, inchargeRemarks;
        String hodStatus, hodBy, hodRemarks;
        String finalStatus;
        // the activity / notice itself
        String category, venue, link, path;
        Date eventDate;
    }

    private Detail loadDetail(int requestId) {
        String sql =
            "SELECT c.REQUEST_TYPE, c.REF_ID, c.CLUB_NAME, c.TITLE, " +
            "       c.REQUESTED_DATE, c.INCHARGE_STATUS, c.INCHARGE_REMARKS, " +
            "       c.HOD_STATUS, c.HOD_REMARKS, c.FINAL_STATUS, " +
            "       u.NAME AS REQUESTER, i.NAME AS INCHARGE_NAME, " +
            "       h.NAME AS HOD_NAME " +
            "FROM CLUB_APPROVAL c " +
            "LEFT JOIN USERS u ON c.REQUESTED_BY = u.USER_ID " +
            "LEFT JOIN USERS i ON c.INCHARGE_BY = i.USER_ID " +
            "LEFT JOIN USERS h ON c.HOD_BY = h.USER_ID " +
            "WHERE c.REQUEST_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, requestId);

            Detail d = new Detail();
            int refId;

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;

                d.type = rs.getString("REQUEST_TYPE");
                refId = rs.getInt("REF_ID");
                d.club = rs.getString("CLUB_NAME");
                d.title = rs.getString("TITLE");
                d.requester = rs.getString("REQUESTER");
                d.requestedDate = rs.getTimestamp("REQUESTED_DATE");
                d.inchargeStatus = rs.getString("INCHARGE_STATUS");
                d.inchargeRemarks = rs.getString("INCHARGE_REMARKS");
                d.inchargeBy = rs.getString("INCHARGE_NAME");
                d.hodStatus = rs.getString("HOD_STATUS");
                d.hodRemarks = rs.getString("HOD_REMARKS");
                d.hodBy = rs.getString("HOD_NAME");
                d.finalStatus = rs.getString("FINAL_STATUS");
            }

            // Now the activity / notice that the request is about
            if (ClubApproval.TYPE_ACTIVITY.equals(d.type)) {
                try (PreparedStatement p2 = con.prepareStatement(
                        "SELECT CATEGORY, START_DATE, VENUE, EXTERNAL_URL, " +
                        "ATTACHMENT_PATH FROM ACTIVITY WHERE ACTIVITY_ID = ?")) {
                    p2.setInt(1, refId);
                    try (ResultSet rs = p2.executeQuery()) {
                        if (rs.next()) {
                            d.category = rs.getString("CATEGORY");
                            d.eventDate = rs.getTimestamp("START_DATE");
                            d.venue = rs.getString("VENUE");
                            d.link = rs.getString("EXTERNAL_URL");
                            d.path = rs.getString("ATTACHMENT_PATH");
                        }
                    }
                }
            } else {
                try (PreparedStatement p2 = con.prepareStatement(
                        "SELECT FILE_PATH, POSTED_DATE FROM CLUB_NOTICE " +
                        "WHERE NOTICE_ID = ?")) {
                    p2.setInt(1, refId);
                    try (ResultSet rs = p2.executeQuery()) {
                        if (rs.next()) {
                            d.path = rs.getString("FILE_PATH");
                            d.eventDate = rs.getTimestamp("POSTED_DATE");
                        }
                    }
                }
            }
            return d;

        } catch (SQLException ex) {
            showError("Unable to open the request.\n" + ex.getMessage());
            ex.printStackTrace();
            return null;
        }
    }

    private void reviewRequest(int requestId) {
        Detail d = loadDetail(requestId);
        if (d == null) {
            showInfo("This request no longer exists.");
            loadData();
            return;
        }

        boolean isActivity = ClubApproval.TYPE_ACTIVITY.equals(d.type);
        String mine = role.isIncharge() ? d.inchargeStatus : d.hodStatus;
        boolean canDecide = "PENDING".equals(d.finalStatus)
            && "PENDING".equals(mine);

        File file = (d.path == null || d.path.trim().isEmpty())
            ? null : new File(d.path.trim());
        boolean fileFound = file != null && file.isFile();

        JPanel panel = new JPanel(new BorderLayout(18, 0));
        panel.setBorder(new EmptyBorder(6, 6, 6, 6));
        panel.add(createPreview(file, fileFound), BorderLayout.WEST);

        JPanel info = new JPanel();
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setPreferredSize(new Dimension(380, 320));

        addLine(info, "Club", d.club);
        addLine(info, "Type", isActivity ? "Activity" : "Notice");
        addLine(info, "Title", d.title);
        if (isActivity) {
            addLine(info, "Category", d.category);
            addLine(info, "Start date",
                d.eventDate == null ? "" : formatDate(d.eventDate));
            addLine(info, "Venue", d.venue);
            addLine(info, "Link", d.link);
        }
        addLine(info, "Requested by", d.requester);
        addLine(info, "Requested on",
            d.requestedDate == null ? "" : formatDate(d.requestedDate));
        addLine(info, "Faculty In-charge", describe(
            d.inchargeStatus, d.inchargeBy, d.inchargeRemarks));
        addLine(info, "HOD", describe(d.hodStatus, d.hodBy, d.hodRemarks));
        addLine(info, "Overall", capitalize(d.finalStatus));

        JButton open = createButton("Open File", BLUE);
        open.setEnabled(fileFound);
        open.addActionListener(e -> openFile(file));
        JPanel openHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 8));
        openHolder.setOpaque(false);
        openHolder.setAlignmentX(Component.LEFT_ALIGNMENT);
        openHolder.add(open);
        info.add(openHolder);
        panel.add(info, BorderLayout.CENTER);

        Object[] options = canDecide
            ? new Object[] { "Approve", "Reject", "Close" }
            : new Object[] { "Close" };

        int choice = JOptionPane.showOptionDialog(
            this, panel, "Club Request - " + d.club,
            JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
            null, options, options[options.length - 1]
        );
        if (choice < 0) return;

        String picked = String.valueOf(options[choice]);
        if (picked.equals("Approve")) {
            decide(requestId, true, "");
        } else if (picked.equals("Reject")) {
            String reason = askRejectReason();
            if (reason != null) {
                decide(requestId, false, reason);
            }
        }
    }

    // "Approved by Ravi  (looks good)"  /  "Pending"
    private String describe(String status, String by, String remarks) {
        String text = capitalize(status);
        if (!"PENDING".equals(status) && by != null) {
            text += " by " + by;
        }
        if (remarks != null && !remarks.trim().isEmpty()) {
            text += "  (" + remarks.trim() + ")";
        }
        return text;
    }

    // The Office Bearer sees this text, so it cannot stay empty
    private String askRejectReason() {
        while (true) {
            String reason = JOptionPane.showInputDialog(
                this,
                "Reason for rejecting (the Office Bearer will see this):",
                "Reject Request", JOptionPane.QUESTION_MESSAGE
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

    private void decide(int requestId, boolean approve, String remarks) {
        try {
            ClubApproval.Outcome outcome = ClubApproval.decide(
                requestId, role, adminId, approve, remarks);
            showInfo(outcome.message);

        } catch (ClubApproval.ApprovalException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Unable to save the decision.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        loadData();
    }

    // The picture of the activity / notice
    private JComponent createPreview(File file, boolean fileFound) {
        JLabel label = new JLabel("", SwingConstants.CENTER);
        label.setOpaque(true);
        label.setBackground(new Color(238, 244, 252));
        label.setBorder(new LineBorder(LINE, 1));
        label.setPreferredSize(new Dimension(330, 320));
        label.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        label.setForeground(TEXT);

        if (!fileFound) {
            label.setText("No image attached");
            return label;
        }

        try {
            BufferedImage picture = ImageIO.read(file);
            if (picture != null) {
                double scale = Math.min(310.0 / picture.getWidth(),
                                        300.0 / picture.getHeight());
                int w = Math.max(1, (int) (picture.getWidth() * scale));
                int h = Math.max(1, (int) (picture.getHeight() * scale));
                label.setIcon(new ImageIcon(
                    picture.getScaledInstance(w, h, Image.SCALE_SMOOTH)));
                return label;
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }

        label.setText("This file cannot be previewed here.");
        return label;
    }

    private void addLine(JPanel panel, String label, String value) {
        String text = (value == null || value.trim().isEmpty())
            ? "-" : value.trim();

        JLabel line = new JLabel("<html><div style='width:350px'><b>"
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
}
