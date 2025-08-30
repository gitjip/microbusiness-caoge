package com.microbusiness.util;

import com.microbusiness.model.Product;
import com.microbusiness.model.User;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.hbm2ddl.SchemaExport;
import org.hibernate.tool.schema.TargetType;

import java.util.EnumSet;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * 数据库初始化工具类
 */
public class DatabaseInitializer {
    private static final Logger logger = Logger.getLogger(DatabaseInitializer.class.getName());
    
    /**
     * 初始化数据库
     */
    public static void initialize() {
        createSchema();
        insertSampleData();
        logger.info("Database initialized successfully");
    }
    
    /**
     * 创建数据库表结构
     */
    public static void createSchema() {
        try {
            // 创建ServiceRegistry
            StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();
            
            // 创建Metadata
            Metadata metadata = new MetadataSources(standardRegistry)
                .addAnnotatedClass(com.microbusiness.model.Product.class)
                .addAnnotatedClass(com.microbusiness.model.User.class)
                .addAnnotatedClass(com.microbusiness.model.CartItem.class)
                .addAnnotatedClass(com.microbusiness.model.Order.class)
                .addAnnotatedClass(com.microbusiness.model.OrderItem.class)
                .getMetadataBuilder()
                .build();
            
            // 创建SchemaExport
            SchemaExport schemaExport = new SchemaExport();
            schemaExport.setFormat(true);
            schemaExport.setOutputFile("database-scripts/schema-export.sql");
            
            // 执行DDL脚本
            schemaExport.execute(EnumSet.of(TargetType.DATABASE), SchemaExport.Action.CREATE, metadata);
            
            logger.info("Database schema created successfully");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to create database schema", e);
            throw new RuntimeException("Failed to create database schema", e);
        }
    }
    
    /**
     * 插入示例数据
     */
    public static void insertSampleData() {
        Session session = null;
        Transaction transaction = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            
            // 检查是否已存在数据
            Long userCount = (Long) session.createQuery("select count(*) from User").uniqueResult();
            if (userCount > 0) {
                logger.info("Sample data already exists, skipping insertion");
                return;
            }
            
            // 插入示例用户
            User admin = new User("admin", "admin123", "admin@example.com");
            User customer1 = new User("customer1", "password", "customer1@example.com");
            User customer2 = new User("customer2", "password", "customer2@example.com");
            
            session.save(admin);
            session.save(customer1);
            session.save(customer2);
            
            // 插入示例商品
            Product product1 = new Product(
                "iPhone 13", 
                5999.00, 
                100, 
                "最新款iPhone手机", 
                "手机", 
                "https://example.com/images/iphone13.jpg"
            );
            
            Product product2 = new Product(
                "MacBook Pro", 
                12999.00, 
                50, 
                "高性能笔记本电脑", 
                "电脑", 
                "https://example.com/images/macbookpro.jpg"
            );
            
            Product product3 = new Product(
                "AirPods Pro", 
                1999.00, 
                200, 
                "无线降噪耳机", 
                "耳机", 
                "https://example.com/images/airpodspro.jpg"
            );
            
            Product product4 = new Product(
                "iPad Air", 
                4799.00, 
                80, 
                "轻薄平板电脑", 
                "平板", 
                "https://example.com/images/ipadair.jpg"
            );
            
            Product product5 = new Product(
                "Apple Watch", 
                3199.00, 
                150, 
                "智能手表", 
                "手表", 
                "https://example.com/images/applewatch.jpg"
            );
            
            session.save(product1);
            session.save(product2);
            session.save(product3);
            session.save(product4);
            session.save(product5);
            
            transaction.commit();
            logger.info("Sample data inserted successfully");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.log(Level.SEVERE, "Failed to insert sample data", e);
            throw new RuntimeException("Failed to insert sample data", e);
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * 清空数据库
     */
    public static void clearDatabase() {
        Session session = null;
        Transaction transaction = null;
        
        try {
            session = HibernateUtil.getSessionFactory().openSession();
            transaction = session.beginTransaction();
            
            // 删除所有数据（注意顺序，因为有外键约束）
            session.createQuery("delete from OrderItem").executeUpdate();
            session.createQuery("delete from Order").executeUpdate();
            session.createQuery("delete from CartItem").executeUpdate();
            session.createQuery("delete from Product").executeUpdate();
            session.createQuery("delete from User").executeUpdate();
            
            transaction.commit();
            logger.info("Database cleared successfully");
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            logger.log(Level.SEVERE, "Failed to clear database", e);
            throw new RuntimeException("Failed to clear database", e);
        } finally {
            if (session != null) {
                session.close();
            }
        }
    }
    
    /**
     * 重置数据库（清空并重新初始化）
     */
    public static void resetDatabase() {
        clearDatabase();
        // insertSampleData();
        logger.info("Database reset successfully");
    }
}