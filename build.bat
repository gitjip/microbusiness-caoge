@echo off
REM 微商系统构建脚本 (Windows版本)

setlocal enabledelayedexpansion

REM 设置颜色
for /F "tokens=1,2 delims=#" %%a in ('"prompt #$H#$E# & echo on & for %%b in (1) do rem"') do (
  set "DEL=%%a"
)

set "RED=%DEL%[31m"
set "GREEN=%DEL%[32m"
set "YELLOW=%DEL%[33m"
set "BLUE=%DEL%[34m"
set "RESET=%DEL%[0m"

REM 日志函数
call :log_info "开始构建微商系统..."

REM 项目根目录
set "ROOT_DIR=%~dp0"
set "JAVA_SERVER_DIR=%ROOT_DIR%java-server"
set "CPP_CLIENT_DIR=%ROOT_DIR%cpp-client"

REM 构建Java服务端
call :log_info "构建Java服务端..."
cd /d "%JAVA_SERVER_DIR%"

REM 检查Maven是否可用
where mvn >nul 2>nul
if errorlevel 1 (
    call :log_error "Maven未找到，请安装Maven后重试"
    exit /b 1
)

REM 清理并打包
call mvn clean package -DskipTests

REM 检查构建结果
if exist "target\micro-business-server-1.0.0.jar" (
    call :log_info "Java服务端构建成功: target\micro-business-server-1.0.0.jar"
) else if exist "target\micro-business-server-1.0.0-jar-with-dependencies.jar" (
    call :log_info "Java服务端构建成功: target\micro-business-server-1.0.0-jar-with-dependencies.jar"
) else (
    call :log_error "Java服务端构建失败，JAR文件未找到"
    exit /b 1
)

REM 构建C++客户端
call :log_info "构建C++客户端..."
cd /d "%CPP_CLIENT_DIR%"

REM 检查CMake是否可用
where cmake >nul 2>nul
if errorlevel 1 (
    call :log_warn "CMake未找到，跳过C++客户端构建"
    goto :build_complete
)

REM 创建构建目录
if exist "build" rmdir /s /q "build"
mkdir "build"
cd build

REM 运行CMake
call cmake ..
if errorlevel 1 (
    call :log_error "CMake配置失败"
    cd /d "%ROOT_DIR%"
    goto :build_complete
)

REM 使用CMake构建
call cmake --build . --config Release
if errorlevel 1 (
    call :log_warn "CMake构建失败，尝试使用make命令"
    REM 尝试使用make命令
    where mingw32-make >nul 2>nul
    if not errorlevel 1 (
        call mingw32-make
    ) else (
        where make >nul 2>nul
        if not errorlevel 1 (
            call make
        ) else (
            call :log_warn "未找到make命令，跳过C++客户端构建"
            cd /d "%ROOT_DIR%"
            goto :build_complete
        )
    )
)

REM 检查构建结果
if exist "Release\main.exe" (
    call :log_info "C++客户端构建成功: Release\main.exe"
) else if exist "main.exe" (
    call :log_info "C++客户端构建成功: main.exe"
) else if exist "main" (
    call :log_info "C++客户端构建成功: main"
) else (
    call :log_warn "C++客户端构建失败，可执行文件未找到"
)

:build_complete
cd /d "%ROOT_DIR%"

call :log_info "微商系统构建完成!"

pause
endlocal
exit /b 0

REM 日志函数
:log_info
echo %GREEN%[INFO] %RESET%%~1
exit /b

:log_warn
echo %YELLOW%[WARN] %RESET%%~1
exit /b

:log_error
echo %RED%[ERROR] %RESET%%~1
exit /b