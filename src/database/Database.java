package database;

import java.sql.*;
import java.io.FileInputStream;
import java.util.Properties;

/**
 * Database Manager - MySQL Version for XAMPP
 * Handles all database operations using MySQL
 */
public class Database {
    
    private static Connection connection;
    
    // MySQL Configuration - Default XAMPP settings
    private static String DB_HOST = "localhost";
    private static String DB_PORT = "3306";
    private static String DB_NAME = "attendance_db";
    private static String DB_USER = "root";
    private static String DB_PASSWORD = "";
    
    /**
     * Load configuration from config.properties if available
     */
    private static void loadConfig() {
        try (FileInputStream fis = new FileInputStream("config.properties")) {
            Properties props = new Properties();
            props.load(fis);
            
            DB_HOST = props.getProperty("db.host", DB_HOST);
            DB_PORT = props.getProperty("db.port", DB_PORT);
            DB_NAME = props.getProperty("db.name", DB_NAME);
            DB_USER = props.getProperty("db.user", DB_USER);
            DB_PASSWORD = props.getProperty("db.password", DB_PASSWORD);
            
            System.out.println("✓ Configuration loaded from config.properties");
        } catch (Exception e) {
            System.out.println("Using default MySQL configuration (XAMPP defaults)");
        }
    }
    
    /**
     * Initialize database connection
     */
    public static void initialize() throws SQLException {
        loadConfig();
        
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Build connection URL
            String url = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME 
                       + "?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            
            System.out.println("Connecting to MySQL database...");
            System.out.println("Host: " + DB_HOST + ":" + DB_PORT);
            System.out.println("Database: " + DB_NAME);
            System.out.println("User: " + DB_USER);
            
            // Connect to database
            connection = DriverManager.getConnection(url, DB_USER, DB_PASSWORD);
            
            System.out.println("✓ Successfully connected to MySQL database: " + DB_NAME);
            System.out.println("✓ Tables should already exist (created via SQL script)");
            
        } catch (ClassNotFoundException e) {
            System.err.println("✗ MySQL JDBC driver not found!");
            System.err.println("Please ensure mysql-connector-java-8.0.33.jar is in the project directory");
            throw new SQLException("MySQL JDBC driver not found. Make sure mysql-connector-java-8.0.33.jar is in classpath", e);
        } catch (SQLException e) {
            System.err.println("✗ Failed to connect to MySQL database!");
            System.err.println("Error: " + e.getMessage());
            System.err.println("");
            System.err.println("Please check:");
            System.err.println("1. XAMPP MySQL is running");
            System.err.println("2. Database '" + DB_NAME + "' exists");
            System.err.println("3. Tables are created (run the SQL script in phpMyAdmin)");
            System.err.println("4. Username and password are correct");
            throw e;
        }
    }
    
    /**
     * Get database connection
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            initialize();
        }
        return connection;
    }
    
    /**
     * Execute a SELECT query and return results
     */
    public static ResultSet query(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt.executeQuery();
    }
    
    /**
     * Execute INSERT, UPDATE, or DELETE
     */
    public static int update(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(sql);
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        return stmt.executeUpdate();
    }
    
    /**
     * Execute INSERT and return generated ID (MySQL version)
     */
    public static long insert(String sql, Object... params) throws SQLException {
        PreparedStatement stmt = getConnection().prepareStatement(
            sql, 
            Statement.RETURN_GENERATED_KEYS
        );
        
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
        
        stmt.executeUpdate();
        
        // Get MySQL generated ID
        ResultSet rs = stmt.getGeneratedKeys();
        if (rs.next()) {
            return rs.getLong(1);
        }
        return -1;
    }
    
    /**
     * Close database connection
     */
    public static void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Database connection closed");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    /**
     * Test database connection
     */
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}
