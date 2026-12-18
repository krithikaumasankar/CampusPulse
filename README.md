# CampusPulse

### Campus Opportunity and Achievement Management System

*A centralized desktop application that helps students discover campus opportunities, participate in activities, and maintain their achievements — all in one place.*

<p align="center">
  <img src="https://img.shields.io/badge/Java%20Swing-Desktop%20UI-orange?style=for-the-badge&logo=java&logoColor=white" alt="Java Swing"/>
  <img src="https://img.shields.io/badge/Oracle-Database-F80000?style=for-the-badge&logo=oracle&logoColor=white" alt="Oracle Database"/>
  <img src="https://img.shields.io/badge/JDBC-Connectivity-007396?style=for-the-badge&logo=java&logoColor=white" alt="JDBC"/>
</p>

---

## 📌 Table of Contents

- [About the Project](#-about-the-project)
- [Problem Statement](#-problem-statement)
- [Objectives](#-objectives)
- [Key Features](#-key-features)
- [Application Preview](#-application-preview)
- [User Modules](#-user-modules)
- [Club Activity Approval Workflow](#-club-activity-approval-workflow)
- [Technology Stack](#-technology-stack)
- [System Architecture](#-system-architecture)
- [Database Overview](#-database-overview)
- [Security](#-security)
- [Project Structure](#-project-structure)
- [Running the Project](#-running-the-project)
- [Future Enhancements](#-future-enhancements)
- [Project Team](#-project-team)

---

## 🌟 About the Project

**CampusPulse** is a Java-based desktop application designed to organize campus opportunities and student achievements through a centralized platform.

In many colleges, information about hackathons, workshops, club activities, competitions, and other opportunities is shared through different communication channels. As a result, students may miss important updates or find it difficult to track their participation and achievements.

CampusPulse addresses this problem by bringing these activities together in one application. It provides separate functionalities for Students, Office Bearers, and Admins, with role-based access to relevant features.

## 🎯 Problem Statement

Students often receive information about campus events and opportunities through multiple channels. This makes it difficult to identify relevant activities, keep track of registrations, and maintain records of achievements.

A centralized system is needed to organize these details and simplify the process of managing campus activities.

## 🎯 Objectives

- Provide a centralized platform for campus opportunities and activities.
- Help students discover and register for relevant activities.
- Allow students to maintain their achievements and certificate records.
- Enable Office Bearers to submit activities for their respective clubs.
- Provide an approval process for club-related activity requests.
- Help administrators manage student information, activities, registrations, and records.

## ✨ Key Features

| Feature | Description |
|---|---|
| Role-Based Login | Separate access for Students, Office Bearers, and Admins. |
| Opportunity Management | Centralized access to campus opportunities and activities. |
| Activity Registration | Students can register for available activities. |
| Achievement Records | Students can maintain their achievement and certificate details. |
| Club-Based Submission | Office Bearers can submit activities only for their assigned clubs. |
| Approval Workflow | Club activity requests go through Faculty In-charge and HOD approval. |
| Administrative Management | Admins can manage students, activities, registrations, and records. |

## 🖥️ Application Preview

The following screenshots provide a glimpse of the CampusPulse application and its role-based dashboards.

### Student Dashboard

<p align="center">
  <img src="screenshots/Student_Dashboard.png" alt="CampusPulse Student Dashboard" width="100%"/>
</p>

### Opportunities and Activities

<p align="center">
  <img src="screenshots/Opportunities_Activities_Page.png" alt="Opportunities and Activities Page" width="100%"/>
</p>

### Office Bearer Dashboard

<p align="center">
  <img src="screenshots/Office_Bearer_Dashboard.png" alt="CampusPulse Office Bearer Dashboard" width="100%"/>
</p>

### Admin Dashboard

<p align="center">
  <img src="screenshots/Admin_Dashboard.png" alt="CampusPulse Admin Dashboard" width="100%"/>
</p>

*Explore the [screenshots folder](screenshots/) to view all 18 application screenshots.*

## 👥 User Modules

### 🎓 Student

- View available opportunities and activities.
- Explore relevant campus events.
- Register for activities.
- View personal registrations.
- Maintain achievements and certificates.
- Manage profile information and interests.

### 🏢 Office Bearer

Office Bearers have student-level access along with additional club-management responsibilities.

- Access student functionalities.
- Submit activities and notices for their assigned club only.
- Manage activities submitted by their club.
- Track approval status and remarks.
- View relevant registration information.

### 🛡️ Admin

The application supports administrative responsibilities through different admin categories.

| Admin Category | Main Responsibility |
|---|---|
| IE Faculty | Manage student and Office Bearer information, activities, registrations, and certificate verification. |
| Faculty In-charge | Review and approve club activity requests at the first level. |
| HOD | Provide the final approval for club activity requests. |

## 🔄 Club Activity Approval Workflow

CampusPulse includes a two-level approval process for activities and notices submitted by Office Bearers.

```text
Office Bearer
      |
      v
Submit Club Activity / Notice
      |
      v
Faculty In-charge Review
      |
      v
   Approved?
    /     \
   No     Yes
   |       |
   v       v
Remarks  HOD Review
Sent       |
           v
        Approved?
         /     \
        No     Yes
        |       |
        v       v
      Remarks  Activity
      Sent     Published
                  |
                  v
            Visible to Students
```

This process ensures that club-related activities are reviewed before being made available to students.

## 🧰 Technology Stack

<p align="center">
  <img src="https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white" alt="Java"/>
  <img src="https://img.shields.io/badge/Oracle-F80000?style=flat-square&logo=oracle&logoColor=white" alt="Oracle"/>
  <img src="https://img.shields.io/badge/Eclipse-2C2255?style=flat-square&logo=eclipseide&logoColor=white" alt="Eclipse"/>
</p>

| Technology | Purpose |
|---|---|
| Java | Core application development |
| Java Swing | Desktop graphical user interface |
| Oracle Database | Data storage and management |
| JDBC | Database connectivity |
| Eclipse IDE | Development environment |
| PBKDF2 | Password hashing |

## 🏗️ System Architecture

CampusPulse follows a simple layered architecture.

```mermaid
flowchart TD
    A["User Interface<br/>Java Swing"] --> B["Application Logic<br/>Java"]
    B --> C["Database Connectivity<br/>JDBC"]
    C --> D[("Oracle Database")]
```

### Architecture Components

1. **User Interface:** Provides screens and forms for Students, Office Bearers, and Admins.
2. **Application Logic:** Handles authentication, role-based operations, activity management, and validations.
3. **Database Connectivity:** Uses JDBC to communicate with the Oracle database.
4. **Database:** Stores user details, activities, registrations, and student records.

## 🗄️ Database Overview

The application uses Oracle Database to store and manage its information.

The main database areas include:

| Database Area | Purpose |
|---|---|
| User Details | Stores common user information and login details. |
| Student Details | Stores student-specific information. |
| Office Bearer Details | Stores club and designation details. |
| Admin Details | Stores administrator information and roles. |
| Activities | Stores activity and opportunity details. |
| Registrations | Maintains student activity registrations. |
| Student Records | Maintains achievement and certificate records. |
| Surveys | Supports survey-related data structures. |

*Refer to the [database folder](database/) for the SQL scripts and database documentation.*

## 🔐 Security

- Role-based access to application features.
- Password hashing using PBKDF2.
- Input validation during registration and login.
- JDBC-based database connectivity.

## 📁 Project Structure

```text
CampusPulse/
│
├── database/
│   ├── 01_create_tables.sql
│   ├── 02_add_constraints.sql
│   ├── 03_insert_sample_data.sql
│   ├── 04_useful_queries.sql
│   ├── 99_drop_all_tables_OPTIONAL.sql
│   └── README.md
│
├── docs/
│   ├── Project_Report.pdf
│   ├── Class_Diagram.png
│   ├── Use_Case_Diagram.png
│   ├── Functional_Decomposition_Diagram.png
│   ├── System_Flowchart.png
│   └── README.md
│
├── screenshots/
│   ├── Application screenshots
│   └── README.md
│
├── src/
│   ├── campuspulse/
│   │   └── Java source files
│   └── images/
│       └── Application image resources
│
├── .gitignore
└── README.md
```

## ▶️ Running the Project

### Prerequisites

Make sure the following are available:

- Java Development Kit (JDK)
- Eclipse IDE
- Oracle Database
- Oracle JDBC driver

### Setup Steps

1. Download the project ZIP from this GitHub repository using the **Code → Download ZIP** option.
2. Extract the downloaded ZIP file.
3. Open Eclipse IDE.
4. Select **File → Import → Existing Projects into Workspace**.
5. Choose the extracted project folder and complete the import.
6. Configure your Oracle database connection details in the project.
7. Ensure the Oracle JDBC driver is added to the project's build path.
8. Execute the required database SQL scripts in the correct order.
9. Run the application's main class from Eclipse.

**Important:** Configure your own database connection details before running the application. Do not upload real database passwords or other credentials to GitHub.

## 🚀 Future Enhancements

- Email notifications for newly published opportunities.
- Advanced opportunity filtering based on student interests.
- Improved reporting and analytics.
- Expanded survey management features.
- Additional dashboard customization.

## 👩‍💻 Project Team

**Krithika U**  
**Priyadarshini S**

Department of Computer Science and Engineering  
Mepco Schlenk Engineering College, Sivakasi.

**Implementation and GitHub Documentation:** Krithika U

---

<p align="center">
  <b>CampusPulse</b>
  <br/>
  <i>Bringing Campus Opportunities Together</i>
</p>
