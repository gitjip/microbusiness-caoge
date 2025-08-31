package com.microbusiness.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ShoppingCart {
    
    @JsonProperty("userId")
    private Integer userId;
    
    @JsonProperty("items")
    private List<CartItem> items = new ArrayList<>();
    
    @JsonProperty("totalAmount")
    private Double totalAmount = 0.0;
    
    @JsonProperty("discountAmount")
    private Double discountAmount = 0.0;
    
    @JsonProperty("finalAmount")
    private Double finalAmount = 0.0;
    
    // 默认构造函数
    public ShoppingCart() {}
    
    // Getter 和 Setter 方法
    public Integer getUserId() {
        return userId;
    }
    
    public void setUserId(Integer userId) {
        this.userId = userId;
    }
    
    public List<CartItem> getItems() {
        return items;
    }
    
    public void setItems(List<CartItem> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
    
    public Double getTotalAmount() {
        return totalAmount;
    }
    
    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount != null ? totalAmount : 0.0;
    }
    
    public Double getDiscountAmount() {
        return discountAmount;
    }
    
    public void setDiscountAmount(Double discountAmount) {
        this.discountAmount = discountAmount != null ? discountAmount : 0.0;
    }
    
    public Double getFinalAmount() {
        return finalAmount;
    }
    
    public void setFinalAmount(Double finalAmount) {
        this.finalAmount = finalAmount != null ? finalAmount : 0.0;
    }
    
    @Override
    public String toString() {
        return "ShoppingCart{" +
                "userId=" + userId +
                ", items=" + (items != null ? items.size() : 0) + " items" +
                ", totalAmount=" + totalAmount +
                ", discountAmount=" + discountAmount +
                ", finalAmount=" + finalAmount +
                '}';
    }
}