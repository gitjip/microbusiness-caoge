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
set "BUILD_DIR=%ROOT_DIR%build"

REM 清理并创建构建目录
if exist "%BUILD_DIR%" rmdir /s /q "%BUILD_DIR%"
mkdir "%BUILD_DIR%"
mkdir "%BUILD_DIR%\java-server"
mkdir "%BUILD_DIR%\cpp-client"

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

REM 复制JAR文件到构建目录
if exist "target\micro-business-server-1.0.0.jar" (
    copy "target\micro-business-server-1.0.0.jar" "%BUILD_DIR%\java-server\micro-business-server.jar"
    call :log_info "Java服务端构建成功: %BUILD_DIR%\java-server\micro-business-server.jar"
) else if exist "target\micro-business-server-1.0.0-jar-with-dependencies.jar" (
    copy "target\micro-business-server-1.0.0-jar-with-dependencies.jar" "%BUILD_DIR%\java-server\micro-business-server.jar"
    call :log_info "Java服务端构建成功: %BUILD_DIR%\java-server\micro-business-server.jar"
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

REM 复制可执行文件到构建目录
if exist "Release\MicroBusinessClient.exe" (
    copy "Release\MicroBusinessClient.exe" "%BUILD_DIR%\cpp-client\MicroBusinessClient.exe"
    call :log_info "C++客户端构建成功: %BUILD_DIR%\cpp-client\MicroBusinessClient.exe"
) else if exist "MicroBusinessClient.exe" (
    copy "MicroBusinessClient.exe" "%BUILD_DIR%\cpp-client\MicroBusinessClient.exe"
    call :log_info "C++客户端构建成功: %BUILD_DIR%\cpp-client\MicroBusinessClient.exe"
) else if exist "MicroBusinessClient" (
    copy "MicroBusinessClient" "%BUILD_DIR%\cpp-client\MicroBusinessClient"
    call :log_info "C++客户端构建成功: %BUILD_DIR%\cpp-client\MicroBusinessClient"
) else (
    call :log_warn "C++客户端构建失败，可执行文件未找到"
)

:build_complete
cd /d "%ROOT_DIR%"

call :log_info "微商系统构建完成!"
call :log_info "构建输出目录: %BUILD_DIR%"
call :log_info "目录结构:"
call :log_info "  build/"
call :log_info "  ├── java-server/"
call :log_info "  │   └── micro-business-server.jar"
call :log_info "  └── cpp-client/"
call :log_info "      └── MicroBusinessClient.exe"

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