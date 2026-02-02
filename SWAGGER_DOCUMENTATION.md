# Swagger/OpenAPI Documentation

## Accessing the Swagger UI

Once the application is running, you can access the interactive Swagger UI at:

```
http://localhost:8080/swagger-ui.html
```

### Alternative URLs

- **OpenAPI JSON Schema**: `http://localhost:8080/api-docs`
- **OpenAPI YAML Schema**: `http://localhost:8080/api-docs.yaml`

---

## What is Swagger/OpenAPI?

**Swagger/OpenAPI** is an open standard for describing REST APIs. It provides:

✅ **Interactive API Documentation**
- View all endpoints in a web interface
- See request/response schemas
- View parameter descriptions and types

✅ **Try-It-Out Functionality**
- Test endpoints directly from the browser
- No need for cURL or Postman
- See real responses from the server

✅ **Machine-Readable Specifications**
- JSON/YAML format for API schema
- Used by code generators
- Enables API discovery

✅ **Developer-Friendly**
- Automatic documentation from code annotations
- Always up-to-date with your API
- Clear error descriptions

---

## Swagger UI Features

### 1. **Endpoint List**
All 10 endpoints are organized by tag "Holdings":
- CRUD operations (POST, GET, PUT, DELETE)
- Query operations (ticker, type, search)
- Statistics operations (portfolio value, count)

### 2. **Operation Details**
Each endpoint shows:
- **Summary**: Brief description of what the endpoint does
- **Description**: Detailed explanation
- **Parameters**: All input parameters with types and descriptions
- **Request Body**: Schema of what to send
- **Responses**: All possible response codes with descriptions
- **Response Schema**: Structure of the returned data

### 3. **Try-It-Out Button**
For each endpoint:
1. Click "Try It Out"
2. Fill in any required parameters
3. Click "Execute"
4. See the actual response from the server

### 4. **Request/Response Examples**
The UI shows:
- cURL command for the request
- Request URL being called
- Response headers
- Response body (formatted JSON)
- Response code

---

## Using Swagger to Test Endpoints

### Example 1: Create a Holding

1. Click on `POST /api/holdings`
2. Click "Try It Out"
3. In the "Request body" field, enter:
```json
{
  "ticker": "TSLA",
  "assetName": "Tesla Inc.",
  "assetType": "STOCK",
  "quantity": "25.50",
  "buyPrice": "250.75"
}
```
4. Click "Execute"
5. See the response (should be 201 Created)

### Example 2: Get All Holdings

1. Click on `GET /api/holdings`
2. Click "Try It Out"
3. Click "Execute"
4. See the list of all holdings (200 OK)

### Example 3: Find by Ticker

1. Click on `GET /api/holdings/ticker/{ticker}`
2. Click "Try It Out"
3. In the "ticker" parameter field, enter: `AAPL`
4. Click "Execute"
5. See the matching holding (200 OK) or 404 if not found

### Example 4: Delete a Holding

1. Click on `DELETE /api/holdings/{id}`
2. Click "Try It Out"
3. In the "id" parameter field, enter: `1`
4. Click "Execute"
5. See success response (204 No Content)

---

## API Response Schemas in Swagger

### Success Response Format
```json
{
  "status": 200,
  "message": "Operation successful",
  "data": {},
  "timestamp": 1704067200000
}
```

### Error Response Format
```json
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

### Validation Error Response Format
```json
{
  "status": 400,
  "message": "Validation failed",
  "data": {
    "quantity": "Quantity must be greater than 0",
    "buyPrice": "Buy price must be greater than 0"
  },
  "timestamp": 1704067200000
}
```

---

## Swagger Annotations Used

### Class-Level Annotations
```java
@Tag(name = "Holdings", description = "API endpoints for managing portfolio holdings")
```
- Organizes endpoints into logical groups

### Method-Level Annotations
```java
@Operation(
    summary = "Create a new holding",
    description = "Create a new portfolio holding with the provided details..."
)
@ApiResponses(value = {
    @ApiResponse(responseCode = "201", description = "Holding created successfully"),
    @ApiResponse(responseCode = "400", description = "Invalid input or validation error"),
    @ApiResponse(responseCode = "409", description = "Ticker already exists")
})
```
- Describe what each endpoint does
- Document all possible response codes

### Parameter Annotations
```java
@Parameter(description = "Holding ID") 
@PathVariable Long id
```
- Describe all input parameters
- Specify parameter types and constraints

---

## Server Configuration in Swagger

The API documentation includes two server configurations:

### Development Server
```
http://localhost:8080
```
Used when testing locally

### Production Server
```
https://api.devfolio.example.com
```
Used in production environments

You can switch between servers in Swagger UI using the "Servers" dropdown.

---

## OpenAPI Specification

The OpenAPI definition is automatically generated from your code and includes:

### API Information
- **Title**: Devfolio API
- **Version**: 2.0.0
- **Description**: Financial Portfolio Manager - REST API for managing investment holdings
- **Contact**: support@devfolio.example.com
- **License**: MIT License

### Endpoint Details
- **Operation ID**: Unique identifier for each endpoint
- **Tags**: Grouping for endpoints
- **Parameters**: All inputs with types and descriptions
- **Request Body**: Schema of request payload
- **Responses**: All possible response codes with descriptions

### Data Models
- **HoldingDTO Schema**: Fields and types
- **ApiResponse Schema**: Response wrapper structure
- **AssetType Enum**: Valid values (STOCK, BOND, CASH)

---

## Exporting the API Specification

### Export as JSON
```
http://localhost:8080/api-docs
```
Use this to:
- Download the OpenAPI JSON specification
- Import into tools like Postman
- Generate client libraries
- Create external documentation

### Export as YAML
```
http://localhost:8080/api-docs.yaml
```
YAML format is more human-readable

---

## Using Swagger with Other Tools

### Postman Integration
1. Open Postman
2. Click "Import"
3. Paste: `http://localhost:8080/api-docs`
4. Import the collection
5. All endpoints are now available in Postman

### Code Generation
Use the OpenAPI spec to generate client libraries:
```bash
# Using OpenAPI Generator
openapi-generator-cli generate \
  -i http://localhost:8080/api-docs \
  -g java \
  -o ./generated-client
```

### External Documentation
Generate HTML documentation:
```bash
# Using Swagger UI standalone
docker run -p 8080:8080 \
  -e SWAGGER_JSON=/path/to/api-docs.json \
  swaggerapi/swagger-ui
```

---

## Troubleshooting Swagger UI

### Problem: Swagger UI not loading

**Solution**: Check that:
1. Application is running: `./mvnw spring-boot:run`
2. Port 8080 is accessible
3. Dependency is added: `springdoc-openapi-starter-webmvc-ui`
4. Correct URL: `http://localhost:8080/swagger-ui.html`

### Problem: Endpoints not appearing in Swagger

**Solution**: Ensure:
1. Controller has `@RestController` annotation
2. Methods have `@GetMapping`, `@PostMapping`, etc.
3. Controller is in the component scan path
4. Application is restarted after adding annotations

### Problem: Parameters not showing in Swagger

**Solution**: Add `@Parameter` annotation:
```java
@Parameter(description = "Holding ID") 
@PathVariable Long id
```

---

## Configuration Properties

These properties in `application.properties` control Swagger behavior:

```properties
# API documentation path
springdoc.api-docs.path=/api-docs

# Swagger UI path
springdoc.swagger-ui.path=/swagger-ui.html

# Enable/disable Swagger UI
springdoc.swagger-ui.enabled=true

# Sort operations by HTTP method
springdoc.swagger-ui.operations-sorter=method

# Sort tags alphabetically
springdoc.swagger-ui.tags-sorter=alpha

# Show common extensions
springdoc.swagger-ui.show-common-extensions=true
```

---

## Benefits of Using Swagger/OpenAPI

✅ **For Developers**
- Interactive testing without Postman/cURL
- Up-to-date documentation
- Clear parameter requirements
- Response formats visible
- Error codes documented

✅ **For Frontend Teams**
- Understand API contracts
- Know response structures
- Test endpoints independently
- Design UIs based on API

✅ **For API Consumers**
- Self-documenting API
- Clear error messages
- Easy to discover endpoints
- Standardized format

✅ **For Deployment Teams**
- API contracts can be versioned
- Monitor API changes
- Generate performance baselines
- Document integration points

---

## Next Steps

### Phase 3 Enhancements (Coming Soon)
1. **Authentication Documentation**
   - Add JWT token endpoints
   - Document authentication headers
   
2. **Pagination Documentation**
   - Document pagination parameters
   - Show page/size query parameters

3. **Advanced Filtering**
   - Document filter parameters
   - Show complex query examples

4. **Rate Limiting Headers**
   - Document rate limit headers
   - Show quota information

---

## Additional Resources

### Documentation Files
- See `API_DOCUMENTATION.md` for manual API reference
- See `README.md` for project overview
- See `QUICK_REFERENCE.md` for quick start

### Official Resources
- [Springdoc OpenAPI](https://springdoc.org/)
- [OpenAPI Specification](https://spec.openapis.org/)
- [Swagger UI](https://swagger.io/tools/swagger-ui/)

---

## Summary

**Swagger/OpenAPI** provides:
1. Interactive API documentation at `/swagger-ui.html`
2. Machine-readable specifications at `/api-docs`
3. Try-it-out functionality for all endpoints
4. Complete parameter and response documentation
5. Error code and validation error descriptions

**Start exploring**: Open your browser to `http://localhost:8080/swagger-ui.html` once the application is running!

---

**Version**: 2.0.0  
**Status**: Production Ready ✅  
**Last Updated**: January 30, 2026
