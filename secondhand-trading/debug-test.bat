@echo off
echo ========================================
echo   Debug and Test
echo ========================================
echo.

:: Check if port 8081 is listening
echo [1] Check backend port 8081...
netstat -ano | findstr :8081
if %errorlevel% neq 0 (
    echo ERROR: Port 8081 not listening! Backend not started.
    echo.
    echo Starting backend now...
    start "Backend" cmd /k "cd /d %~dp0 && mvn spring-boot:run"
    echo Waiting 30 seconds for startup...
    timeout /t 30 /nobreak >nul
)

:: Get local IP
echo.
echo [2] Local IP addresses:
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /C:"IPv4"') do (
    set ip=%%a
    set ip=!ip: =!
    if not "!ip!"=="" echo    !ip!
)

:: Test local connection
echo.
echo [3] Test localhost connection...
curl -s http://127.0.0.1:8081/api/product/list?pageNum=1^&pageSize=10
echo.

:: Check app.js configuration
echo.
echo [4] Current app.js baseUrl:
findstr /C:"baseUrl" miniprogram\app.js

echo.
echo ========================================
echo   Next Steps:
echo   1. Ensure backend is running on 8081
echo   2. Check app.js baseUrl matches your IP
echo   3. In WeChat DevTools: Check "Skip domain check"
echo ========================================
pause
