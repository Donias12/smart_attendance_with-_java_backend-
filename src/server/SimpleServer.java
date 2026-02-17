package server;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import controllers.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;

/**
 * Simple HTTP Server using Java's built-in HttpServer
 * No external dependencies needed!
 */
public class SimpleServer {
    
    private HttpServer server;
    private int port;
    
    public SimpleServer(int port) {
        this.port = port;
    }
    
    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        // Register all routes
        registerRoutes();
        
        // Start server
        server.setExecutor(null); // Use default executor
        server.start();
        
        System.out.println("✓ Server started on port " + port);
    }
    
    private void registerRoutes() {
        // Static files (HTML, CSS, JS)
        server.createContext("/", new StaticFileHandler());
        
        // Lecturer endpoints
        server.createContext("/api/lecturer/register", new LecturerController.Register());
        server.createContext("/api/lecturer/login", new LecturerController.Login());
        server.createContext("/api/lecturer/profile", new LecturerController.Profile());
        server.createContext("/api/lecturer/modules", new LecturerController.Modules());
        
        // Student endpoints
        server.createContext("/api/student/register", new StudentController.Register());
        server.createContext("/api/student/login", new StudentController.Login());
        server.createContext("/api/student/profile", new StudentController.Profile());
        server.createContext("/api/student/modules", new StudentController.Modules());
        server.createContext("/api/student/join-module", new StudentController.JoinModule());
        server.createContext("/api/student/sign-attendance", new StudentController.SignAttendance());
        server.createContext("/api/student/stats", new StudentController.Stats());
        
        // Module endpoints
        server.createContext("/api/module/create", new ModuleController.Create());
        server.createContext("/api/module/statistics", new ModuleController.Statistics());
        server.createContext("/api/module/details", new ModuleController.Details());
        
        // Session endpoints (Enhanced)
        server.createContext("/api/session/generate", new ModuleController.GenerateSession());
        server.createContext("/api/session/active", new ModuleController.ActiveSession());
        server.createContext("/api/session/end", new ModuleController.EndSession());
    }
    
    /**
     * Handler for static files (HTML, CSS, JS)
     */
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Default to index.html
            if (path.equals("/")) {
                path = "/index.html";
            }
            
            // Construct file path
            String filePath = "webapp" + path;
            File file = new File(filePath);
            
            if (file.exists() && !file.isDirectory()) {
                // Determine content type
                String contentType = getContentType(path);
                
                // Read file
                byte[] fileContent = Files.readAllBytes(file.toPath());
                
                // Send response
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, fileContent.length);
                OutputStream os = exchange.getResponseBody();
                os.write(fileContent);
                os.close();
            } else {
                // File not found
                String response = "404 - File Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
            }
        }
        
        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html";
            if (path.endsWith(".css")) return "text/css";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".json")) return "application/json";
            if (path.endsWith(".png")) return "image/png";
            if (path.endsWith(".jpg") || path.endsWith(".jpeg")) return "image/jpeg";
            return "text/plain";
        }
    }
    
    /**
     * Helper to read request body as String
     */
    public static String readBody(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        BufferedReader reader = new BufferedReader(new InputStreamReader(is));
        StringBuilder body = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) {
            body.append(line);
        }
        return body.toString();
    }
    
    /**
     * Helper to send JSON response
     */
    public static void sendJSON(HttpExchange exchange, int statusCode, String json) throws IOException {
        // Enable CORS
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        
        byte[] response = json.getBytes();
        exchange.sendResponseHeaders(statusCode, response.length);
        OutputStream os = exchange.getResponseBody();
        os.write(response);
        os.close();
    }
    
    /**
     * Helper to get header value
     */
    public static String getHeader(HttpExchange exchange, String headerName) {
        return exchange.getRequestHeaders().getFirst(headerName);
    }
}
