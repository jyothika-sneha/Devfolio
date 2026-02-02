# Devfolio API Documentation - Phase 2

## Base URL
```
http://localhost:8080/api/holdings
```

## Overview
This document describes all REST API endpoints for the Devfolio financial portfolio manager. The API provides full CRUD operations for managing investment holdings and includes portfolio statistics endpoints.

---

## Response Format

All API responses follow a consistent format:

```json
{
  "status": 200,
  "message": "Operation successful",
  "data": {},
  "timestamp": 1704067200000
}
```

### Response Fields
- **status**: HTTP status code (200, 201, 204, 400, 404, 409, 500)
- **message**: Human-readable message describing the operation
- **data**: Response payload (may be null for error or delete responses)
- **timestamp**: Unix timestamp in milliseconds when response was generated

---

## HTTP Status Codes

| Code | Meaning | Usage |
|------|---------|-------|
| 200 | OK | Successful GET, PUT operations |
| 201 | Created | Successful POST (resource created) |
| 204 | No Content | Successful DELETE |
| 400 | Bad Request | Validation error or invalid input |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate ticker error |
| 500 | Internal Error | Server error |

---

## Endpoints

### 1. Create Holding (POST)

**Endpoint:**
```
POST /api/holdings
```

**Description:** Create a new portfolio holding.

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "ticker": "AAPL",
  "assetName": "Apple Inc.",
  "assetType": "STOCK",
  "quantity": "50.25",
  "buyPrice": "150.75"
}
```

**Response (201 Created):**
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

**Error Response (409 Conflict - Duplicate Ticker):**
```json
{
  "status": 409,
  "message": "A holding with ticker 'AAPL' already exists",
  "timestamp": 1704067200000
}
```

**Error Response (400 Bad Request - Invalid Input):**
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

**Field Validation Rules:**
- `ticker`: Required, must be unique, max 10 characters
- `assetName`: Required, max 255 characters
- `assetType`: Required, must be STOCK, BOND, or CASH
- `quantity`: Required, must be > 0, decimal with up to 4 places
- `buyPrice`: Required, must be > 0, decimal with up to 4 places

---

### 2. Get All Holdings (GET)

**Endpoint:**
```
GET /api/holdings
```

**Description:** Retrieve all portfolio holdings.

**Request Parameters:** None

**Response (200 OK):**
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
    },
    {
      "id": 2,
      "ticker": "GOOGL",
      "assetName": "Alphabet Inc.",
      "assetType": "STOCK",
      "quantity": "5.25",
      "buyPrice": "2800.75"
    }
  ],
  "timestamp": 1704067200000
}
```

---

### 3. Get Holding by ID (GET)

**Endpoint:**
```
GET /api/holdings/{id}
```

**Description:** Retrieve a specific holding by ID.

**Path Parameters:**
- `id` (Long): The holding ID

**Example:**
```
GET /api/holdings/1
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Holding retrieved successfully",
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

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

---

### 4. Update Holding (PUT)

**Endpoint:**
```
PUT /api/holdings/{id}
```

**Description:** Update an existing holding.

**Path Parameters:**
- `id` (Long): The holding ID

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "ticker": "AAPL",
  "assetName": "Apple Inc.",
  "assetType": "STOCK",
  "quantity": "75.50",
  "buyPrice": "175.50"
}
```

**Example:**
```
PUT /api/holdings/1
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Holding updated successfully",
  "data": {
    "id": 1,
    "ticker": "AAPL",
    "assetName": "Apple Inc.",
    "assetType": "STOCK",
    "quantity": "75.50",
    "buyPrice": "175.50"
  },
  "timestamp": 1704067200000
}
```

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

---

### 5. Delete Holding (DELETE)

**Endpoint:**
```
DELETE /api/holdings/{id}
```

**Description:** Delete a holding.

**Path Parameters:**
- `id` (Long): The holding ID

**Example:**
```
DELETE /api/holdings/1
```

**Response (204 No Content):**
```json
{
  "status": 204,
  "message": "Holding deleted successfully",
  "timestamp": 1704067200000
}
```

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

---

### 6. Find by Ticker (GET)

**Endpoint:**
```
GET /api/holdings/ticker/{ticker}
```

**Description:** Find a holding by ticker symbol.

**Path Parameters:**
- `ticker` (String): The ticker symbol (e.g., "AAPL")

**Example:**
```
GET /api/holdings/ticker/AAPL
```

**Response (200 OK):**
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

**Error Response (404 Not Found):**
```json
{
  "status": 404,
  "message": "Holding not found with ticker: 'UNKNOWN'",
  "timestamp": 1704067200000
}
```

---

### 7. Find by Asset Type (GET)

**Endpoint:**
```
GET /api/holdings/type/{assetType}
```

**Description:** Find all holdings of a specific asset type.

**Path Parameters:**
- `assetType` (Enum): STOCK, BOND, or CASH

**Example:**
```
GET /api/holdings/type/STOCK
GET /api/holdings/type/BOND
GET /api/holdings/type/CASH
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Holdings retrieved by type",
  "data": [
    {
      "id": 1,
      "ticker": "AAPL",
      "assetName": "Apple Inc.",
      "assetType": "STOCK",
      "quantity": "10.50",
      "buyPrice": "150.25"
    },
    {
      "id": 2,
      "ticker": "GOOGL",
      "assetName": "Alphabet Inc.",
      "assetType": "STOCK",
      "quantity": "5.25",
      "buyPrice": "2800.75"
    }
  ],
  "timestamp": 1704067200000
}
```

**Empty Result (200 OK):**
```json
{
  "status": 200,
  "message": "Holdings retrieved by type",
  "data": [],
  "timestamp": 1704067200000
}
```

---

### 8. Search by Name (GET)

**Endpoint:**
```
GET /api/holdings/search?name={assetName}
```

**Description:** Search holdings by asset name (case-insensitive, partial match).

**Query Parameters:**
- `name` (String): The asset name to search for

**Examples:**
```
GET /api/holdings/search?name=Apple
GET /api/holdings/search?name=apple
GET /api/holdings/search?name=Alphabet
GET /api/holdings/search?name=bond
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Search completed",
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

---

### 9. Portfolio Value (GET)

**Endpoint:**
```
GET /api/holdings/stats/portfolio-value
```

**Description:** Calculate and retrieve total portfolio value (sum of all quantity × buyPrice).

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Portfolio value calculated",
  "data": "1575625.50",
  "timestamp": 1704067200000
}
```

---

### 10. Count by Asset Type (GET)

**Endpoint:**
```
GET /api/holdings/stats/count/{assetType}
```

**Description:** Get count of holdings by asset type.

**Path Parameters:**
- `assetType` (Enum): STOCK, BOND, or CASH

**Examples:**
```
GET /api/holdings/stats/count/STOCK
GET /api/holdings/stats/count/BOND
GET /api/holdings/stats/count/CASH
```

**Response (200 OK):**
```json
{
  "status": 200,
  "message": "Count retrieved",
  "data": 3,
  "timestamp": 1704067200000
}
```

---

## Error Handling

### Common Error Scenarios

#### 1. Validation Error (400 Bad Request)
```
POST /api/holdings
Body: {"ticker": "AAPL", "quantity": "-10"}

Response:
{
  "status": 400,
  "message": "Validation failed",
  "data": {
    "quantity": "Quantity must be greater than 0",
    "buyPrice": "Buy price is required"
  },
  "timestamp": 1704067200000
}
```

#### 2. Duplicate Ticker (409 Conflict)
```
POST /api/holdings
Body: {"ticker": "AAPL", ...}

Response (if AAPL already exists):
{
  "status": 409,
  "message": "A holding with ticker 'AAPL' already exists",
  "timestamp": 1704067200000
}
```

#### 3. Resource Not Found (404)
```
GET /api/holdings/999

Response:
{
  "status": 404,
  "message": "Holding not found with id: '999'",
  "timestamp": 1704067200000
}
```

---

## Code Examples

### cURL

#### Create a holding
```bash
curl -X POST http://localhost:8080/api/holdings \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "AAPL",
    "assetName": "Apple Inc.",
    "assetType": "STOCK",
    "quantity": "50.25",
    "buyPrice": "150.75"
  }'
```

#### Get all holdings
```bash
curl -X GET http://localhost:8080/api/holdings
```

#### Get by ID
```bash
curl -X GET http://localhost:8080/api/holdings/1
```

#### Update holding
```bash
curl -X PUT http://localhost:8080/api/holdings/1 \
  -H "Content-Type: application/json" \
  -d '{
    "ticker": "AAPL",
    "assetName": "Apple Inc.",
    "assetType": "STOCK",
    "quantity": "75.50",
    "buyPrice": "175.50"
  }'
```

#### Delete holding
```bash
curl -X DELETE http://localhost:8080/api/holdings/1
```

#### Search by name
```bash
curl -X GET "http://localhost:8080/api/holdings/search?name=Apple"
```

### Java

```java
// Using RestTemplate or WebClient (add dependency)
@Autowired
private RestTemplate restTemplate;

// Create holding
HoldingDTO dto = new HoldingDTO(...);
ResponseEntity<ApiResponse> response = restTemplate.postForEntity(
    "http://localhost:8080/api/holdings",
    dto,
    ApiResponse.class
);

// Get all
ResponseEntity<ApiResponse> response = restTemplate.getForEntity(
    "http://localhost:8080/api/holdings",
    ApiResponse.class
);

// Get by ID
ResponseEntity<ApiResponse> response = restTemplate.getForEntity(
    "http://localhost:8080/api/holdings/1",
    ApiResponse.class
);
```

### JavaScript/Fetch

```javascript
// Create holding
const response = await fetch('http://localhost:8080/api/holdings', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    ticker: 'AAPL',
    assetName: 'Apple Inc.',
    assetType: 'STOCK',
    quantity: '50.25',
    buyPrice: '150.75'
  })
});

// Get all
const response = await fetch('http://localhost:8080/api/holdings');

// Update
const response = await fetch('http://localhost:8080/api/holdings/1', {
  method: 'PUT',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({...})
});

// Delete
const response = await fetch('http://localhost:8080/api/holdings/1', {
  method: 'DELETE'
});
```

---

## Pagination & Filtering

**Note:** Pagination will be added in Phase 3. Current implementation returns all results.

### Planned Features (Phase 3)
- Pagination: `?page=0&size=10`
- Sorting: `?sort=ticker,asc`
- Advanced filtering: `?assetType=STOCK&minPrice=100`

---

## Authentication & Authorization

**Note:** Authentication will be added in Phase 3. Current implementation is open.

### Planned Features (Phase 3)
- JWT authentication
- Role-based access control
- API key support

---

## Rate Limiting

**Note:** Rate limiting will be added in Phase 3.

### Planned Features (Phase 3)
- 100 requests per minute per IP
- Configurable limits

---

## Versioning

**Current Version:** v1 (implicit)

**Planned Versioning (Phase 3):**
- `GET /api/v1/holdings`
- `GET /api/v2/holdings`

---

## Changelog

### Phase 2 (Current)
- ✅ CRUD endpoints (POST, GET, PUT, DELETE)
- ✅ Query endpoints (ticker, type, search)
- ✅ Portfolio statistics
- ✅ Exception handling (404, 409, 400)
- ✅ Request validation
- ✅ Consistent response format

### Phase 3 (Planned)
- [ ] Pagination
- [ ] Advanced filtering
- [ ] Sorting
- [ ] Authentication/Authorization
- [ ] Rate limiting
- [ ] API versioning
- [ ] Swagger/OpenAPI documentation

---

## Support

For issues or questions:
1. Check the error response message
2. Verify request format and data types
3. Review example requests above
4. Check application logs

---

**Last Updated:** January 30, 2026  
**API Version:** Phase 2 (v1)  
**Status:** Production Ready ✅
