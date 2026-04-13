@echo off
chcp 65001 >nul
echo ========================================
echo   二手交易平台 - 启动脚本
echo ========================================
echo.

cd /d "%~dp0"

echo [1/2] 检查Java版本...
java -version
if errorlevel 1 (
    echo [错误] 未找到Java，请先安装JDK 17！
    pause
    exit /b 1
)
echo.

echo [2/2] 启动后端服务...
echo ========================================
echo   正在启动，请稍候...
echo   访问地址: http://localhost:8080
echo   按 Ctrl+C 停止服务
echo ========================================
echo.

mvn clean spring-boot:run

pause
