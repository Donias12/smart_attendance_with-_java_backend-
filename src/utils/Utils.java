package utils;

import java.security.MessageDigest;
import java.util.Random;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility functions for the application
 */
public class Utils {
    
    private static Random random = new Random();
    private static Map<String, Long> tokens = new HashMap<>(); // token -> user_id
    private static Map<String, String> tokenTypes = new HashMap<>(); // token -> "lecturer" or "student"
    
    /**
     * Hash a password using SHA-256
     */
    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
    
    /**
     * Generate a random code of specified length
     */
    public static String generateCode(int length) {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < length; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }
    
    /**
     * Generate 8-character invite code
     */
    public static String generateInviteCode() {
        return generateCode(8);
    }
    
    /**
     * Generate 6-character session code
     */
    public static String generateSessionCode() {
        return generateCode(6);
    }
    
    /**
     * Create a new authentication token
     */
    public static String createToken(long userId, String userType) {
        String token = generateCode(32);
        tokens.put(token, userId);
        tokenTypes.put(token, userType);
        return token;
    }
    
    /**
     * Get user ID from token
     */
    public static Long getUserId(String token) {
        return tokens.get(token);
    }
    
    /**
     * Get user type from token
     */
    public static String getUserType(String token) {
        return tokenTypes.get(token);
    }
    
    /**
     * Check if token is valid
     */
    public static boolean isValidToken(String token, String requiredType) {
        if (token == null || !tokens.containsKey(token)) {
            return false;
        }
        String type = tokenTypes.get(token);
        return type != null && type.equals(requiredType);
    }
}
