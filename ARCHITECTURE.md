# Devfolio Architecture Diagram

## System Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                   Spring Boot Application                    │
│                    (Devfolio v0.0.1)                         │
│                    Port: 8080                                │
└─────────────────────────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      Spring MVC / Spring Web             │
        │    (REST endpoints will be added)        │
        └─────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      Service Layer (Phase 2)             │
        │   (Business logic will be added)         │
        └─────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      Repository Layer                    │
        │   org.example.devfolio.repository.*      │
        │                                           │
        │   ┌─────────────────────────────────┐   │
        │   │  HoldingRepository              │   │
        │   │  extends JpaRepository          │   │
        │   │                                  │   │
        │   │  Methods:                        │   │
        │   │  • save()                        │   │
        │   │  • findById()                    │   │
        │   │  • findAll()                     │   │
        │   │  • delete()                      │   │
        │   │  • findByTicker()                │   │
        │   │  • findByAssetType()             │   │
        │   │  • findByAssetNameContaining*()  │   │
        │   │  • existsByTicker()              │   │
        │   └─────────────────────────────────┘   │
        └─────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      Entity & DTO Layer                  │
        │                                           │
        │   ┌──────────────┐   ┌──────────────┐   │
        │   │ Holding      │   │ HoldingDTO   │   │
        │   │ (Entity)     │   │ (DTO)        │   │
        │   │              │   │              │   │
        │   │ @Entity      │   │ @Data        │   │
        │   │ @Table       │   │ @Builder     │   │
        │   │              │   │              │   │
        │   │ Fields:      │   │ Same as      │   │
        │   │ • id         │   │ Entity       │   │
        │   │ • ticker     │   │ + Helper     │   │
        │   │ • assetName  │   │ getTotalInv()│  │
        │   │ • assetType  │   │              │   │
        │   │ • quantity   │   │              │   │
        │   │ • buyPrice   │   │              │   │
        │   │ • createdAt  │   │              │   │
        │   │ • updatedAt  │   │              │   │
        │   └──────────────┘   └──────────────┘   │
        │         │                    │           │
        │    AssetType Enum            │           │
        │    • STOCK                   │           │
        │    • BOND                    │           │
        │    • CASH                    │           │
        │                              │           │
        │    (Defined in              Uses         │
        │     model package)           AssetType   │
        └─────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      JPA/Hibernate Layer                 │
        │   • Automatic schema management          │
        │   • Query translation                    │
        │   • Transaction management               │
        └─────────────────────────────────────────┘
                              │
                              ▼
        ┌─────────────────────────────────────────┐
        │      MySQL Database (localhost:3306)     │
        │      Database: devfolio_db               │
        │                                           │
        │   ┌─────────────────────────────────┐   │
        │   │  holdings Table                 │   │
        │   ├─────────────────────────────────┤   │
        │   │ id (BIGINT PK)                  │   │
        │   │ ticker (VARCHAR 10, UNIQUE)     │   │
        │   │ asset_name (VARCHAR 255)        │   │
        │   │ asset_type (VARCHAR 50)         │   │
        │   │ quantity (DECIMAL 19,4)         │   │
        │   │ buy_price (DECIMAL 19,4)        │   │
        │   │ created_at (TIMESTAMP)          │   │
        │   │ updated_at (TIMESTAMP)          │   │
        │   │                                  │   │
        │   │ Indexes:                         │   │
        │   │ • idx_ticker                     │   │
        │   │ • idx_asset_type                │   │
        │   │ • idx_created_at                │   │
        │   └─────────────────────────────────┘   │
        │                                           │
        │  Sample Data (5 records included)         │
        │  • AAPL (Apple)                          │
        │  • GOOGL (Google)                        │
        │  • TSLA (Tesla)                          │
        │  • US10Y (Treasury Bond)                 │
        │  • CASH (Cash Reserve)                   │
        └─────────────────────────────────────────┘
```

## Package Structure

```
org.example.devfolio/
│
├── model/                    ← Data Model Layer
│   ├── AssetType.java       (Enum: STOCK, BOND, CASH)
│   └── Holding.java         (JPA Entity)
│
├── dto/                      ← Data Transfer Layer
│   └── HoldingDTO.java      (API Contract)
│
├── repository/               ← Data Access Layer
│   └── HoldingRepository.java (Spring Data JPA)
│
├── service/                  ← (Phase 2) Business Logic
│   └── (To be added)
│
├── controller/               ← (Phase 2) REST API
│   └── (To be added)
│
├── exception/                ← (Phase 2) Error Handling
│   └── (To be added)
│
└── DevfolioApplication.java  ← Bootstrap Class
```

## Data Flow Diagram

```
1. Request (Phase 2)
   Client → HTTP Request → @RestController

2. Validation (Phase 2)
   Request → HoldingDTO → Validation Annotations → Service

3. Business Logic (Phase 2)
   Service → Business Rules → Repository

4. Data Access (Phase 1) ✅
   Repository.save(holding) → Hibernate → SQL → MySQL

5. Response (Phase 2)
   Entity → HoldingDTO → HTTP Response → Client

6. Queries (Phase 1) ✅
   HoldingRepository → findByTicker() → SQL Query → MySQL → Entity
```

## Component Interaction

```
┌─────────────────────────────────────────────────────────────┐
│                      External Layer                          │
│                    (Client / Frontend)                       │
└─────────────────────────────────────────────────────────────┘
                              △
                              │
                         HTTP/JSON
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│               Web Layer (Phase 2)                            │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  @RestController                                      │   │
│  │  • POST /api/holdings (create)                        │   │
│  │  • GET /api/holdings/{id} (read)                      │   │
│  │  • PUT /api/holdings/{id} (update)                    │   │
│  │  • DELETE /api/holdings/{id} (delete)                 │   │
│  │  • GET /api/holdings (list)                           │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              △
                              │
                         Method Calls
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              Service Layer (Phase 2)                         │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  @Service                                             │   │
│  │  • createHolding(HoldingDTO)                          │   │
│  │  • getHolding(Long)                                   │   │
│  │  • updateHolding(Long, HoldingDTO)                    │   │
│  │  • deleteHolding(Long)                                │   │
│  │  • getAllHoldings()                                   │   │
│  │  • searchByTicker(String)                             │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              △
                              │
                         Method Calls
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│           Repository/DAO Layer (Phase 1) ✅                 │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  HoldingRepository extends JpaRepository             │   │
│  │  • save(Holding)                                      │   │
│  │  • findById(Long)                                     │   │
│  │  • findAll()                                          │   │
│  │  • delete(Holding)                                    │   │
│  │  • findByTicker(String)                               │   │
│  │  • findByAssetType(AssetType)                         │   │
│  │  • findByAssetNameContainingIgnoreCase(String)        │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              △
                              │
                         SQL Queries
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│            Persistence Layer (Phase 1) ✅                   │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  Hibernate ORM / JPA                                  │   │
│  │  • Entity mapping                                     │   │
│  │  • Lazy loading                                       │   │
│  │  • Transaction management                             │   │
│  │  • Query translation to SQL                           │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              △
                              │
                         JDBC / SQL
                              │
                              ▼
┌─────────────────────────────────────────────────────────────┐
│              Database Layer (Phase 1) ✅                    │
│  ┌──────────────────────────────────────────────────────┐   │
│  │  MySQL Database: devfolio_db                          │   │
│  │  Table: holdings                                      │   │
│  │  Driver: mysql-connector-j                            │   │
│  │  Connection: localhost:3306                           │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
```

## Entity Lifecycle

```
┌─────────────────────────────────────────────────────────────┐
│                    Entity Lifecycle                          │
└─────────────────────────────────────────────────────────────┘

1. CREATE (New Entity)
   ┌──────────────────────────────────────────────┐
   │ Holding holding = new Holding();             │
   │ holding.setTicker("AAPL");                   │
   │ holding.setAssetName("Apple Inc.");          │
   │ ...                                           │
   └──────────────────────────────────────────────┘
                          ▼
   @PrePersist triggered (sets createdAt)
                          ▼
   repository.save(holding)
                          ▼
   SQL INSERT executed
                          ▼
   ✅ Record created in database

2. READ (Fetch Entity)
   ┌──────────────────────────────────────────────┐
   │ Optional<Holding> h = repository.findById(1);│
   └──────────────────────────────────────────────┘
                          ▼
   SQL SELECT executed
                          ▼
   Result mapped to Holding entity
                          ▼
   ✅ Entity loaded from database

3. UPDATE (Modify Entity)
   ┌──────────────────────────────────────────────┐
   │ holding.setQuantity(new BigDecimal("100"));  │
   │ repository.save(holding);                    │
   └──────────────────────────────────────────────┘
                          ▼
   @PreUpdate triggered (sets updatedAt)
                          ▼
   SQL UPDATE executed
                          ▼
   ✅ Record updated in database

4. DELETE (Remove Entity)
   ┌──────────────────────────────────────────────┐
   │ repository.deleteById(1L);                   │
   └──────────────────────────────────────────────┘
                          ▼
   SQL DELETE executed
                          ▼
   ✅ Record removed from database
```

## Validation Flow

```
Input (HoldingDTO)
       │
       ▼
@NotNull checks
@NotBlank checks
@DecimalMin checks
       │
       ▼
All Valid?
       │
       ├─→ YES → Pass to Repository
       │          │
       │          ▼
       │     Entity Validation
       │     (Same rules)
       │          │
       │          ▼
       │     All Valid?
       │          │
       │          ├─→ YES → Save to DB
       │          │
       │          └─→ NO → Validation Error
       │
       └─→ NO → Return Validation Error


Database Level Constraints:
├─ NOT NULL constraints
├─ UNIQUE constraint on ticker
├─ DECIMAL precision (19,4)
└─ FOREIGN KEY constraints (future)
```

## Query Methods Decision Tree

```
                    Need to Query?
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
        ▼                 ▼                 ▼
      By ID?         By Ticker?         By Type?
        │                 │                 │
        YES               YES               YES
        │                 │                 │
        ▼                 ▼                 ▼
   findById()      findByTicker()    findByAssetType()
        │                 │                 │
        └─────────────────┴─────────────────┘
                          │
                          ▼
                    Need Search?
                          │
                    Search by Name?
                          │
                          YES
                          │
                          ▼
        findByAssetNameContainingIgnoreCase()
                          │
                    Doesn't Exist?
                          │
                          YES
                          │
                          ▼
                  existsByTicker()
                   (boolean check)
```

---

**Phase 1 Complete** ✅

This architecture is ready for Phase 2 API development.

