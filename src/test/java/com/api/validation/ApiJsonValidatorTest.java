package com.api.validation;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.*;
import static io.restassured.RestAssured.*;

/**
 * Example API Test demonstrating comprehensive JSON validation
 * 
 * This test class shows how to use the JsonValidator utility
 * to validate API responses in various scenarios
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApiJsonValidatorTest {
    
    private static JsonValidator validator;
    
    // Sample API responses for testing
    private static final String VALID_USER_RESPONSE = "{\n" +
            "  \"id\": 101,\n" +
            "  \"name\": \"John Doe\",\n" +
            "  \"email\": \"john.doe@example.com\",\n" +
            "  \"age\": 30,\n" +
            "  \"active\": true,\n" +
            "  \"address\": {\n" +
            "    \"street\": \"123 Main St\",\n" +
            "    \"city\": \"New York\",\n" +
            "    \"zipCode\": \"10001\"\n" +
            "  },\n" +
            "  \"roles\": [\"admin\", \"user\"],\n" +
            "  \"metadata\": {\n" +
            "    \"createdAt\": \"2024-01-15T10:30:00Z\",\n" +
            "    \"lastLogin\": \"2024-02-10T14:22:00Z\"\n" +
            "  }\n" +
            "}";


    private static final String INVALID_JSON_RESPONSE =  "{\n" +
            "  \"id\": 101,\n" +
            "  \"name\": \"John Doe\",\n" +
            "  \"email\": \"john.doe@example.com\"\n" +
            "}";


    private static final String USER_JSON_SCHEMA ="{\n" +
            "  \"$schema\": \"http://json-schema.org/draft-07/schema#\",\n" +
            "  \"type\": \"object\",\n" +
            "  \"properties\": {\n" +
            "    \"id\": {\n" +
            "      \"type\": \"integer\"\n" +
            "    },\n" +
            "    \"name\": {\n" +
            "      \"type\": \"string\",\n" +
            "      \"minLength\": 1\n" +
            "    },\n" +
            "    \"email\": {\n" +
            "      \"type\": \"string\",\n" +
            "      \"format\": \"email\"\n" +
            "    },\n" +
            "    \"age\": {\n" +
            "      \"type\": \"integer\",\n" +
            "      \"minimum\": 0,\n" +
            "      \"maximum\": 150\n" +
            "    },\n" +
            "    \"active\": {\n" +
            "      \"type\": \"boolean\"\n" +
            "    },\n" +
            "    \"address\": {\n" +
            "      \"type\": \"object\",\n" +
            "      \"properties\": {\n" +
            "        \"street\": {\"type\": \"string\"},\n" +
            "        \"city\": {\"type\": \"string\"},\n" +
            "        \"zipCode\": {\"type\": \"string\"}\n" +
            "      },\n" +
            "      \"required\": [\"street\", \"city\", \"zipCode\"]\n" +
            "    },\n" +
            "    \"roles\": {\n" +
            "      \"type\": \"array\",\n" +
            "      \"items\": {\n" +
            "        \"type\": \"string\"\n" +
            "      }\n" +
            "    }\n" +
            "  },\n" +
            "  \"required\": [\"id\", \"name\", \"email\"]\n" +
            "}";


    @BeforeAll
    public static void setup() {
        validator = new JsonValidator();
        
        // Configure RestAssured for real API testing (if needed)
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }
    
    // ==================== Syntax Validation Tests ====================
    
    @Test
    @Order(1)
    @DisplayName("Test 1: Validate JSON Syntax - Valid JSON")
    public void testValidJsonSyntax() {
        ValidationResult result = validator.validateSyntax(VALID_USER_RESPONSE);
        
        assertThat(result.isValid()).isTrue();
        assertThat(result.getMessage()).contains("valid");
        System.out.println("✓ Syntax Validation Passed: " + result.getMessage());
    }
    
    @Test
    @Order(2)
    @DisplayName("Test 2: Validate JSON Syntax - Invalid JSON")
    public void testInvalidJsonSyntax() {
        ValidationResult result = validator.validateSyntax(INVALID_JSON_RESPONSE);
        
        assertThat(result.isValid()).isFalse();
        assertThat(result.getMessage()).contains("Invalid JSON syntax");
        System.out.println("✓ Invalid Syntax Detected: " + result.getMessage());
    }
    
    // ==================== Formatting Validation Tests ====================
    
    @Test
    @Order(3)
    @DisplayName("Test 3: Validate JSON Formatting")
    public void testJsonFormatting() throws JsonProcessingException {
        ValidationResult result = validator.validateFormatting(VALID_USER_RESPONSE);
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ Formatting Validation Passed");
        
        // Get pretty printed version
        String prettyJson = validator.prettify(VALID_USER_RESPONSE);
        System.out.println("Pretty Printed JSON:\n" + prettyJson);
    }
    
    // ==================== Key Existence Validation Tests ====================
    
    @Test
    @Order(4)
    @DisplayName("Test 4: Validate Required Keys Exist")
    public void testRequiredKeysExist() {
        ValidationResult result = validator.validateKeysExist(
            VALID_USER_RESPONSE, 
            "id", "name", "email", "address"
        );
        
        assertThat(result.isValid()).isTrue();
        assertThat(result.getDetails().get("foundKeys")).isNotNull();
        System.out.println("✓ All Required Keys Found: " + result.getDetails().get("foundKeys"));
    }
    
    @Test
    @Order(5)
    @DisplayName("Test 5: Validate Missing Keys")
    public void testMissingKeys() {
        ValidationResult result = validator.validateKeysExist(
            VALID_USER_RESPONSE, 
            "id", "name", "phoneNumber", "department"
        );
        
        assertThat(result.isValid()).isFalse();
        assertThat(result.getDetails().get("missingKeys")).isNotNull();
        System.out.println("✗ Missing Keys Detected: " + result.getDetails().get("missingKeys"));
    }
    
    // ==================== Value Verification Tests ====================
    
    @Test
    @Order(6)
    @DisplayName("Test 6: Validate Specific Value")
    public void testValidateSpecificValue() {
        // Validate simple value
        ValidationResult result1 = validator.validateValue(VALID_USER_RESPONSE, "name", "John Doe");
        assertThat(result1.isValid()).isTrue();
        System.out.println("✓ Name Value Validated: " + result1.getDetails());
        
        // Validate integer value
        ValidationResult result2 = validator.validateValue(VALID_USER_RESPONSE, "age", 30);
        assertThat(result2.isValid()).isTrue();
        System.out.println("✓ Age Value Validated: " + result2.getDetails());
        
        // Validate boolean value
        ValidationResult result3 = validator.validateValue(VALID_USER_RESPONSE, "active", true);
        assertThat(result3.isValid()).isTrue();
        System.out.println("✓ Active Status Validated: " + result3.getDetails());
    }
    
    @Test
    @Order(7)
    @DisplayName("Test 7: Validate Nested Value")
    public void testValidateNestedValue() {
        ValidationResult result = validator.validateValue(
            VALID_USER_RESPONSE, 
            "address.city", 
            "New York"
        );
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ Nested Value Validated: " + result.getDetails());
    }
    
    @Test
    @Order(8)
    @DisplayName("Test 8: Validate Array Element")
    public void testValidateArrayElement() {
        ValidationResult result = validator.validateValue(
            VALID_USER_RESPONSE, 
            "roles[0]", 
            "admin"
        );
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ Array Element Validated: " + result.getDetails());
    }
    
    // ==================== Type Validation Tests ====================
    
    @Test
    @Order(9)
    @DisplayName("Test 9: Validate Value Types")
    public void testValidateValueTypes() {
        // Validate String type
        ValidationResult result1 = validator.validateValueType(VALID_USER_RESPONSE, "name", String.class);
        assertThat(result1.isValid()).isTrue();
        
        // Validate Integer type
        ValidationResult result2 = validator.validateValueType(VALID_USER_RESPONSE, "id", Integer.class);
        assertThat(result2.isValid()).isTrue();
        
        // Validate Boolean type
        ValidationResult result3 = validator.validateValueType(VALID_USER_RESPONSE, "active", Boolean.class);
        assertThat(result3.isValid()).isTrue();
        
        // Validate Map type (object)
        ValidationResult result4 = validator.validateValueType(VALID_USER_RESPONSE, "address", Map.class);
        assertThat(result4.isValid()).isTrue();
        
        // Validate List type (array)
        ValidationResult result5 = validator.validateValueType(VALID_USER_RESPONSE, "roles", List.class);
        assertThat(result5.isValid()).isTrue();
        
        System.out.println("✓ All Type Validations Passed");
    }
    
    // ==================== Schema Validation Tests ====================
    
    @Test
    @Order(10)
    @DisplayName("Test 10: Validate Against JSON Schema")
    public void testSchemaValidation() {
        ValidationResult result = validator.validateSchema(
            VALID_USER_RESPONSE, 
            USER_JSON_SCHEMA
        );
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ JSON Schema Validation Passed");
    }
    
    @Test
    @Order(11)
    @DisplayName("Test 11: Schema Validation with Invalid Data")
    public void testSchemaValidationFailure() {
        String invalidUser = "{\n" +
                "  \"id\": \"not-a-number\",\n" +
                "  \"name\": \"\",\n" +
                "  \"email\": \"invalid-email\"\n" +
                "}";

        ValidationResult result = validator.validateSchema(invalidUser, USER_JSON_SCHEMA);
        
        assertThat(result.isValid()).isFalse();
        assertThat(result.getDetails().get("errors")).isNotNull();
        System.out.println("✗ Schema Validation Failed (Expected): " + result.getDetails().get("errors"));
    }
    
    // ==================== Nested Object Validation Tests ====================
    
    @Test
    @Order(12)
    @DisplayName("Test 12: Validate Nested Object Structure")
    public void testNestedObjectValidation() {
        ValidationResult result = validator.validateNestedObject(
            VALID_USER_RESPONSE, 
            "address", 
            "street", "city", "zipCode"
        );
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ Nested Object Validated: " + result.getDetails());
    }
    
    @Test
    @Order(13)
    @DisplayName("Test 13: Validate Nested Object with Missing Keys")
    public void testNestedObjectMissingKeys() {
        ValidationResult result = validator.validateNestedObject(
            VALID_USER_RESPONSE, 
            "address", 
            "street", "city", "zipCode", "country"
        );
        
        assertThat(result.isValid()).isFalse();
        assertThat(result.getDetails().get("missingKeys")).asList().contains("country");
        System.out.println("✗ Missing Keys in Nested Object: " + result.getDetails().get("missingKeys"));
    }
    
    // ==================== Array Validation Tests ====================
    
    @Test
    @Order(14)
    @DisplayName("Test 14: Validate Array Size")
    public void testArraySizeValidation() {
        ValidationResult result = validator.validateArraySize(VALID_USER_RESPONSE, "roles", 2);
        
        assertThat(result.isValid()).isTrue();
        System.out.println("✓ Array Size Validated: " + result.getDetails());
    }
    
    // ==================== Comprehensive Validation Tests ====================
    
    @Test
    @Order(15)
    @DisplayName("Test 15: Run Comprehensive Validation")
    public void testComprehensiveValidation() {
        CompositeValidationResult result = validator.validateAll(
            VALID_USER_RESPONSE,
            USER_JSON_SCHEMA,
            "id", "name", "email", "address"
        );
        
        assertThat(result.isAllValid()).isTrue();
        assertThat(result.getSuccessCount()).isEqualTo(4);
        
        System.out.println("\n" + result.getSummary());
    }
    
    // ==================== Real API Integration Test Example ====================
    
    @Test
    @Order(16)
    @DisplayName("Test 16: Real API Integration - JSONPlaceholder")
    public void testRealApiValidation() {
        // Make actual API call
        Response response = given()
            .when()
            .get("/users/1")
            .then()
            .statusCode(200)
            .extract()
            .response();
        
        String jsonResponse = response.getBody().asString();
        
        // Validate syntax
        ValidationResult syntaxResult = validator.validateSyntax(jsonResponse);
        assertThat(syntaxResult.isValid()).isTrue();
        
        // Validate required keys
        ValidationResult keysResult = validator.validateKeysExist(
            jsonResponse, 
            "id", "name", "email", "address"
        );
        assertThat(keysResult.isValid()).isTrue();
        
        // Validate nested object
        ValidationResult nestedResult = validator.validateNestedObject(
            jsonResponse, 
            "address", 
            "street", "city"
        );
        assertThat(nestedResult.isValid()).isTrue();
        
        // Validate value type
        ValidationResult typeResult = validator.validateValueType(jsonResponse, "id", Integer.class);
        assertThat(typeResult.isValid()).isTrue();
        
        System.out.println("✓ Real API Validation Completed Successfully");
        System.out.println("Response: " + jsonResponse);
    }
    
    // ==================== Complex Scenario Test ====================
    
    @Test
    @Order(17)
    @DisplayName("Test 17: Complex Multi-Level Validation Scenario")
    public void testComplexValidationScenario() {
        String complexJson = "{\n" +
                "  \"status\": \"success\",\n" +
                "  \"data\": {\n" +
                "    \"user\": {\n" +
                "      \"id\": 1001,\n" +
                "      \"profile\": {\n" +
                "        \"firstName\": \"Jane\",\n" +
                "        \"lastName\": \"Smith\",\n" +
                "        \"contacts\": [\n" +
                "          {\n" +
                "            \"type\": \"email\",\n" +
                "            \"value\": \"jane@example.com\",\n" +
                "            \"verified\": true\n" +
                "          },\n" +
                "          {\n" +
                "            \"type\": \"phone\",\n" +
                "            \"value\": \"+1234567890\",\n" +
                "            \"verified\": false\n" +
                "          }\n" +
                "        ]\n" +
                "      }\n" +
                "    }\n" +
                "  },\n" +
                "  \"timestamp\": \"2024-02-11T10:30:00Z\"\n" +
                "}";


        // Validate multiple nested levels
        ValidationResult result1 = validator.validateValue(complexJson, "data.user.id", 1001);
        assertThat(result1.isValid()).isTrue();
        
        ValidationResult result2 = validator.validateValue(
            complexJson, 
            "data.user.profile.firstName", 
            "Jane"
        );
        assertThat(result2.isValid()).isTrue();
        
        ValidationResult result3 = validator.validateValue(
            complexJson, 
            "data.user.profile.contacts[0].type", 
            "email"
        );
        assertThat(result3.isValid()).isTrue();
        
        ValidationResult result4 = validator.validateArraySize(
            complexJson, 
            "data.user.profile.contacts", 
            2
        );
        assertThat(result4.isValid()).isTrue();
        
        System.out.println("✓ Complex Multi-Level Validation Passed");
    }
    
    @AfterAll
    public static void tearDown() {
        System.out.println("\n=== All JSON Validation Tests Completed ===");
    }
}
