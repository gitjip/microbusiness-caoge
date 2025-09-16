@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - C++客户端启动脚本
echo ===================================
echo.

echo [1/2] 启动Java服务器（后台运行）...
cd /d "d:\business_system0\java-server"
start "微商系统-Java服务器" java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar

echo [2/2] 等待服务器启动...
timeout /t 3 /nobreak >nul

echo 🚀 在新终端窗口中启动C++客户端...
cd /d "d:\business_system0\cpp-client\build\Release"
start "微商系统-C++客户端" cmd /k "echo 微商系统 - C++客户端 && echo. && .\main.exe && echo. && echo 客户端已退出，按任意键关闭窗口... && pause"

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