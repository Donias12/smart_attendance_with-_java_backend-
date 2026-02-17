# 🎯 MYSQL VERSION - QUICK REFERENCE

## 📊 Setup Process Overview

```
┌─────────────────────┐
│  1. Install XAMPP   │
│     (MySQL Server)  │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  2. Start MySQL in  │
│   XAMPP Control     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  3. Download JDBC   │
│      Driver JAR     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  4. Run SQL Script  │
│   in phpMyAdmin     │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  5. Compile Java    │
│      Application    │
└──────────┬──────────┘
           │
           ▼
┌─────────────────────┐
│  6. Run Server      │
│   (localhost:3000)  │
└─────────────────────┘
```

## 🔌 Connection Flow

```
┌──────────────┐         ┌──────────────┐         ┌──────────────┐
│   Browser    │  HTTP   │ Java Server  │  JDBC   │    MySQL     │
│ localhost:   │ ◄─────► │   (Main.     │ ◄─────► │  (XAMPP)     │
│    3000      │         │    java)     │         │  Port 3306   │
└──────────────┘         └──────────────┘         └──────────────┘
```

## 📁 Required Files Checklist

```
✅ slf4j-api.jar                    (Included)
✅ slf4j-simple.jar                 (Included)
✅ mysql-connector-java-8.0.33.jar  (DOWNLOAD NEEDED!)
✅ database_setup.sql               (Included)
✅ config.properties                (Included)
✅ All src/ files                   (Included)
✅ All webapp/ files                (Included)
✅ compile.bat / compile.sh         (Included)
✅ run.bat / run.sh                 (Included)
```

## ⚙️ Configuration File (config.properties)

```properties
# Default XAMPP settings - Works out of the box!
db.host=localhost       # MySQL server address
db.port=3306           # MySQL default port
db.name=attendance_db  # Database name
db.user=root           # XAMPP default username
db.password=           # XAMPP default password (empty)
```

## 🗄️ Database Tables Created

```
attendance_db
├── lecturers          (Lecturer accounts)
├── students           (Student accounts)
├── modules            (Course modules)
├── sessions           (Attendance sessions with codes)
├── attendance         (Attendance records)
└── module_students    (Module enrollments)
```

## 🌐 Web Interface URLs

```
Main Site:       http://localhost:3000
phpMyAdmin:      http://localhost/phpmyadmin
Test Page:       http://localhost:3000/test-session.html
```

## 🎮 XAMPP Control Panel Status

```
✅ GREEN = Running (Good!)
❌ RED   = Stopped (Start it!)

Apache  [✅]  ← For phpMyAdmin
MySQL   [✅]  ← For Database (REQUIRED!)
```

## 📝 Command Reference

### Windows
```batch
# Compile
compile.bat

# Run
run.bat

# Check MySQL status
netstat -an | find "3306"
```

### Mac/Linux
```bash
# Compile
chmod +x compile.sh
./compile.sh

# Run
./run.sh

# Check MySQL status
lsof -i:3306
```

## 🔍 Verification Steps

### 1. Check XAMPP
```
Open XAMPP Control Panel
→ MySQL should be GREEN
```

### 2. Check Database
```
Open http://localhost/phpmyadmin
→ Click "attendance_db" on left
→ Should see 6 tables
```

### 3. Check JDBC Driver
```
Windows: dir mysql-connector-java-8.0.33.jar
Linux/Mac: ls -lh mysql-connector-java-8.0.33.jar
→ Should see file (~2.4 MB)
```

### 4. Check Compilation
```
Look for "bin" folder
→ Should contain .class files
```

### 5. Check Server
```
Console should show:
"✓ Successfully connected to MySQL database: attendance_db"
"✓ Server started on port 3000"
```

## 🚨 Common Error Messages & Solutions

| Error | Cause | Solution |
|-------|-------|----------|
| "MySQL JDBC driver not found" | JAR missing | Download JDBC driver |
| "Access denied for user 'root'" | Wrong password | Check config.properties |
| "Unknown database 'attendance_db'" | DB not created | Run database_setup.sql |
| "Communications link failure" | MySQL stopped | Start MySQL in XAMPP |
| "Port 3306 already in use" | Conflict | Close other MySQL instances |
| "Compilation failed" | Missing files | Check all src/ files exist |

## 💾 Database Operations

### Backup Database
```
phpMyAdmin → attendance_db → Export → Go
```

### View All Data
```
phpMyAdmin → attendance_db → [table name] → Browse
```

### Clear All Data
```sql
TRUNCATE TABLE attendance;
TRUNCATE TABLE module_students;
TRUNCATE TABLE sessions;
TRUNCATE TABLE modules;
TRUNCATE TABLE students;
TRUNCATE TABLE lecturers;
```

### Reset and Recreate
```
Drop database → Run database_setup.sql again
```

## 📊 Database Relationships

```
lecturers ─┬─► modules ─┬─► sessions ─► attendance
           │            │
students ──┴─► module_students
```

## 🎯 Key Differences from SQLite Version

| Feature | SQLite | MySQL |
|---------|--------|-------|
| Database Server | No | Yes (XAMPP) |
| Driver File | sqlite-jdbc.jar | mysql-connector-java.jar |
| Database File | attendance.db | MySQL server |
| Management Tool | None | phpMyAdmin ✓ |
| Setup Steps | 2 | 6 |
| Multi-user Support | Limited | Excellent ✓ |

## 🏃 Quick Start (TL;DR)

```
1. Install XAMPP → Start MySQL
2. Download mysql-connector-java-8.0.33.jar → Put in project folder
3. phpMyAdmin → Run database_setup.sql
4. Run: compile.bat (or compile.sh)
5. Run: run.bat (or run.sh)
6. Browse: http://localhost:3000
```

## 📞 Help Resources

```
Setup Guide:     SETUP_MYSQL.md
Checklist:       CHECKLIST.md
JDBC Download:   DOWNLOAD_JDBC_DRIVER.md
Features List:   FEATURES.md
```

---

**Remember**: MySQL must be running in XAMPP before starting the application!

**Tip**: Keep XAMPP Control Panel open while developing to monitor MySQL status.
