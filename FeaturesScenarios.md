# Bookify - Features (Epics) and Scenarios

This document contains an overview of the major features and main use case scenarios for the application.

## 1. Product Features

The major feature categories for the application are defined here. Specific User Stories derived from these will be managed as "Issues" in GitHub at Projects section ("BacklogBookify"). Each issue will have a priority from 1 (low) to 10 (high).The bigger the priority number is, the higher the importance of the story and the more time it will take to implement it. Also, each user story will have sub-tasks defined in its description, to break down the work into manageable pieces, and each sub-task will have its own priority.

### Account and Profile Management
- User registration with username, password, email, age, country and bio
- Login and logout functionality
- Secure authentication system - password encryption and email confirmation
- Profile customization and management

### Personal Virtual Library
- Add to and remove books from personal library
- Edit books in personal library
- Automated book title and author verification at addition
- Track reading status (read, in-progress, to-read) 
- Progress tracking with page numbers for in-progress books
- Personal notes and ratings system for each book
- Privacy controls for each book
- Ability to import public books from reading circle members

### Reading Circles
- Create reading groups
- Search available reading circles
- Join and exit from reading groups
- Group join request system to the admin
- Group chat functionality
- Member profile viewing
- Access to shared (public) books of reading circle members
- Admin controls for group management

### AI-Powered Features
- Automated book summaries
- Memory retention games (matching type)
- Smart weekly book recommendations based on:
  - Personal library analysis
  - Reading circle members' libraries

### Notifications and Engagement
- User ranking system based on books read
- Weekly inactivity notifications (in-app and email) with interactive messages ("I'll come after you moth###&&&##! Read 10 pages now!") 
- Featured content:
  - Top-rated books across platform
  - Most popular books among users
- Capacity to search for local libraries and bookstores

## 2. Scenarios

This document describes key **Quality Attribute Scenarios** for the application.  
Each scenario follows the standard structure: **Source**, **Stimulus**, **Environment**, **Artifact**, **Response**, and **Response Measure**.

---

### 1. Usability

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | New user |
| **Stimulus** | Opens the application for the first time |
| **Environment** | Production environment in normal conditions, 4/5G connection |
| **Artifact** | User interface |
| **Response** | The system displays a clear onboarding sequence with simple steps and suggestive names for account creation and navigation |
| **Response Measure** | The user successfully creates an account and starts using other features in under 3 minutes without assistance |

---

### 2. Responsiveness 

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | Existing user |
| **Stimulus** | Requests loading of their personal library |
| **Environment** | Library contains over 1,000 books |
| **Artifact** | Virtual library module |
| **Response** | The system loads and displays the complete list of books without visible lag |
| **Response Measure** | Response time < 2 seconds |

---

### 3. Security

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | External attacker |
| **Stimulus** | Attempts to access a user account without valid authentication |
| **Environment** | Production environment; system connected to public network |
| **Artifact** | Authentication server |
| **Response** | The system rejects the request and blocks the IP for 10 minutes after three failed login attempts |
| **Response Measure** | No unauthorized access occurs; 100% detection rate in security testing; <1% false positives |

---

### 4. Availability

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | Active user |
| **Stimulus** | Attempts to access the app during scheduled maintenance |
| **Environment** | Server under planned maintenance |
| **Artifact** | Backend API |
| **Response** | The app displays a “Server maintenance – please try again later” message |
| **Response Measure** | System downtime < 1% of total monthly uptime |

---

### 5. Reliability 

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | Active user |
| **Stimulus** | Marks a book as “read” and closes the app |
| **Environment** | Production environment |
| **Artifact** | Progress tracking and synchronization modules |
| **Response** | System ensures the update is saved correctly and visible after re-opening the app |
| **Response Measure** | 0 data loss events |

---

### 6. Modifiability/Maintainability  

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | Development team |
| **Stimulus** | Implements a new type of game mode |
| **Environment** | Staging environment/Production environment |
| **Artifact** | Gamification module and API endpoints |
| **Response** | The feature is integrated without affecting existing modules |
| **Response Measure** | Integration time < 2 days, no critical bugs reported during testing |

---

### 7. Resilience 

| **Element** | **Description** |
|--------------|-----------------|
| **Source** | Active user |
| **Stimulus** | Internet connection drops during reading progress update |
| **Environment** | Application in use |
| **Artifact** | Data synchronization module |
| **Response** | System saves progress locally in cache and automatically syncs once connection is restored |
| **Response Measure** | 0 data loss; sync completed within 10 seconds after reconnection |
 
