package controllers;

import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import database.Database;
import utils.Utils;
import utils.JSON;
import server.SimpleServer;
import java.io.IOException;
import java.sql.ResultSet;
import java.time.LocalDateTime;
import java.util.*;

/**
 * Student Controller - Handles all student operations
 */
public class StudentController {
    
    // Register student
    public static class Register implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                String regNumber = data.get("reg_number");
                String name = data.get("name");
                String email = data.get("email");
                String password = data.get("password");
                String organization = data.getOrDefault("organization", "Default");
                String inviteCode = data.get("invite_code");
                
                // Check invite code
                ResultSet moduleRs = Database.query(
                    "SELECT id FROM modules WHERE invite_code = ?", inviteCode
                );
                
                if (!moduleRs.next()) {
                    SimpleServer.sendJSON(exchange, 400, JSON.object("message", "Invalid invite code"));
                    return;
                }
                
                long moduleId = moduleRs.getLong("id");
                String hashedPassword = Utils.hashPassword(password);
                
                // Insert student
                long studentId = Database.insert(
                    "INSERT INTO students (reg_number, name, email, password, organization) VALUES (?, ?, ?, ?, ?)",
                    regNumber, name, email, hashedPassword, organization
                );
                
                // Join module
                Database.insert(
                    "INSERT INTO module_students (module_id, student_id) VALUES (?, ?)",
                    moduleId, studentId
                );
                
                String token = Utils.createToken(studentId, "student");
                String response = JSON.object(
                    "message", "Registration successful",
                    "token", token
                );
                
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Login student
    public static class Login implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                String regNumber = data.get("reg_number");
                String email = data.get("email");
                String password = Utils.hashPassword(data.get("password"));
                
                ResultSet rs;
                if (regNumber != null && !regNumber.isEmpty()) {
                    rs = Database.query(
                        "SELECT * FROM students WHERE reg_number = ? AND password = ?",
                        regNumber, password
                    );
                } else {
                    rs = Database.query(
                        "SELECT * FROM students WHERE email = ? AND password = ?",
                        email, password
                    );
                }
                
                if (rs.next()) {
                    long id = rs.getLong("id");
                    String token = Utils.createToken(id, "student");
                    String response = JSON.object("message", "Login successful", "token", token);
                    SimpleServer.sendJSON(exchange, 200, response);
                } else {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Invalid credentials"));
                }
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Get profile
    public static class Profile implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "student")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                ResultSet rs = Database.query(
                    "SELECT id, reg_number, name, email, organization FROM students WHERE id = ?",
                    userId
                );
                
                if (rs.next()) {
                    String response = JSON.object(
                        "id", rs.getLong("id"),
                        "reg_number", rs.getString("reg_number"),
                        "name", rs.getString("name"),
                        "email", rs.getString("email"),
                        "organization", rs.getString("organization")
                    );
                    SimpleServer.sendJSON(exchange, 200, response);
                }
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed"));
            }
        }
    }
    
    // Get modules
    public static class Modules implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "student")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                ResultSet rs = Database.query(
                    "SELECT m.*, " +
                    "(SELECT COUNT(*) FROM sessions s WHERE s.module_id = m.id) as total_sessions, " +
                    "(SELECT COUNT(*) FROM attendance a JOIN sessions s ON a.session_id = s.id " +
                    " WHERE s.module_id = m.id AND a.student_id = ?) as attended_sessions " +
                    "FROM modules m JOIN module_students ms ON m.id = ms.module_id " +
                    "WHERE ms.student_id = ?",
                    userId, userId
                );
                
                List<Map<String, Object>> modules = new ArrayList<>();
                while (rs.next()) {
                    int total = rs.getInt("total_sessions");
                    int attended = rs.getInt("attended_sessions");
                    double rate = total > 0 ? (attended * 100.0 / total) : 0.0;
                    
                    Map<String, Object> module = new HashMap<>();
                    module.put("id", rs.getLong("id"));
                    module.put("module_name", rs.getString("module_name"));
                    module.put("academic_year", rs.getString("academic_year"));
                    module.put("total_sessions", total);
                    module.put("attended_sessions", attended);
                    module.put("attendance_rate", Math.round(rate * 10) / 10.0);
                    modules.add(module);
                }
                
                SimpleServer.sendJSON(exchange, 200, JSON.object("modules", modules));
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed"));
            }
        }
    }
    
    // Sign attendance
    public static class SignAttendance implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "student")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                String sessionCode = data.get("session_code");
                
                // Find session
                ResultSet sessionRs = Database.query(
                    "SELECT * FROM sessions WHERE session_code = ?", sessionCode
                );
                
                if (!sessionRs.next()) {
                    SimpleServer.sendJSON(exchange, 404, JSON.object("message", "Invalid session code"));
                    return;
                }
                
                long sessionId = sessionRs.getLong("id");
                String expiresAt = sessionRs.getString("expires_at");
                
                // Check expiry
                LocalDateTime expiry = LocalDateTime.parse(expiresAt.replace(" ", "T"));
                if (LocalDateTime.now().isAfter(expiry)) {
                    SimpleServer.sendJSON(exchange, 400, JSON.object("message", "Session code expired"));
                    return;
                }
                
                // Check enrollment
                long moduleId = sessionRs.getLong("module_id");
                ResultSet enrollRs = Database.query(
                    "SELECT * FROM module_students WHERE module_id = ? AND student_id = ?",
                    moduleId, userId
                );
                
                if (!enrollRs.next()) {
                    SimpleServer.sendJSON(exchange, 403, JSON.object("message", "Not enrolled in this module"));
                    return;
                }
                
                // Sign attendance
                try {
                    Database.insert(
                        "INSERT INTO attendance (session_id, student_id) VALUES (?, ?)",
                        sessionId, userId
                    );
                    SimpleServer.sendJSON(exchange, 200, JSON.object("message", "Attendance signed successfully"));
                } catch (Exception e) {
                    SimpleServer.sendJSON(exchange, 400, JSON.object("message", "Already signed"));
                }
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Get stats
    public static class Stats implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "student")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                ResultSet rs = Database.query(
                    "SELECT " +
                    "(SELECT COUNT(*) FROM module_students WHERE student_id = ?) as total_modules, " +
                    "(SELECT COUNT(DISTINCT s.id) FROM sessions s JOIN module_students ms ON s.module_id = ms.module_id " +
                    " WHERE ms.student_id = ?) as total_sessions, " +
                    "(SELECT COUNT(*) FROM attendance WHERE student_id = ?) as attended_sessions",
                    userId, userId, userId
                );
                
                if (rs.next()) {
                    int total = rs.getInt("total_sessions");
                    int attended = rs.getInt("attended_sessions");
                    double rate = total > 0 ? (attended * 100.0 / total) : 0.0;
                    
                    String response = JSON.object(
                        "total_modules", rs.getInt("total_modules"),
                        "total_sessions", total,
                        "attended_sessions", attended,
                        "attendance_rate", Math.round(rate * 10) / 10.0
                    );
                    SimpleServer.sendJSON(exchange, 200, response);
                }
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed"));
            }
        }
    }
    
    // Join module using invite code
    public static class JoinModule implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "student")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                String inviteCode = data.get("invite_code");
                
                // Check if module exists
                ResultSet moduleRs = Database.query(
                    "SELECT id, module_name FROM modules WHERE invite_code = ?", 
                    inviteCode
                );
                
                if (!moduleRs.next()) {
                    SimpleServer.sendJSON(exchange, 400, JSON.object("message", "Invalid invitation code"));
                    return;
                }
                
                long moduleId = moduleRs.getLong("id");
                String moduleName = moduleRs.getString("module_name");
                
                // Check if already joined
                ResultSet checkRs = Database.query(
                    "SELECT * FROM module_students WHERE module_id = ? AND student_id = ?",
                    moduleId, userId
                );
                
                if (checkRs.next()) {
                    SimpleServer.sendJSON(exchange, 400, JSON.object("message", "You are already enrolled in this module"));
                    return;
                }
                
                // Join module
                Database.insert(
                    "INSERT INTO module_students (module_id, student_id) VALUES (?, ?)",
                    moduleId, userId
                );
                
                String response = JSON.object(
                    "message", "Successfully joined module",
                    "module_name", moduleName
                );
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
}
