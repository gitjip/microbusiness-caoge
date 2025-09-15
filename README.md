# 微商系统 (MicroBusiness System)

一个支持多端接入的现代化电子商务系统，采用**三层架构设计**，提供Web端和桌面端完整的购物体验，包括用户管理、商品管理、购物车、订单处理、促销策略和管理员功能。

## 🚀 系统特色

### 🏗️ 新架构优势（推荐）
- **三层分离**: Vue3前端 + C++ Backend + Java数据库层
- **高性能**: C++业务逻辑处理，响应更快
- **现代化**: Vue3 + Element Plus现代化Web界面
- **可维护**: 职责分明，代码组织清晰

### 🔗 多端支持
- **Web UI**: Vue 3 + Element Plus现代化Web界面
- **桌面客户端**: C++跨平台桌面应用（兼容模式）
- **三协议支持**: Vue↔C++ HTTP API + C++↔Java TCP + Java HTTP REST（兼容）

### 🛡️ 完整的用户角色系统
- **USER**: 普通用户，购物和订单管理
- **MANAGER**: 管理员，促销策略设置
- **ADMIN**: 超级管理员，完全管理权限

### 🎯 丰富的管理功能
- 📊 实时数据统计和用户行为分析
- 🎫 灵活的促销策略管理
- 👥 用户管理和权限控制
- 📦 商品管理和库存控制

## � 快速开始

### 1. 数据库准备
```bash
# 创建数据库
mysql -u root -p
CREATE DATABASE micro_business;

# 导入数据
mysql -u root -p micro_business < database-scripts/init_database.sql
mysql -u root -p micro_business < database-scripts/sample_data.sql
```

### 2. 启动后端服务
```bash
# 编译Java项目
cd java-server
mvn clean package

# 启动HTTP API服务器 (Web UI使用)
java -cp target/micro-business-server-1.0.0-jar-with-dependencies.jar com.microbusiness.adapter.SimpleWebApiServer

# 启动TCP协议服务器 (C++客户端使用)
java -cp target/micro-business-server-1.0.0-jar-with-dependencies.jar com.microbusiness.server.MicroBusinessServer
```

### 3. 启动Web UI
```bash
cd web-ui
npm install
npm run dev
# 访问 http://localhost:3001
```

### 4. 编译C++客户端
```bash
cd cpp-client
mkdir build && cd build
cmake ..
make
./main
```

## 🌐 Web UI界面

### 用户界面
- **登录/注册**: 用户认证和账户创建
- **商品浏览**: 分类浏览、搜索、详情查看
- **购物车**: 添加、修改、删除商品
- **个人中心**: 订单历史、个人信息

### 管理员面板
- **数据统计**: 用户量、商品统计、订单分析
- **用户管理**: 用户列表、登录统计、权限管理
- **商品管理**: 商品信息、库存管理
- **系统监控**: 实时状态、性能指标

## 🖥️ C++桌面客户端

### 功能特性
- TCP协议通信
- 本地数据缓存
- 完整购物流程
- 管理员功能
- 选择性结算

### 管理员专有功能
- 设置全场折扣策略
- 设置满减策略  
- 设置第二件半价策略
- 清除促销策略
- 查询促销信息
- 获取数据库统计
- 用户管理功能

## 🏗️ 系统架构

### 🆕 新架构（推荐）- 三层分离设计

```
┌─────────────────┐  HTTP API  ┌──────────────────┐  TCP连接  ┌──────────────────┐
│   Vue 3 Web UI  │ ◄─────────► │  C++ Backend     │ ◄────────► │ MicroBusinessServer │
│   (Port 3000)   │            │   (Port 8082)    │            │   (Port 8080)    │
└─────────────────┘            └──────────────────┘            └──────────────────┘
                                                                         │
                                                               ┌────────────────────┐
                                                               │   共享业务服务层    │
                                                               │    MySQL数据库     │
                                                               └────────────────────┘
```

**架构特点：**
- 🔵 **Vue3前端** (3000): 现代化用户界面，专注表现层
- 🔷 **C++ Backend** (8082): **HTTP API适配器**，复用MicroBusinessClient业务逻辑
  - 核心设计：HttpApiServer + MicroBusinessClient（代码复用）
  - 功能定位：HTTP ↔ TCP协议转换，为Vue3提供RESTful API
- 🔶 **Java TCP服务器** (8080): 数据库访问层，统一数据管理

### 🔄 原架构（兼容模式）- 双客户端并行

```
┌─────────────────┐  HTTP API  ┌──────────────────┐
│   Vue 3 Web UI  │ ◄─────────► │ SimpleWebApiServer │
│   (Port 3000)   │            │   (Port 8081)    │
└─────────────────┘            └──────────────────┘
                                         │
┌─────────────────┐   TCP协议   ┌──────────────────┐
│  C++桌面客户端  │ ◄─────────► │ MicroBusinessServer │
│                 │            │   (Port 8080)    │
└─────────────────┘            └──────────────────┘
                                         │
                               ┌────────────────────┐
                               │   共享业务服务层    │
                               │    MySQL数据库     │
                               └────────────────────┘
```

**兼容特点：**
- 🌐 **Vue3前端** (3000): 通过HTTP API (8081) 连接Java服务器
- 🖥️ **C++桌面客户端**: 通过TCP协议 (8080) 连接Java服务器
- 📊 **Java双服务器**: HTTP API服务器 + TCP Socket服务器

## 📦 技术栈

### 🆕 新架构技术栈

#### 前端技术
- **Vue 3.4.29**: 渐进式JavaScript框架
- **Element Plus 2.7.6**: Vue 3组件库  
- **Vite 5.3.1**: 现代化构建工具
- **Pinia 2.1.7**: Vue状态管理
- **Vue Router 4.3.3**: 路由管理

#### C++ Backend技术

- **C++17**: 现代C++标准
- **httplib**: 轻量级HTTP服务器库
- **jsoncpp**: JSON数据处理
- **spdlog**: 高性能日志库
- **CMake**: 跨平台构建系统
- **MicroBusinessClient复用**: 业务逻辑代码复用，避免重复开发

#### 后端数据层技术
- **Java 11+**: 核心开发语言
- **Hibernate 5.6**: ORM框架
- **MySQL 8.0**: 关系型数据库
- **Maven**: 项目构建工具
- **Log4j2**: 日志管理

### 🔄 原架构技术栈（兼容）

#### 桌面客户端
- **C++11**: 系统级编程语言
- **CMake**: 跨平台构建系统
- **TCP Socket**: 网络通信

## 📁 项目结构

```
business-system0/
├── web-ui/                               # Vue 3 Web界面
│   ├── src/
│   │   ├── views/                        # 页面组件
│   │   │   ├── Login.vue                 # 登录页面
│   │   │   ├── Register.vue              # 注册页面
│   │   │   ├── Home.vue                  # 首页
│   │   │   ├── Products.vue              # 商品页面
│   │   │   ├── Cart.vue                  # 购物车页面
│   │   │   └── AdminDashboard.vue        # 管理员面板
│   │   ├── stores/                       # Pinia状态管理
│   │   ├── services/                     # API服务
│   │   └── router/                       # 路由配置
│   ├── package.json
│   └── vite.config.js
├── java-server/                          # Java服务端
│   ├── src/main/java/com/microbusiness/
│   │   ├── adapter/
│   │   │   └── SimpleWebApiServer.java   # HTTP API服务器
│   │   ├── server/
│   │   │   └── MicroBusinessServer.java  # TCP协议服务器
│   │   ├── service/                      # 业务服务层
│   │   ├── dao/                          # 数据访问层
│   │   ├── model/                        # 数据模型
│   │   └── strategy/                     # 促销策略
│   └── pom.xml
├── cpp-client/                           # C++桌面客户端
│   ├── src/
│   │   └── MicroBusinessClient.cpp
│   ├── include/
│   │   └── MicroBusinessClient.h
│   └── CMakeLists.txt
├── database-scripts/                     # 数据库脚本
│   ├── init_database.sql
│   └── sample_data.sql
├── docs/                                 # 项目文档
│   ├── API文档.md
│   ├── 架构设计.md
│   ├── 部署指南.md
│   ├── Web UI部署指南.md
│   └── 管理员功能说明.md
└── config/                               # 配置文件
    ├── server-config.properties
    └── client-config.properties
```

## 🔐 测试账户

### Web UI登录
- **超级管理员**: admin / admin123
- **管理员**: manager1 / manager123
- **普通用户**: user1 / password123

### C++客户端登录
相同的账户体系，支持所有功能测试

## 📖 文档导航

### 核心文档
- [📋 API文档](docs/API文档.md) - HTTP REST API和TCP协议详细说明
- [🏗️ 架构设计](docs/架构设计.md) - 系统架构和技术设计
- [🚀 部署指南](docs/部署指南.md) - 完整的系统部署流程
- [🌐 Web UI部署指南](docs/Web UI部署指南.md) - Vue 3前端部署

### 管理员功能
- [👑 管理员功能说明](docs/管理员管理系统功能说明.md) - 管理员功能详细介绍
- [🧪 管理员功能测试指南](docs/管理员功能测试指南.md) - 功能测试说明
- [💻 C++客户端管理员功能](docs/C++客户端管理员功能使用说明.md) - 桌面端管理功能

### 特色功能
- [🛒 选择性结算功能](docs/选择性结算功能说明.md) - 购物车选择性结算
- [📡 协议说明](docs/协议说明.md) - 通信协议详细规范
- [📊 客户端日志说明](docs/客户端日志精简说明.md) - 日志系统说明

## 🔧 开发工具

### 推荐IDE
- **前端**: VS Code + Vue Language Features
- **后端**: IntelliJ IDEA / Eclipse
- **C++**: Visual Studio / CLion / VS Code

### 开发环境配置
```bash
# Node.js环境
node --version  # >= 18.0.0
npm --version   # >= 9.0.0

# Java环境  
java --version  # >= 11
mvn --version   # >= 3.6

# 数据库
mysql --version # >= 8.0
```

## 🤝 贡献指南

1. Fork项目
2. 创建功能分支: `git checkout -b feature/AmazingFeature`
3. 提交更改: `git commit -m 'Add AmazingFeature'`
4. 推送到分支: `git push origin feature/AmazingFeature`
5. 开启Pull Request

## 📄 许可证

本项目采用MIT许可证 - 查看 [LICENSE](LICENSE) 文件了解详情

## 🆘 问题反馈

如遇到问题或有功能建议，请通过以下方式联系：

- 📧 邮件: project@example.com
- 🐛 Issue: 在GitHub仓库提交Issue
- 💬 讨论: 使用GitHub Discussions

## 🔮 未来规划

- [ ] 移动端App开发 (React Native/Flutter)
- [ ] 微服务架构拆分
- [ ] 容器化部署 (Docker/Kubernetes)
- [ ] 云原生支持 (AWS/Azure/阿里云)
- [ ] 实时通知系统 (WebSocket)
- [ ] 支付集成 (支付宝/微信支付)
- [ ] 数据分析和报表系统
- [ ] 多语言国际化支持

---

🎉 **感谢使用微商系统！** 如果觉得项目有用，请给我们一个 ⭐️
├── database-scripts/                     # 数据库脚本
│   ├── init_database.sql
│   └── sample_data.sql
├── docs/                                 # 项目文档
│   ├── 架构设计.md
│   ├── 协议说明.md
│   ├── API文档.md
│   └── 部署指南.md
├── config/                               # 配置文件
│   ├── server-config.properties
│   └── client-config.properties
├── lib/                                  # 依赖库
│   ├── hibernate/
│   │   ├── hibernate-core-5.6.0.Final.jar
│   │   └── ...
│   ├── mysql/
│   │   └── mysql-connector-java-8.0.27.jar
│   └── logging/
│       ├── log4j-core-2.17.1.jar
│       └── log4j-api-2.17.1.jar
├── build/                                # 构建输出
│   ├── java-server/
│   │   └── micro-business-server.jar
│   └── cpp-client/
│       └── MicroBusinessClient.exe
├── logs/                                 # 日志文件
│   ├── server.log
│   └── client.log
└── README.md                             # 项目总说明

## 快速开始

1. 初始化数据库：
   - 执行 `database-scripts/init_database.sql` 和 `database-scripts/sample_data.sql`
2. 配置服务端和客户端：
   - 修改 `config/server-config.properties` 和 `config/client-config.properties`
3. 构建并运行服务端：
   - 进入 `java-server/`，使用 Maven 构建，生成 `build/java-server/micro-business-server.jar`
4. 构建并运行客户端：
   - 进入 `cpp-client/`，使用 CMake 或 g++ 构建，生成 `build/cpp-client/MicroBusinessClient.exe`

## 文档

- 架构设计：`docs/架构设计.md`
- 协议说明：`docs/协议说明.md`
- API 文档：`docs/API文档.md`
- 部署指南：`docs/部署指南.md`

## 依赖

- Java 11+
- Maven 3.6+
- C++17 支持的编译器
- MySQL 8.0+
- Hibernate, MySQL Connector/J, Log4j
