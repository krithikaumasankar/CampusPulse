package campuspulse;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * ClubApproval
 * ------------
 * The approval steps of the club activities and notices.
 *
 *   1. An Office Bearer saves an activity / notice.  It is saved with
 *      APPROVAL_STATUS = 'PENDING' and submit() adds one row to
 *      CLUB_APPROVAL (so nobody else sees it yet).
 *   2. The Faculty In-charge of that club and the HOD each press
 *      Approve or Reject  ->  decide().
 *   3. Both approved  -> the activity / notice becomes APPROVED and is
 *      posted for the students.
 *      One rejected   -> it becomes REJECTED (the Office Bearer sees the
 *      remarks in "My Requests").
 *
 * The student pages only read rows whose APPROVAL_STATUS = 'APPROVED'.
 */
public class ClubApproval {

    public static final String TYPE_ACTIVITY = "ACTIVITY";
    public static final String TYPE_NOTICE = "NOTICE";

    public static final String PENDING = "PENDING";
    public static final String APPROVED = "APPROVED";
    public static final String REJECTED = "REJECTED";

    // Result of decide(): tells the page what to say to the person
    public static class Outcome {
        public final String finalStatus;   // PENDING, APPROVED or REJECTED
        public final String message;

        Outcome(String finalStatus, String message) {
            this.finalStatus = finalStatus;
            this.message = message;
        }
    }

    // A rule was broken (not a database problem)
    public static class ApprovalException extends Exception {
        public ApprovalException(String message) {
            super(message);
        }
    }

    // ---------------------------------------------------------
    // 1) OFFICE BEARER SENDS A REQUEST
    //    Call this with the SAME connection that inserted the
    //    ACTIVITY / CLUB_NOTICE row, before commit().
    // ---------------------------------------------------------
    public static void submit(Connection con, String type, int refId,
                              String clubName, String title,
                              int requestedBy) throws SQLException {
        String sql = "INSERT INTO CLUB_APPROVAL "
            + "(REQUEST_TYPE, REF_ID, CLUB_NAME, TITLE, REQUESTED_BY) "
            + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, type);
            ps.setInt(2, refId);
            ps.setString(3, clubName);
            ps.setString(4, title.length() > 200
                ? title.substring(0, 200) : title);
            ps.setInt(5, requestedBy);
            ps.executeUpdate();
        }
    }

    // ---------------------------------------------------------
    // 2) FACULTY IN-CHARGE / HOD DECIDES
    // ---------------------------------------------------------
    public static Outcome decide(int requestId, AdminRole role, int adminId,
                                 boolean approve, String remarks)
            throws SQLException, ApprovalException {

        if (!role.canApproveClubRequests()) {
            throw new ApprovalException(
                "Only the HOD and the Faculty In-charge can decide "
                + "club requests.");
        }

        String remarkText = remarks == null ? "" : remarks.trim();
        if (remarkText.length() > 500) {
            remarkText = remarkText.substring(0, 500);
        }

        try (Connection con = DBCConnection.getConnection()) {
            con.setAutoCommit(false);

            try {
                Outcome outcome = decideInside(
                    con, requestId, role, adminId, approve, remarkText);
                con.commit();
                return outcome;

            } catch (SQLException | ApprovalException | RuntimeException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private static Outcome decideInside(Connection con, int requestId,
            AdminRole role, int adminId, boolean approve, String remarks)
            throws SQLException, ApprovalException {

        String type;
        int refId;
        String club;
        String inchargeStatus;
        String hodStatus;
        String finalStatus;

        // Lock the row so two approvers cannot overwrite each other
        String read = "SELECT REQUEST_TYPE, REF_ID, CLUB_NAME, "
            + "INCHARGE_STATUS, HOD_STATUS, FINAL_STATUS "
            + "FROM CLUB_APPROVAL WHERE REQUEST_ID = ? FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(read)) {
            ps.setInt(1, requestId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new ApprovalException("This request no longer exists.");
                }
                type = rs.getString("REQUEST_TYPE");
                refId = rs.getInt("REF_ID");
                club = rs.getString("CLUB_NAME");
                inchargeStatus = rs.getString("INCHARGE_STATUS");
                hodStatus = rs.getString("HOD_STATUS");
                finalStatus = rs.getString("FINAL_STATUS");
            }
        }

        if (!PENDING.equals(finalStatus)) {
            throw new ApprovalException(
                "This request has already been " + finalStatus.toLowerCase()
                + ".");
        }

        String decision = approve ? APPROVED : REJECTED;
        String column;   // which half of the row this person fills in

        if (role.isIncharge()) {
            // A Faculty In-charge decides only for his / her own club
            if (!sameName(club, role.clubName)) {
                throw new ApprovalException(
                    "You are the Faculty In-charge of "
                    + (role.clubName.isEmpty() ? "no club" : role.clubName)
                    + ", so you cannot decide a request of " + club + ".");
            }
            if (!PENDING.equals(inchargeStatus)) {
                throw new ApprovalException(
                    "You have already given your decision for this request.");
            }
            column = "INCHARGE";
            inchargeStatus = decision;

        } else {
            if (!PENDING.equals(hodStatus)) {
                throw new ApprovalException(
                    "The HOD has already given a decision for this request.");
            }
            column = "HOD";
            hodStatus = decision;
        }

        // Rejected by one = rejected.  Approved by both = approved.
        String newFinal = PENDING;
        if (REJECTED.equals(inchargeStatus) || REJECTED.equals(hodStatus)) {
            newFinal = REJECTED;
        } else if (APPROVED.equals(inchargeStatus)
                && APPROVED.equals(hodStatus)) {
            newFinal = APPROVED;
        }

        // The column names come from this class only (never from typing)
        String update = "UPDATE CLUB_APPROVAL SET " + column + "_STATUS = ?, "
            + column + "_BY = ?, " + column + "_DATE = SYSDATE, "
            + column + "_REMARKS = ?, FINAL_STATUS = ? WHERE REQUEST_ID = ?";

        try (PreparedStatement ps = con.prepareStatement(update)) {
            ps.setString(1, decision);
            ps.setInt(2, adminId);
            if (remarks.isEmpty()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, remarks);
            }
            ps.setString(4, newFinal);
            ps.setInt(5, requestId);
            ps.executeUpdate();
        }

        // Tell the activity / notice itself (this is what students read)
        if (!PENDING.equals(newFinal)) {
            String table = TYPE_ACTIVITY.equals(type) ? "ACTIVITY" : "CLUB_NOTICE";
            String idColumn = TYPE_ACTIVITY.equals(type)
                ? "ACTIVITY_ID" : "NOTICE_ID";

            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE " + table + " SET APPROVAL_STATUS = ? "
                    + "WHERE " + idColumn + " = ?")) {
                ps.setString(1, newFinal);
                ps.setInt(2, refId);
                ps.executeUpdate();
            }
        }

        String message;
        if (APPROVED.equals(newFinal)) {
            message = "Approved. Both approvals are done, so it is now "
                + "posted for the students.";
        } else if (REJECTED.equals(newFinal)) {
            message = "The request has been rejected. The Office Bearer "
                + "can see your remarks.";
        } else {
            message = "Approved. It will be posted after the "
                + (role.isIncharge() ? "HOD" : "Faculty In-charge")
                + " also approves.";
        }
        return new Outcome(newFinal, message);
    }

    // Removes the approval row of an activity (when the activity is deleted)
    public static void deleteFor(Connection con, String type, int refId)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "DELETE FROM CLUB_APPROVAL "
                + "WHERE REQUEST_TYPE = ? AND REF_ID = ?")) {
            ps.setString(1, type);
            ps.setInt(2, refId);
            ps.executeUpdate();
        }
    }

    static boolean sameName(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }
}
