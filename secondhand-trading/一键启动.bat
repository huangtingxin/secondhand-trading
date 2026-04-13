@echo off
chcp 65001 >nul
echo Releasing port 8080...
for /f "tokens=5" %%a in ('netstat -ano ^| findstr :8080') do (
    echo Killing PID: %%a
    taskkill /f /pid %%a >nul 2>&1
)
timeout /t 3 /nobreak >nul
echo Starting backend...
start "Backend Server" cmd /k "cd /d E:\software\project-java\secondhand-trading && mvn spring-boot:run"
echo Done. Wait 30 seconds for startup.
timeout /t 5 /nobreak >nul
