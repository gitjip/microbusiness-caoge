package com.microbusiness.service;

import com.microbusiness.dao.OrderDAO;
import com.microbusiness.dao.ProductDAO;
import com.microbusiness.exception.InsufficientStockException;
import com.microbusiness.exception.ProductNotFoundException;
import com.microbusiness.model.*;
import com.microbusiness.strategy.PromotionContext;
import com.microbusiness.strategy.PromotionStrategy;
import com.microbusiness.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

/**
 * 订单服务
 */
public class OrderService {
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
}