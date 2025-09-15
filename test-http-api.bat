@echo off
chcp 65001 >nul
echo ===================================
echo   测试HTTP REST API服务器
echo ===================================
echo.

echo 启动HTTP REST API服务器...
cd /d "d:\business_system0\java-server"
java -cp target\micro-business-server-1.0.0-jar-with-dependencies.jar com.microbusiness.adapter.SimpleWebApiServer

pause