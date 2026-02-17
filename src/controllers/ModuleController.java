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
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Module Controller - Handles module operations including session management and statistics
 */
public class ModuleController {
    
    private static DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    // Create module
    public static class Create implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                String moduleName = data.get("module_name");
                String academicYear = data.get("academic_year");
                int maxStudents = Integer.parseInt(data.get("max_students"));
                
                String inviteCode = Utils.generateInviteCode();
                
                long moduleId = Database.insert(
                    "INSERT INTO modules (lecturer_id, module_name, academic_year, max_students, invite_code) " +
                    "VALUES (?, ?, ?, ?, ?)",
                    userId, moduleName, academicYear, maxStudents, inviteCode
                );
                
                String response = JSON.object(
                    "message", "Module created successfully",
                    "module", JSON.object(
                        "id", moduleId,
                        "module_name", moduleName,
                        "academic_year", academicYear,
                        "max_students", maxStudents,
                        "invite_code", inviteCode
                    )
                );
                
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Generate session code with time limit
    public static class GenerateSession implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                System.out.println("Session generation request: " + body);
                
                long moduleId = Long.parseLong(data.get("module_id"));
                int durationMinutes = Integer.parseInt(data.get("duration_minutes"));
                
                System.out.println("Module ID: " + moduleId + ", Duration: " + durationMinutes + " minutes");
                
                // Verify ownership
                ResultSet moduleRs = Database.query(
                    "SELECT * FROM modules WHERE id = ? AND lecturer_id = ?",
                    moduleId, userId
                );
                
                if (!moduleRs.next()) {
                    System.out.println("Access denied for module " + moduleId);
                    SimpleServer.sendJSON(exchange, 403, JSON.object("message", "Access denied"));
                    return;
                }
                
                // Deactivate any existing active sessions for this module
                Database.update(
                    "UPDATE sessions SET is_active = 0 WHERE module_id = ? AND is_active = 1",
                    moduleId
                );
                
                // Generate new session code
                String sessionCode = Utils.generateSessionCode();
                LocalDateTime expiresAt = LocalDateTime.now().plusMinutes(durationMinutes);
                String expiresAtStr = expiresAt.format(formatter);
                
                System.out.println("Generated session code: " + sessionCode + ", Expires: " + expiresAtStr);
                
                long sessionId = Database.insert(
                    "INSERT INTO sessions (module_id, session_code, duration_minutes, expires_at, is_active) VALUES (?, ?, ?, ?, 1)",
                    moduleId, sessionCode, durationMinutes, expiresAtStr
                );
                
                System.out.println("Session created with ID: " + sessionId);
                
                // Build session object separately and parse it
                String sessionObj = JSON.object(
                    "id", sessionId,
                    "session_code", sessionCode,
                    "duration_minutes", durationMinutes,
                    "expires_at", expiresAtStr
                );
                
                // Manually build response with proper JSON structure
                String response = "{\"message\":\"Session created successfully\",\"session\":" + sessionObj + "}";
                
                System.out.println("Sending response: " + response);
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                System.err.println("Error generating session: " + e.getMessage());
                e.printStackTrace();
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Get active session for a module
    public static class ActiveSession implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                String query = exchange.getRequestURI().getQuery();
                long moduleId = Long.parseLong(query.split("=")[1]);
                long userId = Utils.getUserId(token);
                
                // Verify ownership
                ResultSet moduleRs = Database.query(
                    "SELECT * FROM modules WHERE id = ? AND lecturer_id = ?",
                    moduleId, userId
                );
                
                if (!moduleRs.next()) {
                    SimpleServer.sendJSON(exchange, 403, JSON.object("message", "Access denied"));
                    return;
                }
                
                // Get active session
                ResultSet sessionRs = Database.query(
                    "SELECT * FROM sessions WHERE module_id = ? AND is_active = 1 ORDER BY created_at DESC LIMIT 1",
                    moduleId
                );
                
                if (sessionRs.next()) {
                    String expiresAt = sessionRs.getString("expires_at");
                    LocalDateTime expiry = LocalDateTime.parse(expiresAt.replace(" ", "T"));
                    boolean isExpired = LocalDateTime.now().isAfter(expiry);
                    
                    // Auto-deactivate if expired
                    if (isExpired) {
                        Database.update("UPDATE sessions SET is_active = 0 WHERE id = ?", sessionRs.getLong("id"));
                        SimpleServer.sendJSON(exchange, 200, JSON.object("session", null, "message", "No active session"));
                        return;
                    }
                    
                    // Get attendance count for this session
                    ResultSet attendRs = Database.query(
                        "SELECT COUNT(*) as count FROM attendance WHERE session_id = ?",
                        sessionRs.getLong("id")
                    );
                    int attendanceCount = 0;
                    if (attendRs.next()) {
                        attendanceCount = attendRs.getInt("count");
                    }
                    
                    String response = JSON.object(
                        "session", JSON.object(
                            "id", sessionRs.getLong("id"),
                            "session_code", sessionRs.getString("session_code"),
                            "duration_minutes", sessionRs.getInt("duration_minutes"),
                            "expires_at", expiresAt,
                            "created_at", sessionRs.getString("created_at"),
                            "attendance_count", attendanceCount,
                            "is_expired", false
                        )
                    );
                    
                    SimpleServer.sendJSON(exchange, 200, response);
                } else {
                    SimpleServer.sendJSON(exchange, 200, JSON.object("session", null, "message", "No active session"));
                }
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Get module statistics with top and least attending students
    public static class Statistics implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                String query = exchange.getRequestURI().getQuery();
                long moduleId = Long.parseLong(query.split("=")[1]);
                long userId = Utils.getUserId(token);
                
                // Verify ownership
                ResultSet moduleRs = Database.query(
                    "SELECT * FROM modules WHERE id = ? AND lecturer_id = ?",
                    moduleId, userId
                );
                
                if (!moduleRs.next()) {
                    SimpleServer.sendJSON(exchange, 403, JSON.object("message", "Access denied"));
                    return;
                }
                
                // Get student attendance statistics
                ResultSet rs = Database.query(
                    "SELECT s.id, s.reg_number, s.name, " +
                    "(SELECT COUNT(*) FROM sessions WHERE module_id = ?) as total_sessions, " +
                    "(SELECT COUNT(*) FROM attendance a JOIN sessions sess ON a.session_id = sess.id " +
                    " WHERE sess.module_id = ? AND a.student_id = s.id) as attended_sessions " +
                    "FROM students s JOIN module_students ms ON s.id = ms.student_id " +
                    "WHERE ms.module_id = ? " +
                    "ORDER BY attended_sessions DESC",
                    moduleId, moduleId, moduleId
                );
                
                List<Map<String, Object>> students = new ArrayList<>();
                while (rs.next()) {
                    int total = rs.getInt("total_sessions");
                    int attended = rs.getInt("attended_sessions");
                    double rate = total > 0 ? (attended * 100.0 / total) : 0.0;
                    
                    Map<String, Object> student = new HashMap<>();
                    student.put("id", rs.getLong("id"));
                    student.put("reg_number", rs.getString("reg_number"));
                    student.put("name", rs.getString("name"));
                    student.put("total_sessions", total);
                    student.put("attended_sessions", attended);
                    student.put("attendance_rate", Math.round(rate * 10) / 10.0);
                    students.add(student);
                }
                
                // Get top 10 most attending students
                List<Map<String, Object>> mostAttending = students.size() > 0 ? 
                    students.subList(0, Math.min(10, students.size())) : new ArrayList<>();
                
                // Get bottom 10 least attending students (reversed)
                List<Map<String, Object>> leastAttending = new ArrayList<>();
                if (students.size() > 0) {
                    int start = Math.max(0, students.size() - 10);
                    leastAttending = new ArrayList<>(students.subList(start, students.size()));
                    Collections.reverse(leastAttending);
                }
                
                Map<String, Object> stats = new HashMap<>();
                stats.put("total_students", students.size());
                stats.put("most_attending", mostAttending);
                stats.put("least_attending", leastAttending);
                stats.put("all_students", students);
                
                SimpleServer.sendJSON(exchange, 200, JSON.object("statistics", stats));
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // Get module details by ID
    public static class Details implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                String path = exchange.getRequestURI().getPath();
                String[] parts = path.split("/");
                long moduleId = Long.parseLong(parts[parts.length - 1]);
                
                long userId = Utils.getUserId(token);
                
                ResultSet moduleRs = Database.query(
                    "SELECT * FROM modules WHERE id = ? AND lecturer_id = ?",
                    moduleId, userId
                );
                
                if (!moduleRs.next()) {
                    SimpleServer.sendJSON(exchange, 404, JSON.object("message", "Module not found"));
                    return;
                }
                
                ResultSet studentRs = Database.query(
                    "SELECT COUNT(*) as count FROM module_students WHERE module_id = ?",
                    moduleId
                );
                int studentCount = 0;
                if (studentRs.next()) {
                    studentCount = studentRs.getInt("count");
                }
                
                ResultSet sessionRs = Database.query(
                    "SELECT COUNT(*) as count FROM sessions WHERE module_id = ?",
                    moduleId
                );
                int sessionCount = 0;
                if (sessionRs.next()) {
                    sessionCount = sessionRs.getInt("count");
                }
                
                String response = JSON.object(
                    "id", moduleRs.getLong("id"),
                    "module_name", moduleRs.getString("module_name"),
                    "academic_year", moduleRs.getString("academic_year"),
                    "max_students", moduleRs.getInt("max_students"),
                    "invite_code", moduleRs.getString("invite_code"),
                    "created_at", moduleRs.getString("created_at"),
                    "student_count", studentCount,
                    "session_count", sessionCount
                );
                
                SimpleServer.sendJSON(exchange, 200, response);
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
    
    // End active session manually
    public static class EndSession implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String token = SimpleServer.getHeader(exchange, "Authorization");
                if (token != null && token.startsWith("Bearer ")) token = token.substring(7);
                
                if (!Utils.isValidToken(token, "lecturer")) {
                    SimpleServer.sendJSON(exchange, 401, JSON.object("message", "Unauthorized"));
                    return;
                }
                
                long userId = Utils.getUserId(token);
                String body = SimpleServer.readBody(exchange);
                Map<String, String> data = JSON.parse(body);
                
                long sessionId = Long.parseLong(data.get("session_id"));
                
                // Verify ownership through session -> module -> lecturer
                ResultSet sessionRs = Database.query(
                    "SELECT s.*, m.lecturer_id FROM sessions s " +
                    "JOIN modules m ON s.module_id = m.id " +
                    "WHERE s.id = ?",
                    sessionId
                );
                
                if (!sessionRs.next() || sessionRs.getLong("lecturer_id") != userId) {
                    SimpleServer.sendJSON(exchange, 403, JSON.object("message", "Access denied"));
                    return;
                }
                
                Database.update("UPDATE sessions SET is_active = 0 WHERE id = ?", sessionId);
                
                SimpleServer.sendJSON(exchange, 200, JSON.object("message", "Session ended successfully"));
                
            } catch (Exception e) {
                SimpleServer.sendJSON(exchange, 500, JSON.object("message", "Failed: " + e.getMessage()));
            }
        }
    }
}
