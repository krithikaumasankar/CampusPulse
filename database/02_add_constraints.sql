-- =====================================================================
-- CampusPulse - Campus Opportunity and Achievement Management System
-- File    : 02_add_constraints.sql
-- Purpose : Adds the UNIQUE, CHECK and FOREIGN KEY constraints.
-- Run     : AFTER 01_create_tables.sql
--
-- WHAT EACH TYPE OF CONSTRAINT DOES
--   UNIQUE       - no two rows can have the same value (e.g. two users
--                  cannot share one e-mail address).
--   CHECK        - only the listed values are allowed (e.g. a role must
--                  be STUDENT, ADMIN or OFFICE_BEARER).
--   FOREIGN KEY  - a value must already exist in another table (e.g. a
--                  registration must belong to a real student).
--
-- PRIMARY KEY and NOT NULL rules are already part of 01_create_tables.sql.
-- Constraint rules follow Tables 3.1 to 3.12 of the project report.
--
-- No "ON DELETE CASCADE" is used. This matches the Java code: for
-- example, an activity that already has registrations cannot be
-- deleted, and the application tells the admin to set it to CLOSED.
-- =====================================================================


-- =====================================================================
-- A. UNIQUE CONSTRAINTS
-- =====================================================================

-- The e-mail address is used to log in, so it must be unique.
ALTER TABLE users
    ADD CONSTRAINT uq_users_email UNIQUE (email);

-- A register number / staff ID can belong to only one person.
ALTER TABLE student_details
    ADD CONSTRAINT uq_student_register_number UNIQUE (register_number);

ALTER TABLE office_bearer_details
    ADD CONSTRAINT uq_bearer_register_number UNIQUE (register_number);

ALTER TABLE admin_details
    ADD CONSTRAINT uq_admin_staff_id UNIQUE (staff_id);


-- =====================================================================
-- B. CHECK CONSTRAINTS  (allowed values)
-- =====================================================================

-- USERS
ALTER TABLE users
    ADD CONSTRAINT ck_users_role
    CHECK (role IN ('STUDENT', 'ADMIN', 'OFFICE_BEARER'));

-- ADMIN_DETAILS : the three kinds of admin
-- (designation may be empty, as in the report, so NULL is allowed)
ALTER TABLE admin_details
    ADD CONSTRAINT ck_admin_designation
    CHECK (designation IN ('HOD', 'IE_FACULTY', 'FACULTY_INCHARGE'));

-- ACTIVITY
ALTER TABLE activity
    ADD CONSTRAINT ck_activity_category
    CHECK (category IN ('HACKATHON', 'WORKSHOP', 'COMPETITION',
                        'INTERNSHIP', 'COLLEGE EVENT', 'COURSE'));

ALTER TABLE activity
    ADD CONSTRAINT ck_activity_status
    CHECK (status IN ('ACTIVE', 'CLOSED', 'CANCELLED'));

ALTER TABLE activity
    ADD CONSTRAINT ck_activity_approval
    CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'));

-- REGISTRATION
ALTER TABLE registration
    ADD CONSTRAINT ck_registration_status
    CHECK (registration_status IN ('REGISTERED', 'CANCELLED', 'COMPLETED'));

ALTER TABLE registration
    ADD CONSTRAINT ck_registration_attendance
    CHECK (attendance_status IN ('NOT_MARKED', 'PRESENT', 'ABSENT'));

-- STUDENT_RECORD : set by the IE Faculty when verifying a certificate
ALTER TABLE student_record
    ADD CONSTRAINT ck_record_verification
    CHECK (verification_status IN ('PENDING', 'APPROVED', 'REJECTED'));

-- CLUB_NOTICE
ALTER TABLE club_notice
    ADD CONSTRAINT ck_notice_approval
    CHECK (approval_status IN ('PENDING', 'APPROVED', 'REJECTED'));

-- CLUB_APPROVAL
ALTER TABLE club_approval
    ADD CONSTRAINT ck_approval_type
    CHECK (request_type IN ('ACTIVITY', 'NOTICE'));

ALTER TABLE club_approval
    ADD CONSTRAINT ck_approval_incharge
    CHECK (incharge_status IN ('PENDING', 'APPROVED', 'REJECTED'));

ALTER TABLE club_approval
    ADD CONSTRAINT ck_approval_hod
    CHECK (hod_status IN ('PENDING', 'APPROVED', 'REJECTED'));

ALTER TABLE club_approval
    ADD CONSTRAINT ck_approval_final
    CHECK (final_status IN ('PENDING', 'APPROVED', 'REJECTED'));


-- =====================================================================
-- C. FOREIGN KEY CONSTRAINTS  (relationships between tables)
-- =====================================================================

-- ----- The details tables hang from USERS (one-to-one) ---------------
ALTER TABLE student_details
    ADD CONSTRAINT fk_student_user
    FOREIGN KEY (user_id) REFERENCES users (user_id);

ALTER TABLE office_bearer_details
    ADD CONSTRAINT fk_bearer_user
    FOREIGN KEY (user_id) REFERENCES users (user_id);

ALTER TABLE admin_details
    ADD CONSTRAINT fk_admin_user
    FOREIGN KEY (user_id) REFERENCES users (user_id);

-- ----- REGISTRATION : which student registered for which activity ----
ALTER TABLE registration
    ADD CONSTRAINT fk_registration_student
    FOREIGN KEY (student_id) REFERENCES student_details (user_id);

ALTER TABLE registration
    ADD CONSTRAINT fk_registration_activity
    FOREIGN KEY (activity_id) REFERENCES activity (activity_id);

-- ----- STUDENT_RECORD : certificates and achievements ----------------
ALTER TABLE student_record
    ADD CONSTRAINT fk_record_student
    FOREIGN KEY (student_id) REFERENCES student_details (user_id);

ALTER TABLE student_record
    ADD CONSTRAINT fk_record_activity
    FOREIGN KEY (activity_id) REFERENCES activity (activity_id);

ALTER TABLE student_record
    ADD CONSTRAINT fk_record_verified_by
    FOREIGN KEY (verified_by) REFERENCES users (user_id);

-- ----- CLUB_APPROVAL : who asked and who decided ---------------------
ALTER TABLE club_approval
    ADD CONSTRAINT fk_approval_requested_by
    FOREIGN KEY (requested_by) REFERENCES users (user_id);

ALTER TABLE club_approval
    ADD CONSTRAINT fk_approval_incharge_by
    FOREIGN KEY (incharge_by) REFERENCES users (user_id);

ALTER TABLE club_approval
    ADD CONSTRAINT fk_approval_hod_by
    FOREIGN KEY (hod_by) REFERENCES users (user_id);

-- ----- Interests and skills belong to a student ----------------------
-- (Table 3.11 / 3.12 only say "FOREIGN KEY"; the student table is used
--  because these rows describe a student. The delete order in the Java
--  code - interests, skills, student details, user - works with this.)
ALTER TABLE student_interests
    ADD CONSTRAINT fk_interest_student
    FOREIGN KEY (user_id) REFERENCES student_details (user_id);

ALTER TABLE student_skills
    ADD CONSTRAINT fk_skill_student
    FOREIGN KEY (user_id) REFERENCES student_details (user_id);


-- =====================================================================
-- RELATIONSHIPS THAT ARE INTENTIONALLY NOT FOREIGN KEYS
-- (the project report does not define them, so they are not added)
--   * CLUB_NAME in ACTIVITY, CLUB_NOTICE, CLUB_APPROVAL,
--     OFFICE_BEARER_DETAILS and ADMIN_DETAILS is a plain text column
--     that holds a club name from the CLUB table / ClubData.java.
--   * CLUB_APPROVAL.REF_ID points to ACTIVITY or CLUB_NOTICE depending
--     on REQUEST_TYPE, so one foreign key cannot describe it.
-- =====================================================================


-- Check: list all constraints created for the CampusPulse tables.
-- SELECT table_name, constraint_name, constraint_type
--   FROM user_constraints
--  WHERE constraint_type IN ('P', 'U', 'C', 'R')
--    AND constraint_name NOT LIKE 'SYS_C%'
--  ORDER BY table_name, constraint_type, constraint_name;
