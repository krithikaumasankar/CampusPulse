-- =====================================================================
-- CampusPulse - Campus Opportunity and Achievement Management System
-- File    : 04_useful_queries.sql
-- Purpose : Ready-made SELECT queries for checking the database and for
--           testing the data behind each screen of the application.
--           These queries only READ data (nothing is changed).
-- Run     : Any time after 01_create_tables.sql and 02_add_constraints.sql.
--           The sample data (03) is needed to see rows in most results.
--           This file can be run as a whole script (F5 in SQL Developer,
--           or @04_useful_queries.sql in SQL*Plus) or one query at a time
--           (select the query and press Ctrl+Enter in SQL Developer).
--
-- ABOUT THE SUBSTITUTION VARIABLES
--   Some queries contain a value written with an ampersand in front of a
--   name, for example the student ID variable. The values are set in
--   the DEFINE lines just below. Change those values to test other
--   students, activities or clubs. The default values match the sample
--   data of a NEW database (Sample Student One has USER_ID 4 and the
--   first sample activity has ACTIVITY_ID 1). If your IDs are different,
--   change the numbers. Use query 2.4 to find a student's USER_ID.
--
-- Most queries are simplified versions of the JDBC queries used in the
-- Java code (the file name is mentioned next to them).
-- =====================================================================

SET DEFINE ON
SET VERIFY OFF
DEFINE email       = 'sample.student1@example.com'
DEFINE phone       = '0000000004'
DEFINE student_id  = 4
DEFINE activity_id = 1
DEFINE category    = 'HACKATHON'
DEFINE club_name   = 'Robotics Club'


-- =====================================================================
-- 1. CHECK THE DATABASE STRUCTURE
-- =====================================================================

-- 1.1 List all tables (expect the 12 CampusPulse tables)
SELECT table_name
  FROM user_tables
 ORDER BY table_name;

-- 1.2 Show the columns of one table (change the table name)
SELECT column_name, data_type, data_length, nullable, data_default
  FROM user_tab_columns
 WHERE table_name = 'ACTIVITY'
 ORDER BY column_id;

-- 1.3 List all constraints
--     P = primary key, U = unique, C = check / not null, R = foreign key
SELECT table_name, constraint_name, constraint_type, status
  FROM user_constraints
 WHERE constraint_name NOT LIKE 'SYS_C%'
 ORDER BY table_name, constraint_type, constraint_name;

-- 1.4 Show every foreign key and the table it points to
SELECT c.table_name       AS child_table,
       c.constraint_name,
       p.table_name       AS parent_table
  FROM user_constraints c
  JOIN user_constraints p ON c.r_constraint_name = p.constraint_name
 WHERE c.constraint_type = 'R'
 ORDER BY c.table_name, c.constraint_name;

-- 1.5 Check that the ID columns are auto-generated (identity columns)
--     Expect: USERS, ACTIVITY, REGISTRATION, STUDENT_RECORD,
--             CLUB_NOTICE and CLUB_APPROVAL.
SELECT table_name, column_name, generation_type
  FROM user_tab_identity_cols
 ORDER BY table_name;

-- 1.6 Number of rows in every table
SELECT 'USERS' AS table_name, COUNT(*) AS total FROM users
UNION ALL SELECT 'STUDENT_DETAILS',       COUNT(*) FROM student_details
UNION ALL SELECT 'OFFICE_BEARER_DETAILS', COUNT(*) FROM office_bearer_details
UNION ALL SELECT 'ADMIN_DETAILS',         COUNT(*) FROM admin_details
UNION ALL SELECT 'ACTIVITY',              COUNT(*) FROM activity
UNION ALL SELECT 'REGISTRATION',          COUNT(*) FROM registration
UNION ALL SELECT 'STUDENT_RECORD',        COUNT(*) FROM student_record
UNION ALL SELECT 'CLUB',                  COUNT(*) FROM club
UNION ALL SELECT 'CLUB_NOTICE',           COUNT(*) FROM club_notice
UNION ALL SELECT 'CLUB_APPROVAL',         COUNT(*) FROM club_approval
UNION ALL SELECT 'STUDENT_INTERESTS',     COUNT(*) FROM student_interests
UNION ALL SELECT 'STUDENT_SKILLS',        COUNT(*) FROM student_skills;


-- =====================================================================
-- 2. USERS AND ROLES  (Login.java, ProfilePanel.java, AdminRole.java)
-- =====================================================================

-- 2.1 Number of users in each role
SELECT role, COUNT(*) AS total
  FROM users
 GROUP BY role
 ORDER BY role;

-- 2.2 Find a user by e-mail (same idea as the login / forgot-password check)
SELECT user_id, name, email, role
  FROM users
 WHERE LOWER(email) = LOWER('&email');

-- 2.3 All admins with their category and club (HOD / IE_FACULTY / FACULTY_INCHARGE)
SELECT u.user_id, u.name, a.staff_id, a.department, a.designation, a.club_name
  FROM users u
  JOIN admin_details a ON a.user_id = u.user_id
 ORDER BY a.designation, a.department, u.name;

-- 2.4 All students (office bearers are also listed because they are students too)
SELECT s.user_id, s.register_number, u.name, s.department, s.study_year, u.role
  FROM student_details s
  JOIN users u ON u.user_id = s.user_id
 ORDER BY s.register_number;

-- 2.5 All office bearers with their club and position (OfficeBearersPage.java)
SELECT u.user_id, u.name, b.club_name, b.designation, u.phone
  FROM office_bearer_details b
  JOIN users u ON u.user_id = b.user_id
 ORDER BY b.club_name, u.name;

-- 2.6 Interests and skills of one student (MyProfile.java)
SELECT 'INTEREST' AS kind, interest AS item FROM student_interests WHERE user_id = &student_id
UNION ALL
SELECT 'SKILL',            skill             FROM student_skills    WHERE user_id = &student_id;

-- 2.7 Is a phone number already used? (Register.java / ProfilePanel.java check this)
SELECT COUNT(*) AS already_used
  FROM users
 WHERE phone = '&phone';


-- =====================================================================
-- 3. ACTIVITIES  (OpportunitiesActivities.java, ManageActivities.java)
-- =====================================================================

-- 3.1 Activities that students can see and register for
SELECT activity_id, name, category, deadline, start_date, venue, organizer
  FROM activity
 WHERE UPPER(status) = 'ACTIVE'
   AND approval_status = 'APPROVED'
 ORDER BY start_date NULLS LAST, name;

-- 3.2 Same list for one category (HACKATHON, WORKSHOP, COMPETITION,
--     INTERNSHIP, COLLEGE EVENT or COURSE)
SELECT activity_id, name, deadline, start_date
  FROM activity
 WHERE UPPER(status) = 'ACTIVE'
   AND approval_status = 'APPROVED'
   AND category = UPPER('&category')
 ORDER BY start_date NULLS LAST;

-- 3.3 Activities whose registration deadline has not passed yet
SELECT activity_id, name, category, deadline
  FROM activity
 WHERE status = 'ACTIVE'
   AND approval_status = 'APPROVED'
   AND (deadline IS NULL OR deadline >= TRUNC(SYSDATE))
 ORDER BY deadline NULLS LAST;

-- 3.4 What the admin sees in "Manage Activities"
SELECT activity_id, name, category, start_date, venue, status
  FROM activity
 WHERE approval_status = 'APPROVED'
 ORDER BY start_date DESC NULLS LAST, activity_id DESC;

-- 3.5 Activities of one club (ClubPage.java)
SELECT activity_id, name, start_date, venue, approval_status
  FROM activity
 WHERE club_name = '&club_name'
 ORDER BY start_date;

-- 3.6 Number of activities in each category
SELECT category, COUNT(*) AS total
  FROM activity
 GROUP BY category
 ORDER BY total DESC;


-- =====================================================================
-- 4. REGISTRATIONS  (MyRegistrations.java, RegistrationsPage.java)
-- =====================================================================

-- 4.1 Registrations of one student  ("My Registrations")
SELECT r.registration_id, a.name AS activity, a.category, a.start_date,
       r.registration_status, r.attendance_status
  FROM registration r
  JOIN activity a ON a.activity_id = r.activity_id
 WHERE r.student_id = &student_id
 ORDER BY a.start_date NULLS LAST, a.name;

-- 4.2 All registrations with student details  (admin "Registrations" page)
SELECT r.registration_id, u.name AS student, s.register_number,
       a.name AS activity, r.registration_date,
       r.registration_status, r.attendance_status
  FROM registration r
  JOIN users u           ON u.user_id     = r.student_id
  JOIN student_details s ON s.user_id     = r.student_id
  JOIN activity a        ON a.activity_id = r.activity_id
 ORDER BY r.registration_date DESC, r.registration_id DESC;

-- 4.3 Number of active registrations for each activity (cancelled ones are ignored)
SELECT a.activity_id, a.name, COUNT(r.registration_id) AS total_registered
  FROM activity a
  LEFT JOIN registration r
         ON r.activity_id = a.activity_id
        AND r.registration_status <> 'CANCELLED'
 GROUP BY a.activity_id, a.name
 ORDER BY total_registered DESC, a.name;

-- 4.4 Has a student already registered? (RegistrationHelper.java: 0 = not yet)
SELECT COUNT(*) AS already_registered
  FROM registration
 WHERE student_id  = &student_id
   AND activity_id = &activity_id
   AND registration_status <> 'CANCELLED';


-- =====================================================================
-- 5. CERTIFICATES AND ACHIEVEMENTS
--    (AchievementsCertificates.java, CertificatesPage.java)
-- =====================================================================

-- 5.1 Records of one student  ("Achievements and Certificates")
SELECT rec.record_id, rec.record_type, rec.title, a.name AS activity,
       rec.achievement_date, rec.verification_status, rec.remarks
  FROM student_record rec
  LEFT JOIN activity a ON a.activity_id = rec.activity_id
 WHERE rec.student_id = &student_id
 ORDER BY rec.achievement_date DESC NULLS LAST, rec.record_id DESC;

-- 5.2 Certificates waiting for verification by the IE Faculty
SELECT r.record_id, u.name AS student, s.department,
       NVL(a.name, r.title) AS activity_or_title,
       r.achievement_date, r.certificate_path
  FROM student_record r
  JOIN users u                 ON u.user_id = r.student_id
  LEFT JOIN student_details s  ON s.user_id = r.student_id
  LEFT JOIN activity a         ON a.activity_id = r.activity_id
 WHERE r.certificate_path IS NOT NULL
   AND r.verification_status = 'PENDING'
 ORDER BY r.achievement_date DESC NULLS LAST;

-- 5.3 Verified records and who verified them
SELECT r.record_id, u.name AS student, r.title,
       v.name AS verified_by, r.verified_date
  FROM student_record r
  JOIN users u        ON u.user_id = r.student_id
  LEFT JOIN users v   ON v.user_id = r.verified_by
 WHERE r.verification_status = 'APPROVED'
 ORDER BY r.verified_date DESC;

-- 5.4 Number of verified achievements of each student
SELECT u.name, COUNT(*) AS verified_records
  FROM student_record r
  JOIN users u ON u.user_id = r.student_id
 WHERE r.verification_status = 'APPROVED'
 GROUP BY u.name
 ORDER BY verified_records DESC;


-- =====================================================================
-- 6. CLUBS, NOTICES AND APPROVALS
--    (ClubPage.java, ManageClub.java, ClubApprovalsPage.java)
-- =====================================================================

-- 6.1 All clubs
SELECT club_name, description
  FROM club
 ORDER BY club_name;

-- 6.2 Approved notices of one club (newest first)
SELECT notice_id, title, file_path, posted_date
  FROM club_notice
 WHERE club_name = '&club_name'
   AND approval_status = 'APPROVED'
 ORDER BY posted_date DESC, notice_id DESC;

-- 6.3 Every club request with the decision of both approvers
SELECT c.request_id, c.club_name, c.request_type, c.title,
       u.name AS requested_by, c.requested_date,
       c.incharge_status, c.hod_status, c.final_status
  FROM club_approval c
  LEFT JOIN users u ON u.user_id = c.requested_by
 ORDER BY c.requested_date DESC, c.request_id DESC;

-- 6.4 Requests still waiting for a decision
SELECT request_id, club_name, request_type, title, incharge_status, hod_status
  FROM club_approval
 WHERE final_status = 'PENDING'
 ORDER BY requested_date;

-- 6.5 Faculty In-charge of each club
SELECT a.club_name, u.name AS faculty_incharge, a.department
  FROM admin_details a
  JOIN users u ON u.user_id = a.user_id
 WHERE a.designation = 'FACULTY_INCHARGE'
 ORDER BY a.club_name;

-- 6.6 Can an Office Bearer of this club send a request?
--     (ManageClub.java needs one Faculty In-charge for the club AND one HOD.
--      Both numbers should be 1 or more.)
SELECT (SELECT COUNT(*) FROM admin_details
         WHERE designation = 'FACULTY_INCHARGE'
           AND UPPER(TRIM(club_name)) = UPPER(TRIM('&club_name'))) AS incharge_count,
       (SELECT COUNT(*) FROM admin_details
         WHERE designation = 'HOD')                                AS hod_count
  FROM dual;

-- 6.7 Club activities / notices that are approved in CLUB_APPROVAL but
--     whose own APPROVAL_STATUS is different (should return no rows)
SELECT c.request_id, c.request_type, c.ref_id, c.final_status
  FROM club_approval c
 WHERE (c.request_type = 'ACTIVITY' AND c.final_status <> 'PENDING'
        AND c.final_status <> (SELECT a.approval_status FROM activity a
                                WHERE a.activity_id = c.ref_id))
    OR (c.request_type = 'NOTICE' AND c.final_status <> 'PENDING'
        AND c.final_status <> (SELECT n.approval_status FROM club_notice n
                                WHERE n.notice_id = c.ref_id));


-- =====================================================================
-- 7. ADMIN DASHBOARD NUMBERS  (AdminDashboard.java)
-- =====================================================================

-- 7.1 The four numbers on the dashboard cards
--     (students, activities, registrations, students who participated)
SELECT (SELECT COUNT(*) FROM student_details)                      AS total_students,
       (SELECT COUNT(*) FROM activity)                             AS total_activities,
       (SELECT COUNT(*) FROM registration
         WHERE registration_status <> 'CANCELLED')                 AS total_registrations,
       (SELECT COUNT(DISTINCT student_id) FROM registration
         WHERE registration_status = 'COMPLETED')                  AS students_participated
  FROM dual;

-- 7.2 Bar chart: the 4 activities with the most registrations
SELECT * FROM (
    SELECT a.name AS act_name, COUNT(*) AS total
      FROM registration r
      JOIN activity a ON a.activity_id = r.activity_id
     WHERE r.registration_status <> 'CANCELLED'
     GROUP BY a.name
     ORDER BY total DESC
) WHERE ROWNUM <= 4;

-- 7.3 Donut chart: registrations per department of the student
SELECT NVL(s.department, 'Not set') AS dept, COUNT(*) AS total
  FROM registration r
  JOIN student_details s ON s.user_id = r.student_id
 WHERE r.registration_status <> 'CANCELLED'
 GROUP BY s.department
 ORDER BY total DESC;

-- 7.4 Number of students in each department
SELECT NVL(department, 'Not set') AS department, COUNT(*) AS total_students
  FROM student_details
 GROUP BY NVL(department, 'Not set')
 ORDER BY total_students DESC;


-- =====================================================================
-- 8. DATA HEALTH CHECKS  (each query should return NO rows)
-- =====================================================================

-- 8.1 Users with a role but no matching details row
SELECT u.user_id, u.name, u.role
  FROM users u
 WHERE (u.role IN ('STUDENT', 'OFFICE_BEARER')
        AND NOT EXISTS (SELECT 1 FROM student_details s WHERE s.user_id = u.user_id))
    OR (u.role = 'ADMIN'
        AND NOT EXISTS (SELECT 1 FROM admin_details a WHERE a.user_id = u.user_id))
    OR (u.role = 'OFFICE_BEARER'
        AND NOT EXISTS (SELECT 1 FROM office_bearer_details b WHERE b.user_id = u.user_id));

-- 8.2 Faculty In-charge without a club
SELECT user_id, staff_id
  FROM admin_details
 WHERE designation = 'FACULTY_INCHARGE'
   AND club_name IS NULL;

-- 8.3 Club names used in the tables that do not exist in CLUB
SELECT 'ACTIVITY' AS source_table, club_name FROM activity
 WHERE club_name IS NOT NULL AND club_name NOT IN (SELECT club_name FROM club)
UNION
SELECT 'CLUB_NOTICE', club_name FROM club_notice
 WHERE club_name NOT IN (SELECT club_name FROM club)
UNION
SELECT 'OFFICE_BEARER_DETAILS', club_name FROM office_bearer_details
 WHERE club_name IS NOT NULL AND club_name NOT IN (SELECT club_name FROM club)
UNION
SELECT 'ADMIN_DETAILS', club_name FROM admin_details
 WHERE club_name IS NOT NULL AND club_name NOT IN (SELECT club_name FROM club);


-- =====================================================================
-- 9. IDENTIFY THE SAMPLE (TESTING) RECORDS
--    Sample records use @example.com e-mails and names starting with
--    "Sample". Use these queries to see which rows are test data.
-- =====================================================================

-- 9.1 Sample users
SELECT user_id, name, email, role
  FROM users
 WHERE LOWER(email) LIKE '%@example.com'
 ORDER BY user_id;

-- 9.2 Sample activities
SELECT activity_id, name, category, status, approval_status
  FROM activity
 WHERE name LIKE 'Sample %'
 ORDER BY activity_id;

-- 9.3 Sample club notices
SELECT notice_id, club_name, title, approval_status
  FROM club_notice
 WHERE title LIKE 'Sample %'
 ORDER BY notice_id;
