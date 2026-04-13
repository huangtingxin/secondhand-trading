@echo off
echo ========================================
echo   二手交易小程序 - 后端启动脚本
echo ========================================
echo.

cd /d "%~dp0"

echo [1/3] 检查Java环境...
java -version
if errorlevel 1 (
    echo 错误: 未检测到Java环境，请先安装JDK 1.8或以上版本
    pause
    exit /b 1
)

echo.
echo [2/3] 检查Maven环境...
mvn -version
if errorlevel 1 (
    echo 错误: 未检测到Maven环境，请先安装Maven
    pause
    exit /b 1
)

echo.
echo [3/3] 启动Spring Boot应用...
echo.
echo 正在编译项目...
call mvn clean package -DskipTests

if errorlevel 1 (
    echo.
    echo 编译失败，请检查代码错误
    pause
    exit /b 1
)

echo.
echo 正在启动应用...
echo 后端服务地址: http://localhost:8080
echo.
call mvn spring-boot:run

pause
