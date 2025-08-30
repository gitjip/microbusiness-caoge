package com.microbusiness.strategy;

import com.microbusiness.model.ShoppingCart;

/**
 * 折扣策略 - 全场折扣
 */
public class DiscountStrategy implements PromotionStrategy {
    private double discountRate; // 折扣率，0-1之间
    
    public DiscountStrategy(double discountRate) {
        if (discountRate < 0 || discountRate > 1) {
            throw new IllegalArgumentException("折扣率必须在0-1之间");
        }
        this.discountRate = discountRate;
    }
    
    @Override
    public double applyPromotion(ShoppingCart cart) {
        double totalAmount = cart.getTotalAmount();
        double discount = totalAmount * discountRate;
        cart.setDiscountAmount(discount);
        cart.setFinalAmount(totalAmount - discount);
        return discount;
    }
    
    @Override
    public String getStrategyName() {
        return "全场折扣";
    }
    
    @Override
    public String getStrategyDescription() {
        return String.format("全场商品%.0f%%折扣", discountRate * 100);
    }
    
    public double getDiscountRate() {
        return discountRate;
    }
    
    public void setDiscountRate(double discountRate) {
        this.discountRate = discountRate;
    }
}