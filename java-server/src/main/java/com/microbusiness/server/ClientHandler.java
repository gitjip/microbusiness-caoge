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
                    int productId = Integer.parseInt(data);
                    cartService.addToCart(currentUser.getId(), productId, 1);
                    return ProtocolParser.formatSuccessResponse("20020001", "商品已添加到购物车");
                    
                case "1003": // 获取购物车内容
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    ShoppingCart cart = cartService.getCart(currentUser.getId());
                    return ProtocolParser.formatCartResponse(cart);
                    
                case "1004": // 修改购物车商品数量
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    String[] parts = data.split(",");
                    int itemId = Integer.parseInt(parts[0]);
                    int quantity = Integer.parseInt(parts[1]);
                    cartService.updateCartItem(currentUser.getId(), itemId, quantity);
                    return ProtocolParser.formatSuccessResponse("2004", "购物车已更新");
                    
                case "1005": // 从购物车移除商品
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    int removeId = Integer.parseInt(data);
                    cartService.removeFromCart(currentUser.getId(), removeId);
                    return ProtocolParser.formatSuccessResponse("2005", "商品已从购物车移除");
                    
                case "1006": // 结算
                    if (!validateSession()) return ProtocolParser.formatErrorResponse("请先登录");
                    Order order = orderService.checkout(currentUser.getId());
                    return ProtocolParser.formatOrderResponse(order);
                    
                case "1007": // 获取商品分类
                    List<String> categories = productService.getCategories();
                    return ProtocolParser.formatCategoryListResponse(categories);
                    
                case "1008": // 按分类获取商品
                    List<Product> categoryProducts = productService.getProductsByCategory(data);
                    return ProtocolParser.formatProductListResponse(categoryProducts);
                    
                case "1009": // 用户登录
                    String[] loginData = data.split(",");
                    if (loginData.length < 2) {
                        return ProtocolParser.formatErrorResponse("登录参数错误");
                    }
                    User user = UserDAO.findByUsername(loginData[0]);
                    if (user != null && user.getPassword().equals(loginData[1])) {
                        currentUser = user;
                        sessionId = SessionManager.getInstance().createSession(user);
                        return ProtocolParser.formatSuccessResponse("2009", sessionId);
                    } else {
                        return ProtocolParser.formatErrorResponse("用户名或密码错误");
                    }
                    
                case "1010": // 用户注册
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
                    
                default:
                    return ProtocolParser.formatErrorResponse("未知命令");
            }
        } catch (Exception e) {
            logger.error("Error processing request: " + e.getMessage(), e);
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