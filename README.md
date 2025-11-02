# 🎓 RFID Attendance System

A complete IoT-based attendance management system using ESP32, RFID cards, Spring Boot backend, and React frontend with fee management integration.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-17+-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green.svg)](https://spring.io/projects/spring-boot)
[![React](https://img.shields.io/badge/React-18+-blue.svg)](https://reactjs.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)

---

## 📋 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [System Architecture](#system-architecture)
- [Technologies Used](#technologies-used)
- [Hardware Requirements](#hardware-requirements)
- [Project Structure](#project-structure)
- [Installation & Setup](#installation--setup)
- [Configuration](#configuration)
- [Usage Guide](#usage-guide)
- [API Documentation](#api-documentation)
- [Troubleshooting](#troubleshooting)
- [Contributing](#contributing)
- [License](#license)

---

## 🌟 Overview

The RFID Attendance System is a comprehensive solution for educational institutions to automate student attendance tracking using RFID technology. The system integrates fee management to control access based on payment status and provides real-time attendance monitoring through a modern web interface.

### Key Highlights

- **Automated Attendance**: Students scan RFID cards for instant attendance marking
- **Fee-Based Access Control**: Access granted only if fees are paid
- **Real-time Monitoring**: Live attendance updates on web dashboard
- **Multi-School Support**: Manage multiple schools, classes, and sections
- **Comprehensive Reports**: Generate attendance reports by date range
- **Responsive Design**: Mobile-friendly web interface

---

## ✨ Features

### 🔐 IoT Device (ESP32 + RFID)
- **Card Scanning**: Reads RFID cards (13.56MHz)
- **Audio Feedback**: 
  - 1 beep = Access granted ✓
  - 2 beeps = Already marked today ⚠
  - 3 beeps = Access denied (unpaid fees) ✗
  - 4 beeps = Server error ⚡
- **WiFi Connectivity**: Sends data to backend via HTTP
- **Duplicate Prevention**: 3-second delay between same card scans
- **Real-time Processing**: Instant response from server

### 🖥 Backend (Spring Boot)
- **RESTful APIs**: Complete CRUD operations
- **Fee Validation**: Automatic fee status checking
- **Attendance Logic**: 
  - Checks if student exists
  - Validates fee status
  - Prevents duplicate entries (same day)
  - Records check-in time
- **Multi-School Management**: Support for multiple schools
- **Class & Section Organization**: Hierarchical structure
- **Database Integration**: MySQL with JPA/Hibernate
- **CORS Enabled**: Allows frontend and IoT access

### 🎨 Frontend (React)
- **Dashboard**: Overview statistics and today's attendance
- **Student Management**: 
  - Add/Edit/Delete students
  - RFID UID input with scan option
  - Search and filter capabilities
- **Attendance Viewing**: 
  - Real-time today's attendance
  - Auto-refresh every 30 seconds
  - Export to CSV
- **Reports**: Date range attendance reports
- **Fee Management**: 
  - View unpaid students
  - Quick fee status updates
  - Outstanding amount tracking
- **School Management**: View and manage schools

---

## 🏗 System Architecture

```
┌─────────────────┐
│   ESP32 + RFID  │ ──① Scan Card──> Student scans RFID
└────────┬────────┘
         │
         │ ② HTTP POST: /api/attendance/{uid}
         ↓
┌──────────────────────────────────────┐
│    Spring Boot Backend (Port 8080)    │
│                                       │
│  ┌─────────────────────────────────┐ │
│  │  1. Find student by RFID UID    │ │
│  │  2. Check fee_paid status       │ │
│  │  3. Check duplicate (same day)  │ │
│  │  4. Mark attendance if valid    │ │
│  │  5. Return JSON response        │ │
│  └─────────────────────────────────┘ │
│                                       │
│  ┌─────────────────────────────────┐ │
│  │     MySQL Database              │ │
│  │  - schools                      │ │
│  │  - classes                      │ │
│  │  - sections                     │ │
│  │  - students (with RFID UID)     │ │
│  │  - attendance_records           │ │
│  └─────────────────────────────────┘ │
└────────┬─────────────────────────────┘
         │
         │ ③ GET /api/students, /api/attendance/today
         ↓
┌──────────────────────────────────────┐
│   React Frontend (Port 5173)         │
│                                       │
│  - Dashboard (Statistics)            │
│  - Students (Add/Edit with RFID)     │
│  - Attendance (Real-time view)       │
│  - Reports (Date range)              │
│  - Fee Management                    │
└──────────────────────────────────────┘
```

---

## 🛠 Technologies Used

### Hardware
- **ESP32 Development Board** (WiFi-enabled microcontroller)
- **MFRC522 RFID Reader Module** (13.56MHz)
- **Active Buzzer** (5V, audio feedback)
- **RFID Cards/Tags** (ISO 14443A)

### Backend
- **Java 17+**
- **Spring Boot 3.2.0** (Web, Data JPA)
- **MySQL 8.0+** (Database)
- **Maven** (Build tool)
- **Lombok** (Boilerplate reduction)
- **Jackson** (JSON processing)

### Frontend
- **React 18** (UI framework)
- **Vite** (Build tool)
- **React Router DOM** (Routing)
- **Axios** (HTTP client)
- **Lucide React** (Icons)

### IoT Device
- **PlatformIO** (Development environment)
- **Arduino Framework**
- **ArduinoJson** (JSON parsing)
- **MFRC522 Library** (RFID reader)

---

## 🔧 Hardware Requirements

### Required Components

| Component | Quantity | Description |
|-----------|----------|-------------|
| ESP32 Dev Board | 1 | WiFi-enabled microcontroller |
| MFRC522 RFID Reader | 1 | 13.56MHz reader module |
| Active Buzzer | 1 | 5V audio feedback device |
| RFID Cards/Tags | Multiple | ISO 14443A compatible |
| Jumper Wires | ~10 | Male-to-female |
| Breadboard | 1 | For prototyping |
| Micro USB Cable | 1 | For ESP32 power/programming |

### Pin Connections

**RC522 RFID Reader → ESP32**

| RC522 Pin | ESP32 Pin | Description |
|-----------|-----------|-------------|
| SDA/SS | GPIO 5 | Chip Select |
| SCK | GPIO 18 | SPI Clock |
| MOSI | GPIO 23 | Master Out Slave In |
| MISO | GPIO 19 | Master In Slave Out |
| IRQ | Not Connected | Not used |
| GND | GND | Ground |
| RST | GPIO 22 | Reset |
| 3.3V | 3.3V | Power (⚠ NOT 5V!) |

**Buzzer → ESP32**

| Buzzer Pin | ESP32 Pin | Description |
|------------|-----------|-------------|
| Positive (+) | GPIO 4 | Signal Pin |
| Negative (-) | GND | Ground |

⚠ **Important**: RC522 operates at 3.3V. Do NOT connect to 5V!

---

## 📁 Project Structure

```
RFID-Attendance-System/
│
├── esp32-rfid/                    # IoT Device Code
│   ├── src/
│   │   └── main.cpp               # ESP32 main code
│   ├── platformio.ini             # PlatformIO config
│   └── README.md
│
├── attendance-backend/            # Spring Boot Backend
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/attendance/
│   │   │   │   ├── model/         # Entity classes
│   │   │   │   │   ├── School.java
│   │   │   │   │   ├── Class.java
│   │   │   │   │   ├── Section.java
│   │   │   │   │   ├── Student.java
│   │   │   │   │   └── AttendanceRecord.java
│   │   │   │   ├── repository/    # JPA repositories
│   │   │   │   ├── service/       # Business logic
│   │   │   │   ├── controller/    # REST controllers
│   │   │   │   └── config/        # Configuration
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── schema.sql
│   │   └── test/
│   ├── pom.xml
│   └── README.md
│
├── attendance-ui/                 # React Frontend
│   ├── src/
│   │   ├── components/            # Reusable components
│   │   │   ├── Navbar.jsx
│   │   │   ├── Sidebar.jsx
│   │   │   ├── LoadingSpinner.jsx
│   │   │   └── StatCard.jsx
│   │   ├── pages/                 # Page components
│   │   │   ├── Dashboard.jsx
│   │   │   ├── Students.jsx
│   │   │   ├── AddStudent.jsx
│   │   │   ├── Attendance.jsx
│   │   │   ├── AttendanceReports.jsx
│   │   │   ├── FeeManagement.jsx
│   │   │   └── Schools.jsx
│   │   ├── services/              # API services
│   │   │   ├── api.js
│   │   │   ├── studentService.js
│   │   │   ├── attendanceService.js
│   │   │   └── schoolService.js
│   │   ├── App.jsx
│   │   ├── index.css
│   │   └── main.jsx
│   ├── package.json
│   ├── vite.config.js
│   └── .env
│
├── database/
│   └── attendance_system_setup.sql  # Database schema
│
├── docs/
│   ├── API_DOCUMENTATION.md
│   ├── HARDWARE_SETUP.md
│   └── DEPLOYMENT_GUIDE.md
│
└── README.md                      # This file
```

---

## 🚀 Installation & Setup

### Prerequisites

Before starting, ensure you have:

- ✅ **Java 17+** installed
- ✅ **MySQL 8.0+** installed and running
- ✅ **Node.js 18+** and npm installed
- ✅ **PlatformIO** (VSCode extension) for ESP32
- ✅ **Git** for version control

### Step 1: Clone Repository

```bash
git clone https://github.com/priyyannshhu/RFID-Attendance-System.git
cd RFID-Attendance-System
```

### Step 2: Database Setup

#### 2.1 Login to MySQL

```bash
mysql -u root -p
```

#### 2.2 Run Database Script

```sql
source database/attendance_system_setup.sql;
```

#### 2.3 Verify Installation

```sql
USE attendance_system;
SHOW TABLES;
SELECT * FROM students;
```

You should see 6 sample students with RFID UIDs.

### Step 3: Backend Setup

#### 3.1 Navigate to Backend Directory

```bash
cd attendance-backend
```

#### 3.2 Update Database Configuration

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

#### 3.3 Build and Run

```bash
# Using Maven Wrapper
./mvnw clean install
./mvnw spring-boot:run

# Or using installed Maven
mvn clean install
mvn spring-boot:run
```

Server will start on **http://localhost:8080**

#### 3.4 Test Backend

```bash
# Health check
curl http://localhost:8080/api/attendance/health

# Expected response:
# {"status":"UP","service":"Attendance API","timestamp":"..."}
```

### Step 4: Frontend Setup

#### 4.1 Navigate to Frontend Directory

```bash
cd ../attendance-ui
```

#### 4.2 Install Dependencies

```bash
npm install
```

#### 4.3 Create Environment File

Create `.env` file:

```env
VITE_API_URL=http://localhost:8080/api
```

#### 4.4 Run Development Server

```bash
npm run dev
```

Frontend will start on **http://localhost:5173**

#### 4.5 Verify Frontend

Open browser: http://localhost:5173

You should see the dashboard with sample data.

### Step 5: ESP32 Setup

#### 5.1 Open in PlatformIO

1. Open VSCode
2. Install PlatformIO extension
3. Open `esp32-rfid` folder

#### 5.2 Update WiFi Credentials

Edit `src/main.cpp`:

```cpp
const char* ssid = "YOUR_WIFI_SSID";
const char* password = "YOUR_WIFI_PASSWORD";
```

#### 5.3 Update Server URL

Find your computer's IP address:

**Windows:**
```bash
ipconfig
# Look for IPv4 Address: 192.168.x.x
```

**Mac/Linux:**
```bash
ifconfig
# Look for inet 192.168.x.x
```

Update in `main.cpp`:

```cpp
const char* serverUrl = "http://192.168.1.100:8080/api/attendance/";
//                            ↑↑↑ Replace with YOUR IP
```

#### 5.4 Connect Hardware

Follow pin connections from [Hardware Requirements](#hardware-requirements)

#### 5.5 Upload to ESP32

```bash
# In PlatformIO terminal
pio run --target upload

# Open serial monitor
pio device monitor
```

Expected output:

```
=== RFID Attendance System Starting ===
RFID Reader initialized
WiFi Connected!
IP Address: 192.168.x.x
=== System Ready - Please scan RFID card ===
```

---

## ⚙ Configuration

### Backend Configuration

**File:** `attendance-backend/src/main/resources/application.properties`

```properties
# Server Port
server.port=8080

# MySQL Database
spring.datasource.url=jdbc:mysql://localhost:3306/attendance_system
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD

# JPA/Hibernate
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Timezone
spring.jackson.time-zone=Asia/Kolkata
```

### Frontend Configuration

**File:** `attendance-ui/.env`

```env
# Development
VITE_API_URL=http://localhost:8080/api

# Production (after deployment)
# VITE_API_URL=https://your-backend.onrender.com/api
```

### ESP32 Configuration

**File:** `esp32-rfid/src/main.cpp`

```cpp
// WiFi Credentials
const char* ssid = "YOUR_WIFI_NAME";
const char* password = "YOUR_WIFI_PASSWORD";

// Backend Server URL
const char* serverUrl = "http://YOUR_COMPUTER_IP:8080/api/attendance/";

// Scan Delay (milliseconds)
const unsigned long SCAN_DELAY = 3000;
```

---

## 📖 Usage Guide

### Adding a New Student

#### Method 1: Via Web UI (Recommended)

1. Open frontend: http://localhost:5173
2. Navigate to **Students** → **Add Student**
3. Fill in student details:
   - **RFID UID**: Type manually or click "Scan Card"
   - **Name**: Student's full name
   - **School/Class/Section**: Select from dropdowns
   - **Fee Status**: YES (Paid) or NO (Unpaid)
   - **Parent Phone**: Contact number
4. Click **Save Student**

#### Method 2: Via Database (Quick)

```sql
USE attendance_system;

INSERT INTO students (
    rfid_uid, student_name, roll_number, gender, parent_phone,
    school_id, class_id, section_id, admission_date,
    fee_paid, fee_amount, fee_due_date
) VALUES (
    '438B3211',              -- Your card UID
    'John Doe',              -- Name
    '101',                   -- Roll number
    'Male',                  -- Gender
    '9876543210',           -- Parent phone
    1,                       -- School ID
    4,                       -- Class ID
    1,                       -- Section ID
    CURDATE(),              -- Today
    'YES',                   -- Fee paid
    5000.00,                -- Fee amount
    DATE_ADD(CURDATE(), INTERVAL 90 DAY)  -- Due date
);
```

### Marking Attendance

1. **Student arrives** at school gate
2. **Holds RFID card** near reader
3. **ESP32 scans** card and sends UID to backend
4. **Backend validates**:
   - Student exists?
   - Fee paid?
   - Already marked today?
5. **Response**:
   - ✅ **Access Granted**: 1 beep, attendance marked
   - ❌ **Access Denied**: 3 beeps, fee required
   - ⚠ **Already Marked**: 2 beeps, duplicate entry
6. **Admin views** attendance on web dashboard

### Viewing Attendance

1. Open frontend: http://localhost:5173
2. Navigate to **Attendance**
3. View today's attendance with:
   - Student name
   - Check-in time
   - Status (Present/Late)
   - Fee status at scan
4. Auto-refreshes every 30 seconds
5. Click **Export CSV** to download report

### Managing Fees

1. Navigate to **Fee Management**
2. View list of students with unpaid fees
3. See:
   - Outstanding amount
   - Due date
   - Days overdue
4. Click **Mark Paid** to update status
5. Student can now scan card and get access

### Generating Reports

1. Navigate to **Reports**
2. Select **Start Date** and **End Date**
3. Click **Search**
4. View attendance records for date range
5. Click **Export CSV** to download

---

## 🔌 API Documentation

### Base URL

```
http://localhost:8080/api
```

### Attendance APIs

#### Mark Attendance (Main - Used by ESP32)

```http
POST /attendance/{rfidUid}
```

**Example:**
```bash
curl -X POST http://localhost:8080/api/attendance/438B3211
```

**Response (Success):**
```json
{
  "status": "granted",
  "message": "Access granted. Attendance marked successfully.",
  "studentName": "John Doe",
  "studentId": 1,
  "checkInTime": "08:30:15",
  "attendanceStatus": "PRESENT",
  "timestamp": "2025-11-02T08:30:15"
}
```

**Response (Denied - Unpaid Fee):**
```json
{
  "status": "denied",
  "message": "Fee payment required. Please contact office.",
  "studentName": "John Doe",
  "studentId": 1
}
```

**Response (Already Marked):**
```json
{
  "status": "already_marked",
  "message": "Attendance already marked today",
  "studentName": "John Doe",
  "studentId": 1
}
```

#### Get Today's Attendance

```http
GET /attendance/today
```

#### Get Attendance by Date

```http
GET /attendance/date/{date}
```

Example: `/attendance/date/2025-11-02`

#### Get Attendance by Date Range

```http
GET /attendance/range?startDate=2025-11-01&endDate=2025-11-30
```

### Student APIs

#### Get All Students

```http
GET /students
```

#### Get Student by ID

```http
GET /students/{id}
```

#### Get Student by RFID UID

```http
GET /students/rfid/{uid}
```

#### Create Student

```http
POST /students
Content-Type: application/json

{
  "rfidUid": "438B3211",
  "studentName": "John Doe",
  "rollNumber": "101",
  "gender": "Male",
  "parentPhone": "9876543210",
  "school": { "id": 1 },
  "classEntity": { "id": 4 },
  "section": { "id": 1 },
  "feePaid": "YES",
  "feeAmount": 5000.00
}
```

#### Update Student

```http
PUT /students/{id}
Content-Type: application/json

{
  "studentName": "John Doe Updated",
  "feePaid": "YES"
}
```

#### Update Fee Status

```http
PUT /students/{id}/fee
Content-Type: application/json

{
  "feePaid": "YES"
}
```

#### Delete Student

```http
DELETE /students/{id}
```

#### Get Students with Unpaid Fees

```http
GET /students/unpaid-fees
```

### School APIs

#### Get All Schools

```http
GET /schools
```

#### Get Classes by School

```http
GET /schools/{schoolId}/classes
```

#### Get Sections by Class

```http
GET /schools/classes/{classId}/sections
```

---

## 🐛 Troubleshooting

### Issue 1: ESP32 Cannot Connect to Backend

**Symptom:**
```
HTTP Error: -1
Failed to connect to server!
```

**Solutions:**

✅ **Check 1: Backend is running**
```bash
curl http://localhost:8080/api/attendance/health
```

✅ **Check 2: IP address is correct**
```bash
# Test from same network
curl http://192.168.1.100:8080/api/attendance/health
```

✅ **Check 3: Firewall settings**
- **Windows**: Allow Java in Windows Firewall
- **Mac**: System Preferences → Security → Firewall → Allow incoming

✅ **Check 4: Same WiFi network**
- ESP32 and computer must be on same WiFi
- ESP32 only supports 2.4GHz (not 5GHz)

### Issue 2: Student Not Found

**Symptom:**
```json
{"status":"error","message":"Student not registered"}
```

**Solutions:**

✅ **Verify RFID UID in database:**
```sql
SELECT * FROM students WHERE rfid_uid = '438B3211';
```

✅ **Check UID format:**
- Must be uppercase: `438B3211`
- No spaces: `43 8B 32 11` ❌
- No dashes: `43-8B-32-11` ❌

✅ **Add student via Web UI** with exact RFID UID

### Issue 3: Frontend Cannot Reach Backend

**Symptom:**
```
Network Error
CORS Error
```

**Solutions:**

✅ **Check backend is running:**
```bash
curl http://localhost:8080/api/students
```

✅ **Verify .env file:**
```env
VITE_API_URL=http://localhost:8080/api
```

✅ **Restart frontend:**
```bash
npm run dev
```

✅ **Check CorsConfig.java exists:**
```
src/main/java/com/attendance/config/CorsConfig.java
```

### Issue 4: Database Connection Failed

**Symptom:**
```
Could not open JDBC Connection
Access denied for user 'root'@'localhost'
```

**Solutions:**

✅ **Check MySQL is running:**
```bash
# Windows
services.msc → MySQL → Start

# Mac
brew services start mysql

# Linux
sudo systemctl start mysql
```

✅ **Verify password in application.properties:**
```properties
spring.datasource.password=your_actual_password
```

✅ **Test MySQL connection:**
```bash
mysql -u root -p
```

### Issue 5: RFID Reader Not Working

**Symptom:**
```
Card not detected
```

**Solutions:**

✅ **Check 3.3V power** (not 5V!)
✅ **Verify SPI pins** (18, 19, 23)
✅ **Try moving card closer** to reader
✅ **Check RST pin** connection (GPIO 22)
✅ **Test with different card**

---

## 🚀 Deployment

### Backend Deployment (Render.com)

1. Create account on [Render.com](https://render.com)
2. New → Web Service
3. Connect GitHub repository
4. Configure:
   - **Build Command**: `./mvnw clean install`
   - **Start Command**: `java -jar target/attendance-system-0.0.1-SNAPSHOT.jar`
   - **Environment Variables**:
     ```
     SPRING_DATASOURCE_URL=jdbc