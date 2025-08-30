package com.microbusiness.util;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;
import org.hibernate.service.ServiceRegistry;

import java.io.File;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Hibernate工具类
 */
public class HibernateUtil {
    private static final SessionFactory sessionFactory;
    private static final Logger logger = Logger.getLogger(HibernateUtil.class.getName());
    
    static {
        try {
            // 创建ServiceRegistry
            StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure("hibernate.cfg.xml")
                .build();

            // 创建Metadata并手动添加实体类
            Metadata metadata = new MetadataSources(standardRegistry)
                .addAnnotatedClass(com.microbusiness.model.User.class)
                .addAnnotatedClass(com.microbusiness.model.Product.class)
                .addAnnotatedClass(com.microbusiness.model.CartItem.class)
                .addAnnotatedClass(com.microbusiness.model.Order.class)
                .addAnnotatedClass(com.microbusiness.model.OrderItem.class)
                .getMetadataBuilder()
                .build();

            // 创建SessionFactory
            sessionFactory = metadata.getSessionFactoryBuilder().build();
            
            logger.info("Hibernate SessionFactory created successfully");
        } catch (Throwable ex) {
            logger.log(Level.SEVERE, "Initial SessionFactory creation failed", ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    /**
     * 获取SessionFactory实例
     * @return SessionFactory实例
     */
    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
    
    /**
     * 关闭SessionFactory
     */
    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            logger.info("Hibernate SessionFactory closed");
        }
    }
    
    /**
     * 从XML文件创建SessionFactory
     * @param configFile 配置文件路径
     * @return SessionFactory实例
     */
    public static SessionFactory buildSessionFactoryFromConfig(String configFile) {
        try {
            // 创建ServiceRegistry
            StandardServiceRegistry standardRegistry = new StandardServiceRegistryBuilder()
                .configure(configFile)
                .build();
            
            // 创建Metadata
            Metadata metadata = new MetadataSources(standardRegistry)
                .getMetadataBuilder()
                .build();
            
            // 创建SessionFactory
            return metadata.getSessionFactoryBuilder().build();
        } catch (Throwable ex) {
            logger.log(Level.SEVERE, "Failed to create SessionFactory from config file: " + configFile, ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
    
    /**
     * 从属性文件创建SessionFactory
     * @param propertiesFile 属性文件路径
     * @return SessionFactory实例
     */
    public static SessionFactory buildSessionFactoryFromProperties(String propertiesFile) {
        try {
            // 创建Configuration
            Configuration configuration = new Configuration();
            
            // 加载属性文件
            configuration.configure(new File(propertiesFile));
            
            // 创建ServiceRegistry
            ServiceRegistry serviceRegistry = new StandardServiceRegistryBuilder()
                .applySettings(configuration.getProperties())
                .build();
            
            // 创建SessionFactory
            return configuration.buildSessionFactory(serviceRegistry);
        } catch (Throwable ex) {
            logger.log(Level.SEVERE, "Failed to create SessionFactory from properties file: " + propertiesFile, ex);
            throw new ExceptionInInitializerError(ex);
        }
    }
}