package com.microbusiness.model;

import java.util.ArrayList;
import java.util.List;

public class ShoppingCart {
    private List<CartItem> items;
    private double totalAmount;
    private double discountAmount;
    private double finalAmount;
    
    public ShoppingCart() {
        this.items = new ArrayList<>();
        this.totalAmount = 0;
        this.discountAmount = 0;
        this.finalAmount = 0;
    }
    
    public void addItem(CartItem item) {
        // 检查是否已存在相同商品
        for (CartItem cartItem : items) {
            if (cartItem.getProduct().getId() == item.getProduct().getId()) {
                cartItem.setQuantity(cartItem.getQuantity() + item.getQuantity());
                calculateTotals();
                return;
            }
        }
        
        // 添加新商品
        items.add(item);
        calculateTotals();
    }
    
    public void removeItem(int productId) {
        items.removeIf(item -> item.getProduct().getId() == productId);
        calculateTotals();
    }
    
    public void updateQuantity(int productId, int quantity) {
        for (CartItem item : items) {
            if (item.getProduct().getId() == productId) {
                if (quantity <= 0) {
                    removeItem(productId);
                } else {
                    item.setQuantity(quantity);
                }
                calculateTotals();
                return;
            }
        }
    }
    
    public void clear() {
        items.clear();
        totalAmount = 0;
        discountAmount = 0;
        finalAmount = 0;
    }
    
    private void calculateTotals() {
        totalAmount = 0;
        for (CartItem item : items) {
            totalAmount += item.getSubtotal();
        }
        finalAmount = totalAmount - discountAmount;
    }
    
    public void applyDiscount(double discount) {
        discountAmount = discount;
        finalAmount = totalAmount - discountAmount;
    }
    
    // Getters and Setters
    public List<CartItem> getItems() {
        return items;
    }
    
    public void setItems(List<CartItem> items) {
        this.items = items;
        calculateTotals();
    }
    
    public double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
    
    public double getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
        finalAmount = totalAmount - discountAmount;
    }
    
    public double getFinalAmount() {
        return finalAmount;
    }
    
    public void setFinalAmount(double finalAmount) {
        this.finalAmount = finalAmount;
    }
}