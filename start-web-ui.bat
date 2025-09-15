@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - Web UI 完整启动脚本
echo ===================================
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

if not exist "d:\business_system0\web-ui\package.json" (
    echo ✗ Vue项目文件未找到
    pause
    exit /b 1
)
echo ✓ Vue项目文件存在

echo [3/4] 启动 Java 服务器...
cd /d "d:\business_system0\java-server"

echo 启动TCP Socket服务器（为C++客户端提供服务）...
start "Java TCP Server" cmd /k "echo 启动TCP Socket服务器（端口8080）... && java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar"

echo 等待TCP服务器启动...
timeout /t 3 /nobreak >nul

echo 启动HTTP REST API服务器（为Vue前端提供服务）...
start "Java HTTP API Server" cmd /k "echo 启动HTTP REST API服务器（端口8081）... && java -cp target\micro-business-server-1.0.0-jar-with-dependencies.jar com.microbusiness.adapter.SimpleWebApiServer"

echo [4/5] 等待服务器启动并启动Vue前端...
echo 等待HTTP API服务器启动（10秒）...
timeout /t 10 /nobreak >nul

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

echo 启动Vue开发服务器...
start "Vue Web UI" cmd /k "echo 启动Vue开发服务器... && npm run dev"

echo [5/5] 启动C++客户端（可选）...
echo.
set /p start_cpp="是否启动C++客户端？(y/n，默认n): "
if /i "%start_cpp%"=="y" (
    echo 启动C++客户端...
    cd /d "d:\business_system0\cpp-client\build\Release"
    if exist "main.exe" (
        start "C++ Client" cmd /k "echo 启动C++客户端... && .\main.exe"
        echo ✓ C++客户端已启动
    ) else (
        echo ✗ C++客户端可执行文件未找到
        echo   请先运行 build.bat 编译项目
    )
) else (
    echo ✓ 跳过C++客户端启动
)

echo.
echo =====================================================
echo 启动完成！
echo.
echo 🚀 服务状态:
echo   TCP Socket服务器 (C++客户端): localhost:8080
echo   HTTP REST API服务器 (Vue前端): http://localhost:8081/api/
echo   Vue Web UI: http://localhost:3000
if /i "%start_cpp%"=="y" (
    echo   C++ Client: 已启动独立窗口
)
echo.
echo 📝 使用说明:
echo   1. 等待约30秒让所有服务完全启动
echo   2. 访问 http://localhost:3000 使用Web界面
echo   3. C++客户端窗口提供桌面界面
echo   4. 如遇问题请检查各窗口的日志信息
echo.
echo 🔧 故障排除:
echo   - 端口被占用: 关闭占用8080/8081或3000端口的程序
echo   - 启动失败: 检查Java和Node.js是否正确安装
echo   - C++客户端问题: 运行 build.bat 重新编译
echo   - API连接失败: 确认两个Java服务器都已正常启动
echo   - 依赖问题: 删除node_modules文件夹后重新运行
echo =====================================================
echo.

pause