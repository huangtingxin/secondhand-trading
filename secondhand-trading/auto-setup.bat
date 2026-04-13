@echo off
setlocal enabledelayedexpansion

echo ========================================
echo   Auto Setup - Get IP and Configure
echo ========================================
echo.

:: Get IP address
for /f "tokens=2 delims=:" %%a in ('ipconfig ^| findstr /C:"IPv4"') do (
    set ip=%%a
    set ip=!ip: =!
    if not "!ip!"=="" (
        set local_ip=!ip!
        goto :found
    )
)
:found

if "!local_ip!"=="" (
    echo Failed to get IP, using localhost
    set local_ip=127.0.0.1
)

echo Your IP: !local_ip!
echo.

:: Update app.js
echo Updating app.js with IP: !local_ip!...
set app_js=%~dp0miniprogram\app.js

powershell -Command "(Get-Content '!app_js!') -replace 'baseUrl: ''http://[^'']+''', 'baseUrl: ''http://!local_ip!:8081''' | Set-Content '!app_js!'"

echo Done!
echo.
echo Now starting backend on port 8081...
cd /d %~dp0
start "Backend" cmd /k "mvn spring-boot:run"
echo Backend starting... Wait 30 seconds.
timeout /t 5 /nobreak >nul

echo.
echo ========================================
echo   Setup Complete!
echo ========================================
echo Backend: http://!local_ip!:8081
echo App updated with correct IP
echo.
pause
