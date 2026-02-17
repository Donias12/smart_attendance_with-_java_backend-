# ✅ Quick Setup Checklist

Follow these steps in order:

## Before You Start

- [ ] Java JDK installed (`java -version` in terminal)
- [ ] XAMPP downloaded and installed
- [ ] MySQL JDBC driver downloaded

## Step-by-Step Setup

### 1. Install XAMPP
- [ ] Install XAMPP from apachefriends.org
- [ ] Open XAMPP Control Panel
- [ ] Click "Start" for Apache
- [ ] Click "Start" for MySQL
- [ ] Both should show GREEN status

### 2. Get MySQL JDBC Driver
- [ ] Download from: https://dev.mysql.com/downloads/connector/j/
- [ ] OR: https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar
- [ ] Save as `mysql-connector-java-8.0.33.jar`
- [ ] Place in project root folder (same folder as this file)

### 3. Create Database
- [ ] Open browser
- [ ] Go to: http://localhost/phpmyadmin
- [ ] Click "SQL" tab
- [ ] Open `database_setup.sql` file in notepad
- [ ] Copy ALL the text
- [ ] Paste into phpMyAdmin SQL box
- [ ] Click "Go" button
- [ ] Check left sidebar - you should see "attendance_db"
- [ ] Click "attendance_db"
- [ ] You should see 6 tables

### 4. Compile Project
**Windows:**
- [ ] Double-click `compile.bat`
- [ ] Wait for "Compilation successful!"
- [ ] Press any key to close

**Mac/Linux:**
- [ ] Open terminal in project folder
- [ ] Run: `chmod +x compile.sh`
- [ ] Run: `./compile.sh`
- [ ] Should see "Compilation successful!"

### 5. Run Application
**Windows:**
- [ ] Double-click `run.bat`
- [ ] Should see "Server is running on: http://localhost:3000"

**Mac/Linux:**
- [ ] Run: `./run.sh`
- [ ] Should see "Server is running on: http://localhost:3000"

### 6. Test Application
- [ ] Open browser
- [ ] Go to: http://localhost:3000
- [ ] Click "Lecturer Register"
- [ ] Create a test account
- [ ] Login successfully
- [ ] Create a test module

### 7. Verify in Database
- [ ] Go back to phpMyAdmin
- [ ] Click "attendance_db" → "lecturers" table
- [ ] Click "Browse" tab
- [ ] You should see your test lecturer!

## ✅ Success!

If all checkboxes are checked, you're ready to use the system!

---

## ❌ If Something Failed

### Compilation Failed?
- Check Java is installed: `java -version`
- Check MySQL JDBC jar is present and named correctly
- Delete `bin` folder and try again

### Database Creation Failed?
- Check XAMPP MySQL is running (green)
- Make sure you copied the ENTIRE database_setup.sql file
- Try running the SQL script again

### Server Won't Start?
- Check XAMPP MySQL is running
- Check database "attendance_db" exists
- Check tables are created
- Look at error messages in console

### Can't Access Website?
- Check server console says "Server is running"
- Try http://127.0.0.1:3000 instead
- Check firewall isn't blocking port 3000

---

## 🆘 Quick Fixes

**"MySQL JDBC driver not found"**
→ Download the JAR and put it in project folder

**"Access denied for user 'root'"**
→ XAMPP default password is empty. Edit config.properties if you changed it

**"Unknown database 'attendance_db'"**
→ Run database_setup.sql in phpMyAdmin

**"Communications link failure"**
→ Start MySQL in XAMPP Control Panel

---

## 📞 Need Help?

1. Read SETUP_MYSQL.md for detailed instructions
2. Check the Troubleshooting section
3. Ensure XAMPP is running (green status)
4. Verify database exists in phpMyAdmin
