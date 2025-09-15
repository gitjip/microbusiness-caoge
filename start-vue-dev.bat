@echo off
chcp 65001 >nul
echo ===================================
echo   微商系统 - Vue 开发服务器
echo ===================================
echo.

echo [1/3] 环境检查...
echo 检查Node.js环境...
node --version >nul 2>&1
if errorlevel 1 (
    echo ✗ Node.js 环境未找到
    echo   请从 https://nodejs.org/ 下载并安装Node.js
    pause
    exit /b 1
)

npm --version >nul 2>&1
if errorlevel 1 (
    echo ✗ npm 环境未找到
    pause
    exit /b 1
)

echo ✓ Node.js 和 npm 环境正常

echo [2/3] 项目检查和依赖安装...
cd /d "d:\business_system0\web-ui"
echo 当前目录: %CD%

if not exist "package.json" (
    echo ✗ package.json 文件未找到
    echo   请确保在正确的Vue项目目录中
    pause
    exit /b 1
)
echo ✓ package.json 存在

echo 检查 node_modules...
if exist "node_modules" (
    echo ✓ node_modules 存在
    
    echo 检查依赖是否是最新的...
    npm list >nul 2>&1
    if errorlevel 1 (
        echo ⚠ 依赖可能有问题，重新安装...
        rmdir /s /q node_modules 2>nul
        npm install
        if errorlevel 1 (
            echo ✗ 依赖安装失败
            pause
            exit /b 1
        )
    ) else (
        echo ✓ 依赖状态正常
    )
) else (
    echo ✗ node_modules 不存在，正在安装依赖...
    echo 这可能需要几分钟时间，请耐心等待...
    npm install
    if errorlevel 1 (
        echo ✗ 依赖安装失败
        echo   请检查网络连接或尝试使用国内镜像：
        echo   npm config set registry https://registry.npmmirror.com/
        pause
        exit /b 1
    )
    echo ✓ 依赖安装完成
)

echo [3/3] 启动开发服务器...
echo.
echo 🚀 正在启动Vue开发服务器...
echo    访问地址: http://localhost:3000
echo    停止服务: 按 Ctrl+C
echo.
npm run dev

echo.
echo =====================================================
echo Vue开发服务器已停止
echo =====================================================

pause