package com.microbusiness.service;

import com.microbusiness.dao.OrderDAO;
import com.microbusiness.exception.InsufficientStockException;
import com.microbusiness.model.*;
import com.microbusiness.strategy.PromotionContext;
import com.microbusiness.util.HibernateUtil;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import javax.persistence.LockModeType;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * 订单服务
 */
public class OrderService {
    private static final Logger logger = LogManager.getLogger(OrderService.class);
    private PromotionService promotionService;
    
    public OrderService() {
        this.promotionService = new PromotionService();
    }
    
    public Order checkout(int userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // 获取用户
            User user = session.get(User.class, userId);
            if (user == null) {
                throw new IllegalArgumentException("用户不存在: " + userId);
            }
            
            // 获取购物车
            Query<CartItem> cartQuery = session.createQuery(
                "from CartItem where user.id = :userId", 
                CartItem.class
            );
            cartQuery.setParameter("userId", userId);
            List<CartItem> cartItems = cartQuery.list();
            
            if (cartItems.isEmpty()) {
                throw new IllegalArgumentException("购物车为空");
            }
            
            // 创建订单
            ShoppingCart cart = new ShoppingCart();
            cart.setItems(cartItems);
            
            // 应用促销策略
            PromotionContext promotionContext = promotionService.getCurrentPromotion();
            double discount = promotionContext.applyPromotion(cart);
            
            Order order = new Order(
                user, 
                cart.getTotalAmount(), 
                discount, 
                cart.getFinalAmount(), 
                "PENDING"
            );
            
            // 添加订单项
            for (CartItem cartItem : cartItems) {
                Product product = cartItem.getProduct();
                
                // 检查库存
                if (product.getStock() < cartItem.getQuantity()) {
                    throw new InsufficientStockException(
                        product.getId(), 
                        cartItem.getQuantity(), 
                        product.getStock()
                    );
                }
                
                // 创建订单项
                OrderItem orderItem = new OrderItem(
                    order, 
                    product, 
                    cartItem.getQuantity(), 
                    product.getPrice()
                );
                order.addItem(orderItem);
                
                // 更新库存
                product.setStock(product.getStock() - cartItem.getQuantity());
                session.update(product);
            }
            
            // 保存订单
            session.save(order);
            
            // 清空购物车
            Query<?> deleteQuery = session.createQuery(
                "delete from CartItem where user.id = :userId"
            );
            deleteQuery.setParameter("userId", userId);
            deleteQuery.executeUpdate();
            
            transaction.commit();
            return order;
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public Order getOrderById(int orderId) {
        return OrderDAO.findById(orderId);
    }
    
    public List<Order> getOrdersByUser(int userId) {
        return OrderDAO.findByUser(userId);
    }
    
    public List<Order> getAllOrders() {
        return OrderDAO.findAll();
    }
    
    public void updateOrderStatus(int orderId, String status) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("订单不存在: " + orderId);
            }
            
            order.setStatus(status);
            order.setUpdatedAt(new Date());
            session.update(order);
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    public void cancelOrder(int orderId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new IllegalArgumentException("订单不存在: " + orderId);
            }
            
            // 恢复库存
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                session.update(product);
            }
            
            // 更新订单状态
            order.setStatus("CANCELLED");
            order.setUpdatedAt(new Date());
            session.update(order);
            
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        } finally {
            session.close();
        }
    }
    
    /**
     * 选择性结算 - 用户可以选择购物车中的特定商品和数量进行结算
     * @param userId 用户ID
     * @param selectedItems 选择的商品列表 (productId -> quantity)
     * @return 订单对象
     */
    public Order checkoutSelected(int userId, Map<Integer, Integer> selectedItems) {
        logger.info("=== 开始选择性结算 ===");
        logger.info("用户ID: {}, 选择商品数量: {}", userId, selectedItems != null ? selectedItems.size() : 0);
        
        // 前置参数验证
        if (selectedItems == null || selectedItems.isEmpty()) {
            logger.warn("选择性结算失败：未选择任何商品，用户ID: {}", userId);
            throw new IllegalArgumentException("请选择要结算的商品");
        }
        
        // 验证选择商品的合理性
        if (selectedItems.size() > 100) {
            logger.warn("选择性结算失败：选择商品种类过多，用户ID: {}, 商品种类数: {}", userId, selectedItems.size());
            throw new IllegalArgumentException("单次最多只能选择100种不同商品");
        }
        
        // 打印选择的商品详情
        StringBuilder selectedItemsStr = new StringBuilder();
        for (Map.Entry<Integer, Integer> entry : selectedItems.entrySet()) {
            selectedItemsStr.append("商品ID:").append(entry.getKey())
                           .append("->数量:").append(entry.getValue()).append("; ");
        }
        logger.info("选择的商品: {}", selectedItemsStr.toString());
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            logger.debug("数据库事务已开始");
            
            // 获取用户
            User user = session.get(User.class, userId);
            if (user == null) {
                logger.error("选择性结算失败：用户不存在，用户ID: {}", userId);
                throw new IllegalArgumentException("用户不存在: " + userId);
            }
            logger.debug("获取用户成功: {}", user.getUsername());
            
            // 获取用户的购物车（使用悲观锁防止并发修改）
            Query<CartItem> cartQuery = session.createQuery(
                "from CartItem where user.id = :userId", 
                CartItem.class
            );
            cartQuery.setParameter("userId", userId);
            cartQuery.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<CartItem> cartItems = cartQuery.list();
            
            logger.info("获取用户购物车，购物车商品数量: {}", cartItems.size());
            
            if (cartItems.isEmpty()) {
                logger.warn("选择性结算失败：购物车为空，用户ID: {}", userId);
                throw new IllegalArgumentException("购物车为空");
            }
            
            // 创建购物车商品映射，便于快速查找
            Map<Integer, CartItem> cartItemMap = cartItems.stream()
                .collect(Collectors.toMap(
                    item -> item.getProduct().getId(),
                    item -> item
                ));
            
            // 预先加载所有相关商品信息（使用悲观锁）
            List<Integer> productIds = new ArrayList<>(selectedItems.keySet());
            Query<Product> productQuery = session.createQuery(
                "from Product where id in :productIds", 
                Product.class
            );
            productQuery.setParameter("productIds", productIds);
            productQuery.setLockMode(LockModeType.PESSIMISTIC_WRITE);
            List<Product> products = productQuery.list();
            
            logger.debug("预加载商品信息完成，商品数量: {}", products.size());
            
            // 验证并创建选择的商品列表
            List<CartItem> selectedCartItems = new ArrayList<>();
            double totalAmount = 0.0;
            
            logger.info("开始验证选择的商品");
            for (Map.Entry<Integer, Integer> entry : selectedItems.entrySet()) {
                int productId = entry.getKey();
                int selectedQuantity = entry.getValue();
                
                logger.debug("验证商品: ID={}, 选择数量={}", productId, selectedQuantity);
                
                // 再次验证数量（防御性编程）
                if (selectedQuantity <= 0) {
                    logger.error("商品数量验证失败：数量必须大于0，商品ID: {}, 数量: {}", productId, selectedQuantity);
                    throw new IllegalArgumentException("商品数量必须大于0: " + productId);
                }
                
                if (selectedQuantity > 10000) {
                    logger.error("商品数量验证失败：数量过大，商品ID: {}, 数量: {}", productId, selectedQuantity);
                    throw new IllegalArgumentException("单个商品数量不能超过10000: " + productId);
                }
                
                // 在购物车中查找对应商品
                CartItem cartItem = cartItemMap.get(productId);
                if (cartItem == null) {
                    logger.error("商品验证失败：商品不在购物车中，商品ID: {}", productId);
                    throw new IllegalArgumentException("商品不在购物车中: " + productId);
                }
                
                logger.debug("找到购物车商品: ID={}, 购物车数量={}", productId, cartItem.getQuantity());
                
                // 验证选择的数量不超过购物车中的数量
                if (selectedQuantity > cartItem.getQuantity()) {
                    logger.error("数量验证失败：选择数量超过购物车数量，商品ID: {}, 购物车数量: {}, 选择数量: {}", 
                               productId, cartItem.getQuantity(), selectedQuantity);
                    throw new IllegalArgumentException(
                        String.format("选择的数量超过购物车中的数量。商品ID: %d, 购物车数量: %d, 选择数量: %d", 
                                    productId, cartItem.getQuantity(), selectedQuantity)
                    );
                }
                
                // 检查库存（使用最新的库存信息）
                Product product = cartItem.getProduct();
                // 重新从数据库获取最新库存
                session.refresh(product);
                
                if (product.getStock() < selectedQuantity) {
                    logger.error("库存验证失败：库存不足，商品ID: {}, 需要数量: {}, 可用库存: {}", 
                               productId, selectedQuantity, product.getStock());
                    throw new InsufficientStockException(
                        productId, 
                        selectedQuantity, 
                        product.getStock()
                    );
                }
                
                logger.debug("商品验证通过: ID={}, 名称={}, 选择数量={}, 库存={}, 单价={}", 
                           productId, product.getName(), selectedQuantity, product.getStock(), product.getPrice());
                
                // 创建选择的购物车项目用于计算总价
                CartItem selectedItem = new CartItem();
                selectedItem.setProduct(product);
                selectedItem.setQuantity(selectedQuantity);
                selectedCartItems.add(selectedItem);
                
                double itemTotal = product.getPrice() * selectedQuantity;
                totalAmount += itemTotal;
                logger.debug("商品小计: ID={}, 单价={}, 数量={}, 小计={}", 
                           productId, product.getPrice(), selectedQuantity, itemTotal);
            }
            
            logger.info("所有商品验证完成，选择商品总数: {}, 总金额: {}", selectedCartItems.size(), totalAmount);
            
            // 验证总金额的合理性
            if (totalAmount <= 0) {
                logger.error("订单金额验证失败：总金额必须大于0，当前金额: {}", totalAmount);
                throw new IllegalArgumentException("订单金额必须大于0");
            }
            
            if (totalAmount > 1000000) { // 100万限制
                logger.error("订单金额验证失败：单笔订单金额过大，当前金额: {}", totalAmount);
                throw new IllegalArgumentException("单笔订单金额不能超过100万");
            }
            
            // 应用促销策略
            ShoppingCart tempCart = new ShoppingCart();
            tempCart.setItems(selectedCartItems);
            tempCart.setTotalAmount(totalAmount);
            
            logger.debug("开始应用促销策略");
            PromotionContext promotionContext = promotionService.getCurrentPromotion();
            double discount = promotionContext.applyPromotion(tempCart);
            double finalAmount = totalAmount - discount;
            
            // 确保最终金额不为负数
            if (finalAmount < 0) {
                logger.warn("促销后金额为负数，调整为0，原金额: {}, 折扣: {}", totalAmount, discount);
                finalAmount = 0.0;
                discount = totalAmount;
            }
            
            logger.info("促销策略应用完成，原始金额: {}, 折扣金额: {}, 最终金额: {}", totalAmount, discount, finalAmount);
            
            // 创建订单
            Order order = new Order(
                user, 
                totalAmount, 
                discount, 
                finalAmount, 
                "PENDING"
            );
            
            logger.info("创建订单成功，订单状态: PENDING");
            
            // 添加订单项并更新库存
            logger.debug("开始创建订单项并更新库存");
            for (CartItem selectedItem : selectedCartItems) {
                Product product = selectedItem.getProduct();
                int selectedQuantity = selectedItem.getQuantity();
                final int originalProductId = product.getId(); // 保存原始商品ID
                
                logger.debug("准备创建订单项: 商品ID={}, 名称={}, 数量={}, 单价={}", 
                           product.getId(), product.getName(), selectedQuantity, product.getPrice());
                
                // 验证商品信息并获取有效的商品对象
                Product validProduct = product;
                if (product.getName() == null || product.getName().trim().isEmpty()) {
                    logger.error("商品名称为空，重新从数据库获取，商品ID: {}", product.getId());
                    // 重新从数据库获取商品信息
                    Product freshProduct = session.get(Product.class, product.getId());
                    if (freshProduct != null && freshProduct.getName() != null) {
                        validProduct = freshProduct;
                        logger.info("重新获取商品信息成功: ID={}, 名称={}", validProduct.getId(), validProduct.getName());
                    } else {
                        logger.warn("无法从数据库获取有效商品信息，将使用默认值，商品ID: {}", product.getId());
                    }
                }
                
                // 创建订单项
                OrderItem orderItem = new OrderItem(
                    order, 
                    validProduct, 
                    selectedQuantity, 
                    validProduct.getPrice()
                );
                
                // 验证订单项的关键字段
                if (orderItem.getProductName() == null || orderItem.getProductName().trim().isEmpty()) {
                    logger.error("OrderItem的productName为空，手动设置，商品ID: {}", validProduct.getId());
                    orderItem.setProductName(validProduct.getName() != null ? validProduct.getName() : "未知商品");
                }
                
                logger.debug("OrderItem创建完成: productName={}, quantity={}, price={}, totalPrice={}", 
                           orderItem.getProductName(), orderItem.getQuantity(), orderItem.getPrice(), orderItem.getTotalPrice());
                
                order.addItem(orderItem);
                
                logger.debug("订单项添加到订单: 商品ID={}, 名称={}, 数量={}, 单价={}", 
                           validProduct.getId(), orderItem.getProductName(), selectedQuantity, validProduct.getPrice());
                
                // 更新库存（使用validProduct确保是有效的商品对象）
                int oldStock = validProduct.getStock();
                int newStock = oldStock - selectedQuantity;
                validProduct.setStock(newStock);
                session.update(validProduct);
                
                logger.debug("更新商品库存: ID={}, 原库存={}, 新库存={}", 
                           validProduct.getId(), oldStock, newStock);
                
                // 更新购物车中的商品数量
                final int productIdForFilter = originalProductId;
                CartItem cartItem = cartItems.stream()
                    .filter(item -> item.getProduct().getId() == productIdForFilter)
                    .findFirst()
                    .get();
                
                int oldCartQuantity = cartItem.getQuantity();
                int remainingQuantity = oldCartQuantity - selectedQuantity;
                
                if (remainingQuantity <= 0) {
                    // 如果数量为0或负数，从购物车中移除
                    session.delete(cartItem);
                    logger.debug("从购物车移除商品: ID={}, 原数量={}, 结算数量={}", 
                               originalProductId, oldCartQuantity, selectedQuantity);
                } else {
                    // 更新购物车中的数量
                    cartItem.setQuantity(remainingQuantity);
                    session.update(cartItem);
                    logger.debug("更新购物车商品数量: ID={}, 原数量={}, 结算数量={}, 剩余数量={}", 
                               originalProductId, oldCartQuantity, selectedQuantity, remainingQuantity);
                }
            }
            
            // 保存订单
            session.save(order);
            logger.info("订单保存成功，订单ID: {}", order.getId());
            
            transaction.commit();
            logger.info("=== 选择性结算完成 ===");
            logger.info("用户ID: {}, 订单ID: {}, 最终金额: {}, 订单项数量: {}", 
                       userId, order.getId(), order.getFinalAmount(), order.getItems().size());
            
            return order;
        } catch (Exception e) {
            logger.error("选择性结算失败，用户ID: {}, 错误信息: {}", userId, e.getMessage(), e);
            if (transaction != null) {
                transaction.rollback();
                logger.debug("事务已回滚");
            }
            throw e;
        } finally {
            session.close();
            logger.debug("数据库连接已关闭");
        }
    }
}