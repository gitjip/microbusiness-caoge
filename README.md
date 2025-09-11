# micro-business-system 项目总说明

本项目包含一个 Java 服务端和一个 C++ 客户端，支持微型商业系统的基本功能，包括用户管理、商品管理、购物车、订单处理、促销策略、**管理员管理系统**等。

## 🆕 新增功能：管理员管理系统

系统现已支持完整的管理员管理功能：

### 用户角色系统
- **USER**: 普通用户，进行购物操作
- **MANAGER**: 管理员，可设置促销策略  
- **ADMIN**: 超级管理员，拥有完全管理权限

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

### 快速验证
运行管理员功能测试脚本：
- Windows: `test_admin_functions.bat`
- Linux/Mac: `bash test_admin_functions.sh`

详细说明请参考：
- [`docs/管理员管理系统功能说明.md`](docs/管理员管理系统功能说明.md)
- [`docs/管理员功能测试指南.md`](docs/管理员功能测试指南.md)

## 目录结构

- `java-server/`：Java 服务端源码及相关资源
- `cpp-client/`：C++ 客户端源码及相关资源
- `database-scripts/`：数据库初始化及示例数据脚本
- `docs/`：项目相关文档
- `config/`：服务端与客户端配置文件
- `lib/`：依赖库（Hibernate、MySQL Connector、Log4j 等）
- `build/`：编译输出目录
- `logs/`：运行日志

business-system/
├── java-server/                          # Java服务端
│   ├── src/
│   │   └── main/
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── microbusiness/
│   │       │           ├── MicroBusinessServer.java
│   │       │           ├── server/
│   │       │           │   ├── ClientHandler.java
│   │       │           │   └── SessionManager.java
│   │       │           ├── dao/
│   │       │           │   ├── ProductDAO.java
│   │       │           │   ├── UserDAO.java
│   │       │           │   └── OrderDAO.java
│   │       │           ├── model/
│   │       │           │   ├── Product.java
│   │       │           │   ├── User.java
│   │       │           │   ├── CartItem.java
│   │       │           │   ├── ShoppingCart.java
│   │       │           │   ├── Order.java
│   │       │           │   └── OrderItem.java
│   │       │           ├── service/
│   │       │           │   ├── ProductService.java
│   │       │           │   ├── CartService.java
│   │       │           │   ├── OrderService.java
│   │       │           │   └── PromotionService.java
│   │       │           ├── strategy/
│   │       │           │   ├── PromotionStrategy.java
│   │       │           │   ├── DiscountStrategy.java
│   │       │           │   ├── SecondItemDiscountStrategy.java
│   │       │           │   ├── FullReductionStrategy.java
│   │       │           │   └── PromotionContext.java
│   │       │           ├── util/
│   │       │           │   ├── HibernateUtil.java
│   │       │           │   ├── DatabaseInitializer.java
│   │       │           │   └── ProtocolParser.java
│   │       │           └── exception/
│   │       │               ├── BusinessException.java
│   │       │               ├── ProductNotFoundException.java
│   │       │               └── InsufficientStockException.java
│   │       └── resources/
│   │           ├── hibernate.cfg.xml
│   │           ├── db.properties
│   │           └── log4j2.xml
│   ├── pom.xml
│   └── README.md
├── cpp-client/                           # C++客户端
│   ├── include/
│   │   └── MicroBusinessClient.h
│   ├── src/
│   │   └── MicroBusinessClient.cpp
│   ├── resources/
│   ├── CMakeLists.txt
│   └── README.md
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
