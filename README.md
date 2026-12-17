# CampusPulse
### Campus Opportunity and Achievement Management System

**Bringing Campus Opportunities, Activities and Student Achievements Together.**

---

## 1. About the Project

CampusPulse is a Java-based desktop application developed to centralize campus opportunities, activities, event registrations and student achievements in a single platform.

In colleges, information about hackathons, workshops, competitions, club activities and other opportunities is often shared through different communication channels. Students may find it difficult to identify relevant opportunities, keep track of registration deadlines and maintain records of their participation and certificates.

CampusPulse addresses this problem by providing a centralized platform where students can explore opportunities, register for activities and maintain their achievement records.

The system provides separate functionalities for three user roles: **Student, Office Bearer and Admin**, ensuring organized access and efficient management of campus activities.

## 2. Problem Statement

Students receive information about various campus opportunities through multiple emails and communication channels. This makes it difficult to:

- Identify opportunities relevant to their interests and academic year.
- Keep track of event details and registration deadlines.
- Maintain records of registered activities and participation.
- Store and access certificates and achievements in one place.
- Receive organized information about club activities.

CampusPulse aims to simplify these activities through a centralized and role-based management system.

## 3. Objectives

- Provide a centralized platform for campus opportunities and activities.
- Help students discover and register for relevant events.
- Maintain student registration and participation records.
- Organize certificates and achievement details.
- Enable Office Bearers to manage their respective club activities.
- Provide faculty with facilities to manage activities and verify achievements.
- Introduce a structured approval mechanism for club-related requests.

## 4. Modules and Key Features

### 4.1 Student Module

The Student Module allows students to access and manage campus-related opportunities and personal achievements.

Key functionalities:

- Student registration and login.
- Personalized student dashboard.
- Browse and explore opportunities and activities.
- View activity details and registration deadlines.
- Register for available activities.
- Track personal registrations.
- Upload certificates and achievement details.
- View certificate verification status.
- Manage personal profile and interests.

### 4.2 Office Bearer Module

The Office Bearer Module provides additional club management facilities while retaining the common student functionalities.

Key functionalities:

- Access student dashboard functionalities.
- Manage activities and notices for the assigned club.
- Submit club activities and announcements.
- View submitted activity details.
- Track approval status and faculty remarks.

**Club-specific restriction:** An Office Bearer can create and manage activities only for the club assigned during registration. They cannot publish activities on behalf of other clubs.

### 4.3 Admin Module

The Admin Module provides administrative facilities for managing students, activities, certificates and club-related requests.

It includes the following responsibilities:

**IE Faculty**
- Manage student and Office Bearer records.
- Manage campus activities.
- View activity registrations and participation details.
- Verify student certificates and achievements.
- Approve or reject submitted certificates with remarks.

**Faculty In-charge**
- Review club activity and notice requests.
- Approve or reject submitted requests.
- Provide remarks for the submitted requests.

**Head of the Department (HOD)**
- Review requests forwarded after Faculty In-charge approval.
- Provide the final approval or rejection.
- Add remarks regarding club requests.

## 5. Unique Feature – Two-Level Club Approval

One of the important features of CampusPulse is its structured approval process for club activities and notices.

Unlike a basic event management system where club activities can be published directly, CampusPulse introduces two levels of faculty verification.

**Approval Process:**

1. The Office Bearer submits an activity or notice for their assigned club.
2. The request is forwarded to the Faculty In-charge.
3. The Faculty In-charge reviews and approves or rejects the request.
4. Approved requests are forwarded to the HOD.
5. The HOD performs the final review.
6. Only requests approved at both levels become available to students.

This process helps maintain proper faculty supervision and organized club activity management.

## 6. Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Graphical User Interface | Java Swing |
| Database | Oracle Database |
| Database Connectivity | JDBC |
| Password Hashing | PBKDF2 |
| Development Environment | Eclipse IDE |

## 7. System Architecture

CampusPulse follows a layered desktop application architecture in which the user interface communicates with the application logic, which interacts with the Oracle database through JDBC.

```text
          USER
            |
            v
      JAVA SWING
      USER INTERFACE
            |
            v
    APPLICATION LOGIC
            |
            v
          JDBC
            |
            v
     ORACLE DATABASE
```

### Architecture Components

- **Presentation Layer:** Provides the graphical interface using Java Swing.
- **Application Layer:** Handles user authentication, validations, activity management and other application operations.
- **Database Connectivity Layer:** Uses JDBC to communicate with Oracle Database.
- **Database Layer:** Stores user details, academic information, activities, registrations and achievement records.

## 8. Database Management

CampusPulse uses Oracle Database to maintain structured information about users and application activities.

The database includes separate tables for:

- User information.
- Student details.
- Office Bearer details.
- Admin details.
- Activities and registrations.
- Student records and achievements.
- Club-related information and approval records.

Primary keys and foreign keys are used to maintain relationships between relevant records.

## 9. Security Features

- Password hashing using PBKDF2.
- Role-based authentication and access control.
- Validation of user registration details.
- Duplicate email and register number checking.
- Password confirmation and minimum-length validation.
- Security question-based password recovery.

## 10. Installation and Execution

### Prerequisites

Before running the application, ensure that the following are available:

- Java Development Kit (JDK).
- Eclipse IDE.
- Oracle Database.
- Oracle JDBC Driver.

### Setup Instructions

1. Download or clone the CampusPulse repository.

   ```bash
   git clone https://github.com/YOUR-USERNAME/CampusPulse.git
   ```

2. Open Eclipse IDE.

3. Import the downloaded project into Eclipse.

4. Configure the Oracle database connection in the database connection class.

5. Add the Oracle JDBC driver to the project's build path.

6. Execute the provided SQL scripts to create the required database tables.

7. Configure the database connection credentials securely.

8. Run the application's main class to launch CampusPulse.

## 11. Future Enhancements

The following features can be considered for future development:

- Survey creation and response management.
- Email notifications for important deadlines and approvals.
- Advanced activity filtering based on student interests.
- Web-based and mobile application support.
- Enhanced reporting and participation analytics.

## 12. Project Team

**Project Contributors**

- Krithika U
- Priyadharshini S

**Department of Computer Science and Engineering**  
Mepco Schlenk Engineering College, Sivakasi.

## 13. Project Information

| Detail | Information |
|---|---|
| Project Name | CampusPulse |
| Project Type | Academic Mini Project |
| Course Code | 23CS354 |
| Academic Year | 2026–2027 |
| Semester | Third Semester |
| Programming Language | Java |
| Database | Oracle |

---

<p align="center">

**CampusPulse**

*Centralizing Opportunities. Organizing Activities. Celebrating Achievements.*

</p>
