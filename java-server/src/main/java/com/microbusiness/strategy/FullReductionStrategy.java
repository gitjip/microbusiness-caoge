package com.microbusiness.strategy;

import com.microbusiness.model.ShoppingCart;

/**
 * 满减策略
 */
public class FullReductionStrategy implements PromotionStrategy {
    private double threshold; // 满减门槛
    private double reduction; // 减免金额
    
    public FullReductionStrategy(double threshold, double reduction) {
        if (threshold <= 0) {
            throw new IllegalArgumentException("满减门槛必须大于0");
        }
        if (reduction <= 0) {
            throw new IllegalArgumentException("减免金额必须大于0");
        }
        if (reduction >= threshold) {
            throw new IllegalArgumentException("减免金额必须小于满减门槛");
        }
        this.threshold = threshold;
        this.reduction = reduction;
    }
    
    @Override
    public double applyPromotion(ShoppingCart cart) {
        double totalAmount = cart.getTotalAmount();
        double discount = 0;
        
        if (totalAmount >= threshold) {
            // 计算可以享受几次满减
            int times = (int) (totalAmount / threshold);
            discount = reduction * times;
        }
        
        cart.setDiscountAmount(discount);
        cart.setFinalAmount(totalAmount - discount);
        return discount;
    }
    
    @Override
    public String getStrategyName() {
        return "满减优惠";
    }
    
    @Override
    public String getStrategyDescription() {
        return String.format("满%.2f减%.2f", threshold, reduction);
    }
    
    public double getThreshold() {
        return threshold;
    }
    
    public void setThreshold(double threshold) {
        this.threshold = threshold;
    }
    
    public double getReduction() {
        return reduction;
    }
    
    public void setReduction(double reduction) {
        this.reduction = reduction;
    }
}