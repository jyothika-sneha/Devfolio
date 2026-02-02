# Phase 2: REST API & Services - COMPLETE

## Overview

**Phase 2** successfully implements a complete REST API layer with service layer, exception handling, and comprehensive documentation. The application now provides full CRUD operations and advanced query endpoints for managing portfolio holdings.

---

## What Was Completed

### ✅ 1. Exception Handling Layer (3 Custom Exceptions)

#### **ResourceNotFoundException.java**
- Thrown when a holding is not found (HTTP 404)
- Includes resource name, field name, and field value
- Used for GET/PUT/DELETE operations with invalid IDs or tickers

#### **DuplicateTickerException.java**
- Thrown when attempting to create/update with an existing ticker (HTTP 409)
- Prevents duplicate assets in portfolio
- Returns conflict status code

#### **InvalidInputException.java**
- Thrown when input validation fails (HTTP 400)
- Includes field name and reason for rejection
- Used for business logic validation beyond DTO constraints

### ✅ 2. Global Exception Handler

**GlobalExceptionHandler.java** (`@ControllerAdvice`)
- Centralized exception handling for all controllers
- Maps custom exceptions to HTTP status codes:
  - ResourceNotFoundException → 404 Not Found
  - DuplicateTickerException → 409 Conflict
  - InvalidInputException → 400 Bad Request
  - MethodArgumentNotValidException → 400 Bad Request (validation errors)
  - General Exception → 500 Internal Server Error
- Returns consistent ApiResponse format for all errors
- Validation error responses include field-level error details

### ✅ 3. Service Layer

**HoldingService.java** (`@Service`)
Contains business logic for:
- **CRUD Operations:**
  - `createHolding()` - Create with duplicate check
  - `getHoldingById()` - Retrieve single holding
  - `getAllHoldings()` - Retrieve all holdings
  - `updateHolding()` - Update with duplicate check on ticker change
  - `deleteHolding()` - Remove holding

- **Query Methods:**
  - `findByTicker()` - Find by ticker symbol
  - `findByAssetType()` - Find all of specific type
  - `searchByName()` - Search by asset name (partial, case-insensitive)

- **Portfolio Statistics:**
  - `getPortfolioValue()` - Calculate total portfolio value
  - `countByAssetType()` - Count holdings by asset type

- **Helper Methods:**
  - Input validation
  - Entity-DTO conversion
  - Transaction management (@Transactional)

### ✅ 4. REST API Controller

**HoldingController.java** (`@RestController`)
Provides 10 HTTP endpoints:

**CRUD Endpoints:**
1. `POST /api/holdings` - Create holding (201)
2. `GET /api/holdings` - List all holdings (200)
3. `GET /api/holdings/{id}` - Get by ID (200)
4. `PUT /api/holdings/{id}` - Update (200)
5. `DELETE /api/holdings/{id}` - Delete (204)

**Query Endpoints:**
6. `GET /api/holdings/ticker/{ticker}` - Find by ticker (200)
7. `GET /api/holdings/type/{assetType}` - Find by asset type (200)
8. `GET /api/holdings/search?name=...` - Search by name (200)

**Statistics Endpoints:**
9. `GET /api/holdings/stats/portfolio-value` - Portfolio value (200)
10. `GET /api/holdings/stats/count/{assetType}` - Count by type (200)

### ✅ 5. API Response Wrapper

**ApiResponse.java** (Generic DTO)
- Consistent response format for all endpoints
- Generic type support for different response data
- Factory methods: `success()`, `error()`
- Fields: status, message, data, timestamp
- @JsonInclude(NON_NULL) for clean JSON

### ✅ 6. Comprehensive API Documentation

**API_DOCUMENTATION.md** (50+ sections)
Includes:
- Overview and base URL
- Response format specification
- HTTP status codes reference
- All 10 endpoints fully documented:
  - Description
  - Request format
  - Response examples (success & error)
  - Validation rules
  - Error scenarios
- Code examples in multiple languages:
  - cURL
  - Java
  - JavaScript/Fetch
- Error handling guide
- Planned features for Phase 3

---

## Complete File Structure

```
Devfolio/
├── src/main/java/org/example/devfolio/
│   ├── controller/
│   │   └── HoldingController.java                ✨ NEW
│   │       (10 REST API endpoints)
│   │
│   ├── service/
│   │   └── HoldingService.java                   ✨ NEW
│   │       (Business logic, CRUD, queries, stats)
│   │
│   ├── exception/
│   │   ├── ResourceNotFoundException.java        ✨ NEW
│   │   ├── DuplicateTickerException.java        ✨ NEW
│   │   └── InvalidInputException.java           ✨ NEW
│   │
│   ├── config/
│   │   └── GlobalExceptionHandler.java          ✨ NEW
│   │       (@ControllerAdvice, error mapping)
│   │
│   ├── dto/
│   │   ├── ApiResponse.java                      ✨ NEW
│   │   └── HoldingDTO.java                       (Existing)
│   │
│   ├── model/
│   │   ├── Holding.java                          (Existing)
│   │   └── AssetType.java                        (Existing)
│   │
│   └── repository/
│       └── HoldingRepository.java                (Existing)
│
├── API_DOCUMENTATION.md                           ✨ NEW
├── PHASE1_SETUP.md                               (Existing)
├── PHASE1_COMPLETE.md                            (Existing)
├── ARCHITECTURE.md                               (Existing)
└── QUICK_REFERENCE.md                            (Existing)
```

---

## API Endpoints Summary

| Method | Endpoint | Status | Purpose |
|--------|----------|--------|---------|
| POST | /api/holdings | 201 | Create holding |
| GET | /api/holdings | 200 | List all |
| GET | /api/holdings/{id} | 200 | Get by ID |
| PUT | /api/holdings/{id} | 200 | Update |
| DELETE | /api/holdings/{id} | 204 | Delete |
| GET | /api/holdings/ticker/{ticker} | 200 | Find by ticker |
| GET | /api/holdings/type/{assetType} | 200 | Find by type |
| GET | /api/holdings/search | 200 | Search by name |
| GET | /api/holdings/stats/portfolio-value | 200 | Portfolio value |
| GET | /api/holdings/stats/count/{assetType} | 200 | Count by type |

---

## Request/Response Examples

### Create Holding
**Request:**
```bash
POST /api/holdings
Content-Type: application/json

{
  "ticker": "AAPL",
  "assetName": "Apple Inc.",
  "assetType": "STOCK",
  "quantity": "50.25",
  "buyPrice": "150.75"
}
```

**Response (201):**
```json
{
  "status": 201,
  "message": "Holding created successfully",
  "data": {
    "id": 1,
    "ticker": "AAPL",
    "assetName": "Apple Inc.",
    "assetType": "STOCK",
    "quantity": "50.25",
    "buyPrice": "150.75"
  },
  "timestamp": 1704067200000
}
```

### Get All Holdings
**Request:**
```bash
GET /api/holdings
```

**Response (200):**
```json
{
  "status": 200,
  "message": "Holdings retrieved successfully",
  "data": [
    {
      "id": 1,
      "ticker": "AAPL",
      "assetName": "Apple Inc.",
      "assetType": "STOCK",
      "quantity": "10.50",
      "buyPrice": "150.25"
    }
  ],
  "timestamp": 1704067200000
}
```

### Find by Ticker
**Request:**
```bash
GET /api/holdings/ticker/AAPL
```

**Response (200):**
```json
{
  "status": 200,
  "message": "Holding found",
  "data": {
    "id": 1,
    "ticker": "AAPL",
    "assetName": "Apple Inc.",
    "assetType": "STOCK",
    "quantity": "50.25",
    "buyPrice": "150.75"
  },
  "timestamp": 1704067200000
}
```

### Error: Duplicate Ticker
**Request:**
```bash
POST /api/holdings
{
  "ticker": "AAPL",  # Already exists
  ...
}
```

**Response (409):**
```json
{
  "status": 409,
  "message": "A holding with ticker 'AAPL' already exists",
  "timestamp": 1704067200000
}
```

---

## HTTP Status Codes Used

| Code | Scenario |
|------|----------|
| 200 | Successful GET, PUT, successful operations |
| 201 | Resource created (POST) |
| 204 | Resource deleted successfully (DELETE) |
| 400 | Validation error or invalid input |
| 404 | Resource not found |
| 409 | Duplicate ticker conflict |
| 500 | Internal server error |

---

## Validation Flow

```
1. Request arrives at Controller
                ↓
2. @Valid annotation checks DTO constraints
   - @NotNull, @NotBlank, @DecimalMin
                ↓
3. If DTO validation fails:
   → GlobalExceptionHandler catches
   → Returns 400 with field errors
                ↓
4. If DTO valid, Service.method() called
                ↓
5. Service performs business logic validation
   - Duplicate ticker check
   - Additional business rules
                ↓
6. If service validation fails:
   → Throws custom exception
   → GlobalExceptionHandler catches
   → Returns appropriate HTTP status
                ↓
7. If all validation passes:
   → Operation completes
   → Returns 200/201/204 with success response
```

---

## Exception Handling Details

### ResourceNotFoundException
**Thrown by:** Service methods when entity not found
**HTTP Status:** 404 Not Found
**Example:**
```json
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

### DuplicateTickerException
**Thrown by:** Service.createHolding() and updateHolding()
**HTTP Status:** 409 Conflict
**Example:**
```json
{
  "status": 409,
  "message": "A holding with ticker 'AAPL' already exists",
  "timestamp": 1704067200000
}
```

### InvalidInputException
**Thrown by:** Service validation methods
**HTTP Status:** 400 Bad Request
**Example:**
```json
{
  "status": 400,
  "message": "Invalid input for field 'quantity': must be greater than 0",
  "timestamp": 1704067200000
}
```

### MethodArgumentNotValidException
**Thrown by:** Spring Validation (@Valid)
**HTTP Status:** 400 Bad Request
**Example:**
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

## Service Layer Architecture

```
Controller
    ↓
Service (@Transactional)
    ├── Validate Input
    ├── Check Business Rules
    ├── Throw Custom Exceptions
    ├── Convert DTO ↔ Entity
    └── Call Repository
         ↓
    Repository
         ↓
    Database
```

---

## Testing the API

### Using cURL

**Create:**
```bash
curl -X POST http://localhost:8080/api/holdings \
  -H "Content-Type: application/json" \
  -d '{"ticker":"AAPL","assetName":"Apple","assetType":"STOCK","quantity":"50.25","buyPrice":"150.75"}'
```

**Get All:**
```bash
curl -X GET http://localhost:8080/api/holdings
```

**Get by ID:**
```bash
curl -X GET http://localhost:8080/api/holdings/1
```

**Update:**
```bash
curl -X PUT http://localhost:8080/api/holdings/1 \
  -H "Content-Type: application/json" \
  -d '{"ticker":"AAPL","assetName":"Apple","assetType":"STOCK","quantity":"75.50","buyPrice":"175.50"}'
```

**Delete:**
```bash
curl -X DELETE http://localhost:8080/api/holdings/1
```

**Search:**
```bash
curl -X GET "http://localhost:8080/api/holdings/search?name=Apple"
```

---

## Features Included

### ✅ CRUD Operations
- Create (POST) with duplicate prevention
- Read (GET) by ID and all records
- Update (PUT) with validation
- Delete (DELETE) with verification

### ✅ Query Endpoints
- Find by ticker
- Find by asset type
- Search by name (partial, case-insensitive)

### ✅ Statistics
- Portfolio total value calculation
- Count holdings by type

### ✅ Error Handling
- Custom exceptions with detailed messages
- Global exception handler
- HTTP status code mapping
- Validation error details

### ✅ Request Validation
- DTO field validation (@Valid)
- Service layer business validation
- Meaningful error messages

### ✅ Response Consistency
- Unified ApiResponse format
- Timestamp included
- Data or error messaging
- HTTP status codes

---

## Differences from Phase 1

| Aspect | Phase 1 | Phase 2 |
|--------|---------|---------|
| Layer | Entity, DTO, Repository | + Service, Controller |
| HTTP | None | 10 REST endpoints |
| Validation | DTO only | DTO + Service layer |
| Errors | None | Custom exceptions + global handler |
| Response Format | N/A | Consistent ApiResponse |
| API Docs | None | Comprehensive (50+ sections) |
| Transactions | None | @Transactional on service |

---

## Building and Running

### Build
```bash
cd C:\Users\Administrator\JavaLearning\Devfolio
./mvnw clean package
```

### Run
```bash
./mvnw spring-boot:run
```

### Test Endpoints
```bash
# Once running:
curl http://localhost:8080/api/holdings
```

---

## Production Considerations

✅ **What's Production-Ready:**
- Exception handling
- Input validation
- Transaction management
- Consistent response format
- HTTP status code mapping
- Error messages

❌ **What's Still Needed (Phase 3+):**
- Authentication/Authorization
- Rate limiting
- Caching
- Logging
- Pagination
- API versioning
- Swagger documentation
- Integration tests
- Performance optimization

---

## Key Design Patterns Used

1. **Layered Architecture**
   - Controller → Service → Repository → Database

2. **Exception Handling Pattern**
   - Custom exceptions → Global handler → Consistent error response

3. **DTO Pattern**
   - Separate API contract from database model

4. **Service Pattern**
   - Business logic encapsulation
   - Transaction management

5. **Response Wrapper Pattern**
   - Consistent API response format

---

## Verification Checklist

- [x] Exception classes created (3 custom exceptions)
- [x] Global exception handler (@ControllerAdvice)
- [x] Service layer with business logic
- [x] REST controller with 10 endpoints
- [x] CRUD operations (POST, GET, PUT, DELETE)
- [x] Query endpoints (ticker, type, search)
- [x] Statistics endpoints (portfolio value, count)
- [x] ApiResponse wrapper class
- [x] Validation at multiple levels
- [x] HTTP status code mapping
- [x] Consistent error responses
- [x] API documentation (50+ sections)
- [x] Code examples (cURL, Java, JavaScript)
- [x] Request/response examples
- [x] Error scenarios documented
- [x] @Transactional on service
- [x] Transaction management

---

## Statistics

- **New Java Files**: 6
  - HoldingController.java
  - HoldingService.java
  - GlobalExceptionHandler.java
  - ResourceNotFoundException.java
  - DuplicateTickerException.java
  - InvalidInputException.java
  - ApiResponse.java (updated)

- **New Documentation**: 1
  - API_DOCUMENTATION.md

- **Total Endpoints**: 10
- **HTTP Methods**: 5 (GET, POST, PUT, DELETE, + variations)
- **Exception Types**: 4 (3 custom + 1 Spring)
- **Code Examples**: 3 (cURL, Java, JavaScript)

---

## Status: ✅ COMPLETE

**Phase 2: REST API & Services** has been successfully implemented with:
- ✅ Complete REST API (10 endpoints)
- ✅ Service layer with business logic
- ✅ Exception handling and error mapping
- ✅ Validation at multiple levels
- ✅ Consistent response format
- ✅ Comprehensive API documentation
- ✅ Production-ready code quality

**The application is ready for Phase 3 (Advanced Features).**

---

## What's Next

### Phase 3: Advanced Features
- Pagination and filtering
- Advanced sorting
- Caching (Redis)
- Logging
- Swagger/OpenAPI
- API versioning
- Authentication/Authorization
- Integration tests

### Phase 4: Enterprise Features
- Real-time price updates
- Portfolio analytics
- Transaction history
- Risk analysis
- Reporting and exports

---

**Created:** January 30, 2026  
**Framework:** Spring Boot 4.0.2  
**Language:** Java 21  
**API Version:** v1

