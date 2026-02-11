# JSON Validator Utility - Complete Explanation & Architecture

## 📋 Table of Contents
1. [Overview](#overview)
2. [Architecture](#architecture)
3. [Component Explanation](#component-explanation)
4. [Validation Features](#validation-features)
5. [Best Practices](#best-practices)
6. [Usage Patterns](#usage-patterns)
7. [Integration Guide](#integration-guide)

---

## Overview

This is a production-ready Java utility for comprehensive API JSON response validation. It provides a fluent, easy-to-use interface for validating JSON responses in automated API tests.

### Key Benefits

✅ **Comprehensive Validation**: 8+ validation types in a single utility  
✅ **Production Ready**: Proper error handling, logging, and result reporting  
✅ **Easy Integration**: Works with REST Assured, JUnit, TestNG  
✅ **Type Safe**: Uses Java generics for type-safe validations  
✅ **Flexible**: Supports simple to complex JSON structures  
✅ **Well Documented**: Extensive examples and documentation  

---

## Architecture

### High-Level Design

```
┌─────────────────────────────────────────────────────────────┐
│                     Client Test Code                         │
│              (JUnit/TestNG API Tests)                        │
└───────────────────────┬─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                   JsonValidator                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │ • validateSyntax()                                    │  │
│  │ • validateFormatting()                                │  │
│  │ • validateKeysExist()                                 │  │
│  │ • validateValue()                                     │  │
│  │ • validateValueType()                                 │  │
│  │ • validateSchema()                                    │  │
│  │ • validateNestedObject()                              │  │
│  │ • validateArraySize()                                 │  │
│  │ • validateAll() - Comprehensive                       │  │
│  └──────────────────────────────────────────────────────┘  │
└───────────┬────────────────────────────┬────────────────────┘
            │                            │
            ▼                            ▼
┌───────────────────────┐    ┌──────────────────────────────┐
│  Jackson Library      │    │  NetworkNT JSON Schema       │
│  (JSON Processing)    │    │  (Schema Validation)         │
└───────────────────────┘    └──────────────────────────────┘
            │                            │
            ▼                            ▼
┌─────────────────────────────────────────────────────────────┐
│                    ValidationResult                          │
│  • isValid: boolean                                          │
│  • message: String                                           │
│  • details: Map<String, Object>                              │
└─────────────────────────────────────────────────────────────┘
            │
            ▼
┌─────────────────────────────────────────────────────────────┐
│              CompositeValidationResult                       │
│  • Multiple ValidationResult objects                         │
│  • getSummary(), getFailures()                               │
│  • isAllValid()                                              │
└─────────────────────────────────────────────────────────────┘
```

### Class Structure

```
com.api.validation/
├── JsonValidator.java              # Main validation engine
├── ValidationResult.java           # Single validation result
├── CompositeValidationResult.java  # Multiple validation results
└── QuickStartExamples.java         # Example usage patterns
```

---

## Component Explanation

### 1. JsonValidator.java

**Purpose**: Core validation engine that performs all JSON validations.

**Key Responsibilities**:
- Parse and validate JSON syntax
- Navigate JSON structure (nested objects, arrays)
- Compare values and types
- Validate against JSON schemas
- Provide detailed validation results

**Key Methods**:

```java
// Syntax validation - checks if JSON is well-formed
public ValidationResult validateSyntax(String jsonString)

// Key existence - verifies required fields are present
public ValidationResult validateKeysExist(String jsonString, String... keys)

// Value verification - checks if value at path matches expected
public ValidationResult validateValue(String jsonString, String path, Object expectedValue)

// Type checking - validates data type at path
public ValidationResult validateValueType(String jsonString, String path, Class<?> expectedType)

// Schema validation - validates against JSON Schema
public ValidationResult validateSchema(String jsonString, String schemaString)

// Nested validation - validates structure of nested objects
public ValidationResult validateNestedObject(String jsonString, String path, String... requiredKeys)

// Array validation - checks array size
public ValidationResult validateArraySize(String jsonString, String path, int expectedSize)

// Comprehensive - runs multiple validations
public CompositeValidationResult validateAll(String jsonString, String schemaString, String... requiredKeys)
```

**Design Patterns Used**:
- **Builder Pattern**: For fluent API usage
- **Strategy Pattern**: Different validation strategies
- **Factory Pattern**: Creating validation results
- **Template Method**: Common validation flow

### 2. ValidationResult.java

**Purpose**: Immutable result object for single validation operation.

**Structure**:
```java
public class ValidationResult {
    private final boolean valid;        // Pass/fail status
    private final String message;       // Human-readable message
    private final Map<String, Object> details;  // Additional context
}
```

**Features**:
- Immutable - thread-safe
- Factory methods for success/failure
- Detailed context in `details` map
- Clear toString() for debugging

### 3. CompositeValidationResult.java

**Purpose**: Aggregates multiple ValidationResult objects.

**Use Cases**:
- Running comprehensive validations
- Generating test reports
- Identifying which specific validations failed

**Key Methods**:
```java
public boolean isAllValid()           // All validations passed?
public long getSuccessCount()         // Number of passes
public long getFailureCount()         // Number of failures
public String getSummary()            // Formatted report
public Map<String, String> getFailures()  // Just the failures
```

---

## Validation Features

### 1. Syntax Validation

**What it does**: Verifies JSON is syntactically correct.

**When to use**: 
- First validation to run
- Before any other validation
- When receiving external JSON

**Example**:
```java
ValidationResult result = validator.validateSyntax(response);
if (!result.isValid()) {
    throw new AssertionError("Invalid JSON: " + result.getMessage());
}
```

**Technical Details**:
- Uses Jackson's `ObjectMapper.readTree()`
- Catches `JsonProcessingException`
- Returns specific error location if malformed

### 2. Key Existence Validation

**What it does**: Checks if required JSON keys exist.

**Supports**:
- Top-level keys: `"id", "name"`
- Nested keys with dot notation: `"user.address.city"`
- Multiple keys in single call

**Example**:
```java
ValidationResult result = validator.validateKeysExist(
    response,
    "id", "name", "email", "address.city"
);
```

**Technical Details**:
- Recursive traversal for nested keys
- Returns both found and missing keys in details
- Null-safe navigation

### 3. Value Verification

**What it does**: Validates specific values at JSON paths.

**Supports**:
- Simple values: `"name"` → `"John"`
- Nested values: `"user.profile.age"` → `30`
- Array elements: `"items[0].id"` → `123`

**Example**:
```java
// Simple
validator.validateValue(response, "status", "success");

// Nested
validator.validateValue(response, "data.user.email", "test@example.com");

// Array
validator.validateValue(response, "orders[0].total", 99.99);
```

**Technical Details**:
- Path parsing supports dot notation and array indices
- Uses `Objects.equals()` for comparison
- Type-aware comparison (won't match `"123"` with `123`)

### 4. Type Validation

**What it does**: Validates data types at JSON paths.

**Supported Types**:
```java
String.class    → JSON string
Integer.class   → JSON integer
Long.class      → JSON long/integer
Double.class    → JSON number
Boolean.class   → JSON boolean
List.class      → JSON array
Map.class       → JSON object
```

**Example**:
```java
validator.validateValueType(response, "id", Integer.class);
validator.validateValueType(response, "premium", Boolean.class);
validator.validateValueType(response, "tags", List.class);
validator.validateValueType(response, "metadata", Map.class);
```

**Technical Details**:
- Uses Jackson's type detection
- Handles numeric type promotions (int → long, int → double)
- Generic collection types supported

### 5. JSON Schema Validation

**What it does**: Validates entire JSON structure against JSON Schema (Draft-7).

**Benefits**:
- Comprehensive validation in one call
- Contract-based testing
- Validates structure, types, formats, constraints

**Example**:
```java
String schema = """
    {
        "$schema": "http://json-schema.org/draft-07/schema#",
        "type": "object",
        "properties": {
            "id": {"type": "integer", "minimum": 1},
            "email": {"type": "string", "format": "email"},
            "age": {"type": "integer", "minimum": 0, "maximum": 150}
        },
        "required": ["id", "email"]
    }
    """;

ValidationResult result = validator.validateSchema(response, schema);
```

**Technical Details**:
- Uses NetworkNT JSON Schema Validator
- Supports all Draft-7 features
- Returns detailed error messages for violations
- Can validate formats (email, uri, date-time, etc.)

### 6. Nested Object Validation

**What it does**: Validates structure and required keys in nested objects.

**Example**:
```java
// Validates that "address" object has required keys
ValidationResult result = validator.validateNestedObject(
    response,
    "address",  // path to nested object
    "street", "city", "zipCode"  // required keys in that object
);
```

**Use Cases**:
- Validating complex object structures
- Ensuring nested objects have required fields
- API contract testing

**Technical Details**:
- First navigates to the nested object
- Verifies it's actually an object (not array or primitive)
- Checks for required keys within that object
- Returns both found and missing keys

### 7. Array Validation

**What it does**: Validates array size and structure.

**Example**:
```java
// Check array has exactly 5 items
validator.validateArraySize(response, "items", 5);

// Check nested array
validator.validateArraySize(response, "data.orders[0].items", 3);
```

**Technical Details**:
- Navigates to array location
- Verifies node is actually an array
- Compares actual size with expected
- Returns both sizes in details

### 8. Comprehensive Validation

**What it does**: Runs multiple validations and aggregates results.

**Example**:
```java
CompositeValidationResult result = validator.validateAll(
    response,
    schema,      // Optional JSON schema
    "id", "name", "email"  // Required keys
);

System.out.println(result.getSummary());
// Output:
// === Validation Summary ===
// Total Validations: 4
// Passed: 4
// Failed: 0
// Overall Status: PASS
```

**What it validates**:
1. Syntax
2. Formatting
3. Key existence (if keys provided)
4. Schema (if schema provided)

---

## Best Practices

### 1. Validation Order

Always validate in this order:

```java
// 1. Syntax first - nothing else works if JSON is invalid
ValidationResult syntax = validator.validateSyntax(response);
if (!syntax.isValid()) return;

// 2. Schema validation - validates entire structure
ValidationResult schema = validator.validateSchema(response, schema);

// 3. Specific field validations - for critical fields
validator.validateValue(response, "id", expectedId);
validator.validateValue(response, "status", "success");
```

### 2. Error Handling

```java
try {
    ValidationResult result = validator.validateValue(response, "user.id", 123);
    
    if (!result.isValid()) {
        logger.error("Validation failed: {}", result.getMessage());
        logger.error("Details: {}", result.getDetails());
        fail("User ID validation failed");
    }
} catch (Exception e) {
    logger.error("Unexpected error during validation", e);
    fail("Validation error: " + e.getMessage());
}
```

### 3. Schema Reusability

```java
public class SchemaRepository {
    private static final String USER_SCHEMA = loadSchema("user-schema.json");
    private static final String ORDER_SCHEMA = loadSchema("order-schema.json");
    
    private static String loadSchema(String filename) {
        try {
            return new String(
                SchemaRepository.class
                    .getResourceAsStream("/schemas/" + filename)
                    .readAllBytes()
            );
        } catch (IOException e) {
            throw new RuntimeException("Failed to load schema: " + filename, e);
        }
    }
    
    public static String getUserSchema() {
        return USER_SCHEMA;
    }
}

// Usage
validator.validateSchema(response, SchemaRepository.getUserSchema());
```

### 4. Custom Validators

```java
public class UserApiValidator {
    private final JsonValidator jsonValidator = new JsonValidator();
    
    public void validateUserResponse(String response) {
        // Syntax
        assertValid(jsonValidator.validateSyntax(response));
        
        // Required fields
        assertValid(jsonValidator.validateKeysExist(
            response, "id", "username", "email", "active"
        ));
        
        // Types
        assertValid(jsonValidator.validateValueType(response, "id", Integer.class));
        assertValid(jsonValidator.validateValueType(response, "active", Boolean.class));
        
        // Business rules
        String email = extractEmail(response);
        if (!email.endsWith("@company.com")) {
            fail("Email must be from company domain");
        }
    }
    
    private void assertValid(ValidationResult result) {
        if (!result.isValid()) {
            fail(result.getMessage());
        }
    }
}
```

### 5. Integration with REST Assured

```java
@Test
public void testUserApi() {
    Response response = given()
        .baseUri("https://api.example.com")
        .header("Authorization", "Bearer " + token)
        .when()
        .get("/users/123")
        .then()
        .statusCode(200)
        .contentType(ContentType.JSON)
        .extract()
        .response();
    
    String jsonResponse = response.getBody().asString();
    
    // Comprehensive validation
    CompositeValidationResult result = validator.validateAll(
        jsonResponse,
        UserSchemas.GET_USER_SCHEMA,
        "id", "username", "email", "createdAt"
    );
    
    assertThat(result.isAllValid()).isTrue();
    
    // Additional specific validations
    validator.validateValue(jsonResponse, "id", 123);
    validator.validateValueType(jsonResponse, "email", String.class);
}
```

---

## Usage Patterns

### Pattern 1: Quick Validation

```java
// For simple APIs - just check key fields exist
ValidationResult result = validator.validateKeysExist(
    response, "id", "status", "data"
);
assertThat(result.isValid()).isTrue();
```

### Pattern 2: Schema-First Validation

```java
// For well-defined APIs with schemas
ValidationResult result = validator.validateSchema(response, schema);
if (!result.isValid()) {
    System.out.println("Schema errors: " + result.getDetails().get("errors"));
}
assertThat(result.isValid()).isTrue();
```

### Pattern 3: Comprehensive Testing

```java
// For critical APIs - validate everything
CompositeValidationResult result = validator.validateAll(
    response, schema, "id", "status", "timestamp"
);

// Log detailed report
System.out.println(result.getSummary());

// Assert all passed
assertThat(result.isAllValid())
    .withFailMessage("Validations failed: " + result.getFailures())
    .isTrue();
```

### Pattern 4: Nested Structure Testing

```java
// Validate complex nested structures
validator.validateNestedObject(
    response, 
    "data.user.profile", 
    "firstName", "lastName", "email"
);

validator.validateValue(
    response, 
    "data.user.settings.notifications.email", 
    true
);

validator.validateArraySize(
    response, 
    "data.user.orders", 
    10
);
```

---

## Integration Guide

### Step 1: Add Dependencies

Add to your `pom.xml`:

```xml
<dependency>
    <groupId>com.fasterxml.jackson.core</groupId>
    <artifactId>jackson-databind</artifactId>
    <version>2.16.0</version>
</dependency>

<dependency>
    <groupId>com.networknt</groupId>
    <artifactId>json-schema-validator</artifactId>
    <version>1.0.87</version>
</dependency>
```

### Step 2: Create Validator Instance

```java
public class BaseApiTest {
    protected static JsonValidator validator;
    
    @BeforeAll
    public static void setupValidator() {
        validator = new JsonValidator();
    }
}
```

### Step 3: Use in Tests

```java
@Test
public void testGetUser() {
    String response = callApi();
    
    validator.validateSyntax(response);
    validator.validateKeysExist(response, "id", "name");
    validator.validateValue(response, "status", "active");
}
```

### Step 4: Create Helper Methods

```java
public abstract class ApiTestBase {
    protected JsonValidator validator = new JsonValidator();
    
    protected void assertJsonValid(String json) {
        ValidationResult result = validator.validateSyntax(json);
        assertThat(result.isValid())
            .withFailMessage(result.getMessage())
            .isTrue();
    }
    
    protected void assertHasKeys(String json, String... keys) {
        ValidationResult result = validator.validateKeysExist(json, keys);
        assertThat(result.isValid())
            .withFailMessage("Missing keys: " + result.getDetails().get("missingKeys"))
            .isTrue();
    }
}
```

---

## Performance Considerations

1. **Parse Once**: For multiple validations, parse JSON once:
```java
JsonNode node = new ObjectMapper().readTree(response);
// Now use node for multiple operations
```

2. **Cache Schemas**: Compile and cache schemas:
```java
private static final Map<String, JsonSchema> SCHEMA_CACHE = new ConcurrentHashMap<>();
```

3. **Parallel Validation**: For independent validations:
```java
CompletableFuture<ValidationResult> future1 = 
    CompletableFuture.supplyAsync(() -> validator.validateSyntax(json));
CompletableFuture<ValidationResult> future2 = 
    CompletableFuture.supplyAsync(() -> validator.validateSchema(json, schema));
```

---

## Summary

This JSON Validator utility provides:

✅ **8 validation types** for comprehensive testing  
✅ **Production-ready** code with proper error handling  
✅ **Easy integration** with existing test frameworks  
✅ **Detailed results** for debugging  
✅ **Reusable schemas** for maintainability  
✅ **Type-safe** operations  
✅ **Well-documented** with examples  

Perfect for API automation testing with REST Assured, JUnit, and TestNG.
