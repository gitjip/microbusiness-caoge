package com.microbusiness.strategy;

import com.microbusiness.model.CartItem;
import com.microbusiness.model.ShoppingCart;

import java.util.List;

/**
 * 第二件半价策略
 */
public class SecondItemDiscountStrategy implements PromotionStrategy {
    private double discountRate; // 第二件折扣率，默认0.5（半价）
    
    public SecondItemDiscountStrategy() {
        this(0.5);
    }
    
    public SecondItemDiscountStrategy(double discountRate) {
        if (discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("折扣率必须在0-1之间");
        }
        this.discountRate = discountRate;
    }
    
    @Override
    public double applyPromotion(ShoppingCart cart) {
        double discount = 0;
        List<CartItem> items = cart.getItems();
        
        for (CartItem item : items) {
            if (item.getQuantity() >= 2) {
                // 计算第二件及以后的折扣
                int discountedItems = item.getQuantity() - 1;
                double itemDiscount = item.getProduct().getPrice() * discountRate * discountedItems;
                discount += itemDiscount;
            }
        }
        
        cart.setDiscountAmount(discount);
        cart.setFinalAmount(cart.getTotalAmount() - discount);
        return discount;
    }
    
    @Override
    public String getStrategyName() {
        return "第二件半价";
    }
    
    @Override
    public String getStrategyDescription() {
        return String.format("每件商品的第二件及以后享受%.0f%%折扣", discountRate * 100);
    }
    
    public double getDiscountRate() {
        return discountRate;
    }
    
    public void setDiscountRate(double discountRate) {
        this.discountRate = discountRate;
    }
}