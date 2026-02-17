# Smart Attendance System - MySQL/XAMPP Version

A complete attendance management system with **MySQL database** support, designed for use with XAMPP.

## 🌟 What's Different in This Version?

This version uses **MySQL** instead of SQLite, providing:
- ✅ Professional database server (MySQL)
- ✅ phpMyAdmin for visual database management
- ✅ Better performance for multiple users
- ✅ Proper database server architecture
- ✅ Industry-standard RDBMS

## 🚀 Key Features

### For Lecturers
- ✅ Create and manage multiple modules
- ✅ Generate time-limited session codes (5-120 minutes)
- ✅ Real-time active session monitoring
- ✅ View top 10 most attending students
- ✅ View bottom 10 least attending students
- ✅ Complete attendance analytics
- ✅ Permanent invite codes for enrollment

### For Students
- ✅ Sign attendance using session codes
- ✅ Track attendance across all modules
- ✅ Real-time statistics
- ✅ Simple, intuitive interface

### System Features
- ✅ MySQL database with XAMPP
- ✅ phpMyAdmin for database management
- ✅ Session codes expire automatically
- ✅ Comprehensive analytics
- ✅ Secure authentication
- ✅ Responsive web interface

## 📋 Requirements

1. **Java JDK 8 or higher**
2. **XAMPP** (includes Apache and MySQL)
3. **MySQL JDBC Driver** (mysql-connector-java-8.0.33.jar)
4. **Modern web browser**

## 🛠️ Quick Setup

### 1️⃣ Install XAMPP
```
Download from: https://www.apachefriends.org/
Install and start Apache + MySQL
```

### 2️⃣ Download MySQL JDBC Driver
```
Download from: https://dev.mysql.com/downloads/connector/j/
OR: https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
Place in project root folder
```

### 3️⃣ Create Database
```
1. Open http://localhost/phpmyadmin
2. Click "SQL" tab
3. Copy entire database_setup.sql file
4. Paste and click "Go"
```

### 4️⃣ Compile
**Windows:**
```
compile.bat
```

**Mac/Linux:**
```bash
chmod +x compile.sh
./compile.sh
```

### 5️⃣ Run
**Windows:**
```
run.bat
```

**Mac/Linux:**
```bash
./run.sh
```

### 6️⃣ Access
```
Open browser: http://localhost:3000
```

## 📚 Documentation

- **SETUP_MYSQL.md** - Complete detailed setup guide
- **CHECKLIST.md** - Step-by-step checklist
- **DOWNLOAD_JDBC_DRIVER.md** - How to get MySQL JDBC driver
- **database_setup.sql** - SQL script to create database
- **config.properties** - Database configuration

## 🎯 Technology Stack

### Backend
- **Java 8+** - Server-side language
- **MySQL** - Database server
- **HttpServer** - Built-in Java web server
- **JDBC** - Database connectivity

### Frontend
- **HTML5** - Structure
- **CSS3** - Styling
- **Vanilla JavaScript (ES6+)** - Logic and interactivity

### Database
- **MySQL 5.7+** - Relational database
- **phpMyAdmin** - Database management tool

## 📊 Database Schema

```sql
lecturers (id, username, email, password, class_year)
students (id, reg_number, name, email, password, organization)
modules (id, lecturer_id, module_name, academic_year, max_students, invite_code)
sessions (id, module_id, session_code, duration_minutes, expires_at, is_active)
attendance (id, session_id, student_id, signed_at)
module_students (id, module_id, student_id, joined_at)
```

## 🔧 Configuration

Edit `config.properties` to change database settings:

```properties
db.host=localhost
db.port=3306
db.name=attendance_db
db.user=root
db.password=
```

Default settings work with standard XAMPP installation.

## 🐛 Troubleshooting

### MySQL JDBC driver not found
- Download mysql-connector-java-8.0.33.jar
- Place in project root folder
- Check filename is exactly correct

### Access denied for user 'root'
- Default XAMPP password is empty
- If you set a password, update config.properties

### Unknown database 'attendance_db'
- Run database_setup.sql in phpMyAdmin
- Ensure all tables are created

### Communications link failure
- Start MySQL in XAMPP Control Panel
- Ensure it shows green status

## 📁 Project Structure

```
SmartAttendance_MySQL/
│
├── config.properties              # Database configuration
├── database_setup.sql             # MySQL database creation script
├── mysql-connector-java-8.0.33.jar  # MySQL JDBC driver (download separately)
│
├── compile.bat / compile.sh       # Compilation scripts
├── run.bat / run.sh               # Run scripts
│
├── src/                           # Java source code
│   ├── Main.java
│   ├── database/
│   │   └── Database.java          # MySQL connection logic
│   ├── controllers/
│   ├── server/
│   └── utils/
│
└── webapp/                        # Frontend files
    ├── index.html
    ├── lecturer-dashboard.html
    ├── student-dashboard.html
    ├── module-detail.html
    └── styles.css
```

## 💡 Tips

1. **Keep XAMPP Running** - MySQL must be active
2. **Use phpMyAdmin** - Easy database viewing and management
3. **Backup Database** - Export from phpMyAdmin regularly
4. **Check Console** - Server shows detailed connection info
5. **Config File** - Centralized configuration management

## 🔒 Security Features

- Password hashing (SHA-256)
- Token-based authentication
- Session expiration enforcement
- SQL injection prevention
- Input validation

## 🌐 API Endpoints

### Lecturer
- POST `/api/lecturer/register`
- POST `/api/lecturer/login`
- GET `/api/lecturer/modules`

### Student
- POST `/api/student/register`
- POST `/api/student/login`
- POST `/api/student/sign-attendance`
- GET `/api/student/stats`

### Module
- POST `/api/module/create`
- GET `/api/module/statistics`

### Session
- POST `/api/session/generate`
- GET `/api/session/active`
- POST `/api/session/end`

## 📝 License

Educational use - Free to use and modify

## 🙏 Support

For detailed setup instructions, see **SETUP_MYSQL.md**

For step-by-step guide, see **CHECKLIST.md**

---

**Made with ❤️ for better attendance management using MySQL/XAMPP**

*Version 2.0 - MySQL Edition*

### For Lecturers
- ✅ Create and manage multiple modules
- ✅ **Generate time-limited session codes** (5, 10, 15, 30, 60, 90, or 120 minutes)
- ✅ **Real-time active session monitoring** with attendance count
- ✅ **View top 10 most attending students** per module
- ✅ **View bottom 10 least attending students** per module
- ✅ Complete attendance analytics and reporting
- ✅ Permanent invite codes for student enrollment
- ✅ Manual session termination

### For Students
- ✅ **Sign attendance using session codes** provided by lecturers
- ✅ View all enrolled modules
- ✅ Track attendance rate across all modules
- ✅ Real-time attendance statistics
- ✅ Simple, intuitive interface

### System Features
- ✅ **Session codes expire automatically** after set time limit
- ✅ **Session validation** - students can only sign once per session
- ✅ **Enrollment verification** - students must be enrolled in module
- ✅ **Comprehensive analytics** with attendance rankings
- ✅ Secure authentication with JWT-like tokens
- ✅ SQLite database (no external database required)
- ✅ Responsive web interface
- ✅ Works on Windows, Mac, and Linux

## 📋 Requirements

- Java 8 or higher
- Modern web browser (Chrome, Firefox, Safari, Edge)
- No additional software required!

## 🛠️ Installation & Setup

### Windows

1. **Compile the project:**
   ```
   compile.bat
   ```

2. **Run the server:**
   ```
   run.bat
   ```

### Mac/Linux

1. **Make scripts executable:**
   ```bash
   chmod +x compile.sh run.sh
   ```

2. **Compile the project:**
   ```bash
   ./compile.sh
   ```

3. **Run the server:**
   ```bash
   ./run.sh
   ```

The server will start on `http://localhost:3000`

## 📖 Usage Guide

### For Lecturers

1. **Register/Login**
   - Navigate to `http://localhost:3000`
   - Click "Lecturer Login" or "Lecturer Register"
   - Create an account or login

2. **Create a Module**
   - Click "Create Module" button
   - Enter module name, academic year, and max students
   - An invite code will be generated automatically

3. **Generate Session Code** (NEW FEATURE!)
   - Go to your module
   - Click "🎯 Generate Session" button
   - Select session duration (5-120 minutes)
   - Share the generated code with students
   - Code expires automatically after the set duration
   - Monitor attendance in real-time

4. **View Attendance Analytics**
   - Click "📊 View Details" on any module
   - See **Top 10 Most Attending Students**
   - See **Bottom 10 Least Attending Students**
   - View complete student attendance list
   - Monitor active sessions with live attendance count

5. **End Active Session**
   - In module details, click "🛑 End Session" to terminate early
   - Or let it expire automatically

### For Students

1. **Register/Login**
   - Navigate to `http://localhost:3000`
   - Click "Student Login" or "Student Register"
   - Use module invite code during registration to enroll

2. **Sign Attendance** (NEW FEATURE!)
   - Click "✍️ Sign Attendance" in navigation
   - Enter the session code provided by your lecturer
   - Submit before the code expires
   - See confirmation message
   - Your stats update automatically

3. **Track Your Progress**
   - View all your modules
   - See attendance rate for each module
   - Monitor overall attendance statistics

## 🎯 Session Code System

### How It Works

1. **Lecturer generates a session code:**
   - Selects duration (5 to 120 minutes)
   - System generates a unique code
   - Code is valid only for the specified duration

2. **Students sign attendance:**
   - Enter the session code
   - System verifies:
     - Code is valid and not expired
     - Student is enrolled in the module
     - Student hasn't already signed for this session
   - Attendance is recorded with timestamp

3. **Automatic expiration:**
   - Codes expire after the set time
   - Expired codes cannot be used
   - Lecturers can end sessions manually

## 📊 Attendance Analytics

### Top Attending Students
- Displays students with highest attendance rates
- Shows up to 10 students
- Includes attendance count and percentage
- Ranked by number of sessions attended

### Least Attending Students
- Displays students with lowest attendance rates
- Shows up to 10 students
- Helps identify students who need attention
- Includes full attendance statistics

### All Students View
- Complete list of all enrolled students
- Individual attendance tracking
- Attendance rate calculation
- Visual indicators (green/yellow/red)

## 🗄️ Database Schema

```
lecturers
├── id
├── username
├── email
├── password
└── class_year

students
├── id
├── reg_number
├── name
├── email
├── password
└── organization

modules
├── id
├── lecturer_id
├── module_name
├── academic_year
├── max_students
└── invite_code

sessions (ENHANCED)
├── id
├── module_id
├── session_code
├── duration_minutes
├── expires_at
├── created_at
└── is_active

attendance
├── id
├── session_id
├── student_id
└── signed_at

module_students
├── module_id
└── student_id
```

## 🔒 Security Features

- Password hashing for all accounts
- Token-based authentication
- Session expiration enforcement
- Enrollment verification
- Duplicate attendance prevention
- Input validation

## 🌐 API Endpoints

### Lecturer Endpoints
- POST `/api/lecturer/register` - Register new lecturer
- POST `/api/lecturer/login` - Login
- GET `/api/lecturer/profile` - Get profile
- GET `/api/lecturer/modules` - Get all modules

### Student Endpoints
- POST `/api/student/register` - Register new student
- POST `/api/student/login` - Login
- GET `/api/student/profile` - Get profile
- GET `/api/student/modules` - Get enrolled modules
- POST `/api/student/sign-attendance` - Sign attendance with code
- GET `/api/student/stats` - Get attendance statistics

### Module Endpoints
- POST `/api/module/create` - Create new module
- GET `/api/module/details/{id}` - Get module details
- GET `/api/module/statistics?module_id={id}` - Get attendance analytics

### Session Endpoints (NEW)
- POST `/api/session/generate` - Generate session code
- GET `/api/session/active?module_id={id}` - Get active session
- POST `/api/session/end` - End active session

## 💡 Tips & Best Practices

### For Lecturers
- Generate session codes at the start of class
- Choose appropriate durations (15-30 minutes for most classes)
- Monitor the active session display for attendance count
- Check attendance analytics weekly
- End sessions manually if class ends early

### For Students
- Sign attendance as soon as you receive the code
- Don't share codes with absent students (tracked by timestamp)
- Check your attendance rate regularly
- Contact your lecturer if you have attendance discrepancies

## 🐛 Troubleshooting

### Server won't start
- Check if port 3000 is already in use
- Ensure Java is installed: `java -version`
- Recompile the project

### Can't access from other devices
- Use your computer's IP address instead of localhost
- Example: `http://192.168.1.100:3000`
- Ensure firewall allows connections on port 3000

### Session code not working
- Check if code has expired
- Verify you're enrolled in the module
- Ensure you haven't already signed for this session

## 📝 Change Log

### Enhanced Edition (v2.0)
- ✅ Added time-limited session code generation
- ✅ Implemented session code expiration
- ✅ Added top 10 most attending students analytics
- ✅ Added bottom 10 least attending students analytics
- ✅ Added real-time active session monitoring
- ✅ Added manual session termination
- ✅ Enhanced student dashboard with code signing
- ✅ Improved UI/UX with better visual feedback
- ✅ Added comprehensive attendance statistics
- ✅ Fixed all logic issues from previous version

## 📄 License

This project is provided as-is for educational purposes.

## 🤝 Support

If you encounter any issues or have questions, please check:
1. The troubleshooting section above
2. Ensure all requirements are met
3. Check console output for error messages

---

**Made with ❤️ for better attendance management**

*Version 2.0 - Enhanced Edition*
