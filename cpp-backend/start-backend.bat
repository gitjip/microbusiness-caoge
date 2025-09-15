@echo off
chcp 65001 >nul
echo ===================================
echo   C++ Backend HTTP API 启动脚本
echo ===================================
echo.

echo [1/3] 检查Java TCP服务器...
netstat -an | findstr :8080 >nul 2>&1
if errorlevel 1 (
    echo ⚠ 警告: Java TCP服务器（端口8080）可能未启动
    echo   请确保先启动Java TCP Socket服务器
    echo.
    set /p continue="是否继续启动C++ Backend？(y/n): "
    if /i not "%continue%"=="y" (
        echo 取消启动
        pause
        exit /b 1
    )
) else (
    echo ✓ Java TCP服务器正在运行
)

echo [2/3] 检查C++ Backend文件...
cd /d "%~dp0build\bin\Release"
if not exist "cpp-backend-server.exe" (
    echo ✗ C++ Backend可执行文件未找到
    echo   请先运行 build-backend.bat 编译项目
    pause
    exit /b 1
)
echo ✓ C++ Backend文件存在

echo [3/3] 启动C++ Backend服务器...
echo.
echo 🚀 正在启动C++ Backend HTTP API服务器...
echo    监听端口: 8082
echo    Vue3前端访问: http://localhost:8082/api/
echo    连接Java服务器: localhost:8080
echo    日志文件: D:\business_system0\logs\cpp-backend.log
echo.

.\cpp-backend-server.exe

echo.
echo =====================================================
echo C++ Backend服务器已退出
echo =====================================================

pause