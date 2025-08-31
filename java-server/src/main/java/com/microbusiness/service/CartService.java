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
        System.out.println("=== CartService.addToCart called ===");
        System.out.println("UserId: " + userId + ", ProductId: " + productId + ", Quantity: " + quantity);
        
        Session session = null;
        Transaction transaction = null;
        
        try {
            // 先检查商品是否存在
            Product product = ProductDAO.findById(productId);
            if (product == null) {
                System.err.println("Product not found: " + productId);
                throw new ProductNotFoundException(productId);
            }
            System.out.println("Product found: " + product.getName() + ", Stock: " + product.getStock());
            
            // 检查库存
            if (product.getStock() < quantity) {
                System.err.println("Insufficient stock. Required: " + quantity + ", Available: " + product.getStock());
                throw new InsufficientStockException(productId, quantity, product.getStock());
            }
            
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            System.out.println("Database session and transaction started");
            
            // 获取用户 - 使用session内的查询
            User user = session.get(User.class, userId);
            if (user == null) {
                throw new IllegalArgumentException("用户不存在: " + userId);
            }
            
            // 重新在当前session中获取产品对象
            Product sessionProduct = session.get(Product.class, productId);
            if (sessionProduct == null) {
                throw new ProductNotFoundException(productId);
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
                if (sessionProduct.getStock() < newQuantity) {
                    throw new InsufficientStockException(productId, newQuantity, sessionProduct.getStock());
                }
                existingItem.setQuantity(newQuantity);
                session.update(existingItem);
                System.out.println("Updated cart item: userId=" + userId + ", productId=" + productId + ", newQuantity=" + newQuantity);
            } else {
                // 添加新商品
                CartItem newItem = new CartItem(user, sessionProduct, quantity);
                session.save(newItem);
                System.out.println("Added new cart item: userId=" + userId + ", productId=" + productId + ", quantity=" + quantity);
            }
            
            // 提交事务
            transaction.commit();
            System.out.println("Transaction committed successfully for user " + userId);
            
        } catch (Exception e) {
            System.err.println("=== Error in CartService.addToCart ===");
            System.err.println("Error adding to cart: " + e.getMessage());
            e.printStackTrace();
            if (transaction != null) {
                try {
                    transaction.rollback();
                    System.out.println("Transaction rolled back");
                } catch (Exception rollbackEx) {
                    System.err.println("Error rolling back transaction: " + rollbackEx.getMessage());
                }
            }
            throw e;
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Exception closeEx) {
                    System.err.println("Error closing session: " + closeEx.getMessage());
                }
            }
            System.out.println("=== CartService.addToCart completed ===");
        }
    }
    
    public ShoppingCart getCart(int userId) {
        Session session = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            
            // 获取购物车中的所有商品
            Query<CartItem> query = session.createQuery(
                "from CartItem where user.id = :userId", 
                CartItem.class
            );
            query.setParameter("userId", userId);
            List<CartItem> items = query.list();
            
            System.out.println("Found " + items.size() + " cart items for user " + userId);
            
            // 构建购物车对象
            ShoppingCart cart = new ShoppingCart();
            cart.setUserId(userId);
            cart.setItems(items);
            
            // 计算总金额
            double totalAmount = 0.0;
            if (items != null && !items.isEmpty()) {
                for (CartItem item : items) {
                    if (item.getProduct() != null) {
                        double itemTotal = item.getProduct().getPrice() * item.getQuantity();
                        totalAmount += itemTotal;
                        System.out.println("Item: " + item.getProduct().getName() + 
                                         ", Price: " + item.getProduct().getPrice() + 
                                         ", Quantity: " + item.getQuantity() + 
                                         ", Subtotal: " + itemTotal);
                    }
                }
            }
            
            cart.setTotalAmount(totalAmount);
            cart.setDiscountAmount(0.0);
            cart.setFinalAmount(totalAmount);
            
            System.out.println("Cart for user " + userId + " has " + items.size() + " items, total: " + totalAmount);
            
            return cart;
        } catch (Exception e) {
            System.err.println("Error getting cart for user " + userId + ": " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            if (session != null) {
                try {
                    session.close();
                } catch (Exception closeEx) {
                    System.err.println("Error closing session: " + closeEx.getMessage());
                }
            }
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