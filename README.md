# CampusPulse – Campus Opportunity and Achievement Management System

\<p align="center">   \<strong>A Centralized Platform for Campus Opportunities, Activities and Student Achievements\</strong> \</p>

\<p align="center">   \<img src="docs/images/campuspulse-banner.png" alt="CampusPulse Banner" width="850"> \</p>

\<p align="center">
&#x20; \<img src="[https://img.shields.io/badge/Java-Swing-orange?logo=java](https://img.shields.io/badge/Java-Swing-orange?logo=java)" alt="Java">
&#x20; \<img src="[https://img.shields.io/badge/Database-Oracle-red?logo=oracle](https://img.shields.io/badge/Database-Oracle-red?logo=oracle)" alt="Oracle">
&#x20; \<img src="[https://img.shields.io/badge/Connectivity-JDBC-blue](https://img.shields.io/badge/Connectivity-JDBC-blue)" alt="JDBC">
&#x20; \<img src="[https://img.shields.io/badge/Project-Academic-green](https://img.shields.io/badge/Project-Academic-green)" alt="Academic Project">
\</p>

## 📌 About the Project

CampusPulse is a role-based desktop application designed to bring campus opportunities, event registrations, certificates, achievements and club activities together in one centralized platform.

Students often receive information about hackathons, workshops, internships, competitions and other campus events through different communication channels. Keeping track of registration deadlines, participation and certificates becomes difficult.

CampusPulse addresses this problem by providing a common platform where students can explore opportunities, manage registrations and maintain their achievement records.

The application provides separate access and functionalities for Students, Office Bearers and Admins.

## 🎯 Objectives

- Centralize campus opportunities and activities.
- Help students discover and register for relevant events.
- Maintain student registration and participation records.
- Provide a centralized record of certificates and achievements.
- Enable club office bearers to submit activities and notices.
- Introduce a two-level approval process for club requests.
- Help faculty manage participation and verify student achievements.

## ✨ Key Features

### 👨‍🎓 Student Module

- Role-based login and registration.
- Student dashboard.
- Browse and search opportunities.
- Filter activities by category.
- View activity details and registration deadlines.
- Register for activities.
- Track registered activities.
- Upload certificates and achievements.
- View verified achievements.
- Browse college clubs and organizations.
- Manage personal profile, interests and skills.

### 🏛️ Office Bearer Module

- Access all student functionalities.
- Dedicated Manage Club section.
- Submit activities and club notices.
- Manage activities belonging to the registered club.
- Track approval status and faculty remarks.

**Note:** An Office Bearer can submit activities and notices only for their assigned club.

### 👩‍🏫 Admin Module

The Admin role has three categories:

**1. IE Faculty**

- Manage students and office bearers.
- Manage activities.
- View registrations and participation.
- Verify student certificates.
- Approve or reject certificates with remarks.

**2. Faculty In-charge**

- Review club activity and notice requests.
- Approve or reject requests.
- Provide remarks.

**3. HOD**

- Review requests after the Faculty In-charge.
- Approve or reject club requests.
- Provide remarks.

### 🔐 Security Features

- Password hashing using PBKDF2.
- Unique email and register number validation.
- Password strength validation.
- Role-based access control.
- Security question-based password recovery.
- Input validation and user feedback.

## 🔄 Club Approval Workflow

CampusPulse follows a two-level approval process for club activities and notices.

1. The Office Bearer submits an activity or notice.
2. The request is sent to the Faculty In-charge.
3. The Faculty In-charge approves or rejects the request.
4. The HOD reviews the request.
5. The activity or notice becomes visible to students only after both approvals.

## 🛠️ Technology Stack

| Component             | Technology      |
| --------------------- | --------------- |
| Programming Language  | Java            |
| Frontend              | Java Swing      |
| Database              | Oracle Database |
| Database Connectivity | JDBC            |
| Password Security     | PBKDF2          |
| IDE                   | Eclipse IDE     |
| JDK                   | JDK 8 and above |

## 🏗️ System Architecture

CampusPulse follows a desktop application architecture.

```text
       USER
         |
         v
   JAVA SWING UI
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

## 🗄️ Database Design

The application uses Oracle Database to maintain user information, academic details, activities, registrations, certificates and club approval records.

Major database tables include:

- USERS
- STUDENT_DETAILS
- OFFICE_BEARER_DETAILS
- ADMIN_DETAILS
- ACTIVITY
- REGISTRATION
- STUDENT_RECORD
- CLUB
- CLUB_NOTICE
- CLUB_APPROVAL
- STUDENT_INTERESTS
- STUDENT_SKILLS

## 📸 Application Screenshots

Screenshots of the application will be added here.

| Module                  | Preview                                        |
| ----------------------- | ---------------------------------------------- |
| Login                   | `docs/screenshots/login.png`                   |
| Registration            | `docs/screenshots/registration.png`            |
| Student Dashboard       | `docs/screenshots/student-dashboard.png`       |
| Opportunities           | `docs/screenshots/opportunities.png`           |
| Achievements            | `docs/screenshots/achievements.png`            |
| Office Bearer Dashboard | `docs/screenshots/office-bearer-dashboard.png` |
| Manage Club             | `docs/screenshots/manage-club.png`             |
| Admin Dashboard         | `docs/screenshots/admin-dashboard.png`         |

## ⚙️ Installation and Setup

### Prerequisites

- JDK 8 or above.
- Eclipse IDE.
- Oracle Database.
- Oracle JDBC Driver.

### Steps to Run

1. Clone this repository.

   ```bash
   git clone https://github.com/YOUR-USERNAME/CampusPulse.git
   ```

2. Open Eclipse IDE.

3. Import the project into Eclipse as an existing Java project.

4. Configure the Oracle Database connection in the database connection class.

5. Add the Oracle JDBC driver to the project build path.

6. Execute the database creation scripts.

7. Configure the required database credentials.

8. Run the main application class.

**Note:** The actual project structure and database scripts should be checked before following these instructions. Do not upload real database passwords or administrative access codes.

## 🧪 Testing

The project report documents positive and negative test cases covering:

- Student and Admin login.
- User registration.
- Invalid password validation.
- Duplicate register number validation.
- Activity registration.
- Certificate verification.
- Two-level club approval.

## 🚀 Future Enhancements

- Admin survey management and participation reports.
- Email or mobile notifications for deadlines and approvals.
- Web-based or mobile application.
- Additional security for stored security-question answers.

## 👩‍💻 Project Contributors

**Krithika U**
**Priyadharshini S**

Department of Computer Science and Engineering
Mepco Schlenk Engineering College, Sivakasi.

## 🎓 Project Information

- **Project:** Mini Project – I
- **Course Code:** 23CS354
- **Academic Year:** 2026–2027
- **Semester:** Third Semester

---

\<p align="center">
&#x20; \<strong>CampusPulse – Bringing Campus Opportunities and Achievements Together.\</strong>
\</p>
