package utils;

import java.util.Map;
import java.util.HashMap;
import java.util.List;

/**
 * Simple JSON builder - no external libraries needed!
 */
public class JSON {
    
    /**
     * Build a simple JSON object from key-value pairs
     */
    public static String object(Object... keyValues) {
        StringBuilder json = new StringBuilder("{");
        for (int i = 0; i < keyValues.length; i += 2) {
            if (i > 0) json.append(",");
            json.append("\"").append(keyValues[i]).append("\":");
            json.append(toJSON(keyValues[i + 1]));
        }
        json.append("}");
        return json.toString();
    }
    
    /**
     * Build a JSON array
     */
    public static String array(List<?> items) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < items.size(); i++) {
            if (i > 0) json.append(",");
            json.append(toJSON(items.get(i)));
        }
        json.append("]");
        return json.toString();
    }
    
    /**
     * Convert value to JSON representation
     */
    private static String toJSON(Object value) {
        if (value == null) {
            return "null";
        } else if (value instanceof String) {
            return "\"" + escape((String) value) + "\"";
        } else if (value instanceof Number || value instanceof Boolean) {
            return value.toString();
        } else if (value instanceof Map) {
            return mapToJSON((Map<?, ?>) value);
        } else if (value instanceof List) {
            return array((List<?>) value);
        } else {
            return "\"" + value.toString() + "\"";
        }
    }
    
    /**
     * Convert Map to JSON
     */
    private static String mapToJSON(Map<?, ?> map) {
        StringBuilder json = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            if (!first) json.append(",");
            first = false;
            json.append("\"").append(entry.getKey()).append("\":");
            json.append(toJSON(entry.getValue()));
        }
        json.append("}");
        return json.toString();
    }
    
    /**
     * Escape special characters in strings
     */
    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }
    
    /**
     * Parse simple JSON string (basic implementation)
     */
    public static Map<String, String> parse(String json) {
        Map<String, String> result = new HashMap<>();
        
        // Remove braces
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}")) json = json.substring(0, json.length() - 1);
        
        // Split by comma (simple parser, doesn't handle nested objects)
        String[] pairs = json.split(",");
        for (String pair : pairs) {
            String[] keyValue = pair.split(":", 2);
            if (keyValue.length == 2) {
                String key = keyValue[0].trim().replace("\"", "");
                String value = keyValue[1].trim().replace("\"", "");
                result.put(key, value);
            }
        }
        
        return result;
    }
}
