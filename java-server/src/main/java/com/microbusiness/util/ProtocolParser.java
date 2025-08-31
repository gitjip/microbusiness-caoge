package com.microbusiness.util;

import com.microbusiness.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.util.List;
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
            String jsonData = objectMapper.writeValueAsString(order);
            return "2006:" + jsonData;
        } catch (JsonProcessingException e) {
            logger.log(Level.SEVERE, "Failed to format order response", e);
            return formatErrorResponse("服务器错误: 无法格式化订单数据");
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
}