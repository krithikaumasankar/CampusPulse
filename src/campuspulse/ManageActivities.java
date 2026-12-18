package campuspulse;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;

/*
 * ManageActivities
 * ----------------
 * Search box + Add Activity button + table of activities
 * (S.No, Activity Name, Category, Start Date, Venue, Status, Actions).
 *
 * It is an AdminPage like Students, Registrations ... so it has the same
 * side menu and top bar.  (It used to be a plain window with its own
 * "Back" button that only closed itself; since the Dashboard had been
 * closed already, nothing was left on the screen and the admin had to
 * log in again.  Now the side menu is always there.)
 *
 * "Add Activity" and the Edit icon open the AddActivity form.
 *
 * Only APPROVED activities are listed here.  Requests sent by Office
 * Bearers wait in "Club Approvals" until the Faculty In-charge and the
 * HOD have approved them.
 *
 * Open it with:  new ManageActivities(name, userId);
 */
public class ManageActivities extends AdminPage {

    private SearchBox searchField;

    // Every row in allRows looks like this:
    //   0 name   1 category   2 start date   3 venue   4 status
    //   5 (empty, for the Actions column)   6 activity id  <- last item
    public ManageActivities(String username, int adminId) {
        super(username, adminId, "Manage Activities", "\u25A3",
              "Manage Activities");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        searchField = new SearchBox("Search by Name, Category or Venue...");
        searchField.addActionListener(e -> loadData());   // Enter key

        JButton searchButton = createButton("Search", BLUE);
        searchButton.addActionListener(e -> loadData());

        JButton addButton = createButton("+  Add Activity", NAVY);
        addButton.addActionListener(e -> new AddActivity(this, null));

        JPanel toolbar = createToolbar(
            createRoundBox(searchField), searchButton, addButton
        );

        createTable(new String[] {
            "S.No", "Activity Name", "Category", "Start Date",
            "Venue", "Status", "Actions"
        });
        setColumnWidths(70, 260, 150, 140, 200, 120, 130);
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new StatusRenderer());
        table.getColumnModel().getColumn(6)
             .setCellRenderer(new ActionsRenderer());
        addActionClicks(6);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    // ---------------------------------------------------------
    // READ  (also called by AddActivity after saving)
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        String search = "%" + searchField.getText().trim().toUpperCase() + "%";

        String sql =
            "SELECT ACTIVITY_ID, NAME, CATEGORY, START_DATE, VENUE, STATUS " +
            "FROM ACTIVITY " +
            "WHERE APPROVAL_STATUS = 'APPROVED' " +
            "AND (UPPER(NAME) LIKE ? OR UPPER(NVL(CATEGORY, ' ')) LIKE ? " +
            "     OR UPPER(NVL(VENUE, ' ')) LIKE ?) " +
            "ORDER BY START_DATE DESC NULLS LAST, ACTIVITY_ID DESC";

        SimpleDateFormat format = new SimpleDateFormat("dd MMM yyyy");

        allRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);
            ps.setString(3, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    java.sql.Date start = rs.getDate("START_DATE");

                    allRows.add(new Object[] {
                        rs.getString("NAME"),
                        rs.getString("CATEGORY"),
                        start == null ? "" : format.format(start),
                        rs.getString("VENUE"),
                        capitalize(rs.getString("STATUS")),
                        "",
                        rs.getInt("ACTIVITY_ID")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load activities.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        showPage(1);
    }

    // EDIT  (blue icon)
    @Override
    protected void editRow(Object[] data) {
        new AddActivity(this, getId(data));
    }

    // ---------------------------------------------------------
    // DELETE  (red icon)
    // ---------------------------------------------------------
    @Override
    protected void deleteRow(Object[] data) {
        if (!confirmDelete("the activity " + data[0])) return;

        int id = getId(data);

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // the approval record of a club activity goes with it
                ClubApproval.deleteFor(con, ClubApproval.TYPE_ACTIVITY, id);

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM ACTIVITY WHERE ACTIVITY_ID = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            showError("Unable to delete the activity.\n"
                + "An activity that already has registrations or "
                + "records cannot be deleted. Set its status to "
                + "Closed instead.\n\n" + ex.getMessage());
            return;
        }

        loadData();
    }
}
