# Contact Management System

A modern, secure, browser-based Java Web Application for college coursework and viva examinations. Built using **Java 21**, **Jakarta Servlets 6.0**, **JavaServer Pages (JSP)**, **Google Gson**, and **thread-safe JSON file persistence**, fully compatible with **Apache Tomcat 11**.

---

## 1. Project Introduction

The **Contact Management System (CMS)** allows registered users to securely store, organize, search, edit, and categorize personal and professional contacts. The system enforces strict user isolation, ensuring that every user's contacts remain private and cannot be viewed, edited, or deleted by any other user.

Data is stored persistently in JSON format outside the web application's deployment directory (`~/ContactManagementSystemData`), guaranteeing that data survives Apache Tomcat restarts, redeployments, and WAR file rebuilds.

---

## 2. Objectives

- **CLO1 (Core Application Setup & Design):** Apply object-oriented design principles to structure entities (`User`, `Contact`), business services, and secure BCrypt password hashing.
- **CLO2 (Structured Programming & Reliability):** Separate business logic into modular interfaces and implementation classes, enforce server-side validation, defend against XSS, and maintain robust error handling.
- **CLO3 (Server-Side Integration & Deployment):** Implement Jakarta Servlets, manage stateful HTTP sessions, build dynamic JSP views, and package the application into a standard WAR for Apache Tomcat 11.

---

## 3. Technology Stack

| Component | Technology | Version / Specification |
|---|---|---|
| **Programming Language** | Java (JDK) | Java 21 (LTS) |
| **Server-Side API** | Jakarta Servlet API | 6.0.0 (Tomcat 11 compatible) |
| **Templating Engine** | Jakarta Server Pages (JSP) | 3.1.1 |
| **Build & Dependency Tool** | Apache Maven | 3.9+ |
| **JSON Serialization** | Google Gson | 2.10.1 |
| **Password Security** | jBCrypt | 0.4 (Salted BCrypt hashing) |
| **Testing Framework** | JUnit 5 Jupiter | 5.10.2 |
| **Frontend Technologies** | HTML5, CSS3, Modern JavaScript | Pure standards (No bulky frameworks) |
| **Web Server / Servlet Container** | Apache Tomcat | 11.x |
| **IDE / Editor** | Visual Studio Code / Eclipse / IntelliJ | Any standard Java IDE |

---

## 4. Project Phases & Course Learning Outcomes (CLOs)

### Phase 1: Core Application Setup and Design (CLO1)
- Defined the domain model:
  - [`User.java`](src/main/java/com/contactmanagement/model/User.java): Stores `userId`, `username`, `email`, `passwordHash`, `fullName`, and `createdAt`.
  - [`Contact.java`](src/main/java/com/contactmanagement/model/Contact.java): Stores `contactId`, `ownerUserId`, `fullName`, `phone`, `email`, `address`, `category`, `notes`, `createdAt`, and `updatedAt`.
- Implemented [`ValidationUtil.java`](src/main/java/com/contactmanagement/util/ValidationUtil.java) with format validators and password hashing using BCrypt with salt cost factor 12.

### Phase 2: Structured Programming and Reliability (CLO2)
- Established clean service interfaces:
  - [`AuthServiceInterface.java`](src/main/java/com/contactmanagement/service/AuthServiceInterface.java) implemented by [`UserService.java`](src/main/java/com/contactmanagement/service/UserService.java).
  - [`ContactServiceInterface.java`](src/main/java/com/contactmanagement/service/ContactServiceInterface.java) implemented by [`ContactService.java`](src/main/java/com/contactmanagement/service/ContactService.java).
- Built [`JsonStorageUtil.java`](src/main/java/com/contactmanagement/util/JsonStorageUtil.java) using `ReentrantReadWriteLock` and atomic temporary file replacement (`Files.move` with `ATOMIC_MOVE`) to eliminate data corruption.

### Phase 3: Web Interface and Client Interaction (CLO2)
- Clean, responsive UI with CSS custom properties and mobile-first design.
- Built interactive client pages:
  - `index.html`: Modern landing page with feature cards.
  - `login.html` & `register.html`: Clean authentication forms with dual client and server validation.
  - `dashboard.jsp`: Aggregate statistics, category breakdowns, and recent 5 contacts.
  - `contacts.jsp`: Filterable and searchable contacts directory with category pills and delete confirmation modal.
  - `add-contact.jsp` & `edit-contact.jsp`: User-friendly forms with category selection and field preservation on validation errors.
- HTML sanitization routines (`ValidationUtil.escapeHtml`) to prevent Cross-Site Scripting (XSS).

### Phase 4: Server-Side Integration and Execution (CLO1, CLO2, CLO3)
- Jakarta EE Servlets mapped to clean endpoints:
  - `RegisterServlet` (`/register`)
  - `LoginServlet` (`/login`)
  - `LogoutServlet` (`/logout`)
  - `DashboardServlet` (`/dashboard`)
  - `ViewContactsServlet` (`/contacts`)
  - `AddContactServlet` (`/add-contact`)
  - `EditContactServlet` (`/edit-contact`)
  - `DeleteContactServlet` (`/delete-contact`)
  - `SearchContactServlet` (`/search`, `/search-contacts`)
- Strict ownership checks: A user cannot read, update, or delete any contact belonging to another account.
- HTTP Session protection against unauthenticated access and session fixation.

---

## 5. Folder Structure

```text
ContactManagementSystem/
│
├── pom.xml                                  # Maven project configuration (Java 21, Tomcat 11 WAR)
├── README.md                                # Comprehensive documentation & viva guide
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── contactmanagement/
│   │   │           ├── model/
│   │   │           │   ├── User.java        # User model (userId, credentials, profile)
│   │   │           │   └── Contact.java     # Contact model (contactId, ownerUserId, details)
│   │   │           │
│   │   │           ├── service/
│   │   │           │   ├── AuthServiceInterface.java     # Auth contract
│   │   │           │   ├── ContactServiceInterface.java  # Contact CRUD contract
│   │   │           │   ├── UserService.java              # Auth business logic
│   │   │           │   └── ContactService.java           # Contact business logic & ownership
│   │   │           │
│   │   │           ├── servlet/
│   │   │           │   ├── RegisterServlet.java          # Handles user signup
│   │   │           │   ├── LoginServlet.java             # Handles session login
│   │   │           │   ├── LogoutServlet.java            # Handles session logout
│   │   │           │   ├── DashboardServlet.java         # Aggregates dashboard metrics
│   │   │           │   ├── ViewContactsServlet.java      # Renders contact directory
│   │   │           │   ├── AddContactServlet.java        # Adds new contact
│   │   │           │   ├── EditContactServlet.java       # Edits owned contact
│   │   │           │   ├── DeleteContactServlet.java     # Deletes owned contact
│   │   │           │   └── SearchContactServlet.java     # Multi-field search
│   │   │           │
│   │   │           └── util/
│   │   │               ├── ValidationUtil.java           # Regex, BCrypt hashing, XSS escape
│   │   │               └── JsonStorageUtil.java          # Atomic JSON file persistence
│   │   │
│   │   └── webapp/
│   │       ├── index.html                   # Landing page
│   │       ├── login.html                   # Login page
│   │       ├── register.html                # Registration page
│   │       ├── dashboard.jsp                # User dashboard with metrics
│   │       ├── contacts.jsp                 # Full contacts list with search & filter
│   │       ├── add-contact.jsp              # Add contact form
│   │       ├── edit-contact.jsp             # Edit contact form
│   │       ├── css/
│   │       │   └── style.css                # Polished responsive design system
│   │       ├── js/
│   │       │   └── validation.js            # Client-side validation & modal script
│   │       └── WEB-INF/
│   │           └── web.xml                  # Jakarta EE 10 / Tomcat 11 deployment descriptor
│   │
│   └── test/
│       └── java/
│           └── com/
│               └── contactmanagement/
│                   └── ContactManagementSystemTest.java  # 12 automated unit/integration tests
```

---

## 6. How to Build and Package

Ensure that **Java 21** and **Apache Maven** are installed and configured on your system:

```powershell
# Verify Java version (must be Java 21)
java -version

# Verify Maven version
mvn -v
```

Navigate to the project root directory and build the WAR file:

```powershell
cd D:\ContactManagementSystem\ContactManagementSystem

# Run clean build, automated tests, and WAR packaging
mvn clean package
```

Upon successful build, Maven produces the deployment artifact:
`target/ContactManagementSystem.war`

---

## 7. How to Deploy to Apache Tomcat

### Step 1: Copy WAR and setenv to Tomcat
You can run the provided script or manually copy:
```powershell
# Automatic script in project root:
.\build-and-deploy.bat

# Or manual copy:
Copy-Item "setenv.bat" -Destination "C:\Tomcat\apache-tomcat-10.1.59\bin\setenv.bat" -Force
Copy-Item "target\ContactManagementSystem.war" -Destination "C:\Tomcat\apache-tomcat-10.1.59\webapps\ContactManagementSystem.war" -Force
```

### Step 2: Start Apache Tomcat
From the project folder, run:
```powershell
.\run-tomcat.bat
# or in PowerShell:
.\run-tomcat.ps1
```
Or directly from Tomcat's `bin` directory:
```powershell
C:\Tomcat\apache-tomcat-10.1.59\bin\catalina.bat run
```

Tomcat will automatically extract `ContactManagementSystem.war` and connect data to `D:\ContactManagementSystem\ContactManagementSystem\data`.

### Step 3: Open in Browser
Open your preferred browser (Chrome, Edge, Firefox) and navigate to:

```text
http://localhost:8080/ContactManagementSystem/
```

---

## 8. Data Storage Location

Persistent JSON files are automatically created upon first access in:

```text
C:\Users\<YourUsername>\ContactManagementSystemData\
├── users.json
└── contacts.json
```

Because these files reside outside the Tomcat `webapps` directory:
- Data is **not lost** when you rebuild the WAR.
- Data is **not lost** when you restart Tomcat.
- JSON files can be inspected or backed up anytime with standard text editors.

---

## 9. Demonstration Test Checklist (For Teacher / Lab Evaluation)

| # | Test Scenario | Steps to Execute | Expected Result |
|---|---|---|---|
| **1** | Landing Page Access | Open `http://localhost:8080/ContactManagementSystem/` | Index page loads with clean navigation and feature cards. |
| **2** | Account Registration | Click "Get Started", enter name, username, valid email, password (&gt;= 6 chars), and submit | Success alert on login page: "Registration successful! You may now log in." |
| **3** | Duplicate Prevention | Attempt to register again with the same username or email | Error alert: "Username is already registered" or "Email already exists". |
| **4** | Secure Login | Enter registered credentials on `login.html` | Redirected to `dashboard` with personalized welcome greeting. |
| **5** | Password Security | Open `users.json` in Notepad | Password is stored as a BCrypt hash (`$2a$12$...`), never plain text! |
| **6** | Add Contact | Navigate to "+ Add Contact", fill in Name, Phone, Email, Category ("College"), Address, Notes | Contact saved, redirected to `contacts` with green success notification. |
| **7** | Client & Server Validation | Try adding a contact with an invalid phone (e.g., "123") or invalid email | Validation flags error; form values are preserved. |
| **8** | Category Filtering | In `contacts`, click "College" tab | Only College contacts are shown; counter badge updates. |
| **9** | Multi-Field Search | Type part of a name, phone, or email in search bar and click "Search" | Filtered contacts match query; "Reset" button clears filter. |
| **10** | Contact Editing | Click "Edit" next to a contact, update phone/category, and save | Changes persist in table and `contacts.json`. |
| **11** | Contact Deletion | Click "Delete", modal pops up asking for confirmation, confirm delete | Contact is removed safely from storage with alert banner. |
| **12** | Strict User Isolation | Register a second user (User B), log in, view contacts | User B's address book is empty (0 contacts). User A's contacts are invisible! |
| **13** | Direct URL Protection | Log out, then paste `http://localhost:8080/ContactManagementSystem/dashboard` | Access denied; immediately redirected to `login.html`. |

---

## 10. College Project Viva Q&A Guide

### Q1: Why did we use `jakarta.servlet.*` instead of `javax.servlet.*`?
**Answer:** Starting with Jakarta EE 9 and Apache Tomcat 10+ (including Tomcat 11), the Java EE namespace was formally renamed from `javax.*` to `jakarta.*`. Using `jakarta.servlet` ensures native compatibility with modern Tomcat 11 containers without requiring legacy migration tools.

### Q2: How does the application prevent Cross-Site Scripting (XSS)?
**Answer:** All dynamic outputs displayed in JSP pages are passed through `ValidationUtil.escapeHtml()`. This converts dangerous HTML characters like `<`, `>`, `&`, `"`, and `'` into safe HTML character entities (`&lt;`, `&gt;`, `&amp;`), preventing injected JavaScript from executing in the user's browser.

### Q3: How is user password security handled without a database?
**Answer:** Passwords are never stored in plain text. When a user registers, `ValidationUtil.hashPassword()` runs the password through the **BCrypt** hashing algorithm with a random salt and work factor of 12. On login, `BCrypt.checkpw()` safely compares candidate passwords against the stored hash.

### Q4: How is data persisted and protected against concurrent write corruption?
**Answer:** `JsonStorageUtil` uses Java's `ReentrantReadWriteLock` to serialize write operations while allowing concurrent reads. Additionally, writes are performed to a temporary file (`.tmp`) first, followed by an atomic move operation (`Files.move` with `ATOMIC_MOVE`). This ensures the JSON file is never partially written or corrupted if power or execution is interrupted.

### Q5: How is contact ownership enforced?
**Answer:** Every contact record holds an `ownerUserId` property. In `ContactService`, every read, update, search, and delete method checks that the contact's `ownerUserId` matches the authenticated user's ID stored in the server's `HttpSession`. If an unauthorized ID is provided, a `SecurityException` is thrown.

---

## 11. Future Enhancements

- Export contacts to vCard (.vcf) and CSV formats.
- Profile picture upload with server-side thumbnail generation.
- Two-Factor Authentication (2FA) using TOTP (Google Authenticator).
- Contact grouping and shared address books with fine-grained access control.
