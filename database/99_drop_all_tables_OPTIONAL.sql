-- =====================================================================
-- #####################################################################
-- #                                                                   #
-- #   WARNING - DANGEROUS SCRIPT - READ BEFORE YOU RUN IT             #
-- #                                                                   #
-- #####################################################################
--
-- CampusPulse - 99_drop_all_tables_OPTIONAL.sql
--
-- WHAT THIS SCRIPT DOES
--   * It DELETES all 12 CampusPulse tables AND ALL THE DATA inside them
--     (users, activities, registrations, certificates, clubs, notices,
--     approvals, interests and skills).
--   * The deleted data CANNOT be recovered (PURGE skips the recycle bin).
--
-- WHEN YOU MUST NOT RUN IT
--   * DO NOT run it during the normal database setup.
--     The normal setup is only 01, 02, 03 (and 04 for checking).
--   * DO NOT run it on a database that holds real project data.
--   * DO NOT run it if you are not sure which schema you are connected to.
--
-- WHEN YOU MAY RUN IT
--   * ONLY when you intentionally want to reset a TEST database and
--     start again from scratch.
--   * Before running it, check the connected user with:
--         SHOW USER
--     The tables of THAT user will be dropped.
--
-- AFTER RUNNING IT
--   Run 01_create_tables.sql, 02_add_constraints.sql and
--   03_insert_sample_data.sql again, in that order.
--
-- NOTES
--   * The tables are dropped child tables first, so foreign keys do not
--     block the drop.
--   * If a table does not exist, Oracle shows ORA-00942 for that line.
--     This is harmless; the remaining lines still run.
-- =====================================================================

DROP TABLE student_skills          PURGE;
DROP TABLE student_interests       PURGE;
DROP TABLE club_approval           PURGE;
DROP TABLE club_notice             PURGE;
DROP TABLE student_record          PURGE;
DROP TABLE registration            PURGE;
DROP TABLE admin_details           PURGE;
DROP TABLE office_bearer_details   PURGE;
DROP TABLE student_details         PURGE;
DROP TABLE activity                PURGE;
DROP TABLE club                    PURGE;
DROP TABLE users                   PURGE;
