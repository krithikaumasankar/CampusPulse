# CampusPulse
### Campus Opportunity & Achievement Management System

<p align="center">
  <strong>Discover Opportunities. Manage Activities. Celebrate Achievements.</strong>
</p>

<p align="center">
  A centralized, role-based desktop application designed to bring campus opportunities, club activities, event registrations and student achievements together.
</p>

<p align="center">
  ![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
  ![Java Swing](https://img.shields.io/badge/GUI-Java%20Swing-4472C4?style=flat-square)
  ![Oracle](https://img.shields.io/badge/Database-Oracle-F80000?style=flat-square&logo=oracle&logoColor=white)
  ![JDBC](https://img.shields.io/badge/Connectivity-JDBC-356AC3?style=flat-square)
  ![Project](https://img.shields.io/badge/Type-Academic%20Mini%20Project-239B75?style=flat-square)
</p>

---

## Contents

| Section | Description |
|:---|:---|
| [About CampusPulse](#-about-campuspulse) | Project introduction |
| [Problem Statement](#-problem-statement) | The problem addressed |
| [Objectives](#-objectives) | Project goals |
| [Core Modules](#-core-modules) | Student, Office Bearer and Admin |
| [Key Highlight](#-key-highlight) | Two-level club approval |
| [Technology Stack](#-technology-stack) | Tools and technologies |
| [System Architecture](#-system-architecture) | Application structure |
| [Database Overview](#-database-overview) | Data organization |
| [Security](#-security) | Authentication and protection |
| [Installation](#-installation-and-setup) | How to run the application |
| [Future Enhancements](#-future-enhancements) | Planned improvements |
| [Project Team](#-project-team) | Contributors and academic details |

---

## 📌 About CampusPulse

CampusPulse is a Java-based desktop application developed to simplify the way students discover and manage campus-related opportunities and achievements.

In colleges, information about hackathons, workshops, internships, competitions and club activities is often distributed through different emails and communication channels. As a result, students may miss relevant opportunities, overlook registration deadlines or struggle to maintain records of their participation and certificates.

CampusPulse addresses this challenge through a centralized platform that helps students explore opportunities, register for activities and maintain their achievement records.

The application provides three role-based modules:

- **Student** – Explore opportunities and manage achievements.
- **Office Bearer** – Manage activities and notices for the assigned club.
- **Admin** – Manage students, activities, certificates and approval processes.

## 🎯 Problem Statement

Campus-related information is frequently scattered across multiple communication channels, making it difficult for students and faculty to organize and manage opportunities effectively.

CampusPulse aims to reduce this difficulty by bringing important campus activities and student achievement records into one structured desktop application.

## 🎯 Objectives

- Centralize campus opportunities, events and activities.
- Help students discover and register for relevant opportunities.
- Maintain activity registration and participation records.
- Organize student certificates and achievements.
- Enable Office Bearers to manage their respective club activities.
- Provide faculty with facilities to manage activities and verify achievements.
- Establish a structured approval process for club-related requests.

---

## 🧩 Core Modules

### 01. Student Module
*Explore opportunities and keep track of achievements.*

Students can use the platform to discover campus activities and maintain their participation records.

**Functionalities**

- Student registration and login.
- Personalized student dashboard.
- Browse and search campus opportunities.
- Filter activities by category.
- View activity details and registration deadlines.
- Register for available activities.
- Track personal registrations.
- Upload certificates and achievement details.
- View certificate verification status.
- Manage personal profile and interests.

### 02. Office Bearer Module
*Manage club activities with organized faculty supervision.*

Office Bearers receive student-level functionalities along with additional facilities for managing their assigned clubs.

**Functionalities**

- Access common student functionalities.
- Submit club activities and notices.
- Manage activities belonging to the assigned club.
- View submitted activity details.
- Track request approval status.
- View faculty remarks.

**Important Restriction**

An Office Bearer can submit and manage activities only for the club assigned during registration. They cannot publish activities on behalf of other clubs.

### 03. Admin Module
*Maintain organized administration and verification.*

The Admin Module provides different responsibilities based on the assigned administrative category.

| Admin Category | Responsibilities |
|:---|:---|
| **IE Faculty** | Manage students and Office Bearers, manage activities, view registrations and verify certificates. |
| **Faculty In-charge** | Review club activity and notice requests, approve or reject submissions and provide remarks. |
| **HOD** | Perform the final review of forwarded club requests and provide approval or rejection. |

---

## ⭐ Key Highlight – Two-Level Club Approval

CampusPulse introduces a structured approval mechanism for club activities and notices.

Instead of allowing club submissions to become visible immediately, the system follows two levels of faculty verification.

**Approval Workflow**

```text
       OFFICE BEARER
              |
              v
     Submit Club Activity
              |
              v
      FACULTY IN-CHARGE
              |
              v
       Review Request
              |
         +----+----+
         |         |
      Reject     Approve
         |         |
         v         v
      Remarks      HOD
                   |
                   v
              Final Review
                   |
              +----+----+
              |         |
           Reject    Approve
              |         |
              v         v
           Remarks   PUBLISHED
                    FOR STUDENTS
```

**Why is this important?**

- Ensures faculty supervision of club activities.
- Prevents unapproved submissions from being published.
- Maintains a clear approval process.
- Provides approval status and remarks to Office Bearers.

---

## 🛠️ Technology Stack

| Technology | Purpose |
|:---|:---|
| **Java** | Core programming language |
| **Java Swing** | Graphical user interface |
| **Oracle Database** | Data storage and management |
| **JDBC** | Database connectivity |
| **PBKDF2** | Password hashing |
| **Eclipse IDE** | Development environment |

---

## 🏗️ System Architecture

CampusPulse follows a layered desktop application architecture.

```text
       ┌──────────────────────┐
       │         USER         │
       └──────────┬───────────┘
                  |
                  v
       ┌──────────────────────┐
       │    PRESENTATION      │
       │      JAVA SWING      │
       └──────────┬───────────┘
                  |
                  v
       ┌──────────────────────┐
       │   APPLICATION LOGIC  │
       │ Authentication       │
       │ Validations          │
       │ Activity Management  │
       └──────────┬───────────┘
                  |
                  v
       ┌──────────────────────┐
       │         JDBC         │
       │ Database Connectivity│
       └──────────┬───────────┘
                  |
                  v
       ┌──────────────────────┐
       │   ORACLE DATABASE    │
       │ Data Storage         │
       └──────────────────────┘
```

### Architecture Layers

- **Presentation Layer:** Provides the graphical interface through Java Swing.
- **Application Layer:** Handles authentication, validation and application operations.
- **Connectivity Layer:** Uses JDBC to communicate with the database.
- **Database Layer:** Stores user information, academic details, activities, registrations and achievements.

---

## 🗄️ Database Overview

CampusPulse uses Oracle Database to maintain structured information and relationships between application entities.

The database design includes the following major entities:

| Entity | Purpose |
|:---|:---|
| USERS | Common user information |
| STUDENT_DETAILS | Student academic and personal details |
| OFFICE_BEARER_DETAILS | Club and Office Bearer information |
| ADMIN_DETAILS | Administrative information |
| ACTIVITY | Campus activities and opportunities |
| REGISTRATION | Student activity registrations |
| STUDENT_RECORD | Student achievements and certificates |
| CLUB | Club information |
| CLUB_NOTICE | Club announcements |
| CLUB_APPROVAL | Club request approval records |

Additional tables may be used for student interests, skills and other supporting information according to the database implementation.

---

## 🔐 Security Features

CampusPulse incorporates security and validation mechanisms to protect user accounts and maintain reliable application operations.

- Password hashing using PBKDF2.
- Role-based authentication and access control.
- Registration input validation.
- Duplicate email and register number checking.
- Password confirmation and minimum-length validation.
- Security question-based password recovery.

---

## ⚙️ Installation and Setup

### Prerequisites

Ensure that the following software is available:

- Java Development Kit (JDK).
- Eclipse IDE.
- Oracle Database.
- Oracle JDBC Driver.

### Steps to Run

**1. Clone the repository**

```bash
git clone https://github.com/YOUR-USERNAME/CampusPulse.git
```

**2. Open Eclipse IDE**

Import the downloaded project into Eclipse using the existing Java project option, if the repository contains the Eclipse project configuration files.

**3. Configure the database**

- Create or configure the Oracle database.
- Execute the project's SQL table creation scripts.
- Configure the database connection details in the connection class.

**4. Configure JDBC**

Add the appropriate Oracle JDBC driver to the project's build path.

**5. Run the application**

Locate the main application class in Eclipse and execute it to launch CampusPulse.

**Note:** Database credentials and administrative access codes must be configured locally. Do not commit passwords or other sensitive configuration details to the repository.

---

## 🚀 Future Enhancements

The following improvements can be considered for future versions:

- Survey creation and response management.
- Email notifications for important deadlines and approval updates.
- Enhanced opportunity filtering based on student interests.
- Web-based and mobile application support.
- Advanced participation reports and analytics.

---

## 👩‍💻 Project Team

| Contributor | Role |
|:---|:---|
| **Krithika U** | Project Contributor |

**Department of Computer Science and Engineering**  
Mepco Schlenk Engineering College, Sivakasi.

---

## 🎓 Academic Information

| Detail | Information |
|:---|:---|
| Project Name | CampusPulse |
| Project Title | Campus Opportunity and Achievement Management System |
| Project Type | Academic Mini Project |
| Course Code | 23CS354 |
| Academic Year | 2026–2027 |
| Semester | Third Semester |

---

<p align="center">
  <strong>CampusPulse</strong>
  <br>
  <em>Discover Opportunities. Organize Activities. Celebrate Achievements.</em>
</p>
