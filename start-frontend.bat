@echo off
echo ===================================
echo   微商系统 - 快速启动脚本
echo ===================================
echo.

echo 正在启动前端Vue服务器...
cd /d "d:\business_system0\web-ui"
start "Vue前端" cmd /k "npm run dev"

echo.
echo 前端服务器启动中...
echo 访问地址：http://localhost:3000 或 http://localhost:3001
echo.
echo 注意：
echo 1. 前端已启动，如需启动后端请运行Java服务器
echo 2. 后端API地址：http://localhost:8080/api/
echo.

pause