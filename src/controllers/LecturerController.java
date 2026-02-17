package controllers;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import database.Database;
import utils.Utils;
import utils.JSON;
import server.SimpleServer;
import java.io.IOException;
import java.sql.ResultSet;
import java.util.*;

/**
 * Lecturer Controller - Handles all lecturer-related requests
 */
public class LecturerController {
    
    /**
     * Register a new lecturer
     */
    public static class Register implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                // Read request body
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                String username = data.get("username");
                String email = data.get("email");
                String password = data.get("password");
                String classYear = data.get("class_year");
                
                // Validation
                if (username == null || username.trim().isEmpty()) {
                    String error = JSON.object("message", "Username is required");
                    SimpleServer.sendJSON(exchange, 400, error);
                    return;
                }
                if (email == null || email.trim().isEmpty()) {
                    String error = JSON.object("message", "Email is required");
                    SimpleServer.sendJSON(exchange, 400, error);
                    return;
                }
                if (password == null || password.trim().isEmpty()) {
                    String error = JSON.object("message", "Password is required");
                    SimpleServer.sendJSON(exchange, 400, error);
                    return;
                }
                if (classYear == null || classYear.trim().isEmpty()) {
                    String error = JSON.object("message", "Class year is required");
                    SimpleServer.sendJSON(exchange, 400, error);
                    return;
                }
                
                // Hash password
                String hashedPassword = Utils.hashPassword(password);
                
                // Insert into database
                long id = Database.insert(
                    "INSERT INTO lecturers (username, email, password, class_year) VALUES (?, ?, ?, ?)",
                    username, email, hashedPassword, classYear
                );
                
                // Create token
                String token = Utils.createToken(id, "lecturer");
                
                // Send response
                String response = JSON.object(
                    "message", "Registration successful",
                    "token", token,
                    "lecturer", JSON.object(
                        "id", id,
                        "username", username,
                        "email", email,
                        "class_year", classYear
                    )
                );
                
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                e.printStackTrace(); // Log to console for debugging
                String error = JSON.object("message", "Registration failed: " + e.getMessage());
                SimpleServer.sendJSON(exchange, 500, error);
            }
        }
    }
    
    /**
     * Login a lecturer
     */
    public static class Login implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                String username = data.get("username");
                String email = data.get("email");
                String password = data.get("password");
                String hashedPassword = Utils.hashPassword(password);
                
                // Query database
                ResultSet rs;
                if (username != null && !username.isEmpty()) {
                    rs = Database.query(
                        "SELECT * FROM lecturers WHERE username = ? AND password = ?",
                        username, hashedPassword
                    );
                } else {
                    rs = Database.query(
                        "SELECT * FROM lecturers WHERE email = ? AND password = ?",
                        email, hashedPassword
                    );
                }
                
                if (rs.next()) {
                    long id = rs.getLong("id");
                    String token = Utils.createToken(id, "lecturer");
                    
                    String response = JSON.object(
                        "message", "Login successful",
                        "token", token,
                        "lecturer", JSON.object(
                            "id", id,
                            "username", rs.getString("username"),
                            "email", rs.getString("email"),
                            "class_year", rs.getString("class_year")
                        )
                    );
                    
                    SimpleServer.sendJSON(exchange, 200, response);
                } else {
                    String error = JSON.object("message", "Invalid credentials");
                    SimpleServer.sendJSON(exchange, 401, error);
                }
                
            } catch (Exception e) {
                String error = JSON.object("message", "Login failed: " + e.getMessage());
                SimpleServer.sendJSON(exchange, 500, error);
            }
        }
    }
    
    /**
     * Get lecturer profile
     */
    public static class Profile implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    String error = JSON.object("message", "Unauthorized");
                    SimpleServer.sendJSON(exchange, 401, error);
                    return;
                }
                
                long userId = Utils.getUserId(token);
                ResultSet rs = Database.query(
                    "SELECT id, username, email, class_year FROM lecturers WHERE id = ?",
                    userId
                );
                
                if (rs.next()) {
                    String response = JSON.object(
                        "id", rs.getLong("id"),
                        "username", rs.getString("username"),
                        "email", rs.getString("email"),
                        "class_year", rs.getString("class_year")
                    );
                    SimpleServer.sendJSON(exchange, 200, response);
                } else {
                    String error = JSON.object("message", "Lecturer not found");
                    SimpleServer.sendJSON(exchange, 404, error);
                }
                
            } catch (Exception e) {
                String error = JSON.object("message", "Failed: " + e.getMessage());
                SimpleServer.sendJSON(exchange, 500, error);
            }
        }
    }
    
    /**
     * Get all modules for a lecturer
     */
    public static class Modules implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    String error = JSON.object("message", "Unauthorized");
                    SimpleServer.sendJSON(exchange, 401, error);
                    return;
                }
                
                long userId = Utils.getUserId(token);
                ResultSet rs = Database.query(
                    "SELECT m.*, " +
                    "(SELECT COUNT(*) FROM module_students WHERE module_id = m.id) as current_students " +
                    "FROM modules m WHERE m.lecturer_id = ? ORDER BY m.created_at DESC",
                    userId
                );
                
                List<Map<String, Object>> modules = new ArrayList<>();
                while (rs.next()) {
                    Map<String, Object> module = new HashMap<>();
                    module.put("id", rs.getLong("id"));
                    module.put("module_name", rs.getString("module_name"));
                    module.put("academic_year", rs.getString("academic_year"));
                    module.put("max_students", rs.getInt("max_students"));
                    module.put("current_students", rs.getInt("current_students"));
                    module.put("invite_code", rs.getString("invite_code"));
                    module.put("created_at", rs.getString("created_at"));
                    modules.add(module);
                }
                
                String response = JSON.object("modules", modules);
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                String error = JSON.object("message", "Failed: " + e.getMessage());
                SimpleServer.sendJSON(exchange, 500, error);
            }
        }
    }
}
