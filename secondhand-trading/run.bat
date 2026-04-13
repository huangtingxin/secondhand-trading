@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo 正在启动后端服务...
mvn clean spring-boot:run
pause
