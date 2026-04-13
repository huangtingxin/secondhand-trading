@echo off
echo Your current IP addresses:
ipconfig | findstr /C:"IPv4"

echo.
echo Copy the IP (like 192.168.x.x) and update app.js baseUrl
pause
