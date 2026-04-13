@echo off
chcp 65001 >nul
echo ========================================
echo   Mini Program Test - Quick Start
echo ========================================
echo.

echo [Step 1] Check backend status...
netstat -ano | findstr :8080 >nul
if %errorlevel% equ 0 (
    echo OK: Backend is running
) else (
    echo Warning: Backend not running
echo.
echo [Step 2] Config info
echo   Backend: http://192.168.2.219:8080
echo   Project: %~dp0miniprogram
echo.
echo [Step 3] Manual steps:
echo   1. Open WeChat DevTools
echo   2. Import: %~dp0miniprogram
echo   3. Check "Skip domain check"
echo   4. Click "Compile"
echo.
echo [Tips]
echo   - Phone and PC must be on same WiFi
echo   - Run setup-firewall.bat first
echo.

pause
