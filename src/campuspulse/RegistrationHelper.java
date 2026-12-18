package campuspulse;

import javax.swing.JOptionPane;
import java.awt.Component;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;

/*
 * RegistrationHelper
 * ------------------
 * ONE place that registers a student for an activity.
 * It is used by
 *   - Opportunities & Activities  (the Register button on a card)
 *   - the Club page               (the Register button on a club activity)
 * so both behave in exactly the same way.
 */
public class RegistrationHelper {

    // Asks for confirmation and registers the student.
    // Returns true when the registration was saved.
    public static boolean register(Component parent, int studentId,
                                   int activityId, String activityName,
                                   java.util.Date deadline) {

        if (studentId <= 0) {
            JOptionPane.showMessageDialog(parent,
                "The student's USER_ID was not supplied.\n"
                + "Please open this page from the logged-in dashboard.",
                "Student ID Required", JOptionPane.WARNING_MESSAGE);
            return false;
        }

        if (isDeadlineOver(deadline)) {
            JOptionPane.showMessageDialog(parent,
                "Registration for \"" + activityName + "\" closed on "
                + new SimpleDateFormat("dd MMM yyyy").format(deadline) + ".",
                "Registration Closed", JOptionPane.INFORMATION_MESSAGE);
            return false;
        }

        int confirm = JOptionPane.showConfirmDialog(parent,
            "Register for \"" + activityName + "\" in CampusPulse?",
            "Confirm Registration", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return false;

        try (Connection con = DBCConnection.getConnection()) {

            // Only an ACTIVE activity that was approved can be joined
            if (!isOpen(con, activityId)) {
                JOptionPane.showMessageDialog(parent,
                    "This activity is not open for registration.",
                    "Not Available", JOptionPane.INFORMATION_MESSAGE);
                return false;
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO REGISTRATION "
                    + "(STUDENT_ID, ACTIVITY_ID, REGISTRATION_STATUS) "
                    + "VALUES (?, ?, 'REGISTERED')")) {
                ps.setInt(1, studentId);
                ps.setInt(2, activityId);
                ps.executeUpdate();
            }

            JOptionPane.showMessageDialog(parent,
                "Registration successful!\n"
                + "You can find this opportunity in My Registrations.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            return true;

        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1) {            // unique constraint
                JOptionPane.showMessageDialog(parent,
                    "You have already registered for this opportunity.",
                    "Already Registered", JOptionPane.INFORMATION_MESSAGE);
            } else if (ex.getErrorCode() == 2291) {  // foreign key
                JOptionPane.showMessageDialog(parent,
                    "Your account has no student profile, so the "
                    + "registration could not be saved.",
                    "Registration Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent,
                    "Registration could not be completed.\n"
                    + "Please check the REGISTRATION table and database.",
                    "Registration Error", JOptionPane.ERROR_MESSAGE);
                ex.printStackTrace();
            }
            return false;
        }
    }

    // Has this student already registered (and not cancelled)?
    public static boolean isRegistered(int studentId, int activityId) {
        String sql = "SELECT COUNT(*) FROM REGISTRATION "
            + "WHERE STUDENT_ID = ? AND ACTIVITY_ID = ? "
            + "AND REGISTRATION_STATUS <> 'CANCELLED'";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, activityId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            return false;
        }
    }

    // true when the deadline was before today
    public static boolean isDeadlineOver(java.util.Date deadline) {
        if (deadline == null) return false;

        LocalDate last = new java.util.Date(deadline.getTime())
            .toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        return last.isBefore(LocalDate.now());
    }

    private static boolean isOpen(Connection con, int activityId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM ACTIVITY WHERE ACTIVITY_ID = ? "
            + "AND STATUS = 'ACTIVE' AND APPROVAL_STATUS = 'APPROVED'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, activityId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }
}
