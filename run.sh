#!/bin/bash

echo "==================================="
echo "  Starting Smart Attendance System"
echo "  MySQL/XAMPP Version"
echo "==================================="
echo ""

# Check if compiled
if [ ! -d "bin" ]; then
    echo "ERROR: Project not compiled. Run './compile.sh' first."
    exit 1
fi

# Check if MySQL JDBC driver exists
if [ ! -f "mysql-connector-java-8.0.33.jar" ]; then
    echo "ERROR: MySQL JDBC driver not found!"
    echo "Please ensure mysql-connector-java-8.0.33.jar is in this folder."
    exit 1
fi

# Check if MySQL is running
echo "Checking if MySQL is running..."
if lsof -i:3306 >/dev/null 2>&1 || netstat -an 2>/dev/null | grep -q ":3306.*LISTEN"; then
    echo "MySQL is running - OK"
    echo ""
else
    echo ""
    echo "========================================"
    echo "  WARNING: MySQL doesn't seem to be running!"
    echo "========================================"
    echo ""
    echo "Please:"
    echo "1. Open XAMPP Control Panel"
    echo "2. Start MySQL"
    echo "3. Wait for it to start"
    echo "4. Run this script again"
    echo ""
    exit 1
fi

# Run the application
java -cp "bin:mysql-connector-java-8.0.33.jar:slf4j-api.jar:slf4j-simple.jar" Main
