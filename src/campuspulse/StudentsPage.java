package campuspulse;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

/*
 * StudentsPage
 * ------------
 * Search box + Add Student button + table of students
 * (S.No, Register Number, Name, Department, Year, Contact, Actions).
 *
 * Open it with:  new StudentsPage(name, userId);
 *
 * Tables and columns used (from your database):
 *   USERS            -> USER_ID, NAME, EMAIL, PASSWORD_HASH, PHONE, ROLE
 *   STUDENT_DETAILS  -> USER_ID, REGISTER_NUMBER, DEPARTMENT, STUDY_YEAR
 *
 * A student is stored in TWO tables:
 *   USERS (name, email, phone, login)  +  STUDENT_DETAILS (register number ...)
 */
public class StudentsPage extends AdminPage {

    private SearchBox searchField;

    // Every row in allRows looks like this:
    //   0 register number    1 name       2 short department (CSE)
    //   3 year (I, II ...)   4 phone      5 (empty, for the Actions column)
    //   6 real department    7 real year  8 user id  <- last item
    public StudentsPage(String username, int adminId) {
        super(username, adminId, "Students", "☺", "Students");

        contentHolder.add(createContent(), BorderLayout.CENTER);
        loadData();

        setVisible(true);
    }

    private JPanel createContent() {
        // Search box + buttons
        searchField = new SearchBox("Search by Register Number or Name...");
        searchField.addActionListener(e -> loadData());   // Enter key

        JButton searchButton = createButton("Search", BLUE);
        searchButton.addActionListener(e -> loadData());

        JPanel toolbar = createToolbar(
        	    createRoundBox(searchField), searchButton
        	);
        // Table
        createTable(new String[] {
            "S.No", "Register Number", "Name", "Department",
            "Year", "Contact", "Actions"
        });
        setColumnWidths(70, 180, 220, 140, 90, 180, 130);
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
    // READ
    // ---------------------------------------------------------
    @Override
    protected void loadData() {
        String search = "%" + searchField.getText().trim().toUpperCase() + "%";

        String sql =
            "SELECT s.USER_ID, s.REGISTER_NUMBER, u.NAME, s.DEPARTMENT, " +
            "       s.STUDY_YEAR, u.PHONE " +
            "FROM STUDENT_DETAILS s JOIN USERS u ON s.USER_ID = u.USER_ID " +
            "WHERE UPPER(s.REGISTER_NUMBER) LIKE ? OR UPPER(u.NAME) LIKE ? " +
            "ORDER BY s.REGISTER_NUMBER";

        allRows.clear();

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, search);
            ps.setString(2, search);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String department = rs.getString("DEPARTMENT");
                    String year = rs.getString("STUDY_YEAR");

                    allRows.add(new Object[] {
                        rs.getString("REGISTER_NUMBER"),
                        rs.getString("NAME"),
                        shortDepartment(department),
                        toRoman(year),
                        rs.getString("PHONE"),
                        "",
                        department,
                        year,
                        rs.getInt("USER_ID")
                    });
                }
            }

        } catch (SQLException ex) {
            showError("Unable to load students.\n" + ex.getMessage());
            ex.printStackTrace();
        }

        showPage(1);
    }

    // 1 -> I, 2 -> II, 3 -> III, 4 -> IV
    private String toRoman(String year) {
        if (year == null) return "";
        if (year.equals("1")) return "I";
        if (year.equals("2")) return "II";
        if (year.equals("3")) return "III";
        if (year.equals("4")) return "IV";
        return year;
    }

    // ---------------------------------------------------------
    // EDIT  (blue icon)
    // ---------------------------------------------------------
    @Override
    protected void editRow(Object[] data) {
        JTextField name = new JTextField(String.valueOf(data[1]), 20);
        JTextField department = new JTextField(
            data[6] == null ? "" : data[6].toString(), 20
        );
        JTextField year = new JTextField(
            data[7] == null ? "" : data[7].toString(), 20
        );
        JTextField phone = new JTextField(
            data[4] == null ? "" : data[4].toString(), 20
        );

        boolean ok = showForm(
            "Edit Student  (" + data[0] + ")",
            new String[] { "Name", "Department", "Year (1 to 4)", "Phone" },
            new JTextField[] { name, department, year, phone }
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
                        "UPDATE STUDENT_DETAILS SET DEPARTMENT = ?, " +
                        "STUDY_YEAR = ? WHERE USER_ID = ?")) {
                    ps.setString(1, department.getText().trim());
                    ps.setString(2, year.getText().trim());
                    ps.setInt(3, id);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException ex) {
            showError("Unable to update the student.\n" + ex.getMessage());
            return;
        }

        loadData();
    }

    // ---------------------------------------------------------
    // DELETE  (red icon)
    // ---------------------------------------------------------
    @Override
    protected void deleteRow(Object[] data) {
        if (!confirmDelete("student " + data[1])) return;

        int id = getId(data);

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                // The student's own interests and skills go first
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM STUDENT_INTERESTS WHERE USER_ID = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM STUDENT_SKILLS WHERE USER_ID = ?")) {
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM STUDENT_DETAILS WHERE USER_ID = ?")) {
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
            // Usually happens when the student already has registrations,
            // records or survey answers
            showError("Unable to delete the student.\n" +
                "A student who already has registrations, records or " +
                "survey answers cannot be deleted.\n\n" + ex.getMessage());
            return;
        }

        loadData();
    }
}
