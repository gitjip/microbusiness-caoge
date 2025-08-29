# 微商系统 - Java服务端

## 项目简介

微商系统是一个基于Java开发的客户端-服务器架构的电子商务系统。Java服务端提供商品管理、用户管理、购物车管理、订单处理和促销策略等核心功能，通过TCP Socket与C++客户端进行通信。

## 功能特性

- **用户管理**: 用户注册、登录、会话管理
- **商品管理**: 商品浏览、分类查询、库存管理
- **购物车管理**: 添加商品、修改数量、移除商品
- **订单处理**: 订单生成、状态管理、库存更新
- **促销策略**: 折扣策略、满减策略、第二件半价策略
- **TCP通信**: 基于自定义协议的客户端-服务器通信

## 技术栈

- **Java 11+**: 主要编程语言
- **Hibernate 5.6**: ORM框架，用于数据库操作
- **MySQL 8.0**: 关系型数据库
- **Log4j2**: 日志管理框架
- **Jackson**: JSON处理库
- **Maven**: 项目构建和依赖管理

## 项目结构

java-server/
├── src/
│ └── main/
│ ├── java/
│ │ └── com/
│ │ └── microbusiness/
│ │ ├── MicroBusinessServer.java # 服务器主类
│ │ ├── server/ # 服务器相关类
│ │ │ ├── ClientHandler.java # 客户端处理器
│ │ │ └── SessionManager.java # 会话管理器
│ │ ├── dao/ # 数据访问层
│ │ │ ├── ProductDAO.java # 商品数据访问
│ │ │ ├── UserDAO.java # 用户数据访问
│ │ │ └── OrderDAO.java # 订单数据访问
│ │ ├── model/ # 数据模型
│ │ │ ├── Product.java # 商品模型
│ │ │ ├── User.java # 用户模型
│ │ │ ├── CartItem.java # 购物车项模型
│ │ │ ├── ShoppingCart.java # 购物车模型
│ │ │ ├── Order.java # 订单模型
│ │ │ └── OrderItem.java # 订单项模型
│ │ ├── service/ # 服务层
│ │ │ ├── ProductService.java # 商品服务
│ │ │ ├── CartService.java # 购物车服务
│ │ │ ├── OrderService.java # 订单服务
│ │ │ └── PromotionService.java # 促销服务
│ │ ├── strategy/ # 策略模式
│ │ │ ├── PromotionStrategy.java # 促销策略接口
│ │ │ ├── DiscountStrategy.java # 折扣策略
│ │ │ ├── SecondItemDiscountStrategy.java # 第二件半价策略
│ │ │ ├── FullReductionStrategy.java # 满减策略
│ │ │ └── PromotionContext.java # 促销上下文
│ │ ├── util/ # 工具类
│ │ │ ├── HibernateUtil.java # Hibernate工具类
│ │ │ ├── DatabaseInitializer.java # 数据库初始化
│ │ │ └── ProtocolParser.java # 协议解析器
│ │ └── exception/ # 异常类
│ │ ├── BusinessException.java # 业务异常基类
│ │ ├── ProductNotFoundException.java # 商品未找到异常
│ │ └── InsufficientStockException.java # 库存不足异常
│ └── resources/
│ ├── hibernate.cfg.xml # Hibernate配置
│ ├── db.properties # 数据库配置
│ └── log4j2.xml # 日志配置
├── pom.xml # Maven配置
└── README.md # 项目说明
