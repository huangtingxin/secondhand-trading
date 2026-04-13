@echo off
chcp 65001 >nul
echo 开始修复构建问题...
cd /d %~dp0
echo 正在清理并重新构建...
call mvn clean install -DskipTests
pause
