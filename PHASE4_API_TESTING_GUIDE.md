# PHASE 4 API TESTING GUIDE

**Date:** January 31, 2026  
**Status:** ✅ Complete  
**Total Endpoints:** 30  

---

## 🧪 Testing Strategy

### Test Environment Setup
1. **Local Development**: Spring Boot running on localhost:8080
2. **Database**: MySQL with devfolio_db schema
3. **Tool**: cURL, Postman, or REST client
4. **Format**: JSON request/response

### Prerequisites
- ✅ MySQL server running
- ✅ Application started (`./mvnw spring-boot:run`)
- ✅ Schema initialized
- ✅ Sample data loaded

---

## 📋 Complete API Test Suite

### SECTION 1: Transaction Management (10 Endpoints)

#### Test 1.1: Create Transaction
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1,
    "transactionType": "BUY",
    "quantity": "10.5000",
    "price": "150.2500",
    "transactionDate": "2026-01-31T10:30:00",
    "notes": "Test buy transaction"
  }'

Expected Response: 201 Created
{
  "status": "SUCCESS",
  "message": "Transaction created successfully",
  "data": {
    "id": 1,
    "holdingId": 1,
    "ticker": "AAPL",
    "transactionType": "BUY",
    "quantity": "10.5000",
    "price": "150.2500",
    "transactionValue": "1577.6250"
  }
}
```

#### Test 1.2: Get Transaction by ID
```bash
curl -X GET http://localhost:8080/api/transactions/1 \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns transaction details)
```

#### Test 1.3: List All Transactions (Paginated)
```bash
curl -X GET "http://localhost:8080/api/transactions?page=0&size=10" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns page of transactions)
```

#### Test 1.4: Get Transactions by Holding
```bash
curl -X GET "http://localhost:8080/api/transactions/holding/1?page=0&size=10" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns transactions for holding 1)
```

#### Test 1.5: Get Transaction History (by Date)
```bash
curl -X GET http://localhost:8080/api/transactions/history/1 \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns list ordered by transaction date descending)
```

#### Test 1.6: Get Transactions by Type
```bash
curl -X GET http://localhost:8080/api/transactions/type/BUY \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns all BUY transactions)

Valid Types: BUY, SELL, DIVIDEND, ADJUSTMENT, TRANSFER, INTEREST
```

#### Test 1.7: Get Transactions by Date Range
```bash
curl -X GET "http://localhost:8080/api/transactions/date-range?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns transactions within date range)
```

#### Test 1.8: Get Holding Transactions by Date Range
```bash
curl -X GET "http://localhost:8080/api/transactions/holding/1/date-range?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns transactions for holding 1 within date range)
```

#### Test 1.9: Update Transaction
```bash
curl -X PUT http://localhost:8080/api/transactions/1 \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1,
    "transactionType": "SELL",
    "quantity": "5.0000",
    "price": "160.0000",
    "transactionDate": "2026-01-31T14:00:00",
    "notes": "Updated transaction"
  }'

Expected Response: 200 OK
(Returns updated transaction)
```

#### Test 1.10: Delete Transaction
```bash
curl -X DELETE http://localhost:8080/api/transactions/1 \
  -H "Content-Type: application/json"

Expected Response: 204 No Content
(Transaction deleted successfully)
```

---

### SECTION 2: Real-Time Price Updates (7 Endpoints)

#### Test 2.1: Update Price
```bash
curl -X PUT "http://localhost:8080/api/prices/holdings/1?price=155.5000" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
{
  "status": "SUCCESS",
  "message": "Price updated successfully",
  "data": {
    "id": 1,
    "holdingId": 1,
    "ticker": "AAPL",
    "currentPrice": "155.5000",
    "priceChange": "5.2500",
    "priceChangePercent": "3.4918"
  }
}
```

#### Test 2.2: Get Current Price
```bash
curl -X GET http://localhost:8080/api/prices/holdings/1/current \
  -H "Content-Type: application/json"

Expected Response: 200 OK
{
  "status": "SUCCESS",
  "message": "Current price retrieved successfully",
  "data": "155.5000"
}
```

#### Test 2.3: Get Latest Price Record
```bash
curl -X GET http://localhost:8080/api/prices/holdings/1/latest \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns latest PriceHistory record)
```

#### Test 2.4: Get Full Price History
```bash
curl -X GET http://localhost:8080/api/prices/holdings/1/history \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns list of all price history records ordered by date descending)
```

#### Test 2.5: Get Limited Price History
```bash
curl -X GET "http://localhost:8080/api/prices/holdings/1/history-limited?limit=30" \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns last 30 price records)
```

#### Test 2.6: Simulate Price Update (Demo)
```bash
curl -X POST http://localhost:8080/api/prices/holdings/1/simulate \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Generates random price change between -2% and +2%)
```

#### Test 2.7: Simulate All Price Updates
```bash
curl -X POST http://localhost:8080/api/prices/simulate-all \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Simulates price updates for all holdings)
```

---

### SECTION 3: Performance Analytics (4 Endpoints)

#### Test 3.1: Calculate Holding Performance
```bash
curl -X POST http://localhost:8080/api/performance/holdings/1 \
  -H "Content-Type: application/json"

Expected Response: 201 Created
{
  "status": "SUCCESS",
  "message": "Performance metrics calculated successfully",
  "data": {
    "id": 1,
    "holdingId": 1,
    "ticker": "AAPL",
    "totalReturn": "52.5000",
    "totalReturnPercent": "3.3333",
    "unrealizedGain": "52.5000",
    "annualReturnPercent": "3.3333",
    "ytdReturnPercent": "3.3333",
    "calculatedAt": "2026-01-31T10:30:00"
  }
}
```

#### Test 3.2: Get Holding Performance Metrics
```bash
curl -X GET http://localhost:8080/api/performance/holdings/1 \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns latest performance metrics for holding)
```

#### Test 3.3: Calculate Portfolio Analytics
```bash
curl -X POST http://localhost:8080/api/performance/portfolio \
  -H "Content-Type: application/json"

Expected Response: 201 Created
{
  "status": "SUCCESS",
  "message": "Portfolio analytics calculated successfully",
  "data": {
    "totalPortfolioValue": "500000.0000",
    "totalInvested": "480000.0000",
    "totalGain": "20000.0000",
    "totalGainPercent": "4.1667",
    "assetAllocation": {
      "STOCK": "70.00",
      "BOND": "20.00",
      "CASH": "10.00"
    },
    "totalHoldings": 5,
    "calculatedAt": "2026-01-31T10:30:00"
  }
}
```

#### Test 3.4: Get Portfolio Analytics
```bash
curl -X GET http://localhost:8080/api/performance/portfolio \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns comprehensive portfolio analytics)
```

---

### SECTION 4: Risk Analysis (4 Endpoints)

#### Test 4.1: Calculate Holding Risk Metrics
```bash
curl -X POST http://localhost:8080/api/risk/holdings/1 \
  -H "Content-Type: application/json"

Expected Response: 201 Created
{
  "status": "SUCCESS",
  "message": "Risk metrics calculated successfully",
  "data": {
    "id": 1,
    "holdingId": 1,
    "ticker": "AAPL",
    "volatility": "0.015234",
    "annualVolatility": "0.241234",
    "valueAtRisk95": "254.7650",
    "valueAtRisk99": "357.9800",
    "sharpeRatio": "0.1523",
    "beta": "1.0000",
    "riskLevel": "MEDIUM",
    "calculatedAt": "2026-01-31T10:30:00"
  }
}
```

#### Test 4.2: Get Holding Risk Metrics
```bash
curl -X GET http://localhost:8080/api/risk/holdings/1 \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns latest risk metrics)
```

#### Test 4.3: Calculate Portfolio Risk Metrics
```bash
curl -X POST http://localhost:8080/api/risk/portfolio \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Calculates aggregated portfolio risk)
```

#### Test 4.4: Get Portfolio Risk Metrics
```bash
curl -X GET http://localhost:8080/api/risk/portfolio \
  -H "Content-Type: application/json"

Expected Response: 200 OK
(Returns portfolio-level risk metrics)
```

---

### SECTION 5: Reports & Exports (4 Endpoints)

#### Test 5.1: Generate Portfolio Report
```bash
curl -X POST "http://localhost:8080/api/reports/portfolio?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 201 Created
{
  "status": "SUCCESS",
  "message": "Portfolio report generated successfully",
  "data": {
    "reportType": "PORTFOLIO_SUMMARY",
    "generatedAt": "2026-01-31T10:30:00",
    "periodStartDate": "2026-01-01",
    "periodEndDate": "2026-01-31",
    "portfolioAnalytics": {...},
    "riskMetrics": {...},
    "totalHoldings": 5
  }
}
```

#### Test 5.2: Generate Performance Report
```bash
curl -X POST "http://localhost:8080/api/reports/performance?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Returns performance analysis report)
```

#### Test 5.3: Generate Risk Report
```bash
curl -X POST "http://localhost:8080/api/reports/risk?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Returns risk analysis report)
```

#### Test 5.4: Generate Transaction Report
```bash
curl -X POST "http://localhost:8080/api/reports/transactions?startDate=2026-01-01&endDate=2026-01-31" \
  -H "Content-Type: application/json"

Expected Response: 201 Created
(Returns transaction history report)
```

---

## ⚠️ Error Scenarios to Test

### Test E1: Invalid Input
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1,
    "transactionType": "INVALID_TYPE",
    "quantity": "-5",
    "price": "0"
  }'

Expected Response: 400 Bad Request
{
  "status": "ERROR",
  "message": "Invalid transaction type: INVALID_TYPE"
}
```

### Test E2: Resource Not Found
```bash
curl -X GET http://localhost:8080/api/transactions/9999 \
  -H "Content-Type: application/json"

Expected Response: 404 Not Found
{
  "status": "ERROR",
  "message": "Transaction not found with id : 9999"
}
```

### Test E3: Validation Error - Missing Field
```bash
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1
  }'

Expected Response: 400 Bad Request
(Missing required fields)
```

---

## 🧬 Data Flow Testing

### Complete Flow 1: Track a Stock Purchase
```bash
# Step 1: Create BUY transaction
POST /api/transactions
  - holdingId: 1 (AAPL)
  - transactionType: BUY
  - quantity: 100
  - price: 150.00

# Step 2: Update price to reflect market change
PUT /api/prices/holdings/1?price=155.00

# Step 3: Calculate performance
POST /api/performance/holdings/1

# Step 4: Check risk metrics
POST /api/risk/holdings/1

# Step 5: View performance
GET /api/performance/holdings/1

# Step 6: Generate report
POST /api/reports/performance?startDate=2026-01-01&endDate=2026-01-31
```

### Complete Flow 2: Portfolio Analysis
```bash
# Step 1: Simulate price updates for all holdings
POST /api/prices/simulate-all

# Step 2: Calculate portfolio performance
POST /api/performance/portfolio

# Step 3: Calculate portfolio risk
POST /api/risk/portfolio

# Step 4: View portfolio analytics
GET /api/performance/portfolio

# Step 5: View portfolio risk
GET /api/risk/portfolio

# Step 6: Generate comprehensive report
POST /api/reports/portfolio?startDate=2026-01-01&endDate=2026-01-31
```

---

## ✅ Test Execution Checklist

### Functional Tests
- [ ] All 30 endpoints callable
- [ ] Responses have correct HTTP status codes
- [ ] Response format matches specification
- [ ] Pagination works correctly
- [ ] Date filtering works
- [ ] Calculations are accurate

### Data Integrity Tests
- [ ] Transactions saved correctly
- [ ] Prices tracked historically
- [ ] Metrics calculated properly
- [ ] No data loss on updates
- [ ] Deletes work correctly

### Error Handling Tests
- [ ] Invalid input rejected
- [ ] Missing fields caught
- [ ] Invalid IDs return 404
- [ ] Proper error messages
- [ ] Correct HTTP status codes

### Business Logic Tests
- [ ] Duplicates handled
- [ ] Calculations accurate
- [ ] Validations enforced
- [ ] Relationships maintained
- [ ] Cascade deletes work

---

## 📊 Test Results Summary

After running all tests, verify:
- ✅ 30/30 endpoints functional
- ✅ 100% success rate on valid requests
- ✅ 100% error handling on invalid requests
- ✅ All calculations accurate
- ✅ Database integrity maintained

---

**Version:** 4.0  
**Date:** January 31, 2026  
**Status:** ✅ Testing Guide Complete
