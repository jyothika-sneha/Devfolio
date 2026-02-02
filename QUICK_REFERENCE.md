# Devfolio - Quick Reference Guide

## Project Setup (5 minutes)

### 1. Prerequisites
```bash
# Check Java version (need 21+)
java -version

# Check Maven
mvn -version

# Ensure MySQL is running
mysql -u root -p
```

### 2. Database Setup
```bash
# Execute schema
mysql -u root -p < src/main/resources/schema.sql

# Or manually in MySQL:
# mysql> source src/main/resources/schema.sql;
```

### 3. Run Application
```bash
# Build
mvnw clean package

# Run
mvnw spring-boot:run

# App starts on http://localhost:8080
```

---

## Core Components Reference

### AssetType Enum
```java
public enum AssetType {
    STOCK,  // Equity securities
    BOND,   // Fixed income
    CASH    // Cash & equivalents
}
```

### Holding Entity Structure
```java
@Entity
@Table(name = "holdings")
public class Holding {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;                      // Primary key
    
    @Column(unique = true)
    String ticker;                // e.g., "AAPL"
    
    String assetName;             // e.g., "Apple Inc."
    AssetType assetType;          // STOCK, BOND, or CASH
    BigDecimal quantity;          // Number of units
    BigDecimal buyPrice;          // Price per unit
    
    LocalDateTime createdAt;      // Auto-set
    LocalDateTime updatedAt;      // Auto-set
}
```

### HoldingDTO (For APIs)
```java
public class HoldingDTO {
    Long id;
    String ticker;
    String assetName;
    AssetType assetType;
    BigDecimal quantity;
    BigDecimal buyPrice;
    
    // Helper method
    public BigDecimal getTotalInvestment() {
        return quantity.multiply(buyPrice);
    }
}
```

### HoldingRepository Methods
```java
@Repository
public interface HoldingRepository extends JpaRepository<Holding, Long> {
    // Find by ticker
    Optional<Holding> findByTicker(String ticker);
    
    // Find by asset type
    List<Holding> findByAssetType(AssetType assetType);
    
    // Search by name
    List<Holding> findByAssetNameContainingIgnoreCase(String name);
    
    // Check existence
    boolean existsByTicker(String ticker);
}
```

---

## Common Use Cases

### Create a New Holding
```java
Holding holding = Holding.builder()
    .ticker("AAPL")
    .assetName("Apple Inc.")
    .assetType(AssetType.STOCK)
    .quantity(new BigDecimal("50.25"))
    .buyPrice(new BigDecimal("150.75"))
    .build();

holdingRepository.save(holding);
```

### Find All Stocks
```java
List<Holding> stocks = holdingRepository.findByAssetType(AssetType.STOCK);
```

### Find by Ticker
```java
Optional<Holding> apple = holdingRepository.findByTicker("AAPL");
if (apple.isPresent()) {
    Holding h = apple.get();
    System.out.println(h.getTicker() + ": " + h.getAssetName());
}
```

### Search Holdings
```java
List<Holding> results = holdingRepository
    .findByAssetNameContainingIgnoreCase("apple");
```

### Calculate Portfolio Value
```java
List<Holding> allHoldings = holdingRepository.findAll();
BigDecimal totalValue = allHoldings.stream()
    .map(h -> h.getQuantity().multiply(h.getBuyPrice()))
    .reduce(BigDecimal.ZERO, BigDecimal::add);
```

### Update a Holding
```java
Optional<Holding> holding = holdingRepository.findByTicker("AAPL");
holding.ifPresent(h -> {
    h.setQuantity(new BigDecimal("100.50"));
    holdingRepository.save(h);
});
```

---

## Database Schema

### Holdings Table
```sql
CREATE TABLE holdings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticker VARCHAR(10) NOT NULL UNIQUE,
    asset_name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(50) NOT NULL,
    quantity DECIMAL(19,4) NOT NULL,
    buy_price DECIMAL(19,4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ticker (ticker),
    INDEX idx_asset_type (asset_type),
    INDEX idx_created_at (created_at)
);
```

### Sample Data
```sql
INSERT INTO holdings (ticker, asset_name, asset_type, quantity, buy_price) VALUES
('AAPL', 'Apple Inc.', 'STOCK', 10.5000, 150.25),
('GOOGL', 'Alphabet Inc.', 'STOCK', 5.2500, 2800.75),
('TSLA', 'Tesla Inc.', 'STOCK', 8.7500, 850.50),
('US10Y', '10-Year US Treasury Bond', 'BOND', 20.0000, 1000.00),
('CASH', 'Cash Reserve', 'CASH', 50000.0000, 1.00);
```

---

## Configuration

### Application Properties
```properties
# MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=root

# JPA
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Server
server.port=8080
```

---

## Validation Rules

| Field | Rules |
|-------|-------|
| ticker | Required, unique, max 10 chars |
| assetName | Required, max 255 chars |
| assetType | Required, must be STOCK/BOND/CASH |
| quantity | Required, must be > 0, 4 decimals |
| buyPrice | Required, must be > 0, 4 decimals |

---

## Troubleshooting

### Issue: "Connection refused"
```bash
# Check MySQL is running
mysql -u root -p
# If not, start MySQL service
```

### Issue: "Table doesn't exist"
```bash
# Run schema script
mysql -u root -p devfolio_db < src/main/resources/schema.sql
```

### Issue: "Unique constraint violation"
```
# Ticker already exists in database
# Check schema.sql or update query
```

### Issue: "Validation failed"
```
# Ensure all required fields are provided
# Quantity and buyPrice must be positive decimals
```

---

## File Locations

| Component | Location |
|-----------|----------|
| AssetType | src/main/java/org/example/devfolio/model/AssetType.java |
| Holding | src/main/java/org/example/devfolio/model/Holding.java |
| HoldingDTO | src/main/java/org/example/devfolio/dto/HoldingDTO.java |
| Repository | src/main/java/org/example/devfolio/repository/HoldingRepository.java |
| Config | src/main/resources/application.properties |
| Schema | src/main/resources/schema.sql |
| Tests | src/test/java/org/example/devfolio/HoldingRepositoryTest.java |

---

## Maven Commands

```bash
# Clean build
mvn clean package

# Run application
mvn spring-boot:run

# Run tests
mvn test

# Run specific test
mvn test -Dtest=HoldingRepositoryTest

# Skip tests
mvn package -DskipTests

# View dependencies
mvn dependency:tree
```

---

## Dependencies Summary

| Dependency | Purpose |
|------------|---------|
| spring-boot-starter-data-jpa | ORM/Database access |
| spring-boot-starter-validation | Input validation |
| spring-boot-starter-webmvc | Web framework |
| mysql-connector-j | MySQL driver |
| lombok | Code generation |
| spring-boot-devtools | Development tools |

---

## Next Steps

1. **Phase 2**: Build REST API endpoints
2. **Phase 3**: Add service layer with business logic
3. **Phase 4**: Implement advanced features

See **PHASE1_SETUP.md** for complete documentation.

---

**Last Updated**: January 2026  
**Status**: Phase 1 Complete ✅
