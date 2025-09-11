package com.microbusiness.service;

import com.microbusiness.strategy.*;

/**
 * 促销服务
 */
public class PromotionService {
    private PromotionContext promotionContext;
    
    public PromotionService() {
        // 默认使用满减策略
        this.promotionContext = new PromotionContext(
            new FullReductionStrategy(100, 20) // 满100减20
        );
    }
    
    public PromotionContext getCurrentPromotion() {
        return promotionContext;
    }
    
    public void setPromotionStrategy(PromotionStrategy strategy) {
        promotionContext.setStrategy(strategy);
    }
    
    public void setDiscountStrategy(double discountRate) {
        promotionContext.setStrategy(new DiscountStrategy(discountRate));
    }
    
    public void setSecondItemDiscountStrategy(double discountRate) {
        promotionContext.setStrategy(new SecondItemDiscountStrategy(discountRate));
    }
    
    public void setFullReductionStrategy(double threshold, double reduction) {
        promotionContext.setStrategy(new FullReductionStrategy(threshold, reduction));
    }
    
    public String getCurrentPromotionName() {
        return promotionContext.getStrategyName();
    }
    
    public String getCurrentPromotionDescription() {
        return promotionContext.getStrategyDescription();
    }
    
    /**
     * 清除当前促销策略
     */
    public void clearPromotion() {
        promotionContext.clearPromotion();
    }
}