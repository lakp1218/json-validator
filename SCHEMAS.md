# JSON Schema Examples

This directory contains example JSON schemas for common API response patterns.

## User Schema (user-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "User",
  "type": "object",
  "properties": {
    "id": {
      "type": "integer",
      "minimum": 1,
      "description": "Unique user identifier"
    },
    "username": {
      "type": "string",
      "minLength": 3,
      "maxLength": 50,
      "pattern": "^[a-zA-Z0-9_]+$"
    },
    "email": {
      "type": "string",
      "format": "email"
    },
    "firstName": {
      "type": "string",
      "minLength": 1
    },
    "lastName": {
      "type": "string",
      "minLength": 1
    },
    "age": {
      "type": "integer",
      "minimum": 0,
      "maximum": 150
    },
    "active": {
      "type": "boolean"
    },
    "roles": {
      "type": "array",
      "items": {
        "type": "string",
        "enum": ["admin", "user", "moderator", "guest"]
      },
      "minItems": 1,
      "uniqueItems": true
    },
    "address": {
      "type": "object",
      "properties": {
        "street": {"type": "string"},
        "city": {"type": "string"},
        "state": {"type": "string", "pattern": "^[A-Z]{2}$"},
        "zipCode": {"type": "string", "pattern": "^[0-9]{5}(-[0-9]{4})?$"},
        "country": {"type": "string", "default": "US"}
      },
      "required": ["street", "city", "state", "zipCode"]
    },
    "createdAt": {
      "type": "string",
      "format": "date-time"
    },
    "updatedAt": {
      "type": "string",
      "format": "date-time"
    }
  },
  "required": ["id", "username", "email", "active"]
}
```

## Product Schema (product-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Product",
  "type": "object",
  "properties": {
    "id": {
      "type": "string",
      "pattern": "^PROD-[0-9]+$"
    },
    "name": {
      "type": "string",
      "minLength": 1,
      "maxLength": 200
    },
    "description": {
      "type": "string"
    },
    "price": {
      "type": "number",
      "minimum": 0,
      "multipleOf": 0.01
    },
    "currency": {
      "type": "string",
      "enum": ["USD", "EUR", "GBP", "JPY"]
    },
    "category": {
      "type": "object",
      "properties": {
        "id": {"type": "integer"},
        "name": {"type": "string"}
      },
      "required": ["id", "name"]
    },
    "tags": {
      "type": "array",
      "items": {"type": "string"}
    },
    "inStock": {
      "type": "boolean"
    },
    "quantity": {
      "type": "integer",
      "minimum": 0
    },
    "images": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "url": {"type": "string", "format": "uri"},
          "alt": {"type": "string"},
          "primary": {"type": "boolean"}
        },
        "required": ["url"]
      }
    }
  },
  "required": ["id", "name", "price", "currency", "inStock"]
}
```

## API Response Schema (api-response-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "API Response Envelope",
  "type": "object",
  "properties": {
    "status": {
      "type": "string",
      "enum": ["success", "error", "pending"]
    },
    "data": {
      "type": ["object", "array", "null"]
    },
    "error": {
      "type": ["object", "null"],
      "properties": {
        "code": {"type": "string"},
        "message": {"type": "string"},
        "details": {"type": "object"}
      }
    },
    "metadata": {
      "type": "object",
      "properties": {
        "timestamp": {"type": "string", "format": "date-time"},
        "requestId": {"type": "string"},
        "version": {"type": "string"}
      }
    }
  },
  "required": ["status"],
  "anyOf": [
    {
      "properties": {
        "status": {"const": "success"},
        "data": {"not": {"type": "null"}}
      },
      "required": ["data"]
    },
    {
      "properties": {
        "status": {"const": "error"},
        "error": {"not": {"type": "null"}}
      },
      "required": ["error"]
    }
  ]
}
```

## Pagination Schema (pagination-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Paginated Response",
  "type": "object",
  "properties": {
    "data": {
      "type": "array"
    },
    "pagination": {
      "type": "object",
      "properties": {
        "currentPage": {
          "type": "integer",
          "minimum": 1
        },
        "totalPages": {
          "type": "integer",
          "minimum": 0
        },
        "pageSize": {
          "type": "integer",
          "minimum": 1,
          "maximum": 100
        },
        "totalItems": {
          "type": "integer",
          "minimum": 0
        },
        "hasNext": {
          "type": "boolean"
        },
        "hasPrevious": {
          "type": "boolean"
        }
      },
      "required": ["currentPage", "totalPages", "pageSize", "totalItems"]
    },
    "links": {
      "type": "object",
      "properties": {
        "self": {"type": "string", "format": "uri"},
        "first": {"type": "string", "format": "uri"},
        "last": {"type": "string", "format": "uri"},
        "next": {"type": ["string", "null"], "format": "uri"},
        "previous": {"type": ["string", "null"], "format": "uri"}
      }
    }
  },
  "required": ["data", "pagination"]
}
```

## Order Schema (order-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Order",
  "type": "object",
  "properties": {
    "orderId": {
      "type": "string",
      "pattern": "^ORD-[0-9]{10}$"
    },
    "customerId": {
      "type": "integer"
    },
    "orderDate": {
      "type": "string",
      "format": "date-time"
    },
    "status": {
      "type": "string",
      "enum": ["pending", "processing", "shipped", "delivered", "cancelled"]
    },
    "items": {
      "type": "array",
      "items": {
        "type": "object",
        "properties": {
          "productId": {"type": "string"},
          "productName": {"type": "string"},
          "quantity": {"type": "integer", "minimum": 1},
          "unitPrice": {"type": "number", "minimum": 0},
          "totalPrice": {"type": "number", "minimum": 0}
        },
        "required": ["productId", "quantity", "unitPrice", "totalPrice"]
      },
      "minItems": 1
    },
    "shippingAddress": {
      "type": "object",
      "properties": {
        "name": {"type": "string"},
        "street": {"type": "string"},
        "city": {"type": "string"},
        "state": {"type": "string"},
        "zipCode": {"type": "string"},
        "country": {"type": "string"}
      },
      "required": ["name", "street", "city", "state", "zipCode"]
    },
    "payment": {
      "type": "object",
      "properties": {
        "method": {"type": "string", "enum": ["credit_card", "debit_card", "paypal", "bank_transfer"]},
        "status": {"type": "string", "enum": ["pending", "completed", "failed", "refunded"]},
        "transactionId": {"type": "string"}
      },
      "required": ["method", "status"]
    },
    "subtotal": {
      "type": "number",
      "minimum": 0
    },
    "tax": {
      "type": "number",
      "minimum": 0
    },
    "shipping": {
      "type": "number",
      "minimum": 0
    },
    "total": {
      "type": "number",
      "minimum": 0
    }
  },
  "required": ["orderId", "customerId", "orderDate", "status", "items", "total"]
}
```

## Error Response Schema (error-schema.json)

```json
{
  "$schema": "http://json-schema.org/draft-07/schema#",
  "title": "Error Response",
  "type": "object",
  "properties": {
    "error": {
      "type": "object",
      "properties": {
        "code": {
          "type": "string",
          "pattern": "^[A-Z_]+[0-9]*$"
        },
        "message": {
          "type": "string",
          "minLength": 1
        },
        "details": {
          "type": "object",
          "properties": {
            "field": {"type": "string"},
            "reason": {"type": "string"},
            "value": {}
          }
        },
        "timestamp": {
          "type": "string",
          "format": "date-time"
        },
        "path": {
          "type": "string"
        },
        "requestId": {
          "type": "string"
        }
      },
      "required": ["code", "message"]
    }
  },
  "required": ["error"]
}
```

## Usage in Tests

```java
// Load schema from classpath
String schema = new String(
    getClass().getResourceAsStream("/schemas/user-schema.json")
        .readAllBytes()
);

// Validate response against schema
ValidationResult result = validator.validateSchema(apiResponse, schema);
assertThat(result.isValid()).isTrue();
```

## Schema Validation Benefits

1. **Comprehensive Validation**: Single schema validates structure, types, formats, ranges
2. **Maintainability**: Centralized validation rules
3. **Documentation**: Schema serves as API contract documentation
4. **Reusability**: Same schema can be used across multiple tests
5. **Evolution**: Easy to update as API evolves

## Best Practices

1. Store schemas in `src/test/resources/schemas/` directory
2. Version schemas along with API versions
3. Use descriptive schema file names
4. Add comments and descriptions in schemas
5. Keep schemas DRY using `$ref` for common definitions
6. Validate schemas themselves using online validators
