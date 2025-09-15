@echo off
echo 启动 Vue Web UI 开发服务器...
echo.

cd /d "d:\business_system0\web-ui"
echo 当前目录: %CD%
echo.

echo 检查 node_modules 是否存在...
if exist "node_modules" (
    echo ✓ node_modules 存在
) else (
    echo ✗ node_modules 不存在，正在安装依赖...
    npm install
)

echo.
echo 启动开发服务器...
npm run dev

pause