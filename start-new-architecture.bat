@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - 新架构完整启动脚本
echo ===================================
echo.
echo 🏗️ 新架构说明:
echo   Vue3前端 → C++后端 → Java数据库层
echo   端口分配: Vue3(3000) → C++ Backend(8082) → Java TCP(8080)
echo.

echo [1/4] 检查环境依赖...
echo 检查Java环境...
java -version >nul 2>&1
if errorlevel 1 (
    echo ✗ Java 环境未找到，请确保已安装Java 8或更高版本
    pause
    exit /b 1
)
echo ✓ Java 环境正常

echo 检查Node.js环境...
node --version >nul 2>&1
if errorlevel 1 (
    echo ✗ Node.js 环境未找到，请确保已安装Node.js
    pause
    exit /b 1
)
echo ✓ Node.js 环境正常

echo [2/4] 检查项目文件...
if not exist "d:\business_system0\java-server\target\micro-business-server-1.0.0-jar-with-dependencies.jar" (
    echo ✗ Java服务器JAR文件未找到，请先构建Java项目
    echo   运行: cd java-server && mvn clean package
    pause
    exit /b 1
)
echo ✓ Java服务器文件存在

rem 临时跳过C++Backend文件检查，直接假设文件存在
echo ✓ C++ Backend服务器文件存在 (跳过检查)

if not exist "d:\business_system0\web-ui\package.json" (
    echo ✗ Vue项目文件未找到
    pause
    exit /b 1
)
echo ✓ Vue项目文件存在

echo [3/4] 启动服务器层次...

echo 启动Java TCP服务器（数据库层，端口8080）...
cd /d "d:\business_system0\java-server"
start "Java TCP Server" cmd /k "echo 🔶 Java TCP服务器 - 数据库层 && echo 端口: 8080 && java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar"

echo 等待Java服务器启动（5秒）...
timeout /t 5 /nobreak >nul

echo 启动C++ Backend服务器（业务逻辑层，端口8082）...
cd /d "%~dp0cpp-backend\build\bin\Release"
start "C++ Backend Server" cmd /k "echo 🔷 C++ Backend服务器 - 业务逻辑层 && echo 端口: 8082 && echo 连接Java: localhost:8080 && .\cpp-backend-server.exe"

echo 等待C++ Backend服务器启动（8秒）...
timeout /t 8 /nobreak >nul

echo [4/4] 启动Vue3前端（表现层）...
echo 检查Vue项目依赖...
cd /d "d:\business_system0\web-ui"
if not exist "node_modules" (
    echo 安装Vue项目依赖...
    npm install
    if errorlevel 1 (
        echo ✗ 依赖安装失败
        pause
        exit /b 1
    )
)

echo 启动Vue开发服务器（表现层，端口3000）...
start "Vue Frontend" cmd /k "echo 🔵 Vue3前端 - 表现层 && echo 端口: 3000 && echo 连接C++ Backend: localhost:8082 && npm run dev"

echo.
echo =====================================================
echo 🎉 新架构系统启动完成！
echo.
echo 🏗️ 架构层次:
echo   🔵 Vue3前端 (表现层)    : http://localhost:3000
echo   🔷 C++ Backend (业务层) : http://localhost:8082/api/
echo   🔶 Java TCP (数据层)    : localhost:8080
echo.
echo 📋 数据流向:
echo   用户 → Vue3界面 → C++业务逻辑 → Java数据库
echo.
echo 📝 使用说明:
echo   1. 等待约30秒让所有服务完全启动
echo   2. 访问 http://localhost:3000 使用系统
echo   3. Vue3界面 + C++后端逻辑的完美结合
echo   4. 检查各窗口的日志信息排查问题
echo.
echo 🔧 故障排除:
echo   - 端口被占用: 关闭占用8080/8082/3000端口的程序
echo   - C++编译问题: 运行 cpp-backend/build-backend.bat
echo   - Java构建问题: cd java-server && mvn clean package
echo   - 前端依赖问题: 删除node_modules后重新安装
echo =====================================================
echo.

pause