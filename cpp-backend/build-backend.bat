@echo off
chcp 65001 >nul
echo ===================================
echo   C++ Backend 构建脚本
echo ===================================
echo.

echo [1/4] 检查环境...
where cmake >nul 2>&1
if errorlevel 1 (
    echo ✗ CMake 未找到，请确保已安装CMake并添加到PATH
    echo   下载地址: https://cmake.org/download/
    pause
    exit /b 1
)
echo ✓ CMake 环境正常

rem 检查Visual Studio编译器
where cl >nul 2>&1
if errorlevel 1 (
    echo ⚠️  Visual Studio编译器未在PATH中找到
    echo   如果您使用的是Visual Studio，请运行Developer Command Prompt
    echo   或者确保Visual Studio Build Tools已正确安装
)

echo [2/4] 创建构建目录...
cd /d "%~dp0"
if not exist "build" mkdir build
cd build

echo [3/4] 配置项目...

rem 检查vcpkg工具链文件
set VCPKG_TOOLCHAIN=%~dp0..\vcpkg\scripts\buildsystems\vcpkg.cmake
if not exist "%VCPKG_TOOLCHAIN%" (
    echo ✗ vcpkg 工具链文件未找到: %VCPKG_TOOLCHAIN%
    echo   请确保vcpkg已正确安装并位于项目根目录
    pause
    exit /b 1
)

echo 使用vcpkg工具链: %VCPKG_TOOLCHAIN%
cmake .. -DCMAKE_TOOLCHAIN_FILE="%VCPKG_TOOLCHAIN%" -A x64
if errorlevel 1 (
    echo ✗ CMake 配置失败
    pause
    exit /b 1
)
echo ✓ 项目配置完成

echo [4/4] 编译项目...
cmake --build . --config Release
if errorlevel 1 (
    echo ✗ 编译失败
    pause
    exit /b 1
)
echo ✓ 编译完成

echo.
echo =====================================================
echo 🎉 构建完成！
echo.
echo 🎯 可执行文件检查:
if exist "bin\Release\cpp-backend-server.exe" (
    echo    ✓ %~dp0build\bin\Release\cpp-backend-server.exe
    echo    输出目录: bin\Release\
) else if exist "Release\cpp-backend-server.exe" (
    echo    ✓ %~dp0build\Release\cpp-backend-server.exe  
    echo    输出目录: Release\
) else (
    echo    ⚠️  可执行文件未在预期位置找到
    echo    请查找 cpp-backend-server.exe 文件
    dir /s cpp-backend-server.exe 2>nul
)
echo.
echo � 启动说明:
echo    1. 确保Java TCP服务器运行在端口8080
echo    2. 运行可执行文件启动C++ Backend
echo    3. Vue3前端将访问: http://localhost:8082/api/
echo.
echo 📝 构建信息:
echo    - 构建目录: %~dp0build\
echo    - 配置: Release
echo    - 架构: x64
echo    - 依赖: vcpkg (httplib, jsoncpp, spdlog)
echo =====================================================

pause