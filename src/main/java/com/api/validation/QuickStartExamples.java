package com.api.validation;

/**
 * Quick Start Examples for JSON Validator
 * 
 * Copy these examples directly into your test classes
 */
public class QuickStartExamples {
    
    private static final JsonValidator validator = new JsonValidator();
    
    /**
     * EXAMPLE 1: Basic API Response Validation
     */
    public static void example1_BasicValidation() {
        String apiResponse = "{\n" +
                "  \"userId\": 123,\n" +
                "  \"username\": \"john_doe\",\n" +
                "  \"email\": \"john@example.com\"\n" +
                "}";
        
        // Validate JSON syntax
        ValidationResult result = validator.validateSyntax(apiResponse);
        System.out.println("Valid JSON: " + result.isValid());
        
        // Validate required keys exist
        ValidationResult keysResult = validator.validateKeysExist(
            apiResponse, 
            "userId", "username", "email"
        );
        System.out.println("All keys present: " + keysResult.isValid());
        
        // Validate specific value
        ValidationResult valueResult = validator.validateValue(
            apiResponse, 
            "username", 
            "john_doe"
        );
        System.out.println("Username matches: " + valueResult.isValid());
    }
    
    /**
     * EXAMPLE 2: REST Assured Integration
     */
    public static void example2_RestAssuredIntegration() {
        /*
        Response response = given()
            .baseUri("https://api.example.com")
            .when()
            .get("/users/1")
            .then()
            .statusCode(200)
            .extract()
            .response();
        
        String jsonResponse = response.getBody().asString();
        
        // Validate response
        ValidationResult syntaxResult = validator.validateSyntax(jsonResponse);
        assert syntaxResult.isValid() : "Invalid JSON response";
        
        ValidationResult keysResult = validator.validateKeysExist(
            jsonResponse, 
            "id", "name", "email"
        );
        assert keysResult.isValid() : "Missing required keys";
        */
    }
    
    /**
     * EXAMPLE 3: Schema Validation
     */
    public static void example3_SchemaValidation() {
        String apiResponse =
                "{\n" +
                        "  \"id\": 1,\n" +
                        "  \"name\": \"Product A\",\n" +
                        "  \"price\": 29.99,\n" +
                        "  \"inStock\": true\n" +
                        "}";

        String schema =
                "{\n" +
                        "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
                        "  \"type\": \"object\",\n" +
                        "  \"properties\": {\n" +
                        "    \"id\": {\"type\": \"integer\"},\n" +
                        "    \"name\": {\"type\": \"string\"},\n" +
                        "    \"price\": {\"type\": \"number\"},\n" +
                        "    \"inStock\": {\"type\": \"boolean\"}\n" +
                        "  },\n" +
                        "  \"required\": [\"id\", \"name\", \"price\"]\n" +
                        "}";

        
        ValidationResult result = validator.validateSchema(apiResponse, schema);
        
        if (result.isValid()) {
            System.out.println("✓ Response matches schema");
        } else {
            System.out.println("✗ Schema validation failed");
            System.out.println("Errors: " + result.getDetails().get("errors"));
        }
    }
    
    /**
     * EXAMPLE 4: Nested Object Validation
     */
    public static void example4_NestedValidation() {
        String apiResponse =
                "{\n" +
                        "  \"order\": {\n" +
                        "    \"id\": 12345,\n" +
                        "    \"customer\": {\n" +
                        "      \"name\": \"Jane Doe\",\n" +
                        "      \"email\": \"jane@example.com\",\n" +
                        "      \"address\": {\n" +
                        "        \"street\": \"123 Main St\",\n" +
                        "        \"city\": \"Springfield\",\n" +
                        "        \"zipCode\": \"12345\"\n" +
                        "      }\n" +
                        "    },\n" +
                        "    \"items\": [\n" +
                        "      {\"productId\": \"P001\", \"quantity\": 2},\n" +
                        "      {\"productId\": \"P002\", \"quantity\": 1}\n" +
                        "    ]\n" +
                        "  }\n" +
                        "}";


        // Validate nested object structure
        ValidationResult result1 = validator.validateNestedObject(
            apiResponse,
            "order.customer.address",
            "street", "city", "zipCode"
        );
        System.out.println("Address structure valid: " + result1.isValid());
        
        // Validate nested value
        ValidationResult result2 = validator.validateValue(
            apiResponse,
            "order.customer.name",
            "Jane Doe"
        );
        System.out.println("Customer name matches: " + result2.isValid());
        
        // Validate array element
        ValidationResult result3 = validator.validateValue(
            apiResponse,
            "order.items[0].productId",
            "P001"
        );
        System.out.println("First item ID matches: " + result3.isValid());
        
        // Validate array size
        ValidationResult result4 = validator.validateArraySize(
            apiResponse,
            "order.items",
            2
        );
        System.out.println("Array size matches: " + result4.isValid());
    }
    
    /**
     * EXAMPLE 5: Type Validation
     */
    public static void example5_TypeValidation() {
        String apiResponse =
                "{\n" +
                        "  \"id\": 101,\n" +
                        "  \"name\": \"Alice\",\n" +
                        "  \"age\": 30,\n" +
                        "  \"premium\": true,\n" +
                        "  \"tags\": [\"developer\", \"manager\"],\n" +
                        "  \"metadata\": {\n" +
                        "    \"lastLogin\": \"2024-02-11T10:30:00Z\"\n" +
                        "  }\n" +
                        "}";


        // Validate different types
        boolean idIsInteger = validator.validateValueType(
            apiResponse, "id", Integer.class
        ).isValid();
        
        boolean nameIsString = validator.validateValueType(
            apiResponse, "name", String.class
        ).isValid();
        
        boolean premiumIsBoolean = validator.validateValueType(
            apiResponse, "premium", Boolean.class
        ).isValid();
        
        boolean tagsIsArray = validator.validateValueType(
            apiResponse, "tags", java.util.List.class
        ).isValid();
        
        boolean metadataIsObject = validator.validateValueType(
            apiResponse, "metadata", java.util.Map.class
        ).isValid();
        
        System.out.println("All types valid: " + 
            (idIsInteger && nameIsString && premiumIsBoolean && 
             tagsIsArray && metadataIsObject));
    }
    
    /**
     * EXAMPLE 6: Comprehensive Validation
     */
    public static void example6_ComprehensiveValidation() {
        String apiResponse =
                "{\n" +
                        "  \"status\": \"success\",\n" +
                        "  \"data\": {\n" +
                        "    \"userId\": 1,\n" +
                        "    \"username\": \"testuser\",\n" +
                        "    \"email\": \"test@example.com\"\n" +
                        "  }\n" +
                        "}";

        String schema =
                "{\n" +
                        "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
                        "  \"type\": \"object\",\n" +
                        "  \"properties\": {\n" +
                        "    \"status\": {\"type\": \"string\"},\n" +
                        "    \"data\": {\n" +
                        "      \"type\": \"object\",\n" +
                        "      \"properties\": {\n" +
                        "        \"userId\": {\"type\": \"integer\"},\n" +
                        "        \"username\": {\"type\": \"string\"},\n" +
                        "        \"email\": {\"type\": \"string\", \"format\": \"email\"}\n" +
                        "      },\n" +
                        "      \"required\": [\"userId\", \"username\", \"email\"]\n" +
                        "    }\n" +
                        "  },\n" +
                        "  \"required\": [\"status\", \"data\"]\n" +
                        "}";


        CompositeValidationResult result = validator.validateAll(
            apiResponse,
            schema,
            "status", "data"
        );
        
        // Print summary
        System.out.println(result.getSummary());
        
        // Check if all validations passed
        if (result.isAllValid()) {
            System.out.println("✓ All validations passed!");
        } else {
            System.out.println("✗ Some validations failed:");
            result.getFailures().forEach((type, message) -> 
                System.out.println("  - " + type + ": " + message)
            );
        }
    }
    
    /**
     * EXAMPLE 7: Error Response Validation
     */
    public static void example7_ErrorResponseValidation() {
        String errorResponse =
                "{\n" +
                        "  \"error\": {\n" +
                        "    \"code\": \"AUTH_001\",\n" +
                        "    \"message\": \"Invalid authentication token\",\n" +
                        "    \"details\": {\n" +
                        "      \"field\": \"Authorization\",\n" +
                        "      \"reason\": \"Token expired\"\n" +
                        "    }\n" +
                        "  },\n" +
                        "  \"timestamp\": \"2024-02-11T10:30:00Z\"\n" +
                        "}";


        // Validate error structure
        ValidationResult hasErrorKey = validator.validateKeysExist(
            errorResponse, "error", "timestamp"
        );
        
        ValidationResult errorStructure = validator.validateNestedObject(
            errorResponse,
            "error",
            "code", "message", "details"
        );
        
        ValidationResult errorCode = validator.validateValue(
            errorResponse,
            "error.code",
            "AUTH_001"
        );
        
        System.out.println("Error response valid: " + 
            (hasErrorKey.isValid() && errorStructure.isValid() && 
             errorCode.isValid()));
    }
    
    /**
     * EXAMPLE 8: Pagination Response Validation
     */
   /* public static void example8_PaginationValidation() {
        String paginatedResponse =
                "{\n" +
                        "  \"data\": [\n" +
                        "    {\"id\": 1, \"name\": \"Item 1\"},\n" +
                        "    {\"id\": 2, \"name\": \"Item 2\"},\n" +
                        "    {\"id\": 3, \"name\": \"Item 3\"}\n" +
                        "  ],\n" +
                        "  \"pagination\": {\n" +
                        "    \"currentPage\": 1,\n" +
                        "    \"totalPages\": 10,\n" +
                        "    \"pageSize\": 3,\n" +
                        "    \"totalItems\": 30\n" +
                        "  }\n" +
                        "}";

        // Validate pagination structure
        ValidationResult paginationStructure = validator.validateNestedObject(
            ""paginatedResponse.currentPage", "totalPages", "pageSize", "totalItems");
        
        // Validate array size matches pageSize
        ValidationResult arraySize = validator.validateArraySize(
            paginatedResponse,
            "data",
            3
        );
        
        // Validate pagination values
        ValidationResult currentPage = validator.validateValue(
            paginatedResponse,
            "pagination.currentPage",
            1
        );
        
        System.out.println("Pagination valid: " + 
            (paginationStructure.isValid() && arraySize.isValid() && 
             currentPage.isValid()));
    }*/
    
    /**
     * Main method to run all examples
     */
    public static void main(String[] args) {
        System.out.println("=== JSON Validator Quick Start Examples ===\n");
        
        System.out.println("--- Example 1: Basic Validation ---");
        example1_BasicValidation();
        
        System.out.println("\n--- Example 3: Schema Validation ---");
        example3_SchemaValidation();
        
        System.out.println("\n--- Example 4: Nested Validation ---");
        example4_NestedValidation();
        
        System.out.println("\n--- Example 5: Type Validation ---");
        example5_TypeValidation();
        
        System.out.println("\n--- Example 6: Comprehensive Validation ---");
        example6_ComprehensiveValidation();
        
        System.out.println("\n--- Example 7: Error Response Validation ---");
        example7_ErrorResponseValidation();
        
        System.out.println("\n--- Example 8: Pagination Validation ---");
    }
}
