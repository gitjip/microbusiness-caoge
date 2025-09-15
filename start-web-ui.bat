@echo off
echo 正在启动微商系统 Web 版本...
echo.

echo [1/3] 启动 Java Web API 服务器...
cd /d "d:\business_system0\java-server"
start "Java Web API" cmd /k "java -jar target\micro-business-server-1.0.0-jar-with-dependencies.jar"
start "Java Web API" cmd /k "mvn exec:java -Dexec.mainClass=com.microbusiness.adapter.SimpleWebApiServer"

echo [2/3] 等待服务器启动...
timeout /t 5 /nobreak

echo [3/3] 启动 Vue 前端开发服务器...
cd /d "d:\business_system0\web-ui"
start "Vue Web UI" cmd /k "npm run dev"

echo.
echo =====================================================
echo 启动完成！
echo.
echo Java Web API: http://localhost:8080/api/
echo Vue Web UI:   http://localhost:3000
echo.
echo 请等待几秒钟让服务器完全启动，然后访问上述地址
echo =====================================================
echo.

pause