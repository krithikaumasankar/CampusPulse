package campuspulse;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/*
 * AdminRole
 * ---------
 * Admin accounts are split into three categories.  The category is stored
 * in ADMIN_DETAILS.DESIGNATION as a code:
 *
 *   IE_FACULTY        verifies the certificates uploaded by students
 *                     (and keeps the old admin pages: Students,
 *                      Office Bearers, Manage Activities ...)
 *   HOD               approves the club requests (activities / notices)
 *                     sent by Office Bearers
 *   FACULTY_INCHARGE  approves the club requests of ONE club
 *                     (ADMIN_DETAILS.CLUB_NAME)
 *
 * A club request is posted only after BOTH the Faculty In-charge of that
 * club AND the HOD have approved it.
 *
 * The side menu of every admin page is built from menuFor(), and
 * AdminPage.openPage() uses canOpen(), so each category sees (and can
 * open) only its own pages.
 *
 * To rename a category on the screen, change LABEL_* below.
 */
public class AdminRole {

    // ----- codes stored in the database -----
    public static final String IE_FACULTY = "IE_FACULTY";
    public static final String HOD = "HOD";
    public static final String FACULTY_INCHARGE = "FACULTY_INCHARGE";

    // ----- names shown on the screen -----
    public static final String LABEL_IE_FACULTY = "IE Faculty";
    public static final String LABEL_HOD = "HOD";
    public static final String LABEL_FACULTY_INCHARGE = "Faculty In-charge";

    // The three names, in the order used by the Register drop-down
    public static final String[] LABELS = {
        LABEL_HOD, LABEL_IE_FACULTY, LABEL_FACULTY_INCHARGE
    };

    // Menu names (must match the names used in AdminPage.openPage)
    public static final String PAGE_DASHBOARD = "Dashboard";
    public static final String PAGE_STUDENTS = "Students";
    public static final String PAGE_BEARERS = "Office Bearers";
    public static final String PAGE_ACTIVITIES = "Manage Activities";
    public static final String PAGE_REGISTRATIONS = "Registrations";
    public static final String PAGE_CERTIFICATES = "Certificates";
    public static final String PAGE_APPROVALS = "Club Approvals";
    public static final String PAGE_PROFILE = "My Profile";

    public final String code;        // IE_FACULTY, HOD or FACULTY_INCHARGE
    public final String clubName;    // only for FACULTY_INCHARGE, else ""
    public final String department;  // an IE Faculty verifies only the
                                     // certificates of this department

    public AdminRole(String code, String clubName) {
        this(code, clubName, "");
    }

    public AdminRole(String code, String clubName, String department) {
        this.code = code;
        this.clubName = clubName == null ? "" : clubName.trim();
        this.department = department == null ? "" : department.trim();
    }

    // ---------------------------------------------------------
    // CONVERTING BETWEEN CODE, LABEL AND OLD FREE TEXT
    // ---------------------------------------------------------

    // "Faculty In-charge" -> FACULTY_INCHARGE   (used by the Register form)
    public static String codeForLabel(String label) {
        if (LABEL_HOD.equals(label)) return HOD;
        if (LABEL_FACULTY_INCHARGE.equals(label)) return FACULTY_INCHARGE;
        return IE_FACULTY;
    }

    // FACULTY_INCHARGE -> "Faculty In-charge"
    public static String labelForCode(String code) {
        return normalise(code).label();
    }

    // Old rows may still hold free text such as "Professor" or "Head of
    // the Department".  Anything that is not clearly HOD / in-charge is
    // treated as IE Faculty, so an existing admin keeps the old pages.
    public static String normaliseCode(String text) {
        if (text == null) return IE_FACULTY;
        String t = text.trim().toUpperCase();

        if (t.equals(HOD) || t.contains("HOD") || t.contains("HEAD")) {
            return HOD;
        }
        if (t.equals(FACULTY_INCHARGE) || t.contains("CHARGE")) {
            return FACULTY_INCHARGE;
        }
        return IE_FACULTY;
    }

    private static AdminRole normalise(String text) {
        return new AdminRole(normaliseCode(text), "");
    }

    // ---------------------------------------------------------
    // READ THE ROLE OF ONE ADMIN FROM THE DATABASE
    // ---------------------------------------------------------
    public static AdminRole load(int adminId) {
        String sql = "SELECT DESIGNATION, CLUB_NAME, DEPARTMENT " +
                     "FROM ADMIN_DETAILS WHERE USER_ID = ?";

        try (Connection con = DBCConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, adminId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new AdminRole(
                        normaliseCode(rs.getString("DESIGNATION")),
                        rs.getString("CLUB_NAME"),
                        rs.getString("DEPARTMENT"));
                }
            }
        } catch (SQLException ex) {
            // e.g. the CLUB_NAME column has not been added yet
            ex.printStackTrace();
        }
        return new AdminRole(IE_FACULTY, "");
    }

    // ---------------------------------------------------------
    // WHAT THIS CATEGORY CAN DO
    // ---------------------------------------------------------
    public boolean isHod() {
        return HOD.equals(code);
    }

    public boolean isIncharge() {
        return FACULTY_INCHARGE.equals(code);
    }

    public boolean isIeFaculty() {
        return IE_FACULTY.equals(code);
    }

    // Only the IE Faculty verifies certificates
    public boolean canVerifyCertificates() {
        return isIeFaculty();
    }

    // true when this IE Faculty is tied to one department
    // (a blank department = old admin account: sees every department)
    public boolean hasDepartment() {
        return isIeFaculty() && !department.isEmpty();
    }

    // HOD and Faculty In-charge approve club requests
    public boolean canApproveClubRequests() {
        return isHod() || isIncharge();
    }

    // The text shown under the name in the top bar
    public String label() {
        if (isHod()) return LABEL_HOD;
        if (isIncharge()) {
            return clubName.isEmpty()
                ? LABEL_FACULTY_INCHARGE
                : LABEL_FACULTY_INCHARGE + " - " + clubName;
        }
        return LABEL_IE_FACULTY;
    }

    // The side menu of this category (top to bottom)
    public String[] menu() {
        if (isHod() || isIncharge()) {
            return new String[] {
                PAGE_DASHBOARD, PAGE_APPROVALS,
                PAGE_REGISTRATIONS, PAGE_PROFILE
            };
        }
        return new String[] {
            PAGE_DASHBOARD, PAGE_STUDENTS, PAGE_BEARERS, PAGE_ACTIVITIES,
            PAGE_REGISTRATIONS, PAGE_CERTIFICATES, PAGE_PROFILE
        };
    }

    public boolean canOpen(String page) {
        for (String name : menu()) {
            if (name.equals(page)) return true;
        }
        return false;
    }

    // The image file of a menu name (null = use a small symbol instead)
    public static String iconFor(String page) {
        switch (page) {
            case PAGE_DASHBOARD:     return "/images/cp_dashboard.png";
            case PAGE_ACTIVITIES:    return "/images/cp_opportunities.png";
            case PAGE_REGISTRATIONS: return "/images/cp_registrations.png";
            case PAGE_CERTIFICATES:  return "/images/cp_achievements.png";
            case PAGE_PROFILE:       return "/images/cp_profile.png";
            default:                 return null;
        }
    }
}
