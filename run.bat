@echo off
echo ===================================
echo   Starting Smart Attendance System
echo   MySQL/XAMPP Version
echo ===================================
echo.

REM Check if compiled
if not exist bin (
    echo ERROR: Project not compiled. Run 'compile.bat' first.
    pause
    exit /b 1
)

REM Check if MySQL JDBC driver exists
if not exist mysql-connector-java-8.0.33.jar (
    echo ERROR: MySQL JDBC driver not found!
    echo Please ensure mysql-connector-java-8.0.33.jar is in this folder.
    pause
    exit /b 1
)

REM Check if MySQL is running
echo Checking if MySQL is running...
netstat -an | find "3306" | find "LISTENING" >nul
if errorlevel 1 (
    echo.
    echo ========================================
    echo   WARNING: MySQL doesn't seem to be running!
    echo ========================================
    echo.
    echo Please:
    echo 1. Open XAMPP Control Panel
    echo 2. Click 'Start' for MySQL
    echo 3. Wait for it to turn green
    echo 4. Run this script again
    echo.
    pause
    exit /b 1
)

echo MySQL is running - OK
echo.

REM Run the application
java -cp "bin;mysql-connector-java-8.0.33.jar;slf4j-api.jar;slf4j-simple.jar" Main

pause
