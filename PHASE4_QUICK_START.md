# PHASE 4 QUICK START GUIDE

**Date:** January 31, 2026  
**Version:** 4.0  
**Status:** ✅ Implementation Complete

---

## 📦 What's New in Phase 4

Phase 4 adds **30 new REST endpoints** across **5 new controllers** with **6 new services** that deliver enterprise-grade financial portfolio features.

---

## 🚀 Quick Setup

### 1. Initialize Database
```bash
# Create tables and sample data
mysql -u root -p < src/main/resources/schema.sql
```

### 2. Update Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=validate
```

### 3. Build Project
```bash
./mvnw clean install
```

### 4. Run Application
```bash
./mvnw spring-boot:run
# Or: java -jar target/Devfolio-0.0.1-SNAPSHOT.jar
```

### 5. Access API
```
http://localhost:8080/api/
http://localhost:8080/swagger-ui.html (API Documentation)
```

---

## 📚 API Endpoint Reference

### Transaction Management
```bash
# Create transaction
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1,
    "transactionType": "BUY",
    "quantity": "10",
    "price": "150.00",
    "transactionDate": "2026-01-31T10:00:00"
  }'

# Get transaction history
curl http://localhost:8080/api/transactions/history/1

# Get transactions by date range
curl "http://localhost:8080/api/transactions/date-range?startDate=2026-01-01&endDate=2026-01-31"

# List all transactions (paginated)
curl "http://localhost:8080/api/transactions?page=0&size=20"
```

### Real-Time Price Updates
```bash
# Update price
curl -X PUT "http://localhost:8080/api/prices/holdings/1?price=155.50"

# Get current price
curl http://localhost:8080/api/prices/holdings/1/current

# Get price history
curl http://localhost:8080/api/prices/holdings/1/history

# Simulate price update (demo)
curl -X POST http://localhost:8080/api/prices/holdings/1/simulate

# Simulate all price updates
curl -X POST http://localhost:8080/api/prices/simulate-all
```

### Performance Analytics
```bash
# Calculate performance metrics for holding
curl -X POST http://localhost:8080/api/performance/holdings/1

# Get performance metrics
curl http://localhost:8080/api/performance/holdings/1

# Calculate portfolio analytics
curl -X POST http://localhost:8080/api/performance/portfolio

# Get portfolio analytics
curl http://localhost:8080/api/performance/portfolio
```

### Risk Analysis
```bash
# Calculate risk metrics for holding
curl -X POST http://localhost:8080/api/risk/holdings/1

# Get risk metrics
curl http://localhost:8080/api/risk/holdings/1

# Calculate portfolio risk metrics
curl -X POST http://localhost:8080/api/risk/portfolio

# Get portfolio risk metrics
curl http://localhost:8080/api/risk/portfolio
```

### Reports
```bash
# Generate portfolio report
curl -X POST "http://localhost:8080/api/reports/portfolio?startDate=2026-01-01&endDate=2026-01-31"

# Generate performance report
curl -X POST "http://localhost:8080/api/reports/performance?startDate=2026-01-01&endDate=2026-01-31"

# Generate risk report
curl -X POST "http://localhost:8080/api/reports/risk?startDate=2026-01-01&endDate=2026-01-31"

# Generate transaction report
curl -X POST "http://localhost:8080/api/reports/transactions?startDate=2026-01-01&endDate=2026-01-31"
```

---

## 🗄️ Database Tables

### New Tables (8)
1. **transactions** - Complete audit trail of all trades
2. **price_history** - Real-time price tracking
3. **performance_metrics** - Holding performance data
4. **portfolio_performance** - Portfolio-level metrics
5. **risk_metrics** - Volatility, VaR, Sharpe ratio
6. **reports** - Generated report tracking
7. **asset_allocation** - Asset type distribution
8. (holdings table expanded with relationships)

### Sample Query
```sql
-- Get transaction history for holding
SELECT * FROM transactions 
WHERE holding_id = 1 
ORDER BY transaction_date DESC 
LIMIT 10;

-- Get latest price for holding
SELECT * FROM price_history 
WHERE holding_id = 1 
ORDER BY price_date DESC 
LIMIT 1;

-- Get portfolio performance
SELECT * FROM portfolio_performance 
ORDER BY calculated_at DESC 
LIMIT 1;
```

---

## 💡 Common Use Cases

### Use Case 1: Track Buy/Sell Activity
```bash
# Create a BUY transaction
curl -X POST http://localhost:8080/api/transactions \
  -H "Content-Type: application/json" \
  -d '{
    "holdingId": 1,
    "transactionType": "BUY",
    "quantity": "100",
    "price": "150.00",
    "transactionDate": "2026-01-31T09:30:00",
    "notes": "Bulk purchase"
  }'

# View transaction history
curl http://localhost:8080/api/transactions/history/1
```

### Use Case 2: Monitor Portfolio Performance
```bash
# Calculate performance
curl -X POST http://localhost:8080/api/performance/portfolio

# Get portfolio analytics (shows asset allocation, returns, gains)
curl http://localhost:8080/api/performance/portfolio
```

### Use Case 3: Analyze Risk
```bash
# Calculate holding risk
curl -X POST http://localhost:8080/api/risk/holdings/1

# Get risk metrics (shows volatility, VaR, Sharpe ratio)
curl http://localhost:8080/api/risk/holdings/1

# Get portfolio risk
curl http://localhost:8080/api/risk/portfolio
```

### Use Case 4: Generate Reports
```bash
# Portfolio summary report
curl -X POST "http://localhost:8080/api/reports/portfolio?startDate=2026-01-01&endDate=2026-01-31"

# Transaction history report
curl -X POST "http://localhost:8080/api/reports/transactions?startDate=2026-01-01&endDate=2026-01-31"
```

### Use Case 5: Real-Time Price Updates
```bash
# Update AAPL price
curl -X PUT "http://localhost:8080/api/prices/holdings/1?price=165.50"

# View price history
curl http://localhost:8080/api/prices/holdings/1/history

# Check current price
curl http://localhost:8080/api/prices/holdings/1/current
```

---

## 📊 Financial Metrics Explained

### Performance Metrics
- **Total Return**: Current Value - Initial Investment
- **Return %**: (Total Return / Initial Investment) × 100
- **Unrealized Gain**: (Current Price - Buy Price) × Quantity
- **Annual Return**: Annualized return percentage
- **YTD Return**: Year-to-date return percentage

### Risk Metrics
- **Volatility**: Standard deviation of daily returns
- **Daily Volatility**: Single day risk
- **Annual Volatility**: Volatility × √252
- **Value at Risk (VaR)**: Maximum potential loss at confidence level
- **Sharpe Ratio**: Risk-adjusted return metric
- **Beta**: Market sensitivity (1.0 = market)

### Portfolio Analytics
- **Asset Allocation**: Percentage of each asset type
- **Portfolio Value**: Sum of all holdings
- **Total Gain**: Sum of all unrealized gains
- **Diversification**: Mix of different asset types

---

## 🔍 Response Format

### Success Response
```json
{
  "status": "SUCCESS",
  "message": "Transaction created successfully",
  "data": {
    "id": 1,
    "holdingId": 1,
    "ticker": "AAPL",
    "transactionType": "BUY",
    "quantity": "10",
    "price": "150.00",
    "transactionValue": "1500.00"
  },
  "timestamp": "2026-01-31T10:30:00"
}
```

### Error Response
```json
{
  "status": "ERROR",
  "message": "Holding not found",
  "timestamp": "2026-01-31T10:30:00"
}
```

---

## 🧪 Testing with Postman

### Import Collection
1. Open Postman
2. Create new request for each endpoint
3. Set method (GET, POST, PUT, DELETE)
4. Add URL with parameters
5. Add JSON body for POST/PUT requests
6. Send and view response

### Example Postman Test Flow
1. **POST** /api/transactions - Create transaction
2. **GET** /api/transactions/history/1 - Verify transaction
3. **PUT** /api/prices/holdings/1 - Update price
4. **POST** /api/performance/portfolio - Calculate performance
5. **GET** /api/performance/portfolio - View results
6. **POST** /api/risk/portfolio - Calculate risk
7. **GET** /api/risk/portfolio - View risk metrics
8. **POST** /api/reports/portfolio - Generate report

---

## 📝 Transaction Types

| Type | Description | Usage |
|------|-------------|-------|
| BUY | Purchase of security | New position or add to existing |
| SELL | Sale of security | Reduce or close position |
| DIVIDEND | Dividend payment | Cash income from holdings |
| ADJUSTMENT | Portfolio adjustment | Rebalancing or corrections |
| TRANSFER | Transfer of funds | Cash movements |
| INTEREST | Interest payment | Bond interest or savings account |

---

## 🔐 Error Codes

| Status | Error | Meaning |
|--------|-------|---------|
| 200 | OK | Request successful |
| 201 | Created | Resource created |
| 204 | No Content | Deletion successful |
| 400 | Bad Request | Invalid input |
| 404 | Not Found | Resource not found |
| 409 | Conflict | Duplicate/conflict error |
| 500 | Server Error | Internal error |

---

## 🐛 Troubleshooting

### Issue: Database Connection Error
```
Solution: Check application.properties database URL, username, password
          Ensure MySQL server is running
```

### Issue: Port Already in Use
```
Solution: Change port in application.properties:
          server.port=8081
```

### Issue: Build Fails with Java Version
```
Solution: Ensure Java 21+ is installed:
          java -version
          javac -version
```

### Issue: No Records in Database
```
Solution: Run schema.sql to initialize:
          mysql -u root -p < src/main/resources/schema.sql
```

### Issue: 404 on API Endpoints
```
Solution: Ensure application is running
          Check endpoint URLs match exactly
          Verify controller paths (@RequestMapping values)
```

---

## 📖 Documentation Files

### Main Documentation
- **PHASE4_COMPLETE.md** - Full Phase 4 documentation
- **README.md** - Project overview and statistics
- **API_DOCUMENTATION.md** - Complete API reference
- **ARCHITECTURE.md** - System architecture
- **SWAGGER_DOCUMENTATION.md** - Swagger/OpenAPI specs

### Quick References
- **QUICK_REFERENCE.md** - Essential commands
- **PHASE4_IMPLEMENTATION_COMPLETE.md** - Implementation summary

---

## 🔗 Useful Links

### Documentation
- Swagger UI: http://localhost:8080/swagger-ui.html
- API Docs: http://localhost:8080/v3/api-docs

### Database
- MySQL: https://dev.mysql.com/
- SQL Syntax: https://www.mysql.com/

### Framework
- Spring Boot: https://spring.io/projects/spring-boot
- Spring Data JPA: https://spring.io/projects/spring-data-jpa

---

## 📞 Support

### Check Logs
```bash
# View application logs
tail -f target/application.log
```

### Database Debug
```bash
# Connect to MySQL
mysql -u root -p
use devfolio_db;
SHOW TABLES;
SELECT COUNT(*) FROM transactions;
```

### Test Endpoint Health
```bash
curl http://localhost:8080/health
```

---

## ✅ Phase 4 Verification Checklist

- [ ] Database initialized with schema.sql
- [ ] Application starts successfully
- [ ] Can create transaction
- [ ] Can update price
- [ ] Can retrieve performance metrics
- [ ] Can calculate risk metrics
- [ ] Can generate reports
- [ ] All endpoints return proper responses

---

## 🎯 Next Steps

1. **Test All Endpoints** - Use provided cURL commands
2. **Review Documentation** - Read PHASE4_COMPLETE.md
3. **Explore Database** - View tables and data
4. **Integrate Frontend** - Connect UI to API
5. **Plan Phase 5** - Consider WebSocket, exports, auth

---

**Version:** 4.0  
**Status:** ✅ Production Ready  
**Date:** January 31, 2026
