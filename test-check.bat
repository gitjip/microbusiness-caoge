@echo off
echo 当前目录: %CD%
echo 检查文件存在性...

if exist "cpp-backend\build\bin\Release\cpp-backend-server.exe" (
    echo ✓ 文件存在: cpp-backend\build\bin\Release\cpp-backend-server.exe
) else (
    echo ✗ 文件不存在: cpp-backend\build\bin\Release\cpp-backend-server.exe
)

dir cpp-backend\build\bin\Release\cpp-backend-server.exe
pause