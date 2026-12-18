package campuspulse;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/*
 * OfficeBearersPage
 * -----------------
 * Search box + Add Office Bearer button + table
 * (S.No, Name, Club / Organization, Position, Contact, Actions).
 *
 * Open it with:  new OfficeBearersPage(name, userId);
 *
 * Tables and columns used (from your database):
 *   USERS                  -> USER_ID, NAME, EMAIL, PASSWORD_HASH, PHONE, ROLE
 *   OFFICE_BEARER_DETAILS  -> USER_ID, REGISTER_NUMBER, CLUB_NAME, DESIGNATION
 *
 * An office bearer is stored in TWO tables (just like a student):
 *   USERS (name, email, phone, login)  +  OFFICE_BEARER_DETAILS (club ...)
 */
public class OfficeBearersPage extends AdminPage {

    private SearchBox searchField;

    // Every row in allRows looks like this:
    //   0 name   1 club   2 position (designation)   3 phone
    //   4 (empty, for the Actions column)   5 user id  <- last item
    public OfficeBearersPage(String username, int adminId) {
        super(username, adminId, "Office Bearers", "♟", "Office Bearers");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        searchField = new SearchBox("Search by Name or Club...");
        searchField.addActionListener(e -> loadData());   // Enter key

        JButton searchButton = createButton("Search", BLUE);
        searchButton.addActionListener(e -> loadData());

        JPanel toolbar = createToolbar(
        	    createRoundBox(searchField), searchButton
        	);
        
        createTable(new String[] {
            "S.No", "Name", "Club / Organization",
            "Position", "Contact", "Actions"
        });
        setColumnWidths(70, 220, 240, 180, 180, 130);
        table.getColumnModel().getColumn(5)
             .setCellRenderer(new ActionsRenderer());
        addActionClicks(5);

        JPanel content = new JPanel(new BorderLayout(0, 16));
        content.setOpaque(false);
        content.add(toolbar, BorderLayout.NORTH);
        content.add(createTableCard(), BorderLayout.CENTER);
        return content;
    }

    // ---------------------------------------------------------
    // READ
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        String search = "%" + searchField.getText().trim().toUpperCase() + "%";

        String sql =
            "SELECT u.USER_ID, u.NAME, b.CLUB_NAME, b.DESIGNATION, u.PHONE " +
            "FROM OFFICE_BEARER_DETAILS b " +
            "JOIN USERS u ON b.USER_ID = u.USER_ID " +
            "WHERE UPPER(u.NAME) LIKE ? OR UPPER(b.CLUB_NAME) LIKE ? " +
            "ORDER BY u.USER_ID";

        allRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    allRows.add(new Object[] {
                        rs.getString("NAME"),
                        rs.getString("CLUB_NAME"),
                        rs.getString("DESIGNATION"),
                        rs.getString("PHONE"),
                        "",
                        rs.getInt("USER_ID")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load office bearers.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        showPage(1);
    }

    // EDIT  (blue icon)
    @Override
    protected void editRow(Object[] data) {
        JTextField name = new JTextField(String.valueOf(data[0]), 20);
        JTextField club = new JTextField(
            data[1] == null ? "" : data[1].toString(), 20
        );
        JTextField position = new JTextField(
            data[2] == null ? "" : data[2].toString(), 20
        );
        JTextField phone = new JTextField(
            data[3] == null ? "" : data[3].toString(), 20
        );

        boolean ok = showForm(
            "Edit Office Bearer",
            new String[] { "Name", "Club / Organization", "Position", "Phone" },
            new JTextField[] { name, club, position, phone }
        );
        if (!ok) return;

        if (name.getText().trim().isEmpty()) {
            showError("Name is required.");
            return;
        }

        int id = getId(data);

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE USERS SET NAME = ?, PHONE = ? " +
                        "WHERE USER_ID = ?")) {
                    ps.setString(1, name.getText().trim());
                    ps.setString(2, phone.getText().trim());
                    ps.setInt(3, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "UPDATE OFFICE_BEARER_DETAILS SET CLUB_NAME = ?, " +
                        "DESIGNATION = ? WHERE USER_ID = ?")) {
                    ps.setString(1, club.getText().trim());
                    ps.setString(2, position.getText().trim());
                    ps.setInt(3, id);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            showError("Unable to update the office bearer.\n" + ex.getMessage());
            return;
        }

        loadData();
    }

    // ---------------------------------------------------------
    // DELETE  (red icon)
    // ---------------------------------------------------------
    @Override
    protected void deleteRow(Object[] data) {
        if (!confirmDelete(String.valueOf(data[0]))) return;

        int id = getId(data);

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM OFFICE_BEARER_DETAILS WHERE USER_ID = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM USERS WHERE USER_ID = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            showError("Unable to delete the office bearer.\n" + ex.getMessage());
            return;
        }

        loadData();
    }
}
