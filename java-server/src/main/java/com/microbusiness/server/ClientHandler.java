package com.microbusiness.server;

import com.microbusiness.dao.OrderDAO;
import com.microbusiness.dao.ProductDAO;
import com.microbusiness.dao.UserDAO;
import com.microbusiness.model.Order;
import com.microbusiness.model.Product;
import com.microbusiness.model.ShoppingCart;
import com.microbusiness.model.User;
import com.microbusiness.service.CartService;
import com.microbusiness.service.OrderService;
import com.microbusiness.service.ProductService;
import com.microbusiness.util.ProtocolParser;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.List;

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
    
    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
        this.productService = new ProductService();
        this.cartService = new CartService();
        this.orderService = new OrderService();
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
                logger.info("Received from client: " + inputLine);
                
                // 处理客户端请求
                String response = processRequest(inputLine);
                
                // 发送响应前检查连接状态
                if (!clientSocket.isClosed() && out != null) {
                    out.println(response);
                    logger.info("Sent to client: " + response);
                }
            }
        } catch (java.net.SocketTimeoutException e) {
            logger.info("Client timeout: " + clientSocket.getInetAddress().getHostAddress());
        } catch (java.net.SocketException e) {
            // 客户端连接异常断开 - 这是正常情况，只记录INFO级别日志
            logger.info("Client disconnected: " + clientSocket.getInetAddress().getHostAddress() + 
                       " - " + e.getMessage());
        } catch (IOException e) {
            // 其他IO异常 - 记录ERROR级别
            logger.error("Error handling client: " + e.getMessage(), e);
        } catch (Exception e) {
            // 其他未预期异常
            logger.error("Unexpected error in ClientHandler: " + e.getMessage(), e);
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
                        logger.error("Error adding to cart", e);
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
                        
                        logger.info("Cart for user " + currentUser.getId() + " has " + 
                                   (cart.getItems() != null ? cart.getItems().size() : 0) + " items");
                        
                        return ProtocolParser.formatCartResponse(cart);
                    } catch (Exception e) {
                        logger.error("Error getting cart for user " + currentUser.getId(), e);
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
                        logger.error("Error updating cart item", e);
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
                        logger.error("Error removing from cart", e);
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
                        logger.error("Error during checkout", e);
                        return ProtocolParser.formatErrorResponse("结算失败: " + e.getMessage());
                    }
                    
                case "1007": // 获取商品分类
                    try {
                        List<String> categories = productService.getCategories();
                        return ProtocolParser.formatCategoryListResponse(categories);
                    } catch (Exception e) {
                        logger.error("Error getting categories", e);
                        return ProtocolParser.formatErrorResponse("获取分类失败: " + e.getMessage());
                    }
                    
                case "1008": // 按分类获取商品
                    try {
                        List<Product> categoryProducts = productService.getProductsByCategory(data);
                        return ProtocolParser.formatProductListResponse(categoryProducts);
                    } catch (Exception e) {
                        logger.error("Error getting products by category", e);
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
                            logger.info("User logged in successfully: " + user.getUsername() + ", Session: " + sessionId);
                            return ProtocolParser.formatSuccessResponse("2009", sessionId);
                        } else {
                            logger.warn("Login failed for username: " + username);
                            return ProtocolParser.formatErrorResponse("用户名或密码错误");
                        }
                    } catch (Exception e) {
                        logger.error("Error during login", e);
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
                        return ProtocolParser.formatSuccessResponse("2010", "注册成功");
                    } catch (Exception e) {
                        logger.error("Error during registration", e);
                        return ProtocolParser.formatErrorResponse("注册失败: " + e.getMessage());
                    }
                    
                default:
                    return ProtocolParser.formatErrorResponse("未知命令: " + command);
            }
        } catch (Exception e) {
            logger.error("Error processing request: " + request, e);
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
                logger.info("Session cleaned up: " + sessionId);
            }
            
            logger.info("Client resources cleaned up");
        } catch (IOException e) {
            logger.error("Error closing resources: " + e.getMessage(), e);
        }
    }
}