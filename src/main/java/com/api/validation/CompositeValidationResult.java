package com.api.validation;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Represents the combined result of multiple validation operations
 */
public class CompositeValidationResult {
    
    private final Map<String, ValidationResult> results;
    
    public CompositeValidationResult() {
        this.results = new HashMap<>();
    }
    
    public void addResult(String validationType, ValidationResult result) {
        results.put(validationType, result);
    }
    
    public ValidationResult getResult(String validationType) {
        return results.get(validationType);
    }
    
    public Map<String, ValidationResult> getllResults() {
        return new HashMap<>(results);
    }
    
    /**
     * Returns true if all validations passed
     */
    public boolean isAllValid() {
        return results.values().stream().allMatch(ValidationResult::isValid);
    }
    
    /**
     * Returns count of successful validations
     */
    public long getSuccessCount() {
        return results.values().stream().filter(ValidationResult::isValid).count();
    }
    
    /**
     * Returns count of failed validations
     */
    public long getFailureCount() {
        return results.values().stream().filter(r -> !r.isValid()).count();
    }
    
    /**
     * Gets summary of all validation results
     */
    public String getSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Validation Summary ===\n");
        sb.append("Total Validations: ").append(results.size()).append("\n");
        sb.append("Passed: ").append(getSuccessCount()).append("\n");
        sb.append("Failed: ").append(getFailureCount()).append("\n");
        sb.append("Overall Status: ").append(isAllValid() ? "PASS" : "FAIL").append("\n\n");
        
        sb.append("=== Detailed Results ===\n");
        results.forEach((type, result) -> {
            sb.append("[").append(result.isValid() ? "✓" : "✗").append("] ");
            sb.append(type.toUpperCase()).append(": ");
            sb.append(result.getMessage()).append("\n");
            
            if (!result.getDetails().isEmpty()) {
                sb.append("    Details: ").append(result.getDetails()).append("\n");
            }
        });
        
        return sb.toString();
    }
    
    /**
     * Gets list of failed validation types
     */
    public Map<String, String> getFailures() {
        return results.entrySet().stream()
            .filter(entry -> !entry.getValue().isValid())
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().getMessage()
            ));
    }
    
    @Override
    public String toString() {
        return getSummary();
    }
}
