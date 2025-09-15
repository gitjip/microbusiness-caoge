
```markdown
# API文档

## 1. 概述

微商系统提供了双重API接口架构：
- **TCP协议API**：用于C++客户端通信的原始协议
- **HTTP REST API**：用于Web UI和第三方集成的现代化接口

## 2. HTTP REST API（推荐）

### 2.1 基础信息

- **协议**: HTTP/HTTPS
- **数据格式**: JSON
- **编码**: UTF-8
- **基础URL**: `http://localhost:8080/api`
- **认证方式**: Session Token

### 2.2 通用响应格式

**成功响应**:
```json
{
  "success": true,
  "data": { ... },
  "message": "操作成功"
}
```

**错误响应**:
```json
{
  "success": false,
  "message": "错误描述"
}
```

### 2.3 用户认证API

#### 用户登录
- **URL**: `POST /api/login`
- **请求体**:
```json
{
  "username": "用户名",
  "password": "密码"
}
```
- **响应**:
```json
{
  "success": true,
  "message": "登录成功",
  "sessionToken": "会话令牌",
  "user": {
    "id": 1,
    "username": "用户名",
    "role": "USER"
  }
}
```

#### 用户注册
- **URL**: `POST /api/register`
- **请求体**:
```json
{
  "username": "用户名",
  "password": "密码"
}
```

#### 用户登出
- **URL**: `POST /api/logout`
- **Headers**: `Session-Token: {token}`

#### 获取用户信息
- **URL**: `GET /api/user/info`
- **Headers**: `Session-Token: {token}`

### 2.4 商品管理API

#### 获取商品列表
- **URL**: `GET /api/products`
- **响应**:
```json
{
  "success": true,
  "data": [
    {
      "id": 1,
      "name": "商品名称",
      "description": "商品描述",
      "category": "分类",
      "price": 99.99,
      "stock": 100,
      "imageUrl": "图片URL"
    }
  ]
}
```

### 2.5 购物车API

#### 获取购物车
- **URL**: `GET /api/cart`
- **Headers**: `Session-Token: {token}`

#### 添加商品到购物车
- **URL**: `POST /api/cart`
- **Headers**: `Session-Token: {token}`
- **请求体**:
```json
{
  "productId": 1,
  "quantity": 2
}
```

### 2.6 管理员API

#### 获取统计信息
- **URL**: `GET /api/admin/stats`
- **Headers**: `Session-Token: {token}`
- **权限**: 需要管理员权限

#### 获取用户列表
- **URL**: `GET /api/admin/users`
- **Headers**: `Session-Token: {token}`
- **权限**: 需要管理员权限

#### 获取所有商品（管理员）
- **URL**: `GET /api/admin/products`
- **Headers**: `Session-Token: {token}`
- **权限**: 需要管理员权限

## 3. TCP协议API（C++客户端）

### 3.1 基础信息

- **协议类型**: TCP
- **端口**: 8888
- **数据格式**: 自定义文本协议
- **编码格式**: UTF-8

### 3.2 请求格式
`[会话ID:]命令代码[:数据]`

### 3.3 响应格式
- 成功: `状态码[:数据]`
- 错误: `错误码:错误消息`

### 3.4 用户认证协议

#### 用户登录
- **命令**: `1009`
- **格式**: `1009:用户名,密码`
- **响应**: `2009:会话ID`

#### 用户注册
- **命令**: `1010`
- **格式**: `1010:用户名,密码,邮箱`
- **响应**: `2010:注册成功`

### 3.5 商品协议

#### 获取商品列表
- **命令**: `1001`
- **格式**: `会话ID:1001`
- **响应**: `2001:[商品列表JSON]`

#### 获取商品分类
- **命令**: `1007`
- **格式**: `会话ID:1007`
- **响应**: `2007:[分类列表JSON]`

#### 按分类获取商品
- **命令**: `1008`
- **格式**: `会话ID:1008:分类名`
- **响应**: `2008:[商品列表JSON]`

### 3.6 购物车协议

#### 添加商品到购物车
- **命令**: `1002`
- **格式**: `会话ID:1002:商品ID`
- **响应**: `2002:成功消息`

#### 获取购物车内容
- **命令**: `1003`
- **格式**: `会话ID:1003`
- **响应**: `2003:购物车JSON`

#### 修改购物车商品数量
- **命令**: `1004`
- **格式**: `会话ID:1004:商品ID,数量`
- **响应**: `2004:成功消息`

#### 从购物车移除商品
- **命令**: `1005`
- **格式**: `会话ID:1005:商品ID`
- **响应**: `2005:成功消息`

### 3.7 订单协议

#### 全部结算
- **命令**: `1006`
- **格式**: `会话ID:1006`
- **响应**: `2006:订单JSON`

#### 选择性结算
- **命令**: `1011`
- **格式**: `会话ID:1011:商品ID1:数量1,商品ID2:数量2,...`
- **响应**: `2011:订单JSON`

### 3.8 管理员协议（新增）

#### 设置全场折扣
- **命令**: `1012`
- **格式**: `会话ID:1012:折扣率`
- **响应**: `2012:操作结果JSON`

#### 设置满减策略
- **命令**: `1013`
- **格式**: `会话ID:1013:门槛金额,减免金额`
- **响应**: `2013:操作结果JSON`

#### 设置第二件半价
- **命令**: `1014`
- **格式**: `会话ID:1014:折扣率`
- **响应**: `2014:操作结果JSON`

#### 清除促销策略
- **命令**: `1015`
- **格式**: `会话ID:1015`
- **响应**: `2015:操作结果JSON`

#### 获取促销信息
- **命令**: `1016`
- **格式**: `会话ID:1016`
- **响应**: `2016:促销信息JSON`

#### 获取数据库统计
- **命令**: `1020`
- **格式**: `会话ID:1020`
- **响应**: `2020:统计信息JSON`

#### 获取用户管理信息
- **命令**: `1021`
- **格式**: `会话ID:1021`
- **响应**: `2021:用户信息JSON`

## 4. 数据模型

### 4.1 用户模型
```json
{
  "id": 1,
  "username": "用户名",
  "email": "邮箱地址",
  "role": "USER|MANAGER|ADMIN",
  "createdAt": "创建时间",
  "lastLoginAt": "最后登录时间",
  "loginCount": 登录次数
}
```

### 4.2 商品模型
```json
{
  "id": 1,
  "name": "商品名称",
  "description": "商品描述",
  "category": "商品分类",
  "price": 99.99,
  "stock": 100,
  "imageUrl": "图片URL"
}
```

### 4.3 购物车模型
```json
{
  "userId": 1,
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "商品名称",
      "price": 99.99,
      "quantity": 2,
      "subtotal": 199.98
    }
  ],
  "totalAmount": 199.98,
  "discountAmount": 0.0,
  "finalAmount": 199.98
}
```

### 4.4 订单模型
```json
{
  "id": 1,
  "userId": 1,
  "totalAmount": 199.98,
  "discountAmount": 19.98,
  "finalAmount": 180.00,
  "status": "PENDING|COMPLETED|CANCELLED",
  "items": [
    {
      "productId": 1,
      "productName": "商品名称",
      "price": 99.99,
      "quantity": 2
    }
  ],
  "createdAt": "2025-09-15T10:00:00"
}
```

### 4.5 促销信息模型
```json
{
  "strategyName": "策略名称",
  "strategyDescription": "策略描述",
  "canManage": true
}
```

## 5. 错误码说明

### 5.1 HTTP状态码
- `200`: 请求成功
- `400`: 客户端错误（参数错误等）
- `401`: 未授权（需要登录）
- `403`: 权限不足
- `404`: 资源不存在
- `500`: 服务器内部错误

### 5.2 TCP协议错误码
- `400`: 通用客户端错误
- `401`: 未授权访问
- `402`: 参数错误
- `403`: 权限不足
- `404`: 资源未找到
- `500`: 服务器内部错误

## 6. 认证机制

### 6.1 HTTP API认证
- 使用Session Token进行认证
- Token在响应Header中返回：`Session-Token`
- 后续请求需在Header中携带：`Session-Token: {token}`

### 6.2 TCP协议认证
- 登录后获得会话ID
- 所有业务操作需要携带会话ID
- 格式：`会话ID:命令:参数`

## 7. 使用示例

### 7.1 HTTP API使用流程
```bash
# 1. 用户登录
curl -X POST http://localhost:8080/api/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. 获取商品列表
curl -X GET http://localhost:8080/api/products \
  -H "Session-Token: your-session-token"

# 3. 添加商品到购物车
curl -X POST http://localhost:8080/api/cart \
  -H "Content-Type: application/json" \
  -H "Session-Token: your-session-token" \
  -d '{"productId":1,"quantity":2}'
```

### 7.2 TCP协议使用流程
```
1. 连接到服务器: telnet localhost 8888
2. 用户登录: 1009:admin,admin123
3. 获取商品: sessionId:1001
4. 添加购物车: sessionId:1002:1
5. 结算: sessionId:1006
```

## 8. 开发部署

### 8.1 HTTP API服务器
- **文件**: `SimpleWebApiServer.java`
- **端口**: 8080
- **启动**: 运行main方法

### 8.2 TCP协议服务器
- **文件**: `MicroBusinessServer.java`
- **端口**: 8888
- **启动**: 运行main方法

### 8.3 客户端
- **Web UI**: Vue 3 + Vite（端口3001）
- **C++客户端**: 桌面应用程序

建议在生产环境中同时启动两个服务器，以支持不同类型的客户端接入。
```
