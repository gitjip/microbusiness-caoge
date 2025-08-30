package com.microbusiness.dao;

import com.microbusiness.model.Order;
import com.microbusiness.model.User;
import com.microbusiness.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.util.List;

public class OrderDAO {
    
    public static Order findById(int id) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Order order = session.get(Order.class, id);
        session.close();
        return order;
    }
    
    public static List<Order> findByUser(int userId) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Query<Order> query = session.createQuery("from Order where user.id = :userId", Order.class);
        query.setParameter("userId", userId);
        List<Order> orders = query.list();
        session.close();
        return orders;
    }
    
    public static List<Order> findAll() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Query<Order> query = session.createQuery("from Order", Order.class);
        List<Order> orders = query.list();
        session.close();
        return orders;
    }
    
    public static void save(Order order) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.save(order);
        transaction.commit();
        session.close();
    }
    
    public static void update(Order order) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.update(order);
        transaction.commit();
        session.close();
    }
    
    public static void delete(Order order) {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        session.delete(order);
        transaction.commit();
        session.close();
    }
}