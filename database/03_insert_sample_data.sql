-- =====================================================================
-- CampusPulse - Campus Opportunity and Achievement Management System
-- File    : 03_insert_sample_data.sql
-- Purpose : Inserts the club list and a small set of SAMPLE records
--           for testing the application.
--
-- ***  PART A = REFERENCE DATA (the club list, needed by the app)  ***
-- ***  PART B TO J = DUMMY TESTING DATA ONLY  ***
--
-- How to recognise the testing data:
--   * every e-mail ends with @example.com
--   * every name, title, register number and staff ID starts with
--     "Sample" / "SAMPLE"
--   * phone numbers are the fake numbers 0000000001 to 0000000007
-- Run     : AFTER 01_create_tables.sql and 02_add_constraints.sql
--           (the constraints must exist first, so the data is checked)
--           Run it ONLY ONCE (running it again will fail because the
--           club names, e-mails and register numbers must be unique).
--
-- IMPORTANT
--   * Part A (clubs) is real reference data taken from ClubData.java.
--     The application's club pages read CLUB.DESCRIPTION, so keep it.
--   * Part B onwards is DUMMY test data. All names, e-mails, phone
--     numbers and register numbers are made up (example.com addresses).
--     Delete Part B onwards if you do not want sample data.
--   * No real password is stored. PASSWORD_HASH holds a placeholder text
--     that is NOT a valid hash, so these sample accounts CANNOT log in.
--     To test the login, create accounts with the "Register" screen of
--     the application (it stores a proper PBKDF2 hash).
--   * The ID columns are generated automatically, so the IDs are not
--     typed here. Related rows are found with small sub-queries instead.
--   * Dates use SYSDATE, so the sample activities are always upcoming
--     or recent whenever you run this file.
--   * Certificate / poster / notice paths are only examples. The files
--     do not exist, so the app will say "file not found" if you try to
--     open them or approve the pending certificate.
-- =====================================================================


-- =====================================================================
-- PART A. CLUBS  [REFERENCE DATA, not test data]
--         (taken from ClubData.java - 34 clubs)
--         The text is the short tagline used in the application.
-- =====================================================================

-- Co-Curricular clubs (21)
INSERT INTO club (club_name, description) VALUES ('Institution of Engineers', 'Engineering excellence and professional growth.');
INSERT INTO club (club_name, description) VALUES ('IEEE Students Chapter', 'Explore the world of technology and innovation.');
INSERT INTO club (club_name, description) VALUES ('IETE Students Forum', 'Electronics and telecom for tomorrow.');
INSERT INTO club (club_name, description) VALUES ('EDC', 'Entrepreneurship ideas that become ventures.');
INSERT INTO club (club_name, description) VALUES ('IIPC', 'Learn, connect and grow with industry.');
INSERT INTO club (club_name, description) VALUES ('IACES', 'Computer engineering skills for everyone.');
INSERT INTO club (club_name, description) VALUES ('ISTE Student Chapter', 'Teaching, learning and technical education.');
INSERT INTO club (club_name, description) VALUES ('CSI Students Chapter', 'Computing knowledge, shared together.');
INSERT INTO club (club_name, description) VALUES ('Microsoft Campus Club', 'Learn Microsoft technologies hands-on.');
INSERT INTO club (club_name, description) VALUES ('Google Students Club', 'Build, learn and grow with Google tech.');
INSERT INTO club (club_name, description) VALUES ('MBA Association', 'Management skills and leadership.');
INSERT INTO club (club_name, description) VALUES ('MCA Association', 'Applications, coding and software skills.');
INSERT INTO club (club_name, description) VALUES ('Maths Club', 'Numbers, puzzles and logic.');
INSERT INTO club (club_name, description) VALUES ('Science Forum', 'Discover. Discuss. Innovate.');
INSERT INTO club (club_name, description) VALUES ('Apti-Riders Forum', 'Sharpen your aptitude and reasoning.');
INSERT INTO club (club_name, description) VALUES ('SAE India', 'Mobility engineering and design.');
INSERT INTO club (club_name, description) VALUES ('Renewable Energy Club', 'Clean energy for a greener campus.');
INSERT INTO club (club_name, description) VALUES ('Robotics Club', 'Build. Innovate. Automate.');
INSERT INTO club (club_name, description) VALUES ('ASME Club', 'Mechanical engineering in action.');
INSERT INTO club (club_name, description) VALUES ('Biomedical Engineering Society of India', 'Engineering meets healthcare.');
INSERT INTO club (club_name, description) VALUES ('AMIEE Club', 'Electrical engineering and professional growth.');

-- Extra-Curricular clubs (13)
INSERT INTO club (club_name, description) VALUES ('Fine Arts', 'Unleash your creativity.');
INSERT INTO club (club_name, description) VALUES ('Innovative Club', 'Fresh ideas, bold thinking.');
INSERT INTO club (club_name, description) VALUES ('Rifle Club', 'Focus, discipline and precision.');
INSERT INTO club (club_name, description) VALUES ('Literary Association', 'Words, stories and expression.');
INSERT INTO club (club_name, description) VALUES ('Consumer Club', 'Aware consumers, responsible choices.');
INSERT INTO club (club_name, description) VALUES ('Photography Club', 'Capture moments, create memories.');
INSERT INTO club (club_name, description) VALUES ('Readers Club', 'Read more. Discuss more.');
INSERT INTO club (club_name, description) VALUES ('Blue Sky Forum', 'Think big, aim higher.');
INSERT INTO club (club_name, description) VALUES ('NSS', 'Not me, but you.');
INSERT INTO club (club_name, description) VALUES ('NCC', 'Unity and discipline.');
INSERT INTO club (club_name, description) VALUES ('Health Club', 'Healthy body, healthy mind.');
INSERT INTO club (club_name, description) VALUES ('Nature Forum', 'Protect and enjoy nature.');
INSERT INTO club (club_name, description) VALUES ('Heritage Forum', 'Celebrate our culture and heritage.');


-- =====================================================================
-- PART B. SAMPLE USERS  (dummy data)  [TEST DATA ONLY]
--   1 HOD, 1 IE Faculty, 1 Faculty In-charge, 3 Students, 1 Office Bearer
-- =====================================================================
INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample HOD', 'sample.hod@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000001', 'ADMIN');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample IE Faculty', 'sample.iefaculty@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000002', 'ADMIN');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample Faculty Incharge', 'sample.incharge@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000003', 'ADMIN');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample Student One', 'sample.student1@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000004', 'STUDENT');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample Student Two', 'sample.student2@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000005', 'STUDENT');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample Student Three', 'sample.student3@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000006', 'STUDENT');

INSERT INTO users (name, email, password_hash, phone, role)
VALUES ('Sample Office Bearer', 'sample.bearer@example.com',
        'SAMPLE_PLACEHOLDER_NOT_A_REAL_HASH', '0000000007', 'OFFICE_BEARER');


-- =====================================================================
-- PART C. ADMIN DETAILS  (one row per admin user)  [TEST DATA ONLY]
-- =====================================================================
INSERT INTO admin_details
    (user_id, staff_id, department, designation, gender, experience, club_name)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.hod@example.com'),
        'SAMPLE-STAFF-001', 'Computer Science and Engineering',
        'HOD', 'Male', 15, NULL);

INSERT INTO admin_details
    (user_id, staff_id, department, designation, gender, experience, club_name)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.iefaculty@example.com'),
        'SAMPLE-STAFF-002', 'Computer Science and Engineering',
        'IE_FACULTY', 'Female', 8, NULL);

-- A Faculty In-charge is linked to one club through CLUB_NAME.
INSERT INTO admin_details
    (user_id, staff_id, department, designation, gender, experience, club_name)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.incharge@example.com'),
        'SAMPLE-STAFF-003', 'Mechanical Engineering',
        'FACULTY_INCHARGE', 'Male', 10, 'Robotics Club');


-- =====================================================================
-- PART D. STUDENT DETAILS  (students AND the office bearer)  [TEST DATA ONLY]
--   The application also saves a STUDENT_DETAILS row for an Office
--   Bearer, so the same is done here.
-- =====================================================================
INSERT INTO student_details
    (user_id, register_number, degree, department, study_year,
     gender, dob, city, state)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'),
        'SAMPLE-REG-001', 'B.E.', 'Computer Science and Engineering',
        '3rd Year', 'Female', DATE '2005-01-15', 'Sample City', 'Sample State');

INSERT INTO student_details
    (user_id, register_number, degree, department, study_year,
     gender, dob, city, state)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student2@example.com'),
        'SAMPLE-REG-002', 'B.Tech.', 'Information Technology',
        '2nd Year', 'Male', DATE '2006-03-20', 'Sample City', 'Sample State');

INSERT INTO student_details
    (user_id, register_number, degree, department, study_year,
     gender, dob, city, state)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student3@example.com'),
        'SAMPLE-REG-003', 'B.E.', 'Computer Science and Engineering',
        '4th Year', 'Other', DATE '2004-07-10', 'Sample City', 'Sample State');

INSERT INTO student_details
    (user_id, register_number, degree, department, study_year,
     gender, dob, city, state)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'),
        'SAMPLE-REG-004', 'B.E.', 'Mechanical Engineering',
        '3rd Year', 'Male', DATE '2005-05-05', 'Sample City', 'Sample State');

-- Extra details of the Office Bearer (club and position)
INSERT INTO office_bearer_details
    (user_id, register_number, department, study_year, club_name,
     designation, degree, gender, dob, city, state)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'),
        'SAMPLE-REG-004', 'Mechanical Engineering', '3rd Year',
        'Robotics Club', 'Secretary', 'B.E.', 'Male',
        DATE '2005-05-05', 'Sample City', 'Sample State');


-- =====================================================================
-- PART E. INTERESTS AND SKILLS  (values from the Register screen)  [TEST DATA ONLY]
-- =====================================================================
INSERT INTO student_interests (user_id, interest)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'), 'Coding');
INSERT INTO student_interests (user_id, interest)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'), 'Hackathons');
INSERT INTO student_interests (user_id, interest)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student2@example.com'), 'Web Development');
INSERT INTO student_interests (user_id, interest)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student3@example.com'), 'Artificial Intelligence');
INSERT INTO student_interests (user_id, interest)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'), 'IoT');

INSERT INTO student_skills (user_id, skill)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'), 'Java');
INSERT INTO student_skills (user_id, skill)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'), 'SQL');
INSERT INTO student_skills (user_id, skill)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student2@example.com'), 'Python');
INSERT INTO student_skills (user_id, skill)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student3@example.com'), 'Communication');
INSERT INTO student_skills (user_id, skill)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'), 'Leadership');


-- =====================================================================
-- PART F. ACTIVITIES  [TEST DATA ONLY]
--   Activities 1-4 are normal opportunities added by an admin
--   (approval_status uses the default, APPROVED).
--   Activities 5-6 are club activities of the Robotics Club that came
--   from the Office Bearer (one approved, one still pending).
-- =====================================================================
INSERT INTO activity
    (name, category, description, deadline, start_date, venue,
     organizer, external_url, status)
VALUES ('Sample Hackathon 2026', 'HACKATHON',
        'Sample 24-hour hackathon for testing.',
        TRUNC(SYSDATE) + 10, TRUNC(SYSDATE) + 15, 'Sample Auditorium',
        'Sample Organizer', 'https://example.com/hackathon', 'ACTIVE');

INSERT INTO activity
    (name, category, description, deadline, start_date, venue,
     organizer, status)
VALUES ('Sample Python Workshop', 'WORKSHOP',
        'Sample one-day workshop for testing.',
        TRUNC(SYSDATE) + 5, TRUNC(SYSDATE) + 7, 'Sample Seminar Hall',
        'Sample Organizer', 'ACTIVE');

INSERT INTO activity
    (name, category, description, deadline, start_date, venue,
     organizer, external_url, status)
VALUES ('Sample Internship Drive', 'INTERNSHIP',
        'Sample internship opportunity for testing.',
        TRUNC(SYSDATE) + 20, TRUNC(SYSDATE) + 30, 'Online',
        'Sample Company', 'https://example.com/internship', 'ACTIVE');

-- A past activity that is already CLOSED
INSERT INTO activity
    (name, category, description, deadline, start_date, venue,
     organizer, status)
VALUES ('Sample Past Coding Contest', 'COMPETITION',
        'Sample finished contest for testing.',
        TRUNC(SYSDATE) - 20, TRUNC(SYSDATE) - 15, 'Sample Lab',
        'Sample Organizer', 'CLOSED');

-- Club activity, already approved by both approvers
INSERT INTO activity
    (name, category, start_date, venue, organizer, status,
     attachment_path, attachment_type, club_name, approval_status)
VALUES ('Sample Robotics Workshop', 'WORKSHOP',
        TRUNC(SYSDATE) + 12, 'Sample Robotics Lab', 'Robotics Club', 'ACTIVE',
        'uploads/notices/sample_robotics_workshop.png', 'IMAGE',
        'Robotics Club', 'APPROVED');

-- Club activity, still waiting for approval
INSERT INTO activity
    (name, category, start_date, venue, organizer, status,
     attachment_path, attachment_type, club_name, approval_status)
VALUES ('Sample Line Follower Contest', 'COMPETITION',
        TRUNC(SYSDATE) + 25, 'Sample Robotics Lab', 'Robotics Club', 'ACTIVE',
        'uploads/notices/sample_line_follower.png', 'IMAGE',
        'Robotics Club', 'PENDING');


-- =====================================================================
-- PART G. REGISTRATIONS  [TEST DATA ONLY]
--   registration_date is not typed: it takes the default (SYSDATE).
-- =====================================================================
INSERT INTO registration (student_id, activity_id, registration_status)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'),
        (SELECT activity_id FROM activity WHERE name = 'Sample Hackathon 2026'),
        'REGISTERED');

INSERT INTO registration (student_id, activity_id, registration_status)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student2@example.com'),
        (SELECT activity_id FROM activity WHERE name = 'Sample Python Workshop'),
        'REGISTERED');

-- A completed registration with attendance marked
INSERT INTO registration (student_id, activity_id, registration_status, attendance_status)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'),
        (SELECT activity_id FROM activity WHERE name = 'Sample Past Coding Contest'),
        'COMPLETED', 'PRESENT');

-- A cancelled registration
INSERT INTO registration (student_id, activity_id, registration_status)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student3@example.com'),
        (SELECT activity_id FROM activity WHERE name = 'Sample Hackathon 2026'),
        'CANCELLED');


-- =====================================================================
-- PART H. STUDENT RECORDS  (certificates and achievements)  [TEST DATA ONLY]
--   One APPROVED, one PENDING and one REJECTED record.
-- =====================================================================
INSERT INTO student_record
    (student_id, activity_id, record_type, title, description,
     achievement_date, certificate_path, verification_status,
     verified_by, verified_date)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student1@example.com'),
        (SELECT activity_id FROM activity WHERE name = 'Sample Past Coding Contest'),
        'CERTIFICATE', 'Sample Coding Contest Certificate',
        'Sample certificate for testing.',
        TRUNC(SYSDATE) - 14, 'uploads/certificates/sample_certificate_1.pdf',
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.iefaculty@example.com'),
        TRUNC(SYSDATE) - 10);

-- New uploads always start as PENDING (as in AchievementsCertificates.java)
INSERT INTO student_record
    (student_id, record_type, title, description,
     achievement_date, certificate_path, verification_status)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student2@example.com'),
        'ACHIEVEMENT', 'Sample Achievement',
        'Sample achievement waiting for verification.',
        TRUNC(SYSDATE) - 3, 'uploads/certificates/sample_certificate_2.pdf',
        'PENDING');

INSERT INTO student_record
    (student_id, record_type, title, achievement_date, certificate_path,
     verification_status, verified_by, verified_date, remarks)
VALUES ((SELECT user_id FROM users WHERE email = 'sample.student3@example.com'),
        'PARTICIPATION', 'Sample Participation Certificate',
        TRUNC(SYSDATE) - 30, 'uploads/certificates/sample_certificate_3.pdf',
        'REJECTED',
        (SELECT user_id FROM users WHERE email = 'sample.iefaculty@example.com'),
        TRUNC(SYSDATE) - 25,
        'Sample reason: the certificate image is not clear.');


-- =====================================================================
-- PART I. CLUB NOTICES  (one approved, one pending)  [TEST DATA ONLY]
--   posted_date takes the default (SYSDATE).
-- =====================================================================
INSERT INTO club_notice (club_name, title, file_path, approval_status)
VALUES ('Robotics Club', 'Sample Robotics Club Meeting Notice',
        'uploads/notices/sample_notice_1.png', 'APPROVED');

INSERT INTO club_notice (club_name, title, file_path, approval_status)
VALUES ('Robotics Club', 'Sample Robotics Club Pending Notice',
        'uploads/notices/sample_notice_2.png', 'PENDING');


-- =====================================================================
-- PART J. CLUB APPROVAL REQUESTS  [TEST DATA ONLY]
--   One row for each club activity / notice above.
--   FINAL_STATUS is APPROVED only when both the Faculty In-charge and
--   the HOD have approved. A pending request leaves everything PENDING.
-- =====================================================================

-- Approved activity: both approvers said yes.
INSERT INTO club_approval
    (request_type, ref_id, club_name, title, requested_by,
     incharge_status, incharge_by, incharge_date,
     hod_status, hod_by, hod_date, final_status)
VALUES ('ACTIVITY',
        (SELECT activity_id FROM activity WHERE name = 'Sample Robotics Workshop'),
        'Robotics Club', 'Sample Robotics Workshop',
        (SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'),
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.incharge@example.com'),
        TRUNC(SYSDATE) - 2,
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.hod@example.com'),
        TRUNC(SYSDATE) - 1,
        'APPROVED');

-- Pending activity: no decision yet (status columns use the default).
INSERT INTO club_approval
    (request_type, ref_id, club_name, title, requested_by)
VALUES ('ACTIVITY',
        (SELECT activity_id FROM activity WHERE name = 'Sample Line Follower Contest'),
        'Robotics Club', 'Sample Line Follower Contest',
        (SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'));

-- Approved notice
INSERT INTO club_approval
    (request_type, ref_id, club_name, title, requested_by,
     incharge_status, incharge_by, incharge_date,
     hod_status, hod_by, hod_date, final_status)
VALUES ('NOTICE',
        (SELECT notice_id FROM club_notice WHERE title = 'Sample Robotics Club Meeting Notice'),
        'Robotics Club', 'Sample Robotics Club Meeting Notice',
        (SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'),
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.incharge@example.com'),
        TRUNC(SYSDATE) - 2,
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.hod@example.com'),
        TRUNC(SYSDATE) - 1,
        'APPROVED');

-- Pending notice: the Faculty In-charge approved, the HOD has not
-- decided yet, so FINAL_STATUS stays PENDING.
INSERT INTO club_approval
    (request_type, ref_id, club_name, title, requested_by,
     incharge_status, incharge_by, incharge_date)
VALUES ('NOTICE',
        (SELECT notice_id FROM club_notice WHERE title = 'Sample Robotics Club Pending Notice'),
        'Robotics Club', 'Sample Robotics Club Pending Notice',
        (SELECT user_id FROM users WHERE email = 'sample.bearer@example.com'),
        'APPROVED',
        (SELECT user_id FROM users WHERE email = 'sample.incharge@example.com'),
        TRUNC(SYSDATE));


-- Save everything permanently.
COMMIT;

-- Check: how many rows were inserted in each table?
-- SELECT 'CLUB' AS table_name, COUNT(*) AS total FROM club
-- UNION ALL SELECT 'USERS', COUNT(*) FROM users
-- UNION ALL SELECT 'ACTIVITY', COUNT(*) FROM activity
-- UNION ALL SELECT 'REGISTRATION', COUNT(*) FROM registration;
