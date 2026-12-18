# CampusPulse – Database

## 1. Introduction

**CampusPulse – Campus Opportunity and Achievement Management System** is a Java Swing desktop application. This folder contains the SQL scripts that create and prepare its database.

The database stores:

- user accounts and roles (Student, Office Bearer, Admin);
- student, office bearer and faculty details;
- opportunities and club activities;
- student registrations for activities;
- certificates and achievements, and their verification;
- clubs, club notices, and the two-level approval (Faculty In-charge and HOD) of club requests.

Certificate, poster and notice **files are not stored in the database**. Only their file paths are stored.

The table design follows **Chapter 3.5 (Tables 3.1 to 3.12)** of the project report.

## 2. Database technology

| Item | Details |
|------|---------|
| Database | Oracle Database (version **12c or later**, because the scripts use identity columns) |
| Language | Oracle SQL |
| Connection | JDBC (Oracle thin driver), service name `orcl` on `localhost:1521`, as set in `DBCConnection.java` |
| Tools | SQL*Plus or Oracle SQL Developer |

## 3. Files in this folder

| File | Purpose |
|------|---------|
| `01_create_tables.sql` | Creates the 12 tables (columns, data types, `NOT NULL`, defaults, auto-generated IDs, primary keys). |
| `02_add_constraints.sql` | Adds the `UNIQUE`, `CHECK` and `FOREIGN KEY` constraints. |
| `03_insert_sample_data.sql` | Inserts the club list (reference data) and a small set of **dummy testing records**. |
| `04_useful_queries.sql` | Read-only queries for checking the structure and the data. |
| `99_drop_all_tables_OPTIONAL.sql` | **Dangerous reset script. Not part of the setup.** See [section 9](#9-warning-optional-deletion-script). |

## 4. Tables and their purposes

| # | Table | Report table | Purpose |
|---|-------|--------------|---------|
| 1 | `USERS` | 3.1 | Login details and role of every user (e-mail, password hash, role, security question and answer). |
| 2 | `STUDENT_DETAILS` | 3.2 | Academic details of students. Office Bearers also have a row here. |
| 3 | `OFFICE_BEARER_DETAILS` | 3.3 | Club and position of an Office Bearer. |
| 4 | `ADMIN_DETAILS` | 3.4 | Faculty details and admin category: `HOD`, `IE_FACULTY` or `FACULTY_INCHARGE`. |
| 5 | `ACTIVITY` | 3.5 | Opportunities and club activities, with status and approval status. |
| 6 | `REGISTRATION` | 3.6 | A student's registration for an activity, with registration and attendance status. |
| 7 | `STUDENT_RECORD` | 3.7 | Certificates and achievements uploaded by students, with verification status. |
| 8 | `CLUB` | 3.8 | The clubs of the college and their descriptions. |
| 9 | `CLUB_NOTICE` | 3.9 | Notices posted by clubs. |
| 10 | `CLUB_APPROVAL` | 3.10 | Two-level approval of club activities and notices. |
| 11 | `STUDENT_INTERESTS` | 3.11 | Interests chosen by a student (one row per interest). |
| 12 | `STUDENT_SKILLS` | 3.12 | Skills chosen by a student (one row per skill). |

## 5. Keys and relationships

### Primary keys

| Table | Primary key |
|-------|-------------|
| `USERS` | `USER_ID` (auto-generated) |
| `STUDENT_DETAILS` | `USER_ID` |
| `OFFICE_BEARER_DETAILS` | `USER_ID` |
| `ADMIN_DETAILS` | `USER_ID` |
| `ACTIVITY` | `ACTIVITY_ID` (auto-generated) |
| `REGISTRATION` | `REGISTRATION_ID` (auto-generated) |
| `STUDENT_RECORD` | `RECORD_ID` (auto-generated) |
| `CLUB` | `CLUB_NAME` |
| `CLUB_NOTICE` | `NOTICE_ID` (auto-generated) |
| `CLUB_APPROVAL` | `REQUEST_ID` (auto-generated) |
| `STUDENT_INTERESTS` | `USER_ID` + `INTEREST` |
| `STUDENT_SKILLS` | `USER_ID` + `SKILL` |

### Foreign keys

| Child table.column | Parent table.column |
|--------------------|---------------------|
| `STUDENT_DETAILS.USER_ID` | `USERS.USER_ID` |
| `OFFICE_BEARER_DETAILS.USER_ID` | `USERS.USER_ID` |
| `ADMIN_DETAILS.USER_ID` | `USERS.USER_ID` |
| `REGISTRATION.STUDENT_ID` | `STUDENT_DETAILS.USER_ID` |
| `REGISTRATION.ACTIVITY_ID` | `ACTIVITY.ACTIVITY_ID` |
| `STUDENT_RECORD.STUDENT_ID` | `STUDENT_DETAILS.USER_ID` |
| `STUDENT_RECORD.ACTIVITY_ID` | `ACTIVITY.ACTIVITY_ID` |
| `STUDENT_RECORD.VERIFIED_BY` | `USERS.USER_ID` |
| `CLUB_APPROVAL.REQUESTED_BY` | `USERS.USER_ID` |
| `CLUB_APPROVAL.INCHARGE_BY` | `USERS.USER_ID` |
| `CLUB_APPROVAL.HOD_BY` | `USERS.USER_ID` |
| `STUDENT_INTERESTS.USER_ID` | `STUDENT_DETAILS.USER_ID` |
| `STUDENT_SKILLS.USER_ID` | `STUDENT_DETAILS.USER_ID` |

> The report only says "FOREIGN KEY" for the last two rows and does not name the parent table. `STUDENT_DETAILS` was chosen because these rows describe a student. Please confirm this choice.

### Unique constraints

`USERS.EMAIL`, `STUDENT_DETAILS.REGISTER_NUMBER`, `OFFICE_BEARER_DETAILS.REGISTER_NUMBER` and `ADMIN_DETAILS.STAFF_ID`.

### Relationship diagram

```mermaid
erDiagram
    USERS ||--o| STUDENT_DETAILS : "has (user_id)"
    USERS ||--o| OFFICE_BEARER_DETAILS : "has (user_id)"
    USERS ||--o| ADMIN_DETAILS : "has (user_id)"
    STUDENT_DETAILS ||--o{ REGISTRATION : "registers (student_id)"
    ACTIVITY ||--o{ REGISTRATION : "receives (activity_id)"
    STUDENT_DETAILS ||--o{ STUDENT_RECORD : "uploads (student_id)"
    ACTIVITY |o--o{ STUDENT_RECORD : "optional (activity_id)"
    USERS |o--o{ STUDENT_RECORD : "verified_by"
    USERS |o--o{ CLUB_APPROVAL : "requested_by / incharge_by / hod_by"
    STUDENT_DETAILS ||--o{ STUDENT_INTERESTS : "chooses (user_id)"
    STUDENT_DETAILS ||--o{ STUDENT_SKILLS : "has (user_id)"
```

### Links that are not foreign keys

The project report does not define these as foreign keys, so they were not added:

- `CLUB_NAME` in `ACTIVITY`, `CLUB_NOTICE`, `CLUB_APPROVAL`, `OFFICE_BEARER_DETAILS` and `ADMIN_DETAILS` is a plain text column that holds a club name from `CLUB`.
- `CLUB_APPROVAL.REF_ID` holds the ID of an activity **or** a notice (depending on `REQUEST_TYPE`), so one foreign key cannot describe it.

### Other design points

- No `ON DELETE CASCADE` is used. An activity or student that still has related rows cannot be deleted.
- `REGISTRATION` has no unique constraint on `(STUDENT_ID, ACTIVITY_ID)`, because a student whose registration was `CANCELLED` may register again.

## 6. Script execution order

Run the scripts **in this order**, in an **empty schema**, one time each:

| Step | File | Notes |
|------|------|-------|
| 1 | `01_create_tables.sql` | Creates the tables. |
| 2 | `02_add_constraints.sql` | Needs step 1. |
| 3 | `03_insert_sample_data.sql` | Needs steps 1 and 2. Run only once. |
| 4 | `04_useful_queries.sql` | Optional. Read-only. Needs steps 1 and 2. |

> **Which schema?** The tables are created in the schema of the user you are connected as. Use the **same Oracle user that is configured in `DBCConnection.java`**, otherwise the application will not find the tables.

## 7. How to run the scripts

### Option A – SQL*Plus

1. Open a command prompt **in this `database` folder**, so the `@` commands can find the files.
2. Connect. SQL*Plus asks for the password, so it is never written in a file:
   ```
   sqlplus your_username@//localhost:1521/orcl
   ```
3. Confirm the connected user:
   ```
   SQL> SHOW USER
   ```
4. Run the scripts in order:
   ```
   SQL> @01_create_tables.sql
   SQL> @02_add_constraints.sql
   SQL> @03_insert_sample_data.sql
   SQL> @04_useful_queries.sql
   ```
5. Check the result:
   ```
   SQL> SELECT table_name FROM user_tables ORDER BY table_name;
   ```
   You should see 12 tables.

### Option B – Oracle SQL Developer

1. Create a connection: **Hostname** `localhost`, **Port** `1521`, **Service name** `orcl`, and your own user name and password.
2. Open `01_create_tables.sql` with **File → Open** and select your connection.
3. Click **Run Script** (or press **F5**) so that **all** statements run.
4. Repeat for `02_add_constraints.sql` and `03_insert_sample_data.sql`.
5. For `04_useful_queries.sql`, either press **F5** to run everything, or click inside **one** query and press **Ctrl + Enter**.
   The values used by the queries (student ID, club name, and so on) are set in the `DEFINE` lines at the top of the file. Change them to test other values.

## 8. Sample data

- **Part A** of `03_insert_sample_data.sql` is the list of 34 clubs, taken from `ClubData.java`. It is **reference data**, not test data. The club pages read `CLUB.DESCRIPTION`.
- **Parts B to J** are **dummy testing data only**. You can recognise them easily:
  - e-mail addresses end with `@example.com`;
  - names, titles, register numbers and staff IDs start with `Sample` / `SAMPLE`;
  - phone numbers are the fake numbers `0000000001` to `0000000007`.
- The sample data contains **no real personal information, no real passwords and no credentials**.
- The sample users have a placeholder instead of a password hash, so they **cannot log in**. To test the login, create an account with the **Register** screen of the application.
- File paths in the sample records are examples only. The files do not exist.
- `04_useful_queries.sql` (section 9) has queries that list the sample records.
- The sample records were checked against the primary-key, unique, check and foreign-key rules of these scripts (see section 11).

## 9. Warning: optional deletion script

`99_drop_all_tables_OPTIONAL.sql` **deletes all 12 CampusPulse tables and all the data in them. The data cannot be recovered.**

- It is **not part of the normal setup**. Do not run it when installing the database.
- Do not run it on a database that holds real data.
- Use it **only** when you intentionally want to reset a **test** database.
- Before using it, run `SHOW USER` to be sure you are connected to the correct schema.
- After using it, run steps 1 to 3 of section 6 again.

## 10. Security considerations

### Passwords

The Java code hashes passwords with PBKDF2 (`PasswordUtil.java`), and `USERS.PASSWORD_HASH` stores the hash only. No scripts in this folder contain a real password.

### Security answer – current limitation

`USERS.SECURITY_ANSWER` is stored as **plain text**. It is **not hashed**.

- `Register.java` saves the answer exactly as the user typed it.
- `ForgotPassword.java` reads the stored text and compares it with the typed answer, ignoring upper/lower case.

Why this is a risk:

- Anyone who can read the table (for example through a database backup or an administrator account) can read every answer.
- The answer can be used to reset the account password.
- Users often use the same answers on other websites.

**Recommendation:** store security answers as hashes, in the same way as passwords.

This has **not** been done in the current project. These are the changes that would be needed (they must be made by the project team; nothing was changed here):

1. **Registration** (`Register.java`): before saving, clean the answer (remove spaces at both ends and convert to lower case), then hash it with `PasswordUtil.hash(...)`.
2. **Forgot password** (`ForgotPassword.java`): replace the plain comparison with `PasswordUtil.verify(...)`, using the same cleaned answer.
3. **Existing accounts:** answers that are already saved as plain text must be converted once (for example with a small one-time Java program), or the users must set a new answer. A hash cannot be created with SQL alone.
4. **Database structure:** no change is needed. With the current `PasswordUtil` settings a hash is about 83 characters, and `SECURITY_ANSWER` allows 200.

Because the comparison would then be done on a hash, the answer must be cleaned in exactly the same way when it is saved and when it is checked.

### Database credentials

- `DBCConnection.java` contains the database user name and password. **Never upload real credentials to GitHub.** Keep placeholders in the repository.
- Do not run the application with an administrator account (such as `SYSTEM` or `SYS`). Create a separate user with only the rights the application needs.
- None of the scripts in this folder contains a user name, password or connection secret.

### Other points

- Only file **paths** are stored for certificates and notices. Keep the upload folders protected.
- Do not use real student or faculty data for testing. Use the dummy data of `03_insert_sample_data.sql`.

## 11. Compatibility status (please read)

**JDBC compatibility with the Java application still needs to be verified.**

What has been done:

- The table and column definitions follow the project report (Tables 3.1 to 3.12).
- The SQL text inside the Java source files that were provided (`campuspulse.zip`) was read and compared with the column names in these scripts. No column name in a query was missing from the scripts. This was a **reading check only**.
- The scripts were parsed with an Oracle SQL parser, and the creation, constraint and sample-data steps were run in a **test database of a different kind (not Oracle)** to check keys, constraints and sample data.

What has **not** been done:

- The scripts have **not been run on a real Oracle database**.
- The Java application has **not been run** against a database built from these scripts.
- Some queries in the Java code are built at run time (for example the table name for interests and skills, and the `INCHARGE`/`HOD` column names in club approval). Their names were taken from the code, but they have not been tested.

Please run the application after creating the database and test each screen (register, login, activities, registrations, certificates, club approval).

## 12. Troubleshooting common errors

| Error | Usual cause | What to do |
|-------|-------------|------------|
| `ORA-01017: invalid username/password` | Wrong user name or password. | Check the login details. |
| `ORA-12541: no listener` | The Oracle listener is not running. | Start the Oracle database and listener services. |
| `ORA-12514` (listener does not know the service) | Wrong service name. | Use the service name from your JDBC URL (`orcl`) and check it with `lsnrctl status`. |
| `ORA-01031: insufficient privileges` or `ORA-01950: no privileges on tablespace` | The user cannot create tables or has no space quota. | Ask the database administrator to grant `CREATE TABLE` and a quota on the tablespace. |
| `ORA-00955: name is already used by an existing object` | The table already exists (script run twice). | Do not run `01` again. To start again on a **test** database only, see section 9. |
| Syntax error near `GENERATED BY DEFAULT AS IDENTITY` | Oracle version older than 12c. | Use Oracle Database 12c or later. |
| `ORA-00942: table or view does not exist` | `01` was not run, scripts ran out of order, or you are connected to a different user. | Run `SHOW USER`, then run the scripts in the order of section 6. |
| `ORA-02264: name already used by an existing constraint` or `ORA-02261` / `ORA-02275` | `02` was run twice. | Do not run `02` again. |
| `ORA-00001: unique constraint violated` | `03` was run twice (clubs, e-mails or register numbers already exist), or a duplicate e-mail/register number was entered. | Run `03` only once. |
| `ORA-02290: check constraint violated` | A value is not in the allowed list (for example a wrong role or status). | Use one of the allowed values listed in `02_add_constraints.sql`. |
| `ORA-02291: integrity constraint violated – parent key not found` | A row refers to a student, user or activity that does not exist. | Insert the parent row first. |
| `ORA-02292: integrity constraint violated – child record found` | A row cannot be deleted because other rows use it. | Delete the related rows first, or set an activity to `CLOSED` instead. |
| `ORA-12899: value too large for column` | The text is longer than the column size. | Shorten the text. |
| `ORA-01400: cannot insert NULL` | A required (`NOT NULL`) column has no value. | Give a value for that column. |
| SQL*Plus asks `Enter value for ...` | A script line contains `&` followed by a name. | Run `04_useful_queries.sql` as it is (it defines its values first). |
| Application shows "table or view does not exist" | The tables were created in a different user's schema. | Create them with the same user that `DBCConnection.java` uses. |

## 13. Known limitations of the current Java code (not changed)

These were found while reading the Java code. No Java code or table design was changed.

1. **Deleting an Office Bearer, or a student who is also an Office Bearer, fails.** `Register.java` saves an Office Bearer in `USERS`, `STUDENT_DETAILS`, `STUDENT_INTERESTS`, `STUDENT_SKILLS` and `OFFICE_BEARER_DETAILS`. `OfficeBearersPage` deletes only `OFFICE_BEARER_DETAILS` and `USERS`, and `StudentsPage` deletes only the student rows and `USERS`. The foreign keys block both deletes.
2. `STUDENT_DETAILS.INTERESTS` (in the report) is not used by the Java code. Interests are stored in `STUDENT_INTERESTS`.
3. `AdminPage.java` has unused helper methods (`getNextUserId` and `makePasswordHash` using SHA-256). They do not match the rest of the application and should not be used.
