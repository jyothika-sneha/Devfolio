# DEVFOLIO - MYSQL DATABASE SETUP GUIDE

**Date:** January 31, 2026  
**Issue:** MySQL Authentication Error - "Access denied for user 'root'@'localhost'"  
**Status:** Setup Guide  

---

## 🔴 Error Details

```
org.hibernate.exception.AuthException: Unable to open JDBC Connection for DDL execution 
[Access denied for user 'root'@'localhost' (using password: YES)]
```

**Root Cause:** MySQL database is not running or credentials are incorrect

---

## ✅ SOLUTION - STEP BY STEP

### Step 1: Start MySQL Service

**Option A: Windows Services (Recommended)**
```powershell
# Start MySQL Service
net start MySQL80

# Or if using different version:
net start "MySQL57"
# or
net start "MySQL"
```

**Option B: Manual Start**
```powershell
# Navigate to MySQL bin directory
cd "C:\Program Files\MySQL\MySQL Server 8.0\bin"

# Start mysqld
mysqld --console
```

**Option C: Check if MySQL is running**
```powershell
# Check if port 3306 is listening
netstat -ano | findstr :3306
```

---

### Step 2: Create Database and User

**Connect to MySQL:**
```powershell
mysql -u root -p
# When prompted, enter your MySQL root password
# (default is often empty, just press Enter)
```

**If you don't know the MySQL root password:**
```powershell
# Reset MySQL root password (Windows)
net stop MySQL80
mysqld --skip-grant-tables
# In another terminal:
mysql -u root
FLUSH PRIVILEGES;
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
EXIT;
```

---

### Step 3: Create Devfolio Database

**Execute these SQL commands:**

```sql
-- Create database
CREATE DATABASE IF NOT EXISTS devfolio_db;

-- Create user (if not exists)
CREATE USER IF NOT EXISTS 'root'@'localhost' IDENTIFIED BY 'root';

-- Grant privileges
GRANT ALL PRIVILEGES ON devfolio_db.* TO 'root'@'localhost';

-- Apply changes
FLUSH PRIVILEGES;

-- Verify
SHOW DATABASES;
SELECT User, Host FROM mysql.user WHERE User='root';
```

---

### Step 4: Create Tables (Optional - Hibernate will auto-create)

The application will automatically create tables via Hibernate, but you can manually create them:

```bash
# Navigate to project directory
cd C:\Users\Administrator\training\Devfolio\Devfolio

# Run schema (optional)
mysql -u root -p devfolio_db < src/main/resources/schema.sql
```

---

### Step 5: Verify Configuration

**Check application.properties:**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=root
spring.jpa.hibernate.ddl-auto=update
```

**File:** `src/main/resources/application.properties`

---

## 🚀 START APPLICATION

### Step 1: Clean Build
```bash
cd C:\Users\Administrator\training\Devfolio\Devfolio
./mvnw clean package -DskipTests
```

### Step 2: Run Application
```bash
./mvnw spring-boot:run
```

### Step 3: Access Application
```
Frontend:  http://localhost:8080/
API Docs:  http://localhost:8080/swagger-ui.html
API Base:  http://localhost:8080/api/
```

---

## 🔍 TROUBLESHOOTING

### Issue: "Access denied for user 'root'@'localhost'"

**Solution 1: Check MySQL is running**
```powershell
# Test connection
mysql -u root -p
# Should connect successfully
```

**Solution 2: Update credentials in application.properties**
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

**Solution 3: Reset MySQL root password**
```bash
mysqladmin -u root password "root"
```

---

### Issue: "Can't connect to MySQL server on 'localhost'"

**Solution 1: Start MySQL service**
```powershell
net start MySQL80
```

**Solution 2: Check MySQL is listening on port 3306**
```powershell
netstat -ano | findstr :3306
```

**Solution 3: Check firewall**
- Allow port 3306 through Windows Firewall
- Or disable firewall for testing

---

### Issue: "Unknown database 'devfolio_db'"

**Solution: Create database**
```sql
CREATE DATABASE devfolio_db;
```

---

## 📊 Common MySQL Commands

```sql
-- Show all databases
SHOW DATABASES;

-- Use specific database
USE devfolio_db;

-- Show all tables
SHOW TABLES;

-- Show database user privileges
SELECT User, Host FROM mysql.user;

-- Reset root password
ALTER USER 'root'@'localhost' IDENTIFIED BY 'root';
FLUSH PRIVILEGES;

-- Delete old database (if needed)
DROP DATABASE devfolio_db;
```

---

## ✨ QUICK START SCRIPT

**Create file: `start-devfolio.bat`**

```batch
@echo off
echo ======================================
echo   DEVFOLIO APPLICATION STARTUP
echo ======================================

echo.
echo Step 1: Starting MySQL Service...
net start MySQL80
timeout /t 3

echo.
echo Step 2: Building application...
cd C:\Users\Administrator\training\Devfolio\Devfolio
call mvnw clean package -DskipTests

echo.
echo Step 3: Starting Devfolio...
call mvnw spring-boot:run

pause
```

**Run with:**
```powershell
.\start-devfolio.bat
```

---

## 🎯 SUCCESS INDICATORS

When application starts successfully, you should see:

```
2026-01-31T08:00:12.315Z  INFO 9600 --- [  restartedMain] o.s.boot.tomcat.TomcatWebServer          : Tomcat initialized with port 8080 (http)
2026-01-31T08:00:12.430Z  INFO 9600 --- [  restartedMain] b.w.c.s.WebApplicationContextInitializer : Root WebApplicationContext: initialization completed
2026-01-31T08:00:14.654Z  INFO 9600 --- [  restartedMain] com.zaxxer.hikari.HikariDataSource       : HikariPool-1 - Starting...
2026-01-31T08:00:18.609Z  INFO 9600 --- [  restartedMain] o.s.b.w.embedded.tomcat.TomcatWebServer  : Tomcat started on port(s): 8080 (http) with context path ''
2026-01-31T08:00:18.620Z  INFO 9600 --- [  restartedMain] o.example.devfolio.DevfolioApplication   : Started DevfolioApplication in X.XXX seconds
```

---

## 📝 DATABASE CREDENTIALS

**Default Configuration (in application.properties):**
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/devfolio_db
spring.datasource.username=root
spring.datasource.password=root
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

**To change credentials:**
1. Edit `application.properties`
2. Update username and password
3. Create user in MySQL with same credentials
4. Restart application

---

## ✅ VERIFICATION CHECKLIST

- [x] MySQL service is running
- [x] Can connect with: `mysql -u root -p`
- [x] Database exists: `devfolio_db`
- [x] User exists: `root@localhost`
- [x] User has all privileges on `devfolio_db`
- [x] application.properties has correct credentials
- [x] Port 3306 is accessible
- [x] Firewall allows MySQL connection
- [x] Application builds successfully
- [x] Application starts on http://localhost:8080/

---

## 🎉 NEXT STEPS

Once application is running:

1. **Access Frontend:** http://localhost:8080/
2. **View API Docs:** http://localhost:8080/swagger-ui.html
3. **Create Test Holdings:** Add some sample portfolio holdings
4. **Test Endpoints:** Use Swagger UI to test all REST endpoints
5. **Monitor Logs:** Check console for any warnings or errors

---

## 📞 SUPPORT

### Quick Commands Reference

```powershell
# Start MySQL
net start MySQL80

# Stop MySQL
net stop MySQL80

# Connect to MySQL
mysql -u root -p

# Build Devfolio
./mvnw clean package -DskipTests

# Run Devfolio
./mvnw spring-boot:run

# Access Application
start http://localhost:8080/
```

---

**Status:** ✅ SETUP GUIDE COMPLETE  
**Next Action:** Follow steps above to start MySQL and run application  
**Expected Result:** Application runs successfully on http://localhost:8080/  

