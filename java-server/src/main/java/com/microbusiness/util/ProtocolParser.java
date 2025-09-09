package com.microbusiness.util;

import com.microbusiness.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 协议解析工具类
 */
public class ProtocolParser {
    private static final Logger logger = Logger.getLogger(ProtocolParser.class.getName());
    private static final ObjectMapper objectMapper = new ObjectMapper();
    
    static {
        // 配置ObjectMapper
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        objectMapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        objectMapper.setSerializationInclusion(JsonInclude.Include.NON_NULL);
        // 忽略未知属性，避免序列化时出错
        objectMapper.configure(SerializationFeature.FAIL_ON_UNWRAPPED_TYPE_IDENTIFIERS, false);
    }
    
    /**
     * 解析请求命令
     * @param request 请求字符串
     * @return 命令代码
     */
    public static String parseCommand(String request) {
        if (request == null || request.length() < 4) {
            throw new IllegalArgumentException("Invalid request format");
        }
        
        // 检查是否有会话ID前缀 (UUID格式: 36字符)
        if (request.contains(":")) {
            String[] parts = request.split(":", 3);
            
            // 判断第一部分是否为sessionId (UUID长度为36)
            if (parts[0].length() == 36 && parts[0].matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
                // 格式: sessionId:command:data
                return parts.length > 1 ? parts[1] : "";
            } else {
                // 格式: command:data
                return parts[0];
            }
        } else {
            return request.substring(0, 4);
        }
    }
    
    /**
     * 解析请求数据
     * @param request 请求字符串
     * @return 数据部分
     */
    public static String parseData(String request) {
        if (request == null) {
            return "";
        }
        
        // 检查是否有会话ID前缀
        if (request.contains(":")) {
            String[] parts = request.split(":", 3);
            
            // 判断第一部分是否为sessionId (UUID长度为36)
            if (parts[0].length() == 36 && parts[0].matches("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$")) {
                // 格式: sessionId:command:data
                return parts.length > 2 ? parts[2] : "";
            } else {
                // 格式: command:data
                return parts.length > 1 ? parts[1] : "";
            }
        } else {
            return request.length() > 4 ? request.substring(4) : "";
        }
    }
    
    /**
     * 解析会话ID
     * @param request 请求字符串
     * @return 会话ID
     */
    public static String parseSessionId(String request) {
        if (request == null || !request.contains(":")) {
            return null;
        }
        
        String[] parts = request.split(":", 2);
        return parts[0];
    }
    
    /**
     * 格式化商品列表响应
     * @param products 商品列表
     * @return 响应字符串
     */
    public static String formatProductListResponse(List<Product> products) {
        try {
            String jsonData = objectMapper.writeValueAsString(products);
            return "2001:" + jsonData;
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to format product list response", e);
            return formatErrorResponse("服务器错误: 无法格式化商品数据");
        }
    }
    
    /**
     * 格式化购物车响应
     * @param cart 购物车
     * @return 响应字符串
     */
    public static String formatCartResponse(ShoppingCart cart) {
        try {
            if (cart == null) {
                // 返回空购物车
                ShoppingCart emptyCart = new ShoppingCart();
                emptyCart.setItems(new java.util.ArrayList<>());
                emptyCart.setTotalAmount(0.0);
                emptyCart.setDiscountAmount(0.0);
                emptyCart.setFinalAmount(0.0);
                String jsonData = objectMapper.writeValueAsString(emptyCart);
                return "2003:" + jsonData;
            }
            
            // 确保购物车有必要的字段
            if (cart.getItems() == null) {
                cart.setItems(new java.util.ArrayList<>());
            }
            
            String jsonData = objectMapper.writeValueAsString(cart);
            logger.info("Cart response JSON: " + jsonData);
            return "2003:" + jsonData;
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to format cart response", e);
            return formatErrorResponse("服务器错误: 无法格式化购物车数据");
        }
    }
    
    /**
     * 格式化订单响应
     * @param order 订单
     * @return 响应字符串
     */
    public static String formatOrderResponse(Order order) {
        try {
            // 添加详细的调试日志
            logger.info("开始格式化订单响应，订单ID: " + (order != null ? order.getId() : "null"));
            
            if (order == null) {
                logger.warning("订单对象为null");
                return formatErrorResponse("订单数据为空");
            }
            
            // 检查订单的关键字段
            logger.info("订单状态: " + order.getStatus());
            logger.info("订单总金额: " + order.getTotalAmount());
            logger.info("订单项数量: " + (order.getItems() != null ? order.getItems().size() : "null"));
            
            // 确保订单项不为null且已初始化
            if (order.getItems() == null) {
                order.setItems(new java.util.ArrayList<>());
                logger.info("订单项为null，已设置为空列表");
            }
            
            // 检查每个订单项
            for (int i = 0; i < order.getItems().size(); i++) {
                OrderItem item = order.getItems().get(i);
                if (item != null) {
                    logger.info("订单项 " + i + ": 商品ID=" + item.getId() + 
                              ", 商品名=" + item.getProduct().getName() + 
                              ", 数量=" + item.getQuantity() + 
                              ", 价格=" + item.getPrice());
                }
            }
            
            String jsonData = objectMapper.writeValueAsString(order);
            logger.info("订单JSON序列化成功: " + jsonData);
            return "2006:" + jsonData;
            
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "订单序列化失败，详细错误信息: " + e.getMessage(), e);
            
            // 输出更详细的错误信息
            if (order != null) {
                logger.severe("问题订单详情:");
                logger.severe("- 订单ID: " + order.getId());
                logger.severe("- 用户ID: " + order.getUser().getId());
                logger.severe("- 总金额: " + order.getTotalAmount());
                logger.severe("- 折扣金额: " + order.getDiscountAmount());
                logger.severe("- 最终金额: " + order.getFinalAmount());
                logger.severe("- 状态: " + order.getStatus());
                logger.severe("- 订单项数量: " + (order.getItems() != null ? order.getItems().size() : "null"));
            }
            
            return formatErrorResponse("服务器错误: 无法格式化订单数据 - " + e.getMessage());
        } catch (Exception e) {
            logger.log(Level.SEVERE, "订单格式化时发生未知错误: " + e.getMessage(), e);
            return formatErrorResponse("服务器错误: 订单处理异常 - " + e.getMessage());
        }
    }
    
    /**
     * 安全的订单响应格式化（备用方法）
     * @param order 订单
     * @return 响应字符串
     */
    public static String formatOrderResponseSafe(Order order) {
        try {
            if (order == null) {
                return formatErrorResponse("订单数据为空");
            }
            
            // 手动构建简化的订单JSON
            StringBuilder jsonBuilder = new StringBuilder();
            jsonBuilder.append("{");
            jsonBuilder.append("\"id\":").append(order.getId()).append(",");
            jsonBuilder.append("\"userId\":").append(order.getUser().getId()).append(",");
            jsonBuilder.append("\"totalAmount\":").append(order.getTotalAmount()).append(",");
            jsonBuilder.append("\"discountAmount\":").append(order.getDiscountAmount() > 0 ? order.getDiscountAmount() : 0.0).append(",");
            jsonBuilder.append("\"finalAmount\":").append(order.getFinalAmount()).append(",");
            jsonBuilder.append("\"status\":\"").append(order.getStatus() != null ? order.getStatus() : "PENDING").append("\",");
            
            // 处理订单项
            jsonBuilder.append("\"items\":[");
            if (order.getItems() != null && !order.getItems().isEmpty()) {
                for (int i = 0; i < order.getItems().size(); i++) {
                    OrderItem item = order.getItems().get(i);
                    if (i > 0) jsonBuilder.append(",");
                    jsonBuilder.append("{");
                    jsonBuilder.append("\"productId\":").append(item.getProduct().getId()).append(",");
                    jsonBuilder.append("\"productName\":\"").append(item.getProduct().getName() != null ? item.getProduct().getName().replace("\"", "\\\"") : "").append("\",");
                    jsonBuilder.append("\"price\":").append(item.getPrice()).append(",");
                    jsonBuilder.append("\"quantity\":").append(item.getQuantity());
                    jsonBuilder.append("}");
                }
            }
            jsonBuilder.append("]");
            jsonBuilder.append("}");
            
            String jsonData = jsonBuilder.toString();
            logger.info("使用安全方法格式化订单成功: " + jsonData);
            return "2006:" + jsonData;
            
        } catch (Exception e) {
            logger.log(Level.SEVERE, "安全订单格式化也失败了: " + e.getMessage(), e);
            return formatErrorResponse("服务器错误: 订单数据处理失败");
        }
    }
    
    /**
     * 格式化分类列表响应
     * @param categories 分类列表
     * @return 响应字符串
     */
    public static String formatCategoryListResponse(List<String> categories) {
        try {
            String jsonData = objectMapper.writeValueAsString(categories);
            return "2007:" + jsonData;
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to format category list response", e);
            return formatErrorResponse("服务器错误: 无法格式化分类数据");
        }
    }
    
    /**
     * 格式化成功响应
     * @param code 响应码
     * @param message 消息
     * @return 响应字符串
     */
    public static String formatSuccessResponse(String code, String message) {
        return code + ":" + message;
    }
    
    /**
     * 格式化错误响应
     * @param message 错误消息
     * @return 响应字符串
     */
    public static String formatErrorResponse(String message) {
        return "400:" + message;
    }
    
    /**
     * 格式化服务器错误响应
     * @param message 错误消息
     * @return 响应字符串
     */
    public static String formatServerErrorResponse(String message) {
        return "500:" + message;
    }
    
    /**
     * 解析JSON字符串到对象
     * @param json JSON字符串
     * @param clazz 目标类
     * @param <T> 泛型类型
     * @return 解析后的对象
     */
    public static <T> T parseJson(String json, Class<T> clazz) {
        try {
            return objectMapper.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to parse JSON: " + json, e);
            throw new IllegalArgumentException("Invalid JSON format", e);
        }
    }
    
    /**
     * 将对象转换为JSON字符串
     * @param obj 对象
     * @return JSON字符串
     */
    public static String toJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to convert object to JSON", e);
            throw new RuntimeException("Failed to convert object to JSON", e);
        }
    }
    
    /**
     * 解析选择商品数据
     * 格式：productId1:quantity1,productId2:quantity2,...
     * @param data 数据字符串
     * @return 商品ID到数量的映射
     */
    public static Map<Integer, Integer> parseSelectedItems(String data) {
        logger.info("=== 开始解析选择商品数据 ===");
        logger.info("原始数据: " + data);
        
        Map<Integer, Integer> selectedItems = new HashMap<>();
        
        if (data == null || data.trim().isEmpty()) {
            logger.warning("选择商品数据为空");
            throw new IllegalArgumentException("选择商品数据不能为空");
        }
        
        // 预处理数据：去除多余空格和特殊字符
        String cleanData = data.trim().replaceAll("\\s+", "");
        logger.info("清理后数据: " + cleanData);
        
        try {
            String[] pairs = cleanData.split(",");
            logger.info("解析到商品对数量: " + pairs.length);
            
            for (int i = 0; i < pairs.length; i++) {
                String pair = pairs[i].trim();
                if (pair.isEmpty()) {
                    logger.warning("跳过空的商品对，索引: " + i);
                    continue;
                }
                
                logger.fine("解析商品对 [" + i + "]: " + pair);
                String[] parts = pair.split(":");
                if (parts.length != 2) {
                    logger.severe("商品数据格式错误: " + pair);
                    throw new IllegalArgumentException("商品数据格式错误: " + pair + "，应为 productId:quantity");
                }
                
                // 解析并验证商品ID
                int productId;
                try {
                    productId = Integer.parseInt(parts[0].trim());
                } catch (NumberFormatException e) {
                    logger.severe("商品ID格式错误: " + parts[0]);
                    throw new IllegalArgumentException("商品ID必须为有效整数: " + parts[0]);
                }
                
                // 解析并验证数量
                int quantity;
                try {
                    quantity = Integer.parseInt(parts[1].trim());
                } catch (NumberFormatException e) {
                    logger.severe("商品数量格式错误: " + parts[1]);
                    throw new IllegalArgumentException("商品数量必须为有效整数: " + parts[1]);
                }
                
                logger.fine("解析商品: ID=" + productId + ", 数量=" + quantity);
                
                // 验证商品ID范围
                if (productId <= 0) {
                    logger.severe("商品ID验证失败: " + productId);
                    throw new IllegalArgumentException("商品ID必须大于0: " + productId);
                }
                
                // 验证数量范围
                if (quantity <= 0) {
                    logger.severe("商品数量验证失败: " + quantity);
                    throw new IllegalArgumentException("商品数量必须大于0: " + quantity);
                }
                
                // 验证数量上限（防止异常大的数量）
                if (quantity > 10000) {
                    logger.severe("商品数量超过最大限制: " + quantity);
                    throw new IllegalArgumentException("单个商品数量不能超过10000: " + quantity);
                }
                
                // 检查重复的商品ID
                if (selectedItems.containsKey(productId)) {
                    logger.warning("发现重复商品ID: " + productId + "，将累加数量");
                    int existingQuantity = selectedItems.get(productId);
                    int totalQuantity = existingQuantity + quantity;
                    if (totalQuantity > 10000) {
                        logger.severe("累加后数量超过最大限制: " + totalQuantity);
                        throw new IllegalArgumentException("商品ID " + productId + " 的总数量不能超过10000");
                    }
                    selectedItems.put(productId, totalQuantity);
                    logger.info("累加商品数量: ID=" + productId + ", 原数量=" + existingQuantity + ", 新增=" + quantity + ", 总计=" + totalQuantity);
                } else {
                    selectedItems.put(productId, quantity);
                    logger.fine("添加商品到选择列表: ID=" + productId + ", 数量=" + quantity);
                }
            }
            
            if (selectedItems.isEmpty()) {
                logger.warning("解析完成但没有有效的商品选择");
                throw new IllegalArgumentException("没有有效的商品选择");
            }
            
            // 验证选择商品数量不超过限制
            if (selectedItems.size() > 100) {
                logger.severe("选择商品种类过多: " + selectedItems.size());
                throw new IllegalArgumentException("单次最多只能选择100种不同商品");
            }
            
            logger.info("=== 商品数据解析完成 ===");
            logger.info("解析成功的商品数量: " + selectedItems.size());
            StringBuilder resultStr = new StringBuilder();
            for (Map.Entry<Integer, Integer> entry : selectedItems.entrySet()) {
                resultStr.append("ID:").append(entry.getKey())
                        .append("->数量:").append(entry.getValue()).append("; ");
            }
            logger.info("解析结果: " + resultStr.toString());
            
            return selectedItems;
            
        } catch (NumberFormatException e) {
            logger.severe("数字格式解析错误: " + e.getMessage());
            throw new IllegalArgumentException("商品ID或数量格式错误: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // 重新抛出已知的业务异常
            throw e;
        } catch (Exception e) {
            logger.severe("解析选择商品数据时发生未知错误: " + e.getMessage());
            throw new IllegalArgumentException("解析商品数据失败: " + e.getMessage());
        }
    }
}