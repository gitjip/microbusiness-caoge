# 微商系统 - C++客户端

## 项目简介

微商系统的C++客户端是一个功能完整的购物应用程序，支持商品浏览、购物车管理、订单处理以及**管理员促销策略管理**等功能。

## 🆕 新增功能：管理员控制面板

### 管理员功能
- 🎯 **设置全场折扣策略** - 支持全商品折扣优惠
- 💰 **设置满减策略** - 支持满额减免优惠  
- 🛍️ **设置第二件半价策略** - 支持多件商品递增优惠
- ❌ **清除促销策略** - 一键清除所有促销活动
- 📊 **查询促销信息** - 实时查看当前促销状态

### 测试账户
- **管理员**: admin / admin123
- **经理**: manager1 / manager123
- **普通用户**: user1 / password123

## 功能特性

### 普通用户功能
- **用户管理**: 用户注册、登录、注销
- **商品浏览**: 查看商品列表、按分类浏览
- **购物车管理**: 添加商品、修改数量、移除商品
- **订单处理**: 全部结算、选择性结算
- **实时促销**: 自动应用当前生效的促销策略

### 管理员功能
- **促销策略设置**: 动态设置各种促销策略
- **权限验证**: 自动检测和验证管理员权限
- **实时生效**: 促销策略设置后立即对所有用户生效
- **操作日志**: 完整记录所有管理员操作

## 编译和运行

### 环境要求
- C++17 支持的编译器（推荐 GCC 7+ 或 MSVC 2017+）
- CMake 3.10+
- vcpkg 包管理器（用于依赖管理）
- Windows 10+ / Linux / macOS

### 依赖库
- **jsoncpp**: JSON数据解析
- **spdlog**: 日志记录
- **fmt**: 字符串格式化（spdlog依赖）

### Windows 编译（推荐）

1. **安装vcpkg并配置依赖**
   ```bash
   # 如果还没有vcpkg，先安装
   git clone https://github.com/Microsoft/vcpkg.git
   cd vcpkg
   .\bootstrap-vcpkg.bat
   
   # 安装依赖
   .\vcpkg.exe install jsoncpp:x64-windows
   .\vcpkg.exe install spdlog:x64-windows
   .\vcpkg.exe install fmt:x64-windows
   ```

2. **编译项目**
   ```bash
   cd cpp-client
   mkdir build && cd build
   
   # 使用vcpkg工具链
   cmake .. -DCMAKE_TOOLCHAIN_FILE=../../vcpkg/scripts/buildsystems/vcpkg.cmake
   cmake --build . --config Release
   ```

3. **运行程序**
   ```bash
   # 在build目录下
   .\Release\MicroBusinessClient.exe
   ```

### Linux/macOS 编译

1. **安装依赖**
   ```bash
   # Ubuntu/Debian
   sudo apt-get install libjsoncpp-dev libspdlog-dev libfmt-dev
   
   # macOS (使用Homebrew)
   brew install jsoncpp spdlog fmt
   ```

2. **编译项目**
   ```bash
   cd cpp-client
   mkdir build && cd build
   cmake ..
   make -j$(nproc)
   ```

3. **运行程序**
   ```bash
   ./MicroBusinessClient
   ```

## 使用方法

### 启动客户端
1. 确保Java服务端已启动（默认端口8080）
2. 运行客户端程序
3. 根据菜单提示进行操作

### 普通用户流程
1. **注册/登录** - 创建账户或使用现有账户登录
2. **浏览商品** - 查看可购买的商品列表
3. **管理购物车** - 添加商品、修改数量
4. **结算订单** - 选择全部结算或选择性结算

### 管理员流程
1. **管理员登录** - 使用admin或manager1账户登录
2. **进入控制面板** - 选择"管理员控制面板"菜单
3. **设置促销策略** - 根据需要设置各种促销活动
4. **验证效果** - 可切换到普通用户测试促销效果

## 日志系统

### 日志配置
- **文件位置**: `D:/business_system0/logs/client.log`
- **滚动策略**: 最大5MB，保留3个文件
- **日志级别**: DEBUG、INFO、WARN、ERROR

### 日志内容
- 用户操作记录
- 网络通信日志
- 管理员操作审计
- 错误和异常信息

## 项目结构

```
cpp-client/
├── include/
│   └── MicroBusinessClient.h      # 客户端头文件
├── src/
│   ├── main.cpp                   # 主程序入口
│   └── MicroBusinessClient.cpp    # 客户端实现
├── build/                         # 编译输出目录
├── CMakeLists.txt                 # CMake构建脚本
└── README.md                      # 本文档
```

## 网络协议

客户端支持完整的微商系统通信协议：

### 基础协议（1001-1011）
- 商品管理、购物车、订单处理

### 管理员协议（1012-1016）
- 1012: 设置全场折扣
- 1013: 设置满减策略  
- 1014: 设置第二件半价
- 1015: 清除促销策略
- 1016: 获取促销信息

## 故障排除

### 常见问题

1. **编译错误**
   - 确保安装了所有依赖库
   - 检查CMake版本和编译器版本
   - Windows下推荐使用vcpkg管理依赖

2. **连接服务器失败**
   - 确认Java服务端已启动
   - 检查服务器地址和端口（默认localhost:8080）
   - 确认防火墙设置允许连接

3. **管理员功能无法使用**
   - 确认使用管理员账户登录
   - 检查网络连接状态
   - 查看客户端日志了解具体错误

4. **日志文件无法创建**
   - 确保有写入D:/business_system0/logs/目录的权限
   - 手动创建logs目录
   - 检查磁盘空间

### 调试建议

1. **启用详细日志**
   - 修改日志级别为DEBUG
   - 查看完整的网络通信过程

2. **使用网络工具**
   - 使用telnet测试服务器连接
   - 使用Wireshark分析网络数据包

3. **检查服务端日志**
   - 对比客户端和服务端日志
   - 确认请求是否正确到达服务端

## 开发说明

### 代码结构
- **MicroBusinessClient.h**: 定义所有数据结构和接口
- **MicroBusinessClient.cpp**: 实现网络通信和协议处理
- **main.cpp**: 实现用户界面和主要业务流程

### 关键组件
- **网络通信**: TCP Socket连接和数据收发
- **协议解析**: 自定义文本协议的编码解码
- **JSON处理**: 使用jsoncpp解析服务端数据
- **日志系统**: 使用spdlog记录操作日志

### 扩展指南
1. 添加新功能需要同时修改头文件和实现文件
2. 新的协议需要在服务端和客户端同步实现
3. 界面修改主要在main.cpp中进行
4. 建议为新功能添加对应的日志记录

## 许可证

本项目是微商系统的一部分，遵循项目整体的许可证协议。

## 技术支持

如有问题或建议，请参考：
- 项目文档：`docs/`目录下的相关文档
- 管理员功能说明：`docs/C++客户端管理员功能使用说明.md`
- 服务端接口文档：`docs/协议说明.md`