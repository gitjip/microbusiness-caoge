package com.microbusiness.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import javax.persistence.*;

@Entity
@Table(name = "order_items")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    @JsonIgnore  // 忽略序列化order字段，打破循环引用
    private Order order;
    
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    @JsonIgnore  // 忽略序列化product对象，避免额外的数据加载
    private Product product;
    
    @Column(name = "product_name", nullable = false, length = 100)
    private String productName;  // 商品名称快照
    
    @Column(name = "quantity", nullable = false)
    private int quantity;
    
    @Column(name = "price", nullable = false)
    private double price;
    
    @Column(name = "total_price", nullable = false)
    private double totalPrice;  // 该项总价
    
    public OrderItem() {
    }
    
    public OrderItem(Order order, Product product, int quantity, double price) {
        this.order = order;
        this.product = product;
        this.productName = product != null ? product.getName() : "未知商品";  // 设置商品名称快照，确保不为null
        this.quantity = quantity;
        this.price = price;
        this.totalPrice = price * quantity;  // 计算总价
    }
    
    // Getters and Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public Order getOrder() {
        return order;
    }
    
    public void setOrder(Order order) {
        this.order = order;
    }
    
    public Product getProduct() {
        return product;
    }
    
    public void setProduct(Product product) {
        this.product = product;
    }
    
    // 添加这些方法用于JSON序列化，提供必要的商品信息
    public Long getProductId() {
        return product != null ? (long) product.getId() : null;
    }
    
    public String getProductName() {
        return productName;  // 直接返回存储的商品名称快照
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        // 更新数量时重新计算总价
        this.totalPrice = this.price * quantity;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
        // 更新价格时重新计算总价
        this.totalPrice = price * this.quantity;
    }
    
    public double getTotalPrice() {
        return totalPrice;
    }
    
    public void setTotalPrice(double totalPrice) {
        this.totalPrice = totalPrice;
    }
    
    public double getSubtotal() {
        return totalPrice;  // 返回存储的总价
    }
}