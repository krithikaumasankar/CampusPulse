package campuspulse;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;

/*
 * RegistrationsPage
 * -----------------
 * Three filters (Activity, Department, Status) + Export button + table
 * (S.No, Student Name, Register Number, Activity, Department, Status).
 *
 * Open it with:  new RegistrationsPage(name, userId);
 *
 * Tables and columns used (from your database):
 *   REGISTRATION     -> REGISTRATION_ID, STUDENT_ID, ACTIVITY_ID,
 *                       REGISTRATION_DATE, REGISTRATION_STATUS
 *   USERS            -> USER_ID, NAME
 *   STUDENT_DETAILS  -> USER_ID, REGISTER_NUMBER, DEPARTMENT
 *   ACTIVITY         -> ACTIVITY_ID, NAME
 *
 * How the filters work:
 *   1. loadData() reads ALL registrations once into masterRows.
 *   2. applyFilters() copies only the matching rows into allRows.
 */
public class RegistrationsPage extends AdminPage {

    private JComboBox<String> activityBox;
    private JComboBox<String> departmentBox;
    private JComboBox<String> statusBox;

    // true while the filter lists are being refilled
    // (so that the page does not reload by itself)
    private boolean loading = false;

    // All registrations, before filtering
    private ArrayList<Object[]> masterRows = new ArrayList<Object[]>();

    // Every row looks like this:
    //   0 student name   1 register number   2 activity
    //   3 short department   4 status   5 registration id  <- last item
    public RegistrationsPage(String username, int adminId) {
        super(username, adminId, "Registrations", "\u2637", "Registrations");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        // The three filter boxes
        activityBox = createFilterBox("All Activities");
        departmentBox = createFilterBox("All Departments");
        statusBox = createFilterBox("All Statuses");
        // Only the 3 statuses your REGISTRATION table allows
        // (REGISTERED, COMPLETED, CANCELLED)
        statusBox.addItem("Registered");
        statusBox.addItem("Completed");
        statusBox.addItem("Cancelled");

        JPanel filters = new JPanel(new GridLayout(1, 3, 12, 0));
        filters.setOpaque(false);
        filters.setPreferredSize(new Dimension(660, 46));
        filters.add(createRoundBox(activityBox));
        filters.add(createRoundBox(departmentBox));
        filters.add(createRoundBox(statusBox));

        JPanel filterHolder = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        filterHolder.setOpaque(false);
        filterHolder.add(filters);

        JButton exportButton = createButton("Export", BLUE);
        exportButton.addActionListener(e ->
            saveCsv("registrations.csv", allRows)
        );

        JPanel toolbar = createToolbar(filterHolder, exportButton);

        // Table
        createTable(new String[] {
            "S.No", "Student Name", "Register Number",
            "Activity", "Department", "Status"
        });
        setColumnWidths(70, 220, 190, 220, 160, 160);
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new StatusRenderer());

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    private JComboBox<String> createFilterBox(String firstItem) {
        JComboBox<String> box = new JComboBox<String>();
        box.addItem(firstItem);
        box.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        box.setForeground(TEXT);
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(0, 0, 0, 0));
        box.setCursor(new Cursor(Cursor.HAND_CURSOR));
        box.addActionListener(e -> {
            if (!loading) applyFilters();
        });
        return box;
    }

    // ---------------------------------------------------------
    // READ
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        String sql =
            "SELECT r.REGISTRATION_ID, u.NAME AS STUDENT_NAME, " +
            "       s.REGISTER_NUMBER, a.NAME AS ACT_NAME, " +
            "       s.DEPARTMENT, r.REGISTRATION_STATUS " +
            "FROM REGISTRATION r " +
            "JOIN USERS u ON r.STUDENT_ID = u.USER_ID " +
            "JOIN STUDENT_DETAILS s ON r.STUDENT_ID = s.USER_ID " +
            "JOIN ACTIVITY a ON r.ACTIVITY_ID = a.ACTIVITY_ID " +
            // a Faculty In-charge sees only the activities of his / her club
            (role.isIncharge()
                ? "WHERE UPPER(TRIM(a.CLUB_NAME)) = UPPER(TRIM(?)) " : "") +
            "ORDER BY r.REGISTRATION_DATE DESC, r.REGISTRATION_ID DESC";

        masterRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            if (role.isIncharge()) {
                ps.setString(1, role.clubName);
            }

            try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                masterRows.add(new Object[] {
                    rs.getString("STUDENT_NAME"),
                    rs.getString("REGISTER_NUMBER"),
                    rs.getString("ACT_NAME"),
                    shortDepartment(rs.getString("DEPARTMENT")),
                    capitalize(rs.getString("REGISTRATION_STATUS")),
                    rs.getInt("REGISTRATION_ID")
                });
            }
            }

        } catch (SQLException ex) {
            showError("Unable to load registrations.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        fillFilters();
        applyFilters();
    }

    // Puts the activity names and departments found in the data
    // into the two filter lists
    private void fillFilters() {
        loading = true;

        String oldActivity = (String) activityBox.getSelectedItem();
        String oldDepartment = (String) departmentBox.getSelectedItem();

        ArrayList<String> activities = new ArrayList<String>();
        ArrayList<String> departments = new ArrayList<String>();

        for (Object[] row : masterRows) {
            String activity = (String) row[2];
            String department = (String) row[3];

            if (activity != null && !activities.contains(activity)) {
                activities.add(activity);
            }
            if (department != null && !departments.contains(department)) {
                departments.add(department);
            }
        }

        activityBox.removeAllItems();
        activityBox.addItem("All Activities");
        for (String activity : activities) {
            activityBox.addItem(activity);
        }

        departmentBox.removeAllItems();
        departmentBox.addItem("All Departments");
        for (String department : departments) {
            departmentBox.addItem(department);
        }

        // keep what the person had selected
        if (oldActivity != null) activityBox.setSelectedItem(oldActivity);
        if (oldDepartment != null) departmentBox.setSelectedItem(oldDepartment);

        loading = false;
    }

    // Copies only the rows that match the 3 filters into allRows
    private void applyFilters() {
        String activity = (String) activityBox.getSelectedItem();
        String department = (String) departmentBox.getSelectedItem();
        String status = (String) statusBox.getSelectedItem();

        if (activity == null || department == null || status == null) return;

        allRows.clear();

        for (Object[] row : masterRows) {
            boolean activityOk =
                activity.equals("All Activities") || activity.equals(row[2]);
            boolean departmentOk =
                department.equals("All Departments") || department.equals(row[3]);
            boolean statusOk =
                status.equals("All Statuses") || status.equals(row[4]);

            if (activityOk && departmentOk && statusOk) {
                allRows.add(row);
            }
        }

        showPage(1);
    }
}
