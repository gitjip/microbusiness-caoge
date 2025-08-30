package com.microbusiness.service;

import com.microbusiness.dao.ProductDAO;
import com.microbusiness.exception.InsufficientStockException;
import com.microbusiness.exception.ProductNotFoundException;
import com.microbusiness.model.CartItem;
import com.microbusiness.model.Product;
import com.microbusiness.model.ShoppingCart;
import com.microbusiness.model.User;
import com.microbusiness.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

/**
 * 购物车服务
 */
public class CartService {
    
    public void addToCart(int userId, int productId, int quantity) {
        // 检查商品是否存在
        Product product = ProductDAO.findById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        // 检查库存
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId, quantity, product.getStock());
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // 获取用户
            User user = session.get(User.class, userId);
            if (user == null) {
                throw new IllegalArgumentException("用户不存在: " + userId);
            }
            
            // 检查购物车中是否已有该商品
            Query<CartItem> query = session.createQuery(
                "from CartItem where user.id = :userId and product.id = :productId", 
                CartItem.class
            );
            query.setParameter("userId", userId);
            query.setParameter("productId", productId);
            CartItem existingItem = query.uniqueResult();
            
            if (existingItem != null) {
                // 更新数量
                int newQuantity = existingItem.getQuantity() + quantity;
                if (product.getStock() < newQuantity) {
                    throw new InsufficientStockException(productId, newQuantity, product.getStock());
                }
                existingItem.setQuantity(newQuantity);
                session.update(existingItem);
            } else {
                // 添加新商品
                CartItem newItem = new CartItem(user, product, quantity);
                session.save(newItem);
            }
            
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
    
    public ShoppingCart getCart(int userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        
        try {
            // 获取购物车中的所有商品
            Query<CartItem> query = session.createQuery(
                "from CartItem where user.id = :userId", 
                CartItem.class
            );
            query.setParameter("userId", userId);
            List<CartItem> items = query.list();
            
            // 构建购物车对象
            ShoppingCart cart = new ShoppingCart();
            cart.setItems(items);
            
            return cart;
        } finally {
            session.close();
        }
    }
    
    public void updateCartItem(int userId, int productId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(userId, productId);
            return;
        }
        
        // 检查商品是否存在和库存是否足够
        Product product = ProductDAO.findById(productId);
        if (product == null) {
            throw new ProductNotFoundException(productId);
        }
        
        if (product.getStock() < quantity) {
            throw new InsufficientStockException(productId, quantity, product.getStock());
        }
        
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // 查找购物车项
            Query<CartItem> query = session.createQuery(
                "from CartItem where user.id = :userId and product.id = :productId", 
                CartItem.class
            );
            query.setParameter("userId", userId);
            query.setParameter("productId", productId);
            CartItem item = query.uniqueResult();
            
            if (item != null) {
                item.setQuantity(quantity);
                session.update(item);
            } else {
                // 如果不存在，则添加新项
                User user = session.get(User.class, userId);
                if (user == null) {
                    throw new IllegalArgumentException("用户不存在: " + userId);
                }
                
                CartItem newItem = new CartItem(user, product, quantity);
                session.save(newItem);
            }
            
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
    
    public void removeFromCart(int userId, int productId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // 查找并删除购物车项
            Query<CartItem> query = session.createQuery(
                "from CartItem where user.id = :userId and product.id = :productId", 
                CartItem.class
            );
            query.setParameter("userId", userId);
            query.setParameter("productId", productId);
            CartItem item = query.uniqueResult();
            
            if (item != null) {
                session.delete(item);
            }
            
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
    
    public void clearCart(int userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = null;
        
        try {
            transaction = session.beginTransaction();
            
            // 删除用户的所有购物车项
            Query<?> query = session.createQuery(
                "delete from CartItem where user.id = :userId"
            );
            query.setParameter("userId", userId);
            query.executeUpdate();
            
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