# API JSON Response Validator - Comprehensive Guide

## Overview

A robust Java utility for validating API JSON responses with comprehensive validation capabilities including syntax, formatting, key existence, value verification, JSON schema validation, and nested object validation.

## Features

### 1. **Syntax Validation**
Validates that JSON is syntactically correct and well-formed.

```java
ValidationResult result = validator.validateSyntax(jsonResponse);
if (result.isValid()) {
    System.out.println("Valid JSON");
}
```

### 2. **Formatting Validation**
Checks JSON formatting and provides pretty-printed output.

```java
ValidationResult result = validator.validateFormatting(jsonResponse);
String prettyJson = validator.prettify(jsonResponse);
```

### 3. **Key Existence Validation**
Verifies that required keys exist in JSON, supports nested keys with dot notation.

```java
ValidationResult result = validator.validateKeysExist(
    jsonResponse, 
    "id", "name", "email", "address.city"
);
```

### 4. **Value Verification**
Validates specific values at given JSON paths, supports nested paths and array indices.

```java
// Simple value
validator.validateValue(jsonResponse, "name", "John Doe");

// Nested value
validator.validateValue(jsonResponse, "address.city", "New York");

// Array element
validator.validateValue(jsonResponse, "roles[0]", "admin");
```

### 5. **Type Validation**
Validates data types at specified JSON paths.

```java
validator.validateValueType(jsonResponse, "id", Integer.class);
validator.validateValueType(jsonResponse, "name", String.class);
validator.validateValueType(jsonResponse, "active", Boolean.class);
validator.validateValueType(jsonResponse, "address", Map.class);
validator.validateValueType(jsonResponse, "roles", List.class);
```

### 6. **JSON Schema Validation**
Validates JSON against a JSON Schema (Draft-7).

```java
String schema = """
    {
        "$schema": "http://json-schema.org/draft-07/schema#",
        "type": "object",
        "properties": {
            "id": {"type": "integer"},
            "name": {"type": "string"}
        },
        "required": ["id", "name"]
    }
    """;

ValidationResult result = validator.validateSchema(jsonResponse, schema);
```

### 7. **Nested Object Validation**
Validates structure and required keys in nested objects.

```java
ValidationResult result = validator.validateNestedObject(
    jsonResponse, 
    "address",  // path to nested object
    "street", "city", "zipCode"  // required keys
);
```

### 8. **Array Validation**
Validates array size and structure.

```java
ValidationResult result = validator.validateArraySize(jsonResponse, "roles", 2);
```

### 9. **Comprehensive Validation**
Runs multiple validations in one call.

```java
CompositeValidationResult result = validator.validateAll(
    jsonResponse,
    schemaString,
    "id", "name", "email"
);

System.out.println(result.getSummary());
```

## Installation

### Maven Dependencies

Add to your `pom.xml`:

```xml
<dependencies>
    <!-- Jackson for JSON processing -->
    <dependency>
        <groupId>com.fasterxml.jackson.core</groupId>
        <artifactId>jackson-databind</artifactId>
        <version>2.16.0</version>
    </dependency>

    <!-- JSON Schema Validator -->
    <dependency>
        <groupId>com.networknt</groupId>
        <artifactId>json-schema-validator</artifactId>
        <version>1.0.87</version>
    </dependency>

    <!-- Testing Dependencies -->
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter-api</artifactId>
        <version>5.10.1</version>
        <scope>test</scope>
    </dependency>

    <dependency>
        <groupId>io.rest-assured</groupId>
        <artifactId>rest-assured</artifactId>
        <version>5.4.0</version>
        <scope>test</scope>
    </dependency>

    <dependency>
        <groupId>org.assertj</groupId>
        <artifactId>assertj-core</artifactId>
        <version>3.24.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>
```

## Usage Examples

### Basic API Test

```java
import com.api.validation.JsonValidator;
import io.restassured.response.Response;
import static io.restassured.RestAssured.*;

public class UserApiTest {
    
    private JsonValidator validator = new JsonValidator();
    
    @Test
    public void testGetUserApi() {
        // Make API call
        Response response = given()
            .when()
            .get("https://api.example.com/users/1")
            .then()
            .statusCode(200)
            .extract()
            .response();
        
        String jsonResponse = response.getBody().asString();
        
        // 1. Validate JSON syntax
        ValidationResult syntaxResult = validator.validateSyntax(jsonResponse);
        assertThat(syntaxResult.isValid()).isTrue();
        
        // 2. Validate required keys
        ValidationResult keysResult = validator.validateKeysExist(
            jsonResponse, 
            "id", "name", "email", "address"
        );
        assertThat(keysResult.isValid()).isTrue();
        
        // 3. Validate specific values
        validator.validateValue(jsonResponse, "id", 1);
        validator.validateValueType(jsonResponse, "name", String.class);
        
        // 4. Validate nested object
        ValidationResult nestedResult = validator.validateNestedObject(
            jsonResponse, 
            "address", 
            "street", "city", "zipCode"
        );
        assertThat(nestedResult.isValid()).isTrue();
    }
}
```

### Schema-Based Validation

```java
@Test
public void testUserSchemaValidation() {
    String userSchema = """
        {
            "$schema": "http://json-schema.org/draft-07/schema#",
            "type": "object",
            "properties": {
                "id": {"type": "integer", "minimum": 1},
                "name": {"type": "string", "minLength": 1},
                "email": {"type": "string", "format": "email"},
                "age": {"type": "integer", "minimum": 0, "maximum": 150},
                "address": {
                    "type": "object",
                    "properties": {
                        "street": {"type": "string"},
                        "city": {"type": "string"}
                    },
                    "required": ["street", "city"]
                }
            },
            "required": ["id", "name", "email"]
        }
        """;
    
    ValidationResult result = validator.validateSchema(apiResponse, userSchema);
    
    if (!result.isValid()) {
        System.out.println("Schema validation errors: " + result.getDetails().get("errors"));
    }
}
```

### Complex Nested Validation

```java
@Test
public void testComplexNestedStructure() {
    String complexResponse = getApiResponse();
    
    // Validate deeply nested values
    validator.validateValue(complexResponse, "data.user.profile.firstName", "John");
    validator.validateValue(complexResponse, "data.user.settings.notifications.email", true);
    validator.validateValue(complexResponse, "data.orders[0].items[0].productId", "PROD-123");
    
    // Validate array sizes
    validator.validateArraySize(complexResponse, "data.orders", 5);
    validator.validateArraySize(complexResponse, "data.orders[0].items", 3);
    
    // Validate nested objects
    validator.validateNestedObject(
        complexResponse,
        "data.user.profile",
        "firstName", "lastName", "email"
    );
}
```

### Comprehensive Validation with Reporting

```java
@Test
public void testComprehensiveApiValidation() {
    CompositeValidationResult result = validator.validateAll(
        apiResponse,
        schemaString,
        "id", "name", "email", "status"
    );
    
    // Print detailed summary
    System.out.println(result.getSummary());
    
    // Check overall status
    if (result.isAllValid()) {
        System.out.println("All validations passed!");
    } else {
        System.out.println("Failures: " + result.getFailures());
    }
    
    // Get specific validation results
    ValidationResult syntaxResult = result.getResult("syntax");
    ValidationResult schemaResult = result.getResult("schema");
}
```

## Best Practices

### 1. **Always Validate Syntax First**
```java
// Always check syntax before other validations
ValidationResult syntaxResult = validator.validateSyntax(jsonResponse);
if (!syntaxResult.isValid()) {
    throw new AssertionError("Invalid JSON: " + syntaxResult.getMessage());
}
```

### 2. **Use Schema Validation for Complex APIs**
For APIs with complex structures, define JSON schemas and use schema validation instead of manual field checking.

```java
// Better approach for complex validation
validator.validateSchema(response, detailedSchema);

// Instead of
validator.validateKeysExist(response, "field1", "field2", ...);
validator.validateValueType(response, "field1", String.class);
// ... many more validations
```

### 3. **Create Reusable Schemas**
Store schemas in resource files for reusability.

```java
String schema = new String(
    getClass().getResourceAsStream("/schemas/user-schema.json").readAllBytes()
);
validator.validateSchema(response, schema);
```

### 4. **Use Composite Validation for Critical APIs**
```java
CompositeValidationResult result = validator.validateAll(
    response, 
    schema, 
    "id", "status", "timestamp"
);

// Log detailed results
logger.info(result.getSummary());

// Assert overall success
assertThat(result.isAllValid()).isTrue();
```

### 5. **Handle Validation Failures Gracefully**
```java
ValidationResult result = validator.validateValue(response, "status", "active");

if (!result.isValid()) {
    logger.error("Validation failed: {}", result.getMessage());
    logger.error("Details: {}", result.getDetails());
    
    // Take appropriate action
    throw new AssertionError("Status validation failed");
}
```

### 6. **Validate Response Structure Before Values**
```java
// 1. Validate syntax
validator.validateSyntax(response);

// 2. Validate schema/structure
validator.validateSchema(response, schema);

// 3. Validate specific values
validator.validateValue(response, "id", expectedId);
```

### 7. **Use Path Notation for Nested Values**
```java
// Use dot notation for nested objects
validator.validateValue(response, "user.profile.email", "test@example.com");

// Use bracket notation for arrays
validator.validateValue(response, "users[0].name", "John");
validator.validateValue(response, "data.items[2].id", 123);
```

### 8. **Implement Custom Validators for Domain Logic**
```java
public class CustomUserValidator {
    private JsonValidator jsonValidator;
    
    public ValidationResult validateUserResponse(String response) {
        // Syntax validation
        ValidationResult syntaxResult = jsonValidator.validateSyntax(response);
        if (!syntaxResult.isValid()) {
            return syntaxResult;
        }
        
        // Business logic validation
        ValidationResult emailResult = jsonValidator.validateValue(response, "email", ...);
        ValidationResult roleResult = jsonValidator.validateValueType(response, "role", String.class);
        
        // Custom validation
        String email = extractEmail(response);
        if (!email.endsWith("@company.com")) {
            return ValidationResult.failure("Email must be from company domain");
        }
        
        return ValidationResult.success("User validation passed");
    }
}
```

### 9. **Log Validation Results**
```java
ValidationResult result = validator.validateValue(response, "status", "success");

logger.info("Validation Type: Status Check");
logger.info("Valid: {}", result.isValid());
logger.info("Message: {}", result.getMessage());
logger.info("Details: {}", result.getDetails());
```

### 10. **Use Type-Safe Validation**
```java
// Instead of string comparisons
validator.validateValueType(response, "age", Integer.class);
validator.validateValueType(response, "premium", Boolean.class);

// Instead of
Object age = getValueFromJson(response, "age");
assertTrue(age instanceof Integer);
```

## Advanced Features

### Custom Validation Chain

```java
public class ValidationChain {
    private JsonValidator validator = new JsonValidator();
    private List<ValidationResult> results = new ArrayList<>();
    
    public ValidationChain validateSyntax(String json) {
        results.add(validator.validateSyntax(json));
        return this;
    }
    
    public ValidationChain validateKey(String json, String... keys) {
        results.add(validator.validateKeysExist(json, keys));
        return this;
    }
    
    public ValidationChain validateSchema(String json, String schema) {
        results.add(validator.validateSchema(json, schema));
        return this;
    }
    
    public boolean allValid() {
        return results.stream().allMatch(ValidationResult::isValid);
    }
}

// Usage
boolean valid = new ValidationChain()
    .validateSyntax(response)
    .validateKey(response, "id", "name")
    .validateSchema(response, schema)
    .allValid();
```

### Performance Considerations

1. **Parse JSON Once**: If doing multiple validations, consider parsing JSON once and reusing the JsonNode
2. **Schema Caching**: Cache compiled schemas for repeated validations
3. **Async Validation**: For large responses, consider async validation

```java
// Cache schemas
private static final Map<String, JsonSchema> schemaCache = new ConcurrentHashMap<>();

public ValidationResult validateWithCache(String json, String schemaKey, String schemaString) {
    JsonSchema schema = schemaCache.computeIfAbsent(schemaKey, 
        k -> schemaFactory.getSchema(schemaString));
    // ... validate
}
```

## Error Handling

```java
try {
    ValidationResult result = validator.validateSchema(response, schema);
    if (!result.isValid()) {
        handleValidationFailure(result);
    }
} catch (JsonProcessingException e) {
    logger.error("Failed to parse JSON", e);
    throw new RuntimeException("Invalid JSON format", e);
} catch (Exception e) {
    logger.error("Unexpected validation error", e);
    throw new RuntimeException("Validation failed", e);
}
```

## Testing Tips

1. **Test with valid and invalid data**
2. **Test edge cases** (null, empty, malformed JSON)
3. **Test nested structures** at various depths
4. **Test array operations** (empty arrays, single elements, multiple elements)
5. **Test schema evolution** (backward compatibility)

## Contributing

Feel free to extend the JsonValidator class with additional validation methods based on your specific needs.

## License

MIT License - Free to use and modify

## Support

For issues or questions, please refer to the test class for comprehensive examples.
