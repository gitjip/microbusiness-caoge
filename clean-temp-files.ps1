# 清理无用文件的PowerShell脚本
# 兼容PowerShell和cmd的版本

Write-Host "=======================================" -ForegroundColor Cyan
Write-Host "   微商系统 - 清理无用文件脚本" -ForegroundColor Yellow
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host ""

Write-Host "[1/7] 清理vcpkg构建缓存..." -ForegroundColor Green
Write-Host "删除vcpkg下载缓存..."
Remove-Item "vcpkg\downloads\*.zip" -Force -ErrorAction SilentlyContinue
Remove-Item "vcpkg\downloads\*.7z" -Force -ErrorAction SilentlyContinue  
Remove-Item "vcpkg\downloads\*.exe" -Force -ErrorAction SilentlyContinue
Remove-Item "vcpkg\downloads\*.tar.gz" -Force -ErrorAction SilentlyContinue
Remove-Item "vcpkg\downloads\*.zst" -Force -ErrorAction SilentlyContinue

Write-Host "清理vcpkg构建临时文件..."
if (Test-Path "vcpkg\buildtrees") {
    Get-ChildItem "vcpkg\buildtrees" -Directory | ForEach-Object {
        Remove-Item "$($_.FullName)\src" -Recurse -Force -ErrorAction SilentlyContinue
        Remove-Item "$($_.FullName)\*.log" -Force -ErrorAction SilentlyContinue
    }
}

Write-Host "[2/7] 清理Java项目构建缓存..." -ForegroundColor Green
Remove-Item "java-server\target\classes" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "java-server\target\generated-sources" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "java-server\target\generated-test-sources" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "java-server\target\maven-archiver" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "java-server\target\maven-status" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "java-server\target\archive-tmp" -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "[3/7] 清理C++项目构建缓存..." -ForegroundColor Green
Remove-Item "cpp-client\build\CMakeFiles" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "cpp-client\build\main.dir" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "cpp-client\build\x64" -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "[4/7] 清理前端项目缓存..." -ForegroundColor Green
Remove-Item "web-ui\node_modules\.cache" -Recurse -Force -ErrorAction SilentlyContinue
Remove-Item "web-ui\dist" -Recurse -Force -ErrorAction SilentlyContinue

Write-Host "[5/7] 清理日志文件..." -ForegroundColor Green
if (-not (Test-Path "logs\backup")) {
    New-Item -ItemType Directory -Path "logs\backup" -Force | Out-Null
    Write-Host "创建日志备份目录..."
}
if (Test-Path "logs\*.log") {
    Write-Host "备份重要日志..."
    Copy-Item "logs\*.log" "logs\backup\" -ErrorAction SilentlyContinue
    Write-Host "清理当前日志..."
    Remove-Item "logs\*.log" -Force -ErrorAction SilentlyContinue
}

Write-Host "[6/7] 清理Visual Studio临时文件..." -ForegroundColor Green
Get-ChildItem -Path . -Recurse -Filter "*.vcxproj.user" | Remove-Item -Force -ErrorAction SilentlyContinue

Write-Host "[7/7] 清理其他临时文件..." -ForegroundColor Green
Get-ChildItem -Path . -Recurse -Filter "*.tmp" | Remove-Item -Force -ErrorAction SilentlyContinue
Get-ChildItem -Path . -Recurse -Filter "*.bak" | Remove-Item -Force -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "=======================================" -ForegroundColor Cyan
Write-Host "✅ 清理完成！" -ForegroundColor Green
Write-Host ""
Write-Host "📊 已清理的内容：" -ForegroundColor Yellow
Write-Host "  🗂️ vcpkg下载缓存和构建临时文件" -ForegroundColor White
Write-Host "  🗂️ Java Maven构建缓存" -ForegroundColor White
Write-Host "  🗂️ C++ CMake构建缓存" -ForegroundColor White
Write-Host "  🗂️ 前端构建缓存" -ForegroundColor White
Write-Host "  🗂️ 日志文件（已备份到logs/backup）" -ForegroundColor White
Write-Host "  🗂️ Visual Studio用户配置文件" -ForegroundColor White
Write-Host "  🗂️ 其他临时文件" -ForegroundColor White
Write-Host ""
Write-Host "🔧 保留的重要文件：" -ForegroundColor Yellow
Write-Host "  ✓ Java编译后的JAR文件" -ForegroundColor Green
Write-Host "  ✓ C++可执行文件" -ForegroundColor Green
Write-Host "  ✓ 前端node_modules（仅清理缓存）" -ForegroundColor Green
Write-Host "  ✓ vcpkg已安装的库" -ForegroundColor Green
Write-Host "=======================================" -ForegroundColor Cyan

# 显示清理后的磁盘空间信息
Write-Host ""
Write-Host "📊 清理统计：" -ForegroundColor Yellow
$projectSize = (Get-ChildItem -Path . -Recurse | Measure-Object -Property Length -Sum).Sum / 1MB
Write-Host "  项目当前大小: $([math]::Round($projectSize, 2)) MB" -ForegroundColor White

Read-Host "按Enter键继续..."