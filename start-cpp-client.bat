@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - C++客户端启动脚本
echo ===================================
echo.

echo [1/3] 检查TCP Socket服务器...
echo 检查TCP服务器连接（localhost:8080）...
timeout /t 2 /nobreak >nul
netstat -an | findstr :8080 >nul 2>&1
if errorlevel 1 (
    echo ⚠ 警告: TCP Socket服务器（端口8080）可能未启动
    echo   请确保先启动Java TCP Socket服务器
    echo   运行: java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar
    echo.
    set /p continue="是否继续启动C++客户端？(y/n): "
    if /i not "%continue%"=="y" (
        echo 取消启动
        pause
        exit /b 1
    )
) else (
    echo ✓ TCP Socket服务器正在运行
)

echo [2/3] 检查C++客户端文件...
cd /d "d:\business_system0\cpp-client\build\Release"
if not exist "main.exe" (
    echo ✗ C++客户端可执行文件未找到
    echo   请先运行 build.bat 编译项目
    pause
    exit /b 1
)
echo ✓ C++客户端文件存在

echo [3/3] 启动C++客户端...
echo.
echo 🚀 正在启动C++桌面客户端...
echo    连接服务器: localhost:8080
echo    日志文件: D:\business_system0\logs\client.log
echo.

.\main.exe

echo.
echo =====================================================
echo C++客户端已退出
echo =====================================================
echo.
echo 📋 说明:
echo   - 客户端日志保存在: D:\business_system0\logs\client.log
echo   - 如遇连接问题，请确保TCP服务器正在运行
echo   - 测试账户: admin/admin123, manager1/manager123, user1/password123
echo.

pause