package com.microbusiness.dao;

import com.microbusiness.model.Product;
import com.microbusiness.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class ProductDAO {
    
    public static Product findById(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Product product = session.get(Product.class, id);
        session.close();
        return product;
    }
    
    public static List<Product> findAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Query<Product> query = session.createQuery("from Product", Product.class);
        List<Product> products = query.list();
        session.close();
        return products;
    }
    
    public static List<Product> findByCategory(String category) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Query<Product> query = session.createQuery("from Product where category = :category", Product.class);
        query.setParameter("category", category);
        List<Product> products = query.list();
        session.close();
        return products;
    }
    
    public static List<String> findCategories() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Query<String> query = session.createQuery("select distinct category from Product", String.class);
        List<String> categories = query.list();
        session.close();
        return categories;
    }
    
    public static void save(Product product) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.save(product);
        transaction.commit();
        session.close();
    }
    
    public static void update(Product product) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.update(product);
        transaction.commit();
        session.close();
    }
    
    public static void delete(Product product) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.delete(product);
        transaction.commit();
        session.close();
    }
    
    public static void updateStock(int productId, int quantity) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        
        Query<?> query = session.createQuery("update Product set stock = stock - :quantity where id = :id");
        query.setParameter("quantity", quantity);
        query.setParameter("id", productId);
        query.executeUpdate();
        
        transaction.commit();
        session.close();
    }
}