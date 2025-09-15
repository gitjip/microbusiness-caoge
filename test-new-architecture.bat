@echo off
chcp 65001 >nul
echo =======================================
echo   新架构连接测试脚本
echo =======================================
echo.

echo [测试1] 检查Java TCP服务器（端口8080）...
netstat -an | findstr ":8080" >nul
if errorlevel 1 (
    echo ✗ Java TCP服务器未启动（端口8080）
    echo   请先运行Java服务器
) else (
    echo ✓ Java TCP服务器正在运行（端口8080）
)

echo [测试2] 检查C++ Backend服务器（端口8082）...
netstat -an | findstr ":8082" >nul
if errorlevel 1 (
    echo ✗ C++ Backend服务器未启动（端口8082）
    echo   请先运行C++ Backend服务器
) else (
    echo ✓ C++ Backend服务器正在运行（端口8082）
)

echo [测试3] 检查Vue开发服务器（端口3000）...
netstat -an | findstr ":3000" >nul
if errorlevel 1 (
    echo ✗ Vue开发服务器未启动（端口3000）
    echo   请先运行Vue开发服务器
) else (
    echo ✓ Vue开发服务器正在运行（端口3000）
)

echo.
echo [API连接测试] 测试C++ Backend API响应...

rem 使用PowerShell进行HTTP测试
powershell -Command "try { $response = Invoke-WebRequest -Uri 'http://localhost:8082/api/test' -TimeoutSec 5; if ($response.StatusCode -eq 200) { Write-Host '✓ C++ Backend API响应正常' } else { Write-Host '⚠ C++ Backend API响应状态码:' $response.StatusCode } } catch { Write-Host '✗ C++ Backend API无响应或错误:' $_.Exception.Message }"

echo.
echo =======================================
echo 🔧 故障排除建议：
echo.
echo 如果Java TCP服务器未启动：
echo   cd java-server
echo   java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar
echo.
echo 如果C++ Backend服务器未启动：
echo   cd cpp-backend
echo   build-backend.bat
echo   start-backend.bat
echo.
echo 如果Vue服务器未启动：
echo   cd web-ui
echo   npm install
echo   npm run dev
echo.
echo 🚀 一键启动所有服务：
echo   双击运行 start-new-architecture.bat
echo =======================================

pause