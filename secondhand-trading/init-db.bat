@echo off
chcp 65001 >nul
cd /d "%~dp0"
echo 正在初始化数据库...
mysql -u root -proot < src\main\resources\schema.sql
if errorlevel 1 (
    echo 数据库初始化失败，请检查MySQL是否启动
    pause
    exit /b 1
)
echo 数据库初始化完成！
pause
