# Web UI部署指南

## 1. 概述

本指南介绍如何部署和配置微商系统的Vue 3 Web UI界面。该Web界面提供现代化的用户体验，支持商品浏览、购物车管理、用户管理等完整功能。

## 2. 系统架构

### 2.1 技术栈

- **前端框架**: Vue 3.4.29
- **构建工具**: Vite 5.3.1
- **UI组件库**: Element Plus 2.7.6
- **状态管理**: Pinia 2.1.7
- **路由管理**: Vue Router 4.3.3
- **HTTP客户端**: 基于fetch的自定义服务

### 2.2 架构概览

```
┌─────────────────┐    HTTP API    ┌──────────────────┐
│   Vue 3 Web UI  │ ◄──────────────► │ SimpleWebApiServer │
│   (Port 3001)   │                │   (Port 8080)    │
└─────────────────┘                └──────────────────┘
                                           │
                                           ▼
                                   ┌──────────────────┐
                                   │   Java Backend   │
                                   │     Services     │
                                   └──────────────────┘
                                           │
                                           ▼
                                   ┌──────────────────┐
                                   │  MySQL Database  │
                                   └──────────────────┘
```

## 3. 环境要求

### 3.1 软件依赖

- **Node.js**: 18.0.0 或更高版本
- **npm**: 9.0.0 或更高版本
- **Java**: JDK 8 或更高版本
- **MySQL**: 5.7 或更高版本

### 3.2 系统要求

- **操作系统**: Windows 10/11, macOS, Linux
- **内存**: 最少4GB RAM
- **磁盘空间**: 500MB可用空间
- **网络**: 需要网络连接下载依赖

## 4. 快速部署

### 4.1 克隆项目

```bash
# 进入项目目录
cd d:\business_system0
```

### 4.2 安装前端依赖

```bash
# 进入Web UI目录
cd web-ui

# 安装依赖（如果尚未安装）
npm install
```

### 4.3 启动后端服务

```bash
# 回到项目根目录
cd ..

# 启动HTTP API服务器
java -cp "java-server/target/micro-business-server-1.0.0-jar-with-dependencies.jar" com.microbusiness.adapter.SimpleWebApiServer
```

### 4.4 启动前端开发服务器

```bash
# 在新的终端窗口中，进入Web UI目录
cd web-ui

# 启动开发服务器
npm run dev
```

### 4.5 访问应用

- **Web UI**: http://localhost:3001
- **API服务**: http://localhost:8080

## 5. 详细部署步骤

### 5.1 数据库配置

```bash
# 1. 启动MySQL服务
# 2. 创建数据库
mysql -u root -p
CREATE DATABASE micro_business;

# 3. 导入初始数据
mysql -u root -p micro_business < database-scripts/init_database.sql
mysql -u root -p micro_business < database-scripts/sample_data.sql
```

### 5.2 后端服务配置

```bash
# 1. 编译Java项目（如果需要）
cd java-server
mvn clean package

# 2. 配置数据库连接
# 编辑 config/server-config.properties
```

**server-config.properties示例**:
```properties
db.url=jdbc:mysql://localhost:3306/micro_business
db.username=root
db.password=your_password
server.port=8888
api.port=8080
```

### 5.3 前端项目配置

**package.json**:
```json
{
  "name": "micro-business-web-ui",
  "private": true,
  "version": "1.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "vue": "^3.4.29",
    "vue-router": "^4.3.3",
    "pinia": "^2.1.7",
    "element-plus": "^2.7.6"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^5.0.5",
    "vite": "^5.3.1"
  }
}
```

**vite.config.js**:
```javascript
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 3001,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})
```

## 6. 项目结构

### 6.1 前端目录结构

```
web-ui/
├── public/                 # 静态资源
├── src/
│   ├── components/         # Vue组件
│   │   ├── Navigation.vue  # 导航组件
│   │   └── ...
│   ├── views/              # 页面组件
│   │   ├── Login.vue       # 登录页面
│   │   ├── Register.vue    # 注册页面
│   │   ├── Home.vue        # 首页
│   │   ├── Products.vue    # 商品页面
│   │   ├── Cart.vue        # 购物车页面
│   │   └── AdminDashboard.vue # 管理员面板
│   ├── stores/             # Pinia状态管理
│   │   ├── user.js         # 用户状态
│   │   ├── products.js     # 商品状态
│   │   └── cart.js         # 购物车状态
│   ├── services/           # API服务
│   │   └── api.js          # API调用封装
│   ├── router/             # 路由配置
│   │   └── index.js        # 路由定义
│   ├── App.vue             # 根组件
│   └── main.js             # 入口文件
├── package.json            # 项目配置
├── vite.config.js          # Vite配置
└── README.md               # 项目说明
```

### 6.2 后端API服务

```
java-server/
├── src/main/java/com/microbusiness/
│   ├── adapter/
│   │   └── SimpleWebApiServer.java  # HTTP API服务器
│   ├── service/                     # 业务逻辑层
│   ├── dao/                         # 数据访问层
│   └── model/                       # 数据模型
└── target/
    └── micro-business-server-1.0.0-jar-with-dependencies.jar
```

## 7. 功能特性

### 7.1 用户功能

- **用户注册/登录**: 支持用户账户管理
- **商品浏览**: 分类浏览、搜索、详情查看
- **购物车管理**: 添加、修改、删除商品
- **订单管理**: 结算、订单历史
- **响应式设计**: 支持桌面和移动设备

### 7.2 管理员功能

- **数据统计**: 用户数量、商品统计、销售数据
- **用户管理**: 查看用户列表、登录统计
- **商品管理**: 商品信息管理
- **系统监控**: 实时状态监控

### 7.3 界面特性

- **现代化UI**: 基于Element Plus的美观界面
- **流畅交互**: Vue 3响应式数据绑定
- **状态管理**: Pinia实现的全局状态管理
- **路由导航**: Vue Router实现的单页应用

## 8. 开发配置

### 8.1 开发环境启动

```bash
# 启动后端API服务
java -cp "java-server/target/micro-business-server-1.0.0-jar-with-dependencies.jar" com.microbusiness.adapter.SimpleWebApiServer

# 启动前端开发服务器
cd web-ui
npm run dev
```

### 8.2 生产环境构建

```bash
# 构建前端项目
cd web-ui
npm run build

# 生成的文件在 dist/ 目录下
# 可以部署到任何静态文件服务器
```

### 8.3 生产环境部署

```bash
# 1. 构建前端
npm run build

# 2. 部署静态文件到Web服务器（如Nginx）
cp -r dist/* /var/www/html/

# 3. 配置反向代理到后端API
# Nginx配置示例：
# location /api {
#     proxy_pass http://localhost:8080;
# }
```

## 9. 故障排除

### 9.1 常见问题

**问题1**: 前端无法连接到后端API
- **解决**: 检查后端服务是否在8080端口运行
- **检查**: `curl http://localhost:8080/api/products`

**问题2**: 页面白屏或组件无法显示
- **解决**: 检查浏览器控制台错误信息
- **检查**: Node.js版本是否满足要求

**问题3**: 数据库连接失败
- **解决**: 检查MySQL服务状态和配置文件
- **检查**: 数据库用户权限和密码

### 9.2 日志检查

```bash
# 查看后端日志
tail -f logs/server.log

# 查看前端开发服务器日志
# 直接查看终端输出

# 查看MySQL日志
tail -f /var/log/mysql/error.log
```

## 10. 性能优化

### 10.1 前端优化

- **代码分割**: Vite自动实现路由级代码分割
- **资源压缩**: 生产构建自动压缩CSS/JS
- **缓存策略**: 配置适当的HTTP缓存头
- **CDN部署**: 静态资源使用CDN加速

### 10.2 后端优化

- **连接池**: 配置数据库连接池
- **缓存**: 实现Redis缓存热点数据
- **负载均衡**: 多实例部署和负载均衡

## 11. 安全考虑

### 11.1 前端安全

- **XSS防护**: Element Plus内置XSS防护
- **CSRF防护**: 使用token验证
- **HTTPS**: 生产环境强制使用HTTPS

### 11.2 后端安全

- **输入验证**: 严格验证所有输入参数
- **SQL注入防护**: 使用预处理语句
- **会话管理**: 安全的session token生成

## 12. 监控和维护

### 12.1 健康检查

```bash
# 检查前端服务
curl http://localhost:3001

# 检查后端API
curl http://localhost:8080/api/products

# 检查数据库连接
mysql -u root -p -e "SELECT 1"
```

### 12.2 备份策略

- **数据库备份**: 定期备份MySQL数据
- **代码备份**: 使用Git版本控制
- **配置备份**: 备份配置文件

## 13. 更新和升级

### 13.1 前端更新

```bash
# 更新依赖
npm update

# 检查过时的包
npm outdated
```

### 13.2 后端更新

```bash
# 重新编译
mvn clean package

# 重启服务
```

## 14. 支持和文档

- **项目文档**: 查看`docs/`目录下的其他文档
- **API文档**: `docs/API文档.md`
- **架构文档**: `docs/架构设计.md`
- **问题反馈**: 通过项目Issue提交问题