package com.microbusiness.server;
import com.microbusiness.dao.UserDAO;
import com.microbusiness.model.Order;
import com.microbusiness.model.Product;
import com.microbusiness.model.ShoppingCart;
import com.microbusiness.model.User;
import com.microbusiness.service.CartService;
import com.microbusiness.service.OrderService;
import com.microbusiness.service.ProductService;
import com.microbusiness.service.AdminService;
import com.microbusiness.util.ProtocolParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;
import java.util.Map;

public class ClientHandler implements Runnable {
    private static final Logger logger = LogManager.getLogger(ClientHandler.class);
    private static final int READ_TIMEOUT = 30000; // 30秒超时
    private Socket clientSocket;
    private PrintWriter out;
    private BufferedReader in;
    private String sessionId;
    private User currentUser;
    
    private ProductService productService;
    private CartService cartService;
    private OrderService orderService;
    private AdminService adminService;
    
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.productService = new ProductService();
        this.cartService = new CartService();
        this.orderService = new OrderService();
        this.adminService = new AdminService();
    }
    
    @Override
    public void run() {
        try {
            // 设置Socket超时
            clientSocket.setSoTimeout(READ_TIMEOUT);
            
            // 获取输入输出流
            out = new PrintWriter(clientSocket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            
            String inputLine;
            while ((inputLine = in.readLine()) != null) {
                // 处理客户端请求
                String response = processRequest(inputLine);
                
                // 发送响应前检查连接状态
                if (!clientSocket.isClosed() && out != null) {
                    out.println(response);
                }
            }
        } catch (java.net.SocketTimeoutException e) {
            logger.debug("客户端连接超时: " + clientSocket.getInetAddress().getHostAddress());
        } catch (java.net.SocketException e) {
            // 客户端连接异常断开 - 这是正常情况，只记录DEBUG级别日志
            logger.debug("客户端断开连接: " + clientSocket.getInetAddress().getHostAddress());
        } catch (IOException e) {
            // 其他IO异常 - 记录ERROR级别
            logger.error("处理客户端时出错: " + e.getMessage());
        } catch (Exception e) {
            // 其他未预期异常
            logger.error("ClientHandler发生未预期错误: " + e.getMessage(), e);
        } finally {
            closeResources();
        }
    }
    
    private String processRequest(String request) {
        try {
            // 解析协议
            String command = ProtocolParser.parseCommand(request);
            String data = ProtocolParser.parseData(request);
            
            // 处理不同命令
            switch (command) {
                case "1001": // 获取商品列表
                    List<Product> products = productService.getAllProducts();
                    return ProtocolParser.formatProductListResponse(products);
                    
                case "1002": // 添加商品到购物车
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    try {
                        int productId = Integer.parseInt(data);
                        cartService.addToCart(currentUser.getId(), productId, 1);
                        return ProtocolParser.formatSuccessResponse("2002", "商品已添加到购物车");
                    } catch (NumberFormatException e) {
                        return ProtocolParser.formatErrorResponse("商品ID格式错误");
                    } catch (Exception e) {
                        logger.error("添加商品到购物车失败", e);
                        return ProtocolParser.formatErrorResponse("添加商品失败: " + e.getMessage());
                    }
                    
                case "1003": // 获取购物车内容
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    try {
                        ShoppingCart cart = cartService.getCart(currentUser.getId());
                        if (cart == null) {
                            // 创建空购物车
                            cart = new ShoppingCart();
                            cart.setUserId(currentUser.getId());
                            cart.setItems(new java.util.ArrayList<>());
                            cart.setTotalAmount(0.0);
                            cart.setDiscountAmount(0.0);
                            cart.setFinalAmount(0.0);
                        }
                        
                        // 设置用户ID确保购物车有用户信息
                        cart.setUserId(currentUser.getId());
                        
                        return ProtocolParser.formatCartResponse(cart);
                    } catch (Exception e) {
                        logger.error("获取用户购物车失败 - 用户ID: " + currentUser.getId(), e);
                        return ProtocolParser.formatErrorResponse("获取购物车失败: " + e.getMessage());
                    }
                    
                case "1004": // 修改购物车商品数量
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    try {
                        String[] parts = data.split(",");
                        if (parts.length < 2) {
                            return ProtocolParser.formatErrorResponse("参数格式错误");
                        }
                        int itemId = Integer.parseInt(parts[0]);
                        int quantity = Integer.parseInt(parts[1]);
                        cartService.updateCartItem(currentUser.getId(), itemId, quantity);
                        return ProtocolParser.formatSuccessResponse("2004", "购物车已更新");
                    } catch (NumberFormatException e) {
                        return ProtocolParser.formatErrorResponse("参数格式错误");
                    } catch (Exception e) {
                        logger.error("更新购物车商品失败", e);
                        return ProtocolParser.formatErrorResponse("更新购物车失败: " + e.getMessage());
                    }
                    
                case "1005": // 从购物车移除商品
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    try {
                        int removeId = Integer.parseInt(data);
                        cartService.removeFromCart(currentUser.getId(), removeId);
                        return ProtocolParser.formatSuccessResponse("2005", "商品已从购物车移除");
                    } catch (NumberFormatException e) {
                        return ProtocolParser.formatErrorResponse("商品ID格式错误");
                    } catch (Exception e) {
                        logger.error("从购物车移除商品失败", e);
                        return ProtocolParser.formatErrorResponse("移除商品失败: " + e.getMessage());
                    }
                    
                case "1006": // 结算
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    try {
                        Order order = orderService.checkout(currentUser.getId());
                        if (order == null) {
                            return ProtocolParser.formatErrorResponse("购物车为空，无法结算");
                        }
                        return ProtocolParser.formatOrderResponse(order);
                    } catch (Exception e) {
                        logger.error("订单结算失败", e);
                        return ProtocolParser.formatErrorResponse("结算失败: " + e.getMessage());
                    }
                    
                case "1007": // 获取商品分类
                    try {
                        List<String> categories = productService.getCategories();
                        return ProtocolParser.formatCategoryListResponse(categories);
                    } catch (Exception e) {
                        logger.error("获取商品分类失败", e);
                        return ProtocolParser.formatErrorResponse("获取分类失败: " + e.getMessage());
                    }
                    
                case "1008": // 按分类获取商品
                    try {
                        List<Product> categoryProducts = productService.getProductsByCategory(data);
                        return ProtocolParser.formatProductListResponse(categoryProducts);
                    } catch (Exception e) {
                        logger.error("按分类获取商品失败", e);
                        return ProtocolParser.formatErrorResponse("获取商品失败: " + e.getMessage());
                    }
                    
                case "1009": // 用户登录
                    try {
                        String[] loginData = data.split(",");
                        if (loginData.length < 2) {
                            return ProtocolParser.formatErrorResponse("登录参数错误，格式：用户名,密码");
                        }
                        
                        String username = loginData[0].trim();
                        String password = loginData[1].trim();
                        
                        if (username.isEmpty() || password.isEmpty()) {
                            return ProtocolParser.formatErrorResponse("用户名和密码不能为空");
                        }
                        
                        User user = UserDAO.findByUsername(username);
                        if (user != null && user.getPassword().equals(password)) {
                            currentUser = user;
                            sessionId = SessionManager.getInstance().createSession(user);
                            
                            // 更新最后登录时间
                            try {
                                UserDAO.updateLastLoginTime(user.getId());
                            } catch (Exception updateEx) {
                                logger.warn("更新用户最后登录时间失败: " + updateEx.getMessage());
                            }
                            
                            logger.info("用户登录成功: " + user.getUsername());
                            return ProtocolParser.formatSuccessResponse("2009", sessionId);
                        } else {
                            logger.warn("用户登录失败: " + username);
                            return ProtocolParser.formatErrorResponse("用户名或密码错误");
                        }
                    } catch (Exception e) {
                        logger.error("用户登录时发生错误", e);
                        return ProtocolParser.formatErrorResponse("登录失败: " + e.getMessage());
                    }
                    
                case "1010": // 用户注册
                    try {
                        String[] registerData = data.split(",");
                        if (registerData.length < 3) {
                            return ProtocolParser.formatErrorResponse("注册参数错误");
                        }
                        if (UserDAO.findByUsername(registerData[0]) != null) {
                            return ProtocolParser.formatErrorResponse("用户名已存在");
                        }
                        User newUser = new User(registerData[0], registerData[1], registerData[2]);
                        UserDAO.save(newUser);
                        logger.info("新用户注册成功: " + registerData[0]);
                        return ProtocolParser.formatSuccessResponse("2010", "注册成功");
                    } catch (Exception e) {
                        logger.error("用户注册时发生错误", e);
                        return ProtocolParser.formatErrorResponse("注册失败: " + e.getMessage());
                    }
                    
                case "1011": // 选择性结算
                    logger.info("=== 收到选择性结算请求 ===");
                    logger.info("用户: {}, 请求数据: {}", 
                              currentUser != null ? currentUser.getUsername() : "未知", data);
                    
                    if (!validateSession()) {
                        logger.warn("选择性结算失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    // 参数验证
                    if (data == null || data.trim().isEmpty()) {
                        logger.warn("选择性结算失败：请求数据为空，用户: {}", currentUser.getUsername());
                        return ProtocolParser.formatErrorResponse("请选择要结算的商品");
                    }
                    
                    try {
                        logger.debug("开始解析选择商品数据");
                        // 解析选择的商品数据，增强错误处理
                        Map<Integer, Integer> selectedItems;
                        try {
                            selectedItems = ProtocolParser.parseSelectedItems(data);
                        } catch (IllegalArgumentException e) {
                            logger.warn("选择性结算数据解析失败，用户: {}, 原因: {}", 
                                      currentUser.getUsername(), e.getMessage());
                            return ProtocolParser.formatErrorResponse("商品数据格式错误: " + e.getMessage());
                        }
                        
                        logger.info("商品数据解析成功，用户: {}, 选择商品数量: {}", 
                                  currentUser.getUsername(), selectedItems.size());
                        
                        // 记录详细的选择商品信息
                        StringBuilder selectedItemsLog = new StringBuilder();
                        selectedItems.forEach((productId, quantity) -> 
                            selectedItemsLog.append("商品ID:").append(productId)
                                          .append("(数量:").append(quantity).append(") "));
                        logger.info("选择的商品详情: {}", selectedItemsLog.toString());
                        
                        logger.debug("开始执行选择性结算");
                        // 执行选择性结算
                        Order order;
                        try {
                            order = orderService.checkoutSelected(currentUser.getId(), selectedItems);
                        } catch (IllegalArgumentException e) {
                            logger.warn("选择性结算业务逻辑失败，用户: {}, 原因: {}", 
                                      currentUser.getUsername(), e.getMessage());
                            return ProtocolParser.formatErrorResponse("结算失败: " + e.getMessage());
                        } catch (Exception e) {
                            // 检查是否是库存不足异常
                            if (e.getClass().getSimpleName().equals("InsufficientStockException")) {
                                logger.warn("选择性结算库存不足，用户: {}, 错误: {}", 
                                          currentUser.getUsername(), e.getMessage());
                                return ProtocolParser.formatErrorResponse("商品库存不足: " + e.getMessage());
                            }
                            logger.error("选择性结算服务异常，用户: {}, 错误: {}", 
                                       currentUser.getUsername(), e.getMessage(), e);
                            return ProtocolParser.formatErrorResponse("结算服务异常，请稍后重试");
                        }
                        
                        if (order == null) {
                            logger.error("选择性结算返回空订单，用户: {}", currentUser.getUsername());
                            return ProtocolParser.formatErrorResponse("结算失败，无法创建订单");
                        }
                        
                        logger.info("选择性结算成功完成，用户: {}, 订单ID: {}, 订单金额: {}, 订单项数量: {}", 
                                  currentUser.getUsername(), order.getId(), order.getFinalAmount(), 
                                  order.getItems() != null ? order.getItems().size() : 0);
                        
                        // 格式化响应
                        try {
                            return ProtocolParser.formatOrderResponse(order);
                        } catch (Exception e) {
                            logger.error("格式化订单响应失败，用户: {}, 订单ID: {}, 错误: {}", 
                                       currentUser.getUsername(), order.getId(), e.getMessage(), e);
                            // 尝试使用安全的格式化方法
                            try {
                                return ProtocolParser.formatOrderResponseSafe(order);
                            } catch (Exception e2) {
                                logger.error("安全格式化订单响应也失败，用户: {}, 订单ID: {}", 
                                           currentUser.getUsername(), order.getId(), e2);
                                return ProtocolParser.formatErrorResponse("订单创建成功，但响应格式化失败，订单ID: " + order.getId());
                            }
                        }
                        
                    } catch (Exception e) {
                        logger.error("选择性结算发生未预期错误，用户: {}, 错误信息: {}", 
                                   currentUser.getUsername(), e.getMessage(), e);
                        return ProtocolParser.formatErrorResponse("系统异常，请稍后重试");
                    }
                    
                case "1012": // 管理员 - 设置全场折扣策略
                    logger.info("=== 收到设置全场折扣策略请求 ===");
                    logger.info("用户: {}, 请求数据: {}", 
                              currentUser != null ? currentUser.getUsername() : "未知", data);
                    
                    if (!validateSession()) {
                        logger.warn("设置促销策略失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        double discountRate = Double.parseDouble(data.trim());
                        AdminService.AdminOperationResult result = adminService.setDiscountStrategy(currentUser.getId(), discountRate);
                        
                        if (result.isSuccess()) {
                            logger.info("设置全场折扣策略成功，用户: {}, 折扣率: {}", currentUser.getUsername(), discountRate);
                            return ProtocolParser.formatSuccessResponse("2012", result.getMessage());
                        } else {
                            logger.warn("设置全场折扣策略失败，用户: {}, 原因: {}", currentUser.getUsername(), result.getMessage());
                            return ProtocolParser.formatErrorResponse(result.getMessage());
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("设置全场折扣策略失败：折扣率格式错误，用户: {}, 数据: {}", currentUser.getUsername(), data);
                        return ProtocolParser.formatErrorResponse("折扣率格式错误");
                    } catch (Exception e) {
                        logger.error("设置全场折扣策略时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("设置失败: " + e.getMessage());
                    }
                    
                case "1013": // 管理员 - 设置满减策略
                    logger.info("=== 收到设置满减策略请求 ===");
                    logger.info("用户: {}, 请求数据: {}", 
                              currentUser != null ? currentUser.getUsername() : "未知", data);
                    
                    if (!validateSession()) {
                        logger.warn("设置满减策略失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        String[] params = data.split(",");
                        if (params.length != 2) {
                            return ProtocolParser.formatErrorResponse("参数格式错误，请使用：门槛金额,减免金额");
                        }
                        
                        double threshold = Double.parseDouble(params[0].trim());
                        double reduction = Double.parseDouble(params[1].trim());
                        
                        AdminService.AdminOperationResult result = adminService.setFullReductionStrategy(currentUser.getId(), threshold, reduction);
                        
                        if (result.isSuccess()) {
                            logger.info("设置满减策略成功，用户: {}, 门槛: {}, 减免: {}", currentUser.getUsername(), threshold, reduction);
                            return ProtocolParser.formatSuccessResponse("2013", result.getMessage());
                        } else {
                            logger.warn("设置满减策略失败，用户: {}, 原因: {}", currentUser.getUsername(), result.getMessage());
                            return ProtocolParser.formatErrorResponse(result.getMessage());
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("设置满减策略失败：参数格式错误，用户: {}, 数据: {}", currentUser.getUsername(), data);
                        return ProtocolParser.formatErrorResponse("参数格式错误，请输入数字");
                    } catch (Exception e) {
                        logger.error("设置满减策略时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("设置失败: " + e.getMessage());
                    }
                    
                case "1014": // 管理员 - 设置第二件半价策略
                    logger.info("=== 收到设置第二件半价策略请求 ===");
                    logger.info("用户: {}, 请求数据: {}", 
                              currentUser != null ? currentUser.getUsername() : "未知", data);
                    
                    if (!validateSession()) {
                        logger.warn("设置第二件半价策略失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        double discountRate = Double.parseDouble(data.trim());
                        AdminService.AdminOperationResult result = adminService.setSecondItemDiscountStrategy(currentUser.getId(), discountRate);
                        
                        if (result.isSuccess()) {
                            logger.info("设置第二件半价策略成功，用户: {}, 折扣率: {}", currentUser.getUsername(), discountRate);
                            return ProtocolParser.formatSuccessResponse("2014", result.getMessage());
                        } else {
                            logger.warn("设置第二件半价策略失败，用户: {}, 原因: {}", currentUser.getUsername(), result.getMessage());
                            return ProtocolParser.formatErrorResponse(result.getMessage());
                        }
                    } catch (NumberFormatException e) {
                        logger.warn("设置第二件半价策略失败：折扣率格式错误，用户: {}, 数据: {}", currentUser.getUsername(), data);
                        return ProtocolParser.formatErrorResponse("折扣率格式错误");
                    } catch (Exception e) {
                        logger.error("设置第二件半价策略时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("设置失败: " + e.getMessage());
                    }
                    
                case "1015": // 管理员 - 清除促销策略
                    logger.info("=== 收到清除促销策略请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("清除促销策略失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        AdminService.AdminOperationResult result = adminService.clearPromotion(currentUser.getId());
                        
                        if (result.isSuccess()) {
                            logger.info("清除促销策略成功，用户: {}", currentUser.getUsername());
                            return ProtocolParser.formatSuccessResponse("2015", result.getMessage());
                        } else {
                            logger.warn("清除促销策略失败，用户: {}, 原因: {}", currentUser.getUsername(), result.getMessage());
                            return ProtocolParser.formatErrorResponse(result.getMessage());
                        }
                    } catch (Exception e) {
                        logger.error("清除促销策略时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("清除失败: " + e.getMessage());
                    }
                    
                case "1016": // 获取当前促销信息
                    logger.info("=== 收到获取促销信息请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取促销信息失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        AdminService.PromotionInfo promotionInfo = adminService.getCurrentPromotionInfo(currentUser.getId());
                        
                        // 构建JSON响应
                        StringBuilder jsonBuilder = new StringBuilder();
                        jsonBuilder.append("{");
                        jsonBuilder.append("\"strategyName\":\"").append(promotionInfo.getStrategyName()).append("\",");
                        jsonBuilder.append("\"strategyDescription\":\"").append(promotionInfo.getStrategyDescription()).append("\",");
                        jsonBuilder.append("\"canManage\":").append(promotionInfo.isCanManage());
                        jsonBuilder.append("}");
                        
                        logger.info("获取促销信息成功，用户: {}, 策略: {}", currentUser.getUsername(), promotionInfo.getStrategyName());
                        return ProtocolParser.formatSuccessResponse("2016", jsonBuilder.toString());
                    } catch (Exception e) {
                        logger.error("获取促销信息时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                case "1017": // 管理员 - 获取数据库统计信息
                    logger.info("=== 收到获取数据库统计信息请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取数据库统计信息失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        AdminService.DatabaseStats stats = adminService.getDatabaseStats(currentUser.getId());
                        
                        // 构建JSON响应
                        StringBuilder statsJson = new StringBuilder();
                        statsJson.append("{");
                        statsJson.append("\"totalUsers\":").append(stats.getTotalUsers()).append(",");
                        statsJson.append("\"adminUsers\":").append(stats.getAdminUsers()).append(",");
                        statsJson.append("\"totalProducts\":").append(stats.getTotalProducts()).append(",");
                        statsJson.append("\"totalStock\":").append(stats.getTotalStock()).append(",");
                        statsJson.append("\"totalOrders\":").append(stats.getTotalOrders()).append(",");
                        statsJson.append("\"totalRevenue\":").append(stats.getTotalRevenue()).append(",");
                        
                        // 分类统计
                        statsJson.append("\"categoryStats\":{");
                        boolean first = true;
                        for (Map.Entry<String, Integer> entry : stats.getCategoryStats().entrySet()) {
                            if (!first) statsJson.append(",");
                            statsJson.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
                            first = false;
                        }
                        statsJson.append("},");
                        
                        // 订单状态统计
                        statsJson.append("\"orderStatusStats\":{");
                        first = true;
                        for (Map.Entry<String, Integer> entry : stats.getOrderStatusStats().entrySet()) {
                            if (!first) statsJson.append(",");
                            statsJson.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
                            first = false;
                        }
                        statsJson.append("}");
                        statsJson.append("}");
                        
                        logger.info("获取数据库统计信息成功，用户: {}", currentUser.getUsername());
                        return ProtocolParser.formatSuccessResponse("2017", statsJson.toString());
                    } catch (Exception e) {
                        logger.error("获取数据库统计信息时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                case "1018": // 管理员 - 获取最近用户列表
                    logger.info("=== 收到获取最近用户列表请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取用户列表失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        int limit = 20; // 默认显示20个用户
                        if (data != null && !data.trim().isEmpty()) {
                            try {
                                limit = Integer.parseInt(data.trim());
                            } catch (NumberFormatException e) {
                                // 使用默认值
                            }
                        }
                        
                        List<Map<String, Object>> users = adminService.getRecentUsers(currentUser.getId(), limit);
                        
                        // 构建JSON响应
                        StringBuilder usersJson = new StringBuilder();
                        usersJson.append("[");
                        for (int i = 0; i < users.size(); i++) {
                            if (i > 0) usersJson.append(",");
                            Map<String, Object> user = users.get(i);
                            usersJson.append("{");
                            usersJson.append("\"id\":").append(user.get("id")).append(",");
                            usersJson.append("\"username\":\"").append(user.get("username")).append("\",");
                            usersJson.append("\"email\":\"").append(user.get("email")).append("\",");
                            usersJson.append("\"role\":\"").append(user.get("role")).append("\",");
                            usersJson.append("\"status\":\"").append(user.get("status")).append("\",");
                            usersJson.append("\"createdAt\":\"").append(user.get("createdAt")).append("\"");
                            usersJson.append("}");
                        }
                        usersJson.append("]");
                        
                        logger.info("获取用户列表成功，用户: {}, 返回数量: {}", currentUser.getUsername(), users.size());
                        return ProtocolParser.formatSuccessResponse("2018", usersJson.toString());
                    } catch (Exception e) {
                        logger.error("获取用户列表时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                case "1019": // 管理员 - 获取热门商品列表
                    logger.info("=== 收到获取热门商品列表请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取商品列表失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        int limit = 10; // 默认显示10个商品
                        if (data != null && !data.trim().isEmpty()) {
                            try {
                                limit = Integer.parseInt(data.trim());
                            } catch (NumberFormatException e) {
                                // 使用默认值
                            }
                        }
                        
                        List<Map<String, Object>> popularProducts = adminService.getPopularProducts(currentUser.getId(), limit);
                        
                        // 构建JSON响应
                        StringBuilder productsJson = new StringBuilder();
                        productsJson.append("[");
                        for (int i = 0; i < popularProducts.size(); i++) {
                            if (i > 0) productsJson.append(",");
                            Map<String, Object> product = popularProducts.get(i);
                            productsJson.append("{");
                            productsJson.append("\"id\":").append(product.get("id")).append(",");
                            productsJson.append("\"name\":\"").append(product.get("name")).append("\",");
                            productsJson.append("\"price\":").append(product.get("price")).append(",");
                            productsJson.append("\"stock\":").append(product.get("stock")).append(",");
                            productsJson.append("\"category\":\"").append(product.get("category")).append("\",");
                            productsJson.append("\"totalSold\":").append(product.get("totalSold"));
                            productsJson.append("}");
                        }
                        productsJson.append("]");
                        
                        logger.info("获取商品列表成功，用户: {}, 返回数量: {}", currentUser.getUsername(), popularProducts.size());
                        return ProtocolParser.formatSuccessResponse("2019", productsJson.toString());
                    } catch (Exception e) {
                        logger.error("获取商品列表时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                case "1020": // 获取当前用户信息
                    logger.info("=== 收到获取当前用户信息请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取用户信息失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        // 构建当前用户信息JSON
                        StringBuilder userJson = new StringBuilder();
                        userJson.append("{");
                        userJson.append("\"id\":").append(currentUser.getId()).append(",");
                        userJson.append("\"username\":\"").append(currentUser.getUsername()).append("\",");
                        userJson.append("\"email\":\"").append(currentUser.getEmail()).append("\",");
                        userJson.append("\"phoneNumber\":\"").append("").append("\","); // 暂时为空，User实体中没有此字段
                        userJson.append("\"role\":\"").append(currentUser.getRole().toString()).append("\",");
                        userJson.append("\"status\":\"active\","); // 默认状态
                        userJson.append("\"createdAt\":\"").append(currentUser.getCreatedAt()).append("\"");
                        userJson.append("}");
                        
                        logger.info("获取当前用户信息成功，用户: {}", currentUser.getUsername());
                        return ProtocolParser.formatSuccessResponse("2020", userJson.toString());
                    } catch (Exception e) {
                        logger.error("获取当前用户信息时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                case "1021": // 管理员 - 获取用户管理信息（包含最后登录时间）
                    logger.info("=== 收到获取用户管理信息请求 ===");
                    logger.info("用户: {}", currentUser != null ? currentUser.getUsername() : "未知");
                    
                    if (!validateSession()) {
                        logger.warn("获取用户管理信息失败：用户未登录");
                        return ProtocolParser.formatErrorResponse("请先登录");
                    }
                    
                    try {
                        int limit = 20; // 默认显示20个用户
                        if (data != null && !data.trim().isEmpty()) {
                            try {
                                limit = Integer.parseInt(data.trim());
                            } catch (NumberFormatException e) {
                                // 使用默认值
                            }
                        }
                        
                        List<Map<String, Object>> userManagementInfo = adminService.getUserManagementInfo(currentUser.getId(), limit);
                        
                        // 构建JSON响应
                        StringBuilder usersJson = new StringBuilder();
                        usersJson.append("[");
                        for (int i = 0; i < userManagementInfo.size(); i++) {
                            if (i > 0) usersJson.append(",");
                            Map<String, Object> user = userManagementInfo.get(i);
                            usersJson.append("{");
                            usersJson.append("\"id\":").append(user.get("id")).append(",");
                            usersJson.append("\"username\":\"").append(user.get("username")).append("\",");
                            usersJson.append("\"email\":\"").append(user.get("email")).append("\",");
                            usersJson.append("\"role\":\"").append(user.get("role")).append("\",");
                            usersJson.append("\"status\":\"").append(user.get("status")).append("\",");
                            usersJson.append("\"createdAt\":\"").append(user.get("createdAt")).append("\",");
                            usersJson.append("\"lastLoginAt\":\"").append(user.get("lastLoginAt")).append("\",");
                            usersJson.append("\"daysSinceLogin\":").append(user.get("daysSinceLogin")).append(",");
                            usersJson.append("\"activityStatus\":\"").append(user.get("activityStatus")).append("\",");
                            usersJson.append("\"loginCount\":").append(user.get("loginCount"));
                            usersJson.append("}");
                        }
                        usersJson.append("]");
                        
                        logger.info("获取用户管理信息成功，用户: {}, 返回数量: {}", currentUser.getUsername(), userManagementInfo.size());
                        return ProtocolParser.formatSuccessResponse("2021", usersJson.toString());
                    } catch (Exception e) {
                        logger.error("获取用户管理信息时发生错误，用户: {}", currentUser.getUsername(), e);
                        return ProtocolParser.formatErrorResponse("获取失败: " + e.getMessage());
                    }
                    
                default:
                    return ProtocolParser.formatErrorResponse("未知命令: " + command);
            }
        } catch (Exception e) {
            logger.error("处理请求时发生错误: " + request, e);
            return ProtocolParser.formatErrorResponse("服务器错误: " + e.getMessage());
        }
    }
    
    private boolean validateSession() {
        return currentUser != null && sessionId != null && 
               SessionManager.getInstance().validateSession(sessionId, currentUser.getId());
    }
    
    private void closeResources() {
        try {
            // 清理资源
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
            }
            
            // 清理用户会话
            if (sessionId != null) {
                SessionManager.getInstance().removeSession(sessionId);
                logger.debug("会话清理完成: " + sessionId);
            }
            
        } catch (IOException e) {
            logger.error("关闭资源时出错: " + e.getMessage());
        }
    }
}