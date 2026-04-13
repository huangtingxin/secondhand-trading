@echo off
echo ========================================
echo   Configure Firewall - Port 8081
echo ========================================
echo.
echo Adding firewall rule...
echo.

netsh advfirewall firewall add rule name="Secondhand Trading Backend" dir=in action=allow protocol=TCP localport=8081

if %errorlevel% equ 0 (
    echo.
    echo [SUCCESS] Firewall configured!
    echo [SUCCESS] Mobile can now access backend service
) else (
    echo.
    echo [FAILED] Please run as Administrator
    echo.
    echo Manual configuration:
    echo 1. Open Windows Defender Firewall
    echo 2. Advanced Settings - Inbound Rules - New Rule
    echo 3. Port - TCP - 8081 - Allow connection
)

echo.
pause
