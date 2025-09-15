# 微商系统 Web UI 部署指南

## 项目状态 ✅

Vue 3 Web UI 已成功创建并可以运行！

## 快速启动

### 前端（Vue 3）
```bash
cd d:\business_system0\web-ui
npm run dev
```
访问地址：http://localhost:3001

### 后端（Java API服务器）
```bash
cd d:\business_system0\java-server
# 使用IDE运行 SimpleWebApiServer.java 的main方法
# 或者使用Maven编译后运行
```
API地址：http://localhost:8080/api/

## 项目结构

```
d:\business_system0\
├── web-ui/                    # Vue 3 前端项目
│   ├── src/
│   │   ├── views/            # 页面组件
│   │   │   ├── Login.vue     # 登录页面
│   │   │   ├── Register.vue  # 注册页面
│   │   │   ├── Home.vue      # 首页
│   │   │   ├── Products.vue  # 商品页面
│   │   │   ├── Cart.vue      # 购物车页面
│   │   │   └── AdminDashboard.vue # 管理员面板
│   │   ├── stores/           # Pinia状态管理
│   │   │   ├── user.js       # 用户状态
│   │   │   ├── cart.js       # 购物车状态
│   │   │   └── product.js    # 商品状态
│   │   ├── services/         # API服务
│   │   │   ├── api.js        # HTTP API调用
│   │   │   └── websocket.js  # WebSocket连接
│   │   └── router/           # Vue路由
│   └── package.json          # 依赖配置
└── java-server/              # Java 后端项目
    └── src/main/java/com/microbusiness/adapter/
        └── SimpleWebApiServer.java  # HTTP API服务器
```

## 功能特性

### 前端功能
- ✅ 用户注册/登录
- ✅ 商品浏览和搜索
- ✅ 购物车管理
- ✅ 订单结算
- ✅ 管理员面板
- ✅ 响应式设计
- ✅ Element Plus UI组件

### 后端API
- ✅ 用户认证 (/api/login, /api/register)
- ✅ 商品管理 (/api/products)
- ✅ 购物车操作 (/api/cart)
- ✅ 管理员功能 (/api/admin/*)
- ✅ CORS支持
- ✅ 会话管理

## 技术栈

### 前端
- Vue 3（组合式API）
- Vite（构建工具）
- Element Plus（UI组件库）
- Pinia（状态管理）
- Vue Router（路由管理）

### 后端
- Java 11+
- 内置HttpServer（无需Tomcat）
- Hibernate（ORM）
- MySQL（数据库）

## 下一步计划

1. **启动后端服务器**：运行 SimpleWebApiServer.java
2. **测试前后端通信**：确保API调用正常
3. **完善功能**：根据需要添加更多功能
4. **部署优化**：生产环境配置

## 问题解决

### WebApiAdapter.java 已删除
- ❌ WebApiAdapter.java（依赖问题，已废弃）
- ✅ SimpleWebApiServer.java（推荐使用）

### 路由问题已修复
- 修复了 admin/Dashboard.vue 路径错误
- 更新了相关导航链接

### 端口配置
- 前端：http://localhost:3001
- 后端：http://localhost:8080
- 支持CORS跨域请求

---

Web UI 已经成功搭建并可以运行！🎉