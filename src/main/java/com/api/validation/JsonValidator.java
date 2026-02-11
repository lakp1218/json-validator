package com.api.validation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.networknt.schema.JsonSchema;
import com.networknt.schema.JsonSchemaFactory;
import com.networknt.schema.SpecVersion;
import com.networknt.schema.ValidationMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Comprehensive JSON Validation Utility for API Response Testing
 * 
 * Features:
 * - JSON syntax validation
 * - JSON formatting validation
 * - Key existence validation
 * - Value verification (type and content)
 * - JSON Schema validation
 * - Nested object validation
 * 
 * @author API Automation Team
 * @version 1.0.0
 */
public class JsonValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(JsonValidator.class);
    private final ObjectMapper objectMapper;
    private final JsonSchemaFactory schemaFactory;
    
    public JsonValidator() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.schemaFactory = JsonSchemaFactory.getInstance(SpecVersion.VersionFlag.V7);
    }
    
    /**
     * Validates JSON syntax
     * 
     * @param jsonString JSON string to validate
     * @return ValidationResult with syntax validation status
     */
    public ValidationResult validateSyntax(String jsonString) {
        logger.debug("Validating JSON syntax");
        
        if (jsonString == null || jsonString.trim().isEmpty()) {
            return ValidationResult.failure("JSON string is null or empty");
        }
        
        try {
            objectMapper.readTree(jsonString);
            return ValidationResult.success("JSON syntax is valid");
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Invalid JSON syntax: " + e.getMessage());
        }
    }
    
    /**
     * Validates JSON formatting (checks if properly formatted/indented)
     * 
     * @param jsonString JSON string to validate
     * @return ValidationResult with formatting validation status
     */
    public ValidationResult validateFormatting(String jsonString) {
        logger.debug("Validating JSON formatting");
        
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            String prettyJson = objectMapper.writerWithDefaultPrettyPrinter()
                                           .writeValueAsString(jsonNode);
            
            // Check if the JSON is well-formatted
            boolean isFormatted = jsonString.trim().contains("\n") || 
                                 jsonString.trim().contains("\t");
            
            return ValidationResult.success("JSON formatting validated", 
                                          Map.of("formatted", isFormatted,
                                                "prettyPrint", prettyJson));
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error validating formatting: " + e.getMessage());
        }
    }
    
    /**
     * Validates if specified keys exist in JSON
     * 
     * @param jsonString JSON string to validate
     * @param keys Required keys to check
     * @return ValidationResult with key existence validation status
     */
    public ValidationResult validateKeysExist(String jsonString, String... keys) {
        logger.debug("Validating key existence for: {}", Arrays.toString(keys));
        
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            List<String> missingKeys = new ArrayList<>();
            List<String> foundKeys = new ArrayList<>();
            
            for (String key : keys) {
                if (hasKey(rootNode, key)) {
                    foundKeys.add(key);
                } else {
                    missingKeys.add(key);
                }
            }
            
            if (missingKeys.isEmpty()) {
                return ValidationResult.success("All required keys found", 
                                              Map.of("foundKeys", foundKeys));
            } else {
                return ValidationResult.failure("Missing keys: " + missingKeys,
                                              Map.of("missingKeys", missingKeys,
                                                    "foundKeys", foundKeys));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error parsing JSON: " + e.getMessage());
        }
    }
    
    /**
     * Validates value at specified JSON path
     * 
     * @param jsonString JSON string to validate
     * @param path JSON path (e.g., "user.name" or "items[0].id")
     * @param expectedValue Expected value
     * @return ValidationResult with value verification status
     */
    public ValidationResult validateValue(String jsonString, String path, Object expectedValue) {
        logger.debug("Validating value at path: {} with expected value: {}", path, expectedValue);
        
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            JsonNode valueNode = getNodeByPath(rootNode, path);
            
            if (valueNode == null || valueNode.isMissingNode()) {
                return ValidationResult.failure("Path not found: " + path);
            }
            
            Object actualValue = extractValue(valueNode);
            boolean matches = Objects.equals(actualValue, expectedValue);
            
            if (matches) {
                return ValidationResult.success("Value matches at path: " + path,
                                              Map.of("path", path, 
                                                    "actualValue", actualValue,
                                                    "expectedValue", expectedValue));
            } else {
                return ValidationResult.failure("Value mismatch at path: " + path,
                                              Map.of("path", path,
                                                    "actualValue", actualValue,
                                                    "expectedValue", expectedValue));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error parsing JSON: " + e.getMessage());
        }
    }
    
    /**
     * Validates value type at specified JSON path
     * 
     * @param jsonString JSON string to validate
     * @param path JSON path
     * @param expectedType Expected Java class type
     * @return ValidationResult with type validation status
     */
    public ValidationResult validateValueType(String jsonString, String path, Class<?> expectedType) {
        logger.debug("Validating value type at path: {} with expected type: {}", path, expectedType);
        
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            JsonNode valueNode = getNodeByPath(rootNode, path);
            
            if (valueNode == null || valueNode.isMissingNode()) {
                return ValidationResult.failure("Path not found: " + path);
            }
            
            boolean typeMatches = isTypeMatch(valueNode, expectedType);
            String actualType = getNodeType(valueNode);
            
            if (typeMatches) {
                return ValidationResult.success("Type matches at path: " + path,
                                              Map.of("path", path,
                                                    "expectedType", expectedType.getSimpleName(),
                                                    "actualType", actualType));
            } else {
                return ValidationResult.failure("Type mismatch at path: " + path,
                                              Map.of("path", path,
                                                    "expectedType", expectedType.getSimpleName(),
                                                    "actualType", actualType));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error parsing JSON: " + e.getMessage());
        }
    }
    
    /**
     * Validates JSON against JSON Schema
     * 
     * @param jsonString JSON string to validate
     * @param schemaString JSON Schema as string
     * @return ValidationResult with schema validation status
     */
    public ValidationResult validateSchema(String jsonString, String schemaString) {
        logger.debug("Validating JSON against schema");
        
        try {
            JsonNode jsonNode = objectMapper.readTree(jsonString);
            JsonNode schemaNode = objectMapper.readTree(schemaString);
            
            JsonSchema schema = schemaFactory.getSchema(schemaNode);
            Set<ValidationMessage> errors = schema.validate(jsonNode);
            
            if (errors.isEmpty()) {
                return ValidationResult.success("JSON validates against schema");
            } else {
                List<String> errorMessages = errors.stream()
                    .map(ValidationMessage::getMessage)
                    .collect(Collectors.toList());
                
                return ValidationResult.failure("Schema validation failed",
                                              Map.of("errors", errorMessages));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error processing JSON or schema: " + e.getMessage());
        }
    }
    
    /**
     * Validates nested object structure
     * 
     * @param jsonString JSON string to validate
     * @param path Path to nested object
     * @param requiredKeys Required keys in nested object
     * @return ValidationResult with nested object validation status
     */
    public ValidationResult validateNestedObject(String jsonString, String path, String... requiredKeys) {
        logger.debug("Validating nested object at path: {}", path);
        
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            JsonNode nestedNode = getNodeByPath(rootNode, path);
            
            if (nestedNode == null || nestedNode.isMissingNode()) {
                return ValidationResult.failure("Nested object not found at path: " + path);
            }
            
            if (!nestedNode.isObject()) {
                return ValidationResult.failure("Path does not point to an object: " + path);
            }
            
            List<String> missingKeys = new ArrayList<>();
            List<String> foundKeys = new ArrayList<>();
            
            for (String key : requiredKeys) {
                if (nestedNode.has(key)) {
                    foundKeys.add(key);
                } else {
                    missingKeys.add(key);
                }
            }
            
            if (missingKeys.isEmpty()) {
                return ValidationResult.success("Nested object validation passed",
                                              Map.of("path", path,
                                                    "foundKeys", foundKeys));
            } else {
                return ValidationResult.failure("Missing keys in nested object",
                                              Map.of("path", path,
                                                    "missingKeys", missingKeys,
                                                    "foundKeys", foundKeys));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error parsing JSON: " + e.getMessage());
        }
    }
    
    /**
     * Validates array size at specified path
     * 
     * @param jsonString JSON string to validate
     * @param path Path to array
     * @param expectedSize Expected array size
     * @return ValidationResult with array size validation status
     */
    public ValidationResult validateArraySize(String jsonString, String path, int expectedSize) {
        logger.debug("Validating array size at path: {}", path);
        
        try {
            JsonNode rootNode = objectMapper.readTree(jsonString);
            JsonNode arrayNode = getNodeByPath(rootNode, path);
            
            if (arrayNode == null || arrayNode.isMissingNode()) {
                return ValidationResult.failure("Array not found at path: " + path);
            }
            
            if (!arrayNode.isArray()) {
                return ValidationResult.failure("Path does not point to an array: " + path);
            }
            
            int actualSize = arrayNode.size();
            boolean matches = actualSize == expectedSize;
            
            if (matches) {
                return ValidationResult.success("Array size matches",
                                              Map.of("path", path,
                                                    "expectedSize", expectedSize,
                                                    "actualSize", actualSize));
            } else {
                return ValidationResult.failure("Array size mismatch",
                                              Map.of("path", path,
                                                    "expectedSize", expectedSize,
                                                    "actualSize", actualSize));
            }
        } catch (JsonProcessingException e) {
            return ValidationResult.failure("Error parsing JSON: " + e.getMessage());
        }
    }
    
    /**
     * Comprehensive validation - runs all validations
     * 
     * @param jsonString JSON string to validate
     * @param schemaString Optional JSON Schema
     * @param requiredKeys Optional required keys
     * @return CompositeValidationResult with all validation results
     */
    public CompositeValidationResult validateAll(String jsonString, String schemaString, String... requiredKeys) {
        logger.debug("Running comprehensive validation");
        
        CompositeValidationResult result = new CompositeValidationResult();
        
        // Syntax validation
        result.addResult("syntax", validateSyntax(jsonString));
        
        // Formatting validation
        result.addResult("formatting", validateFormatting(jsonString));
        
        // Key existence validation
        if (requiredKeys != null && requiredKeys.length > 0) {
            result.addResult("keyExistence", validateKeysExist(jsonString, requiredKeys));
        }
        
        // Schema validation
        if (schemaString != null && !schemaString.trim().isEmpty()) {
            result.addResult("schema", validateSchema(jsonString, schemaString));
        }
        
        return result;
    }
    
    // ==================== Helper Methods ====================
    
    /**
     * Checks if a key exists in JSON (supports dot notation for nested keys)
     */
    private boolean hasKey(JsonNode node, String key) {
        if (key.contains(".")) {
            String[] parts = key.split("\\.", 2);
            if (node.has(parts[0])) {
                return hasKey(node.get(parts[0]), parts[1]);
            }
            return false;
        }
        return node.has(key);
    }
    
    /**
     * Gets JsonNode by path (supports dot notation and array index)
     */
    private JsonNode getNodeByPath(JsonNode rootNode, String path) {
        if (path == null || path.isEmpty()) {
            return rootNode;
        }
        
        String[] parts = path.split("\\.");
        JsonNode currentNode = rootNode;
        
        for (String part : parts) {
            if (currentNode == null || currentNode.isMissingNode()) {
                return null;
            }
            
            // Handle array index notation: items[0]
            if (part.contains("[") && part.contains("]")) {
                String fieldName = part.substring(0, part.indexOf('['));
                int index = Integer.parseInt(part.substring(part.indexOf('[') + 1, part.indexOf(']')));
                
                currentNode = currentNode.get(fieldName);
                if (currentNode != null && currentNode.isArray() && index < currentNode.size()) {
                    currentNode = currentNode.get(index);
                } else {
                    return null;
                }
            } else {
                currentNode = currentNode.get(part);
            }
        }
        
        return currentNode;
    }
    
    /**
     * Extracts value from JsonNode
     */
    private Object extractValue(JsonNode node) {
        if (node.isNull()) {
            return null;
        } else if (node.isBoolean()) {
            return node.asBoolean();
        } else if (node.isInt()) {
            return node.asInt();
        } else if (node.isLong()) {
            return node.asLong();
        } else if (node.isDouble() || node.isFloat()) {
            return node.asDouble();
        } else if (node.isTextual()) {
            return node.asText();
        } else if (node.isArray() || node.isObject()) {
            return node;
        }
        return node.asText();
    }
    
    /**
     * Checks if JsonNode type matches expected Java class
     */
    private boolean isTypeMatch(JsonNode node, Class<?> expectedType) {
        if (expectedType == String.class) {
            return node.isTextual();
        } else if (expectedType == Integer.class || expectedType == int.class) {
            return node.isInt();
        } else if (expectedType == Long.class || expectedType == long.class) {
            return node.isLong() || node.isInt();
        } else if (expectedType == Double.class || expectedType == double.class) {
            return node.isDouble() || node.isFloat() || node.isInt();
        } else if (expectedType == Boolean.class || expectedType == boolean.class) {
            return node.isBoolean();
        } else if (expectedType == List.class || expectedType == ArrayList.class) {
            return node.isArray();
        } else if (expectedType == Map.class || expectedType == HashMap.class) {
            return node.isObject();
        }
        return false;
    }
    
    /**
     * Gets the type name of JsonNode
     */
    private String getNodeType(JsonNode node) {
        if (node.isNull()) return "null";
        if (node.isBoolean()) return "boolean";
        if (node.isInt()) return "integer";
        if (node.isLong()) return "long";
        if (node.isDouble() || node.isFloat()) return "double";
        if (node.isTextual()) return "string";
        if (node.isArray()) return "array";
        if (node.isObject()) return "object";
        return "unknown";
    }
    
    /**
     * Converts JSON string to pretty formatted JSON
     */
    public String prettify(String jsonString) throws JsonProcessingException {
        JsonNode jsonNode = objectMapper.readTree(jsonString);
        return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(jsonNode);
    }
    
    /**
     * Converts JSON string to Map
     */
    public Map<String, Object> toMap(String jsonString) throws IOException {
        return objectMapper.readValue(jsonString, Map.class);
    }
    
    /**
     * Converts JSON string to specific Java object
     */
    public <T> T toObject(String jsonString, Class<T> clazz) throws IOException {
        return objectMapper.readValue(jsonString, clazz);
    }
}
