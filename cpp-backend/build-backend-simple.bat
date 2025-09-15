@echo off
chcp 65001 >nul
echo ===================================
echo   C++ Backend 快速构建脚本
echo ===================================
echo.

echo [1/3] 检查环境...
where cmake >nul 2>&1
if errorlevel 1 (
    echo ✗ CMake 未找到，请安装CMake并添加到PATH
    echo   下载地址: https://cmake.org/download/
    pause
    exit /b 1
)
echo ✓ CMake 环境正常

where cl >nul 2>&1
if errorlevel 1 (
    echo ✗ Visual Studio 编译器未找到
    echo   请安装 Visual Studio 2019 或更高版本
    echo   或运行 Developer Command Prompt
    pause
    exit /b 1
)
echo ✓ Visual Studio 编译器正常

echo [2/3] 准备构建...
cd /d "%~dp0"
if not exist "build" mkdir build
cd build

echo [3/3] 构建项目...
echo 正在配置项目...

rem 首先尝试使用vcpkg
set VCPKG_TOOLCHAIN=%~dp0..\vcpkg\scripts\buildsystems\vcpkg.cmake
if exist "%VCPKG_TOOLCHAIN%" (
    echo 使用vcpkg工具链构建...
    cmake .. -DCMAKE_TOOLCHAIN_FILE="%VCPKG_TOOLCHAIN%" -A x64
) else (
    echo vcpkg未找到，尝试系统默认构建...
    cmake .. -A x64
)

if errorlevel 1 (
    echo ✗ CMake 配置失败
    echo.
    echo 故障排除建议:
    echo 1. 确保vcpkg已安装: ..\vcpkg\bootstrap-vcpkg.bat
    echo 2. 安装所需包: ..\vcpkg\vcpkg.exe install httplib jsoncpp spdlog
    echo 3. 或者手动安装依赖库
    pause
    exit /b 1
)

echo 正在编译...
cmake --build . --config Release

if errorlevel 1 (
    echo ✗ 编译失败
    echo.
    echo 常见问题解决:
    echo 1. 检查Visual Studio是否正确安装
    echo 2. 检查依赖库是否安装完整
    echo 3. 查看上方错误信息进行针对性修复
    pause
    exit /b 1
)

echo.
echo =====================================================
echo 🎉 构建成功！
echo.
echo 📁 输出文件:
if exist "bin\Release\cpp-backend-server.exe" (
    echo    ✓ %~dp0build\bin\Release\cpp-backend-server.exe
) else if exist "Release\cpp-backend-server.exe" (
    echo    ✓ %~dp0build\Release\cpp-backend-server.exe
) else (
    echo    ⚠️  可执行文件位置可能不同，请查找 cpp-backend-server.exe
)
echo.
echo 🚀 测试运行:
echo    1. 确保Java TCP服务器在端口8080运行
echo    2. 运行: .\cpp-backend-server.exe
echo    3. 访问: http://localhost:8082/api/
echo.
echo 📋 下一步:
echo    运行 start-new-architecture.bat 启动完整系统
echo =====================================================

pause