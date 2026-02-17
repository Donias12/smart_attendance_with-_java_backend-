# 📥 HOW TO GET MySQL JDBC Driver

You need the MySQL JDBC driver file: **mysql-connector-java-8.0.33.jar**

This file is required for Java to connect to MySQL database.

---

## ⚡ Quick Download (Recommended)

**Direct Download Link:**
https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.0.33/mysql-connector-j-8.0.33.jar

1. Click the link above
2. Your browser will download the JAR file
3. **Rename it** to: `mysql-connector-java-8.0.33.jar`
4. **Move it** to your project folder (same location as this file)

✅ Done!

---

## 🌐 Official Download (Alternative)

If the quick link doesn't work:

1. **Go to**: https://dev.mysql.com/downloads/connector/j/

2. **Select**:
   - Platform: **Platform Independent**
   - Operating System: Select ZIP Archive

3. **Download**:
   - Click "Download" button
   - You may need to create Oracle account (or click "No thanks, just start my download")

4. **Extract**:
   - Unzip the downloaded file
   - Look for a file named like: `mysql-connector-j-8.0.33.jar`

5. **Rename** (if needed):
   - Rename to exactly: `mysql-connector-java-8.0.33.jar`

6. **Move**:
   - Copy to your project root folder

---

## 📁 Where to Place the JAR File

```
SmartAttendance_MySQL/
├── mysql-connector-java-8.0.33.jar  ← PUT IT HERE!
├── compile.bat
├── run.bat
├── config.properties
├── database_setup.sql
├── src/
└── webapp/
```

The JAR file should be in the **same folder** as:
- compile.bat / compile.sh
- run.bat / run.sh
- config.properties

---

## ✅ Verify Installation

**Windows (Command Prompt):**
```
dir mysql-connector-java-8.0.33.jar
```

**Mac/Linux (Terminal):**
```bash
ls -lh mysql-connector-java-8.0.33.jar
```

You should see the file listed!

---

## ⚠️ Common Mistakes

### ❌ Wrong filename
- File must be named **exactly**: `mysql-connector-java-8.0.33.jar`
- Not: `mysql-connector-j-8.0.33.jar`
- Not: `mysql-connector-java.jar`

### ❌ Wrong location
- Must be in **project root folder**
- Not in `src/` folder
- Not in `bin/` folder
- Same level as `compile.bat`

### ❌ Different version
- If you download version 8.2.0 or 9.0.0, that's OK!
- Just **update** the filenames in:
  - `compile.bat` line 12
  - `compile.sh` line 19
  - `run.bat` line 14
  - `run.sh` line 14

---

## 🔍 File Size

The MySQL JDBC driver is approximately **2.4 MB**

If your file is much smaller or larger, you may have downloaded the wrong thing.

---

## 🆘 Still Can't Get It?

**Option 1**: Use older version
- Search for "mysql-connector-java 5.1.49 download"
- It's older but still works

**Option 2**: Ask someone
- The file is safe and widely distributed
- Any Java developer will have it
- Can be shared via USB or email

**Option 3**: Alternative source
- Maven Repository: https://mvnrepository.com/artifact/mysql/mysql-connector-java
- Click version 8.0.33
- Click "jar" download link

---

## ✨ After Download

Once you have the JAR file in place:

1. Run `compile.bat` (Windows) or `./compile.sh` (Mac/Linux)
2. It should compile successfully!
3. If not, check the filename and location again

---

**Good luck! 🚀**
