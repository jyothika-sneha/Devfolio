# Devfolio - Financial Portfolio Manager
## Phase 1: Foundation (Skeleton & Database)

### Project Overview
Devfolio is a production-ready Spring Boot application for managing a financial investment portfolio. This foundation phase establishes the project structure, database schema, and core entities.

---

## Setup Instructions

### Prerequisites
- **Java 21** or later
- **Maven 3.6+**
- **MySQL 8.0+** running on localhost
- MySQL user with credentials: `root:root` (configurable in `application.properties`)

### 1. Database Setup

Before running the application, create the MySQL database:

```bash
mysql -u root -p < src/main/resources/schema.sql
```

Or manually execute the commands in `src/main/resources/schema.sql`:
```sql
CREATE DATABASE IF NOT EXISTS devfolio_db;
USE devfolio_db;

CREATE TABLE IF NOT EXISTS holdings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticker VARCHAR(10) NOT NULL UNIQUE,
    asset_name VARCHAR(255) NOT NULL,
    asset_type VARCHAR(50) NOT NULL,
    check (asset_type IN ('STOCK', 'BOND', 'CASH')),
    quantity DECIMAL(19,4) NOT NULL,
    buy_price DECIMAL(19,4) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_ticker (ticker),
    INDEX idx_asset_type (asset_type),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
```

### 2. Configure MySQL Connection

Edit `src/main/resources/application.properties` if your MySQL credentials differ:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=root
```

### 3. Build and Run

```bash
# Clean build
./mvnw clean package

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

---

## Project Architecture

### Directory Structure
```
src/main/java/org/example/devfolio/
├── model/
│   ├── AssetType.java       # Enum: STOCK, BOND, CASH
│   └── Holding.java         # JPA Entity
├── dto/
│   └── HoldingDTO.java      # Data Transfer Object
├── repository/
│   └── HoldingRepository.java # Spring Data JPA Repository
└── DevfolioApplication.java # Main Spring Boot application

src/main/resources/
├── application.properties    # Configuration file
├── schema.sql               # Database initialization script
├── static/                  # Static web resources
└── templates/               # Thymeleaf templates
```

---

## Core Components

### 1. **AssetType Enum** (`model/AssetType.java`)
Defines the supported types of financial assets:
- **STOCK**: Equity securities
- **BOND**: Fixed income securities
- **CASH**: Cash and cash equivalents

### 2. **Holding Entity** (`model/Holding.java`)
JPA entity representing a portfolio holding:

| Field | Type | Description |
|-------|------|-------------|
| id | Long | Primary key (auto-generated) |
| ticker | String | Asset ticker symbol (unique) |
| assetName | String | Full name of the asset |
| assetType | AssetType | Enum: STOCK, BOND, CASH |
| quantity | BigDecimal | Number of units held |
| buyPrice | BigDecimal | Purchase price per unit |
| createdAt | LocalDateTime | Timestamp when record was created |
| updatedAt | LocalDateTime | Timestamp when record was last updated |

**Validation Rules:**
- All fields are required
- Quantity and buyPrice must be > 0
- Ticker must be unique
- CreatedAt and updatedAt are automatically managed

**Features:**
- Uses Lombok for boilerplate reduction (@Data, @Builder)
- Automatic timestamp management via JPA lifecycle callbacks
- Jakarta validation annotations for input validation
- Precision: 19 digits total, 4 decimal places for financial values

### 3. **HoldingDTO** (`dto/HoldingDTO.java`)
Data Transfer Object used for API communication:
- Separates the API contract from internal database model
- Prevents exposure of internal entity details
- Includes a `getTotalInvestment()` helper method
- Uses same validation rules as Entity

### 4. **HoldingRepository** (`repository/HoldingRepository.java`)
Spring Data JPA repository providing:
- **CRUD operations**: save, findById, findAll, delete (inherited)
- **Custom queries**:
  - `findByTicker(String)`: Find by asset ticker
  - `findByAssetType(AssetType)`: Find by asset type
  - `findByAssetNameContainingIgnoreCase(String)`: Search by asset name
  - `existsByTicker(String)`: Check if ticker exists

---

## Dependencies

### Included in pom.xml
```xml
<!-- Spring Boot Starters -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-jpa</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-webmvc</artifactId>
</dependency>

<!-- Database -->
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Utilities -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>

<!-- Development Tools -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-devtools</artifactId>
    <scope>runtime</scope>
</dependency>
```

---

## Sample Data

The `schema.sql` script includes sample data:
- **AAPL** (Apple Inc.): 10.5 shares @ $150.25
- **GOOGL** (Alphabet Inc.): 5.25 shares @ $2800.75
- **TSLA** (Tesla Inc.): 8.75 shares @ $850.50
- **US10Y** (10-Year US Treasury Bond): 20 bonds @ $1000.00
- **CASH** (Cash Reserve): 50,000 @ $1.00

---

## Next Steps

This foundation is ready for:
- **Phase 2**: REST API endpoints for CRUD operations on holdings
- **Phase 3**: Business logic services (portfolio valuation, analytics)
- **Phase 4**: Advanced features (transaction history, performance tracking)

---

## Configuration Properties

### Database
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

### JPA/Hibernate
```properties
spring.jpa.hibernate.ddl-auto=update  # Automatically update schema
spring.jpa.show-sql=false             # Log SQL statements
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.properties.hibernate.format_sql=true
```

### Server
```properties
server.port=8080
```

---

## Troubleshooting

### Connection Refused
- Ensure MySQL is running: `mysql -u root -p`
- Check `application.properties` connection URL and credentials

### Table Not Found
- Run the schema.sql script: `mysql -u root -p devfolio_db < schema.sql`
- Or let Hibernate auto-create with `spring.jpa.hibernate.ddl-auto=create-drop`

### Validation Errors
- Check that all required fields are provided in requests
- Quantity and buyPrice must be positive decimal values

---

## Production Considerations

- Change default MySQL credentials in production
- Use environment variables for sensitive configuration
- Enable SQL logging only during development
- Configure connection pooling (HikariCP)
- Implement proper error handling and logging
- Add transaction management for complex operations
- Implement security (authentication/authorization)

---

**Status**: ✅ Phase 1 Complete - Foundation established
