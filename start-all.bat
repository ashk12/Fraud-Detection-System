@echo off
echo ========================================
echo   Fraud Detection System - Startup
echo ========================================

echo.
echo [1/2] Starting Docker infrastructure...
docker-compose up -d
timeout /t 15 /nobreak

echo.
echo [2/2] Starting all microservices...
echo Each service will open in a new terminal window.
echo.

start "API Gateway :8080" cmd /k "cd api-gateway && mvn spring-boot:run"
timeout /t 5 /nobreak

start "User Service :8081" cmd /k "cd user-service && mvn spring-boot:run"
timeout /t 5 /nobreak

start "Transaction Service :8082" cmd /k "cd transaction-service && mvn spring-boot:run"
timeout /t 5 /nobreak

start "Fraud Detection Service :8083" cmd /k "cd fraud-detection-service && mvn spring-boot:run"
timeout /t 5 /nobreak

start "Notification Service :8084" cmd /k "cd notification-service && mvn spring-boot:run"
timeout /t 5 /nobreak

start "Audit Service :8085" cmd /k "cd audit-service && mvn spring-boot:run"

echo.
echo ========================================
echo All services starting up!
echo Wait ~60 seconds for everything to boot.
echo.
echo Health check URLs:
echo   http://localhost:8081/api/users/health
echo   http://localhost:8082/api/transactions/health
echo   http://localhost:8083/api/fraud/health
echo   http://localhost:8085/api/audit/health
echo ========================================
pause
