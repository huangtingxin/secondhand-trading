@echo off
chcp 65001 >nul
echo Kill process on port 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do (
    taskkill /f /pid %%a >nul 2>&1
)
echo Done.
