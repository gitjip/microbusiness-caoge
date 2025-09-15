package com.microbusiness.adapter;

import com.microbusiness.service.AdminService;
import com.microbusiness.service.ProductService;
import com.microbusiness.service.CartService;
import com.microbusiness.model.User;
import com.microbusiness.model.Product;
import com.microbusiness.model.UserRole;
import com.microbusiness.model.ShoppingCart;
import com.microbusiness.dao.UserDAO;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.Headers;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.Executors;

/**
 * 基于HttpServer的Web API适配器
 * 为Vue Web UI提供RESTful API接口
 */
public class SimpleWebApiServer {
    private static final int HTTP_PORT = 8081;  // 修改为8081端口，避免与TCP服务器冲突
    private HttpServer server;
    private ProductService productService;
    private CartService cartService;
    private AdminService adminService;
    
    // 简单的会话存储（生产环境应使用更安全的方案）
    private Map<String, UserSession> sessions = new HashMap<>();

    public SimpleWebApiServer() {
        this.productService = new ProductService();
        this.cartService = new CartService();
        this.adminService = new AdminService();
    }

    public void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress(HTTP_PORT), 0);
        
        // 设置API路由
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/logout", new LogoutHandler());
        server.createContext("/api/user/info", new UserInfoHandler());
        server.createContext("/api/products", new ProductsHandler());
        server.createContext("/api/cart", new CartHandler());
        server.createContext("/api/admin/stats", new AdminStatsHandler());
        server.createContext("/api/admin/users", new AdminUsersHandler());
        server.createContext("/api/admin/products", new AdminProductsHandler());
        
        // 设置静态文件服务（可选）
        server.createContext("/", new StaticFileHandler());

        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        
        System.out.println("Web API服务器已启动，端口: " + HTTP_PORT);
        System.out.println("API地址: http://localhost:" + HTTP_PORT + "/api/");
        System.out.println("Web UI地址: http://localhost:3000 (需要先启动Vue开发服务器)");
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
            System.out.println("Web API服务器已停止");
        }
    }

    // 用户会话类
    private static class UserSession {
        public int userId;
        public String username;
        public UserRole role;
        public long createTime;

        public UserSession(int userId, String username, UserRole role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
            this.createTime = System.currentTimeMillis();
        }

        public boolean isExpired() {
            return System.currentTimeMillis() - createTime > 24 * 60 * 60 * 1000; // 24小时过期
        }
    }

    // 基础处理器类
    private abstract class BaseHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // 设置CORS头
            Headers headers = exchange.getResponseHeaders();
            headers.set("Access-Control-Allow-Origin", "*");
            headers.set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
            headers.set("Access-Control-Allow-Headers", "Content-Type, Authorization, Session-Token");
            headers.set("Content-Type", "application/json; charset=UTF-8");

            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, 0);
                exchange.close();
                return;
            }

            try {
                String response = handleRequest(exchange);
                byte[] responseBytes = response.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(200, responseBytes.length);
                
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(responseBytes);
                }
            } catch (Exception e) {
                e.printStackTrace();
                String errorResponse = "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}";
                byte[] errorBytes = errorResponse.getBytes(StandardCharsets.UTF_8);
                exchange.sendResponseHeaders(500, errorBytes.length);
                
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(errorBytes);
                }
            }
        }

        protected abstract String handleRequest(HttpExchange exchange) throws Exception;

        protected String readRequestBody(HttpExchange exchange) throws IOException {
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8))) {
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                return sb.toString();
            }
        }

        protected UserSession getSession(HttpExchange exchange) {
            String sessionToken = exchange.getRequestHeaders().getFirst("Session-Token");
            if (sessionToken != null) {
                UserSession session = sessions.get(sessionToken);
                if (session != null && !session.isExpired()) {
                    return session;
                }
                if (session != null && session.isExpired()) {
                    sessions.remove(sessionToken);
                }
            }
            return null;
        }

        protected String createSession(User user) {
            String sessionToken = UUID.randomUUID().toString();
            sessions.put(sessionToken, new UserSession(user.getId(), user.getUsername(), user.getRole()));
            return sessionToken;
        }
    }

    // 登录处理器
    private class LoginHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            if (!"POST".equals(exchange.getRequestMethod())) {
                return "{\"success\":false,\"message\":\"只支持POST方法\"}";
            }

            String requestBody = readRequestBody(exchange);
            // 简单解析JSON（生产环境建议使用专业的JSON库）
            String username = extractJsonValue(requestBody, "username");
            String password = extractJsonValue(requestBody, "password");

            // 直接使用UserDAO进行用户验证
            User user = UserDAO.findByUsername(username);
            if (user != null && user.getPassword().equals(password)) {
                // 更新最后登录时间
                UserDAO.updateLastLoginTime(user.getId());
                
                String sessionToken = createSession(user);
                exchange.getResponseHeaders().set("Session-Token", sessionToken);
                
                return String.format(
                    "{\"success\":true,\"message\":\"登录成功\",\"sessionToken\":\"%s\",\"user\":{\"id\":%d,\"username\":\"%s\",\"role\":\"%s\"}}",
                    sessionToken, user.getId(), user.getUsername(), user.getRole()
                );
            } else {
                return "{\"success\":false,\"message\":\"用户名或密码错误\"}";
            }
        }
    }

    // 注册处理器
    private class RegisterHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            if (!"POST".equals(exchange.getRequestMethod())) {
                return "{\"success\":false,\"message\":\"只支持POST方法\"}";
            }

            String requestBody = readRequestBody(exchange);
            String username = extractJsonValue(requestBody, "username");
            String password = extractJsonValue(requestBody, "password");

            try {
                // 检查用户名是否已存在
                User existingUser = UserDAO.findByUsername(username);
                if (existingUser != null) {
                    return "{\"success\":false,\"message\":\"用户名已存在\"}";
                }
                
                // 创建新用户
                User newUser = new User(username, password, username + "@example.com");
                UserDAO.save(newUser);
                
                return String.format(
                    "{\"success\":true,\"message\":\"注册成功\",\"user\":{\"id\":%d,\"username\":\"%s\"}}",
                    newUser.getId(), newUser.getUsername()
                );
            } catch (Exception e) {
                return "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}";
            }
        }
    }

    // 登出处理器
    private class LogoutHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            String sessionToken = exchange.getRequestHeaders().getFirst("Session-Token");
            if (sessionToken != null) {
                sessions.remove(sessionToken);
            }
            return "{\"success\":true,\"message\":\"登出成功\"}";
        }
    }

    // 用户信息处理器
    private class UserInfoHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            UserSession session = getSession(exchange);
            if (session == null) {
                return "{\"success\":false,\"message\":\"用户未登录\"}";
            }

            return String.format(
                "{\"success\":true,\"data\":{\"id\":%d,\"username\":\"%s\",\"role\":\"%s\"}}",
                session.userId, session.username, session.role
            );
        }
    }

    // 商品处理器
    private class ProductsHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Product> products = productService.getAllProducts();
                StringBuilder sb = new StringBuilder();
                sb.append("{\"success\":true,\"data\":[");
                
                for (int i = 0; i < products.size(); i++) {
                    Product p = products.get(i);
                    if (i > 0) sb.append(",");
                    sb.append(String.format(
                        "{\"id\":%d,\"name\":\"%s\",\"description\":\"%s\",\"category\":\"%s\",\"price\":%.2f,\"stock\":%d}",
                        p.getId(), 
                        escapeJson(p.getName()), 
                        escapeJson(p.getDescription()), 
                        escapeJson(p.getCategory()), 
                        p.getPrice(), 
                        p.getStock()
                    ));
                }
                
                sb.append("]}");
                return sb.toString();
            }
            
            return "{\"success\":false,\"message\":\"不支持的HTTP方法\"}";
        }
    }

    // 购物车处理器
    private class CartHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            UserSession session = getSession(exchange);
            if (session == null) {
                return "{\"success\":false,\"message\":\"用户未登录\"}";
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                // 获取购物车内容
                try {
                    ShoppingCart cart = cartService.getCart(session.userId);
                    return buildCartResponse(cart);
                } catch (Exception e) {
                    return "{\"success\":false,\"message\":\"获取购物车失败: " + e.getMessage() + "\"}";
                }
            } else if ("POST".equals(exchange.getRequestMethod())) {
                // 添加到购物车
                String requestBody = readRequestBody(exchange);
                String productIdStr = extractJsonValue(requestBody, "productId");
                String quantityStr = extractJsonValue(requestBody, "quantity");
                
                int productId = Integer.parseInt(productIdStr);
                int quantity = quantityStr != null ? Integer.parseInt(quantityStr) : 1;
                
                try {
                    cartService.addToCart(session.userId, productId, quantity);
                    return "{\"success\":true,\"message\":\"商品已添加到购物车\"}";
                } catch (Exception e) {
                    return "{\"success\":false,\"message\":\"" + e.getMessage() + "\"}";
                }
            }
            
            return "{\"success\":false,\"message\":\"不支持的HTTP方法\"}";
        }
    }

    // 管理员统计处理器
    private class AdminStatsHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            UserSession session = getSession(exchange);
            if (session == null || session.role != UserRole.ADMIN) {
                return "{\"success\":false,\"message\":\"需要管理员权限\"}";
            }

            AdminService.DatabaseStats stats = adminService.getDatabaseStats(session.userId);
            
            return String.format(
                "{\"success\":true,\"data\":{\"totalUsers\":%d,\"totalProducts\":%d,\"totalOrders\":%d,\"totalRevenue\":%.2f}}",
                stats.getTotalUsers(),
                stats.getTotalProducts(),
                stats.getTotalOrders(),
                stats.getTotalRevenue()
            );
        }
    }

    // 管理员用户管理处理器
    private class AdminUsersHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            UserSession session = getSession(exchange);
            if (session == null || session.role != UserRole.ADMIN) {
                return "{\"success\":false,\"message\":\"需要管理员权限\"}";
            }

            if ("GET".equals(exchange.getRequestMethod())) {
                List<Map<String, Object>> userManagementInfo = adminService.getUserManagementInfo(session.userId, 50);
                
                StringBuilder sb = new StringBuilder();
                sb.append("{\"success\":true,\"data\":{\"users\":[");
                
                for (int i = 0; i < userManagementInfo.size(); i++) {
                    Map<String, Object> user = userManagementInfo.get(i);
                    if (i > 0) sb.append(",");
                    sb.append(String.format(
                        "{\"id\":%d,\"username\":\"%s\",\"role\":\"%s\",\"loginCount\":%d,\"lastLoginAt\":\"%s\"}",
                        user.get("id"),
                        user.get("username"),
                        user.get("role"),
                        user.get("loginCount"),
                        user.get("lastLoginAt") != null ? user.get("lastLoginAt").toString() : ""
                    ));
                }
                
                sb.append("]}}");
                return sb.toString();
            }
            
            return "{\"success\":false,\"message\":\"不支持的HTTP方法\"}";
        }
    }

    // 管理员商品管理处理器
    private class AdminProductsHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            UserSession session = getSession(exchange);
            if (session == null || session.role != UserRole.ADMIN) {
                return "{\"success\":false,\"message\":\"需要管理员权限\"}";
            }

            // 复用商品处理器的逻辑
            ProductsHandler productsHandler = new ProductsHandler();
            return productsHandler.handleRequest(exchange);
        }
    }

    // 静态文件处理器（简单实现）
    private class StaticFileHandler extends BaseHandler {
        @Override
        protected String handleRequest(HttpExchange exchange) throws Exception {
            return "{\"message\":\"请访问 http://localhost:3000 查看Web UI（需要先运行 npm run dev）\"}";
        }
    }

    // 工具方法：构建购物车响应
    private String buildCartResponse(ShoppingCart cart) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"success\":true,\"data\":{\"items\":[");
        
        if (cart.getItems() != null) {
            for (int i = 0; i < cart.getItems().size(); i++) {
                com.microbusiness.model.CartItem item = cart.getItems().get(i);
                if (i > 0) sb.append(",");
                sb.append(String.format(
                    "{\"id\":%d,\"productId\":%d,\"name\":\"%s\",\"price\":%.2f,\"quantity\":%d,\"subtotal\":%.2f}",
                    item.getId(),
                    item.getProduct().getId(),
                    escapeJson(item.getProduct().getName()),
                    item.getProduct().getPrice(),
                    item.getQuantity(),
                    item.getProduct().getPrice() * item.getQuantity()
                ));
            }
        }
        
        sb.append(String.format(
            "],\"totalAmount\":%.2f,\"discountAmount\":%.2f,\"finalAmount\":%.2f}}",
            cart.getTotalAmount(),
            cart.getDiscountAmount(),
            cart.getFinalAmount()
        ));
        
        return sb.toString();
    }

    // 工具方法：简单的JSON值提取
    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;
        
        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;
        
        int valueStart = colonIndex + 1;
        while (valueStart < json.length() && (json.charAt(valueStart) == ' ' || json.charAt(valueStart) == '\t')) {
            valueStart++;
        }
        
        if (valueStart >= json.length()) return null;
        
        if (json.charAt(valueStart) == '"') {
            // 字符串值
            valueStart++;
            int valueEnd = json.indexOf('"', valueStart);
            if (valueEnd == -1) return null;
            return json.substring(valueStart, valueEnd);
        } else {
            // 数字或布尔值
            int valueEnd = valueStart;
            while (valueEnd < json.length() && 
                   json.charAt(valueEnd) != ',' && 
                   json.charAt(valueEnd) != '}' && 
                   json.charAt(valueEnd) != ' ') {
                valueEnd++;
            }
            return json.substring(valueStart, valueEnd);
        }
    }

    // 工具方法：JSON转义
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }

    // 主方法用于测试
    public static void main(String[] args) {
        try {
            SimpleWebApiServer server = new SimpleWebApiServer();
            server.start();
            
            // 保持服务器运行
            Runtime.getRuntime().addShutdownHook(new Thread(server::stop));
            
            System.out.println("按 Ctrl+C 停止服务器");
            Thread.currentThread().join();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}