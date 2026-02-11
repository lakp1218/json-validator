package com.api.validation;

import java.util.HashMap;
import java.util.Map;

/**
 * Represents the result of a JSON validation operation
 */
public class ValidationResult {
    
    private final boolean valid;
    private final String message;
    private final Map<String, Object> details;
    
    private ValidationResult(boolean valid, String message, Map<String, Object> details) {
        this.valid = valid;
        this.message = message;
        this.details = details != null ? details : new HashMap<>();
    }
    
    public static ValidationResult success(String message) {
        return new ValidationResult(true, message, null);
    }
    
    public static ValidationResult success(String message, Map<String, Object> details) {
        return new ValidationResult(true, message, details);
    }
    
    public static ValidationResult failure(String message) {
        return new ValidationResult(false, message, null);
    }
    
    public static ValidationResult failure(String message, Map<String, Object> details) {
        return new ValidationResult(false, message, details);
    }
    
    public boolean isValid() {
        return valid;
    }
    
    public String getMessage() {
        return message;
    }
    
    public Map<String, Object> getDetails() {
        return new HashMap<>(details);
    }
    
    public Object getDetail(String key) {
        return details.get(key);
    }
    
    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("ValidationResult{");
        sb.append("valid=").append(valid);
        sb.append(", message='").append(message).append('\'');
        if (!details.isEmpty()) {
            sb.append(", details=").append(details);
        }
        sb.append('}');
        return sb.toString();
    }
}
