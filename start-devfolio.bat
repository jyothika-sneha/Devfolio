@echo off
REM ============================================
REM   DEVFOLIO APPLICATION - QUICK START
REM ============================================

setlocal enabledelayedexpansion

echo.
echo ============================================
echo   DEVFOLIO - Financial Portfolio Manager
echo   Version 4.1 (Phase 4 + Frontend)
echo ============================================
echo.

REM Step 1: Start MySQL Service
echo [1/3] Starting MySQL Service...
echo.
net start MySQL80 >nul 2>&1
if errorlevel 1 (
    echo ⚠️  MySQL service not found. Trying MySQL...
    net start MySQL >nul 2>&1
    if errorlevel 1 (
        echo ❌ ERROR: Could not start MySQL service
        echo Please ensure MySQL is installed and try manually:
        echo   Command: net start MySQL80
        timeout /t 5
        goto end
    )
)
echo ✅ MySQL Service Started (or already running)
timeout /t 2

REM Step 2: Build Application
echo.
echo [2/3] Building Devfolio Application...
echo.
cd /d "C:\Users\Administrator\training\Devfolio\Devfolio"

if not exist "pom.xml" (
    echo ❌ ERROR: pom.xml not found
    echo Please run from correct directory
    timeout /t 5
    goto end
)

call mvnw clean package -DskipTests -q
if errorlevel 1 (
    echo ❌ ERROR: Build failed
    echo Please check error messages above
    timeout /t 5
    goto end
)
echo ✅ Application Built Successfully

REM Step 3: Run Application
echo.
echo [3/3] Starting Devfolio on http://localhost:8080/
echo.
echo ============================================
echo   Application is starting...
echo
echo   Frontend:  http://localhost:8080/
echo   API Docs:  http://localhost:8080/swagger-ui.html
echo   API Base:  http://localhost:8080/api/
echo ============================================
echo.

call mvnw spring-boot:run

:end
echo.
echo Press any key to exit...
pause >nul
exit /b
