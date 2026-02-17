import database.Database;
import server.SimpleServer;

/**
 * Main Application Entry Point
 * Enhanced Smart Attendance System with Session Code Management
 */
public class Main {
    
    public static void main(String[] args) {
        try {
            System.out.println("==============================================");
            System.out.println("  Smart Attendance System - Enhanced Edition");
            System.out.println("==============================================");
            System.out.println();
            
            // Initialize database
            System.out.println("Initializing database...");
            Database.initialize();
            System.out.println("✓ Database initialized successfully");
            
            // Create and start server (routes are registered internally)
            System.out.println("Starting server...");
            SimpleServer server = new SimpleServer(3000);
            server.start();
            
            System.out.println();
            System.out.println("==============================================");
            System.out.println("  Server is running on:");
            System.out.println("  http://localhost:3000");
            System.out.println("==============================================");
            System.out.println();
            System.out.println("Features:");
            System.out.println("  ✓ Session code generation with time limits");
            System.out.println("  ✓ Student attendance signing with codes");
            System.out.println("  ✓ Top 10 most attending students");
            System.out.println("  ✓ Bottom 10 least attending students");
            System.out.println("  ✓ Real-time session management");
            System.out.println("  ✓ Comprehensive attendance analytics");
            System.out.println();
            System.out.println("Press Ctrl+C to stop the server");
            System.out.println("==============================================");
            
        } catch (Exception e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
