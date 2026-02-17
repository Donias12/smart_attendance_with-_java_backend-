# 🚀 Smart Attendance System - MySQL/XAMPP Version

## Complete Setup Guide

This version uses **MySQL** database instead of SQLite, requiring **XAMPP** to be installed and running.

---

## 📋 Prerequisites

1. **Java JDK 8 or higher** installed
2. **XAMPP** installed (includes Apache and MySQL)
3. **MySQL JDBC Driver** (mysql-connector-java-8.0.33.jar)

---

## 🔧 Installation Steps

### Step 1: Install XAMPP

1. Download XAMPP from: https://www.apachefriends.org/
2. Install XAMPP (default location is fine)
   - **Windows**: `C:\xampp`
   - **Mac**: `/Applications/XAMPP`
   - **Linux**: `/opt/lampp`
3. Open XAMPP Control Panel
4. **Start Apache** (for phpMyAdmin)
5. **Start MySQL** (the database server)

✅ **Verify**: Both services should show **green** status

---

### Step 2: Download MySQL JDBC Driver

**IMPORTANT**: You need the MySQL connector to connect Java to MySQL.

#### Option A: Download from Official Site
1. Go to: https://dev.mysql.com/downloads/connector/j/
2. Select **"Platform Independent"** ZIP
3. Download the file
4. Extract and find `mysql-connector-j-8.0.33.jar` (or similar version)
5. **Copy this JAR file** to your project root folder (same location as this README)

#### Option B: Direct Download Link
- https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
- Save as `mysql-connector-java-8.0.33.jar` in project root

✅ **Verify**: You should see `mysql-connector-java-8.0.33.jar` in the project folder

---

### Step 3: Create MySQL Database

1. **Open phpMyAdmin**
   - Go to: http://localhost/phpmyadmin
   - Default username: `root`
   - Default password: *(leave empty)*

2. **Create Database**
   - Click **"SQL"** tab at the top
   - Copy the **entire contents** of `database_setup.sql`
   - Paste into the SQL query box
   - Click **"Go"** button

3. **Verify Tables Created**
   - Click **"attendance_db"** in the left sidebar
   - You should see 6 tables:
     - ✅ lecturers
     - ✅ students
     - ✅ modules
     - ✅ sessions
     - ✅ attendance
     - ✅ module_students

---

### Step 4: Configure Database Connection (Optional)

The application uses default XAMPP settings:
- **Host**: localhost
- **Port**: 3306
- **Database**: attendance_db
- **Username**: root
- **Password**: *(empty)*

If you've changed your MySQL password or settings, edit `config.properties`:

```properties
db.host=localhost
db.port=3306
db.name=attendance_db
db.user=root
db.password=YOUR_PASSWORD_HERE
```

---

### Step 5: Compile the Application

#### Windows:
```
compile.bat
```

#### Mac/Linux:
```bash
chmod +x compile.sh
./compile.sh
```

✅ **Expected Output**:
```
========================================
  Compilation successful!
========================================

NEXT STEPS:
1. Make sure XAMPP MySQL is running
2. Run the database_setup.sql in phpMyAdmin
3. Run 'run.bat' to start the server
```

---

### Step 6: Run the Application

#### Windows:
```
run.bat
```

#### Mac/Linux:
```bash
./run.sh
```

✅ **Expected Output**:
```
==============================================
  Smart Attendance System - Enhanced Edition
==============================================

Connecting to MySQL database...
Host: localhost:3306
Database: attendance_db
User: root
✓ Successfully connected to MySQL database: attendance_db
✓ Tables should already exist (created via SQL script)
✓ Server started on port 3000

==============================================
  Server is running on:
  http://localhost:3000
==============================================
```

---

## 🌐 Access the Application

Open your browser and go to: **http://localhost:3000**

---

## 🎯 Quick Test

1. **Register as Lecturer**
   - Go to Lecturer Register
   - Create an account
   - Login

2. **Create a Module**
   - Click "Create Module"
   - Fill in details
   - Note the invite code

3. **Check Database**
   - Open phpMyAdmin
   - Go to attendance_db → lecturers table
   - You should see your lecturer account!

---

## 🔍 Troubleshooting

### Error: "MySQL JDBC driver not found"
**Problem**: The JAR file is missing or named incorrectly

**Solution**:
1. Ensure `mysql-connector-java-8.0.33.jar` exists in project root
2. Check filename is **exactly** `mysql-connector-java-8.0.33.jar`
3. If you have a different version, update the filenames in:
   - `compile.bat` / `compile.sh`
   - `run.bat` / `run.sh`

---

### Error: "Access denied for user 'root'"
**Problem**: MySQL password is incorrect

**Solution**:
1. Default XAMPP password is **empty** (no password)
2. If you set a password, update `config.properties`:
   ```
   db.password=your_password_here
   ```

---

### Error: "Unknown database 'attendance_db'"
**Problem**: Database was not created

**Solution**:
1. Open phpMyAdmin: http://localhost/phpmyadmin
2. Click "SQL" tab
3. Copy and paste **entire** `database_setup.sql` file
4. Click "Go"

---

### Error: "Communications link failure"
**Problem**: MySQL is not running

**Solution**:
1. Open XAMPP Control Panel
2. Click **"Start"** next to MySQL
3. Wait for it to turn **green**
4. Try running the application again

---

### Warning: "MySQL doesn't seem to be running"
**Problem**: MySQL service is not started

**Solution**:
1. Open XAMPP Control Panel
2. Ensure MySQL shows **green** status
3. If red, click "Start"

---

### Error during compilation
**Problem**: Java files have errors

**Solution**:
1. Ensure you have Java JDK installed: `java -version`
2. Check all files were extracted properly
3. Try deleting `bin/` folder and recompiling

---

## 📊 Database Management

### View Data in phpMyAdmin

1. Open: http://localhost/phpmyadmin
2. Click **"attendance_db"** on left
3. Click any table to view data
4. Use **"Browse"** tab to see records

### Backup Database

**Method 1: phpMyAdmin**
1. Click **"attendance_db"**
2. Click **"Export"** tab
3. Click **"Go"**
4. Save the .sql file

**Method 2: Command Line**
```bash
mysqldump -u root attendance_db > backup.sql
```

### Restore Database

**Method 1: phpMyAdmin**
1. Click **"attendance_db"**
2. Click **"Import"** tab
3. Choose your backup.sql file
4. Click **"Go"**

**Method 2: Command Line**
```bash
mysql -u root attendance_db < backup.sql
```

### Reset Database (Clear All Data)

In phpMyAdmin SQL tab:
```sql
-- Delete all data but keep tables
USE attendance_db;
TRUNCATE TABLE attendance;
TRUNCATE TABLE module_students;
TRUNCATE TABLE sessions;
TRUNCATE TABLE modules;
TRUNCATE TABLE students;
TRUNCATE TABLE lecturers;
```

---

## 🔄 Differences from SQLite Version

| Feature | SQLite Version | MySQL Version |
|---------|---------------|---------------|
| **Database Server** | None (file-based) | XAMPP MySQL required |
| **Setup** | Just run | Install XAMPP + create DB |
| **JDBC Driver** | sqlite-jdbc.jar | mysql-connector-java.jar |
| **Data File** | attendance.db | MySQL server |
| **phpMyAdmin** | No | Yes ✓ |
| **Multi-user** | Limited | Excellent |
| **Performance** | Good for small | Better for large |
| **Deployment** | Very easy | Moderate |

---

## ✅ Advantages of MySQL Version

1. **Professional Database**: Industry-standard RDBMS
2. **Better Performance**: Optimized for concurrent access
3. **phpMyAdmin**: Easy visual database management
4. **Scalability**: Handles more users and data
5. **Advanced Features**: Stored procedures, triggers, views
6. **Better Backups**: Multiple backup tools available
7. **Remote Access**: Can connect from other machines
8. **ACID Compliance**: Full transaction support

---

## 📁 File Structure

```
SmartAttendance_MySQL/
│
├── config.properties              ← Database configuration
├── database_setup.sql             ← Run this in phpMyAdmin!
├── mysql-connector-java-8.0.33.jar  ← Download this!
│
├── compile.bat / compile.sh       ← Compile scripts
├── run.bat / run.sh               ← Run scripts
│
├── src/                           ← Java source code
│   ├── Main.java
│   ├── database/
│   │   └── Database.java          ← Modified for MySQL
│   ├── controllers/
│   ├── server/
│   └── utils/
│
└── webapp/                        ← Frontend (unchanged)
    ├── index.html
    ├── lecturer-dashboard.html
    ├── student-dashboard.html
    └── ...
```

---

## 🎓 Learning Resources

**MySQL Basics:**
- Official Docs: https://dev.mysql.com/doc/
- phpMyAdmin: https://docs.phpmyadmin.net/

**XAMPP:**
- Official Site: https://www.apachefriends.org/
- Tutorials: https://www.apachefriends.org/faq_windows.html

---

## 💡 Tips

1. **Keep XAMPP Running**: MySQL must be running for the app to work
2. **Use phpMyAdmin**: Great for viewing and managing data
3. **Backup Regularly**: Export your database weekly
4. **Check Console**: Server console shows detailed MySQL connection info
5. **Config File**: Use config.properties for easy configuration changes

---

## 🚨 Important Notes

- ⚠️ **XAMPP must be running** before starting the application
- ⚠️ **Database must be created** using the SQL script
- ⚠️ **MySQL JDBC driver** must be downloaded separately
- ⚠️ Default MySQL port is **3306** (ensure it's not blocked)
- ⚠️ Default password is **empty** for XAMPP MySQL

---

## ✨ Features (Same as SQLite Version)

All features from the original version are maintained:
- ✅ Session code generation with time limits
- ✅ Student attendance signing
- ✅ Top 10 most attending students
- ✅ Bottom 10 least attending students
- ✅ Real-time session monitoring
- ✅ Comprehensive analytics

---

## 📞 Support

If you encounter issues:

1. **Check XAMPP**: Ensure MySQL is running (green in control panel)
2. **Check Database**: Verify tables exist in phpMyAdmin
3. **Check JDBC Driver**: Ensure JAR file is present
4. **Check Console**: Look for error messages in terminal
5. **Check Ports**: Ensure port 3306 (MySQL) and 3000 (server) are free

---

**Happy Attendance Tracking with MySQL! 🎉**
