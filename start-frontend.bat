@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - 前端快速启动
echo ===================================
echo.

echo [1/2] 环境检查...
node --version >nul 2>&1
if errorlevel 1 (
    echo ✗ Node.js 环境未找到，请先安装Node.js
    echo   下载地址: https://nodejs.org/
    pause
    exit /b 1
)
echo ✓ Node.js 环境正常

echo [2/2] 启动前端服务器...
cd /d "d:\business_system0\web-ui"

if not exist "package.json" (
    echo ✗ Vue项目文件未找到
    echo   请确保在正确目录: d:\business_system0\web-ui
    pause
    exit /b 1
)

echo 快速启动Vue前端服务器...
if not exist "node_modules" (
    echo ⚠ 检测到首次运行，正在安装依赖...
    npm install
    if errorlevel 1 (
        echo ✗ 依赖安装失败
        pause
        exit /b 1
    )
)

start "Vue前端" cmd /k "title Vue开发服务器 && echo 🚀 启动Vue开发服务器... && npm run dev"

echo.
echo =====================================================
echo 🎉 前端服务器启动中...
echo.
echo 📍 访问地址: 
echo    主地址: http://localhost:3000
echo    备用地址: http://localhost:3001
echo.
echo 📋 重要提示:
echo    ✓ 前端服务器已在新窗口中启动
echo    ✓ 前端支持热重载，修改代码自动刷新
echo    ⚠ 如需完整功能，请确保后端API也在运行
echo.
echo 🔧 后端启动方式:
echo    方式1: 双击 start-web-ui.bat (推荐，完整启动)
echo    方式2: 手动启动Java服务器到 http://localhost:8080/api/
echo.
echo 💡 开发提示:
echo    - 使用Chrome DevTools进行调试
echo    - 检查浏览器控制台查看API请求状态
echo    - 使用Vue DevTools浏览器扩展进行Vue调试
echo =====================================================

pause