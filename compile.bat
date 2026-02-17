@echo off
echo ===================================
echo   Compiling Smart Attendance System
echo   MySQL/XAMPP Version
echo ===================================
echo.

REM Check if MySQL JDBC driver exists
if not exist mysql-connector-java-8.0.33.jar (
    echo ERROR: MySQL JDBC driver not found!
    echo.
    echo Please download mysql-connector-java-8.0.33.jar and place it in this folder.
    echo Download from: https://dev.mysql.com/downloads/connector/j/
    echo.
    pause
    exit /b 1
)

REM Create bin directory if it doesn't exist
if not exist bin mkdir bin

REM Compile all Java files with MySQL driver
echo Compiling Java files...
javac -d bin -cp ".;mysql-connector-java-8.0.33.jar;slf4j-api.jar;slf4j-simple.jar" src\database\*.java src\utils\*.java src\server\*.java src\controllers\*.java src\Main.java

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo   Compilation successful!
    echo ========================================
    echo.
    echo NEXT STEPS:
    echo 1. Make sure XAMPP MySQL is running
    echo 2. Run the database_setup.sql in phpMyAdmin
    echo 3. Run 'run.bat' to start the server
    echo.
) else (
    echo.
    echo ========================================
    echo   Compilation failed!
    echo ========================================
    echo.
    echo Please check the error messages above.
    echo.
    pause
    exit /b 1
)

pause
