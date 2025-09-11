package com.microbusiness.strategy;

import com.microbusiness.model.ShoppingCart;

/**
 * 促销策略上下文
 */
public class PromotionContext {
    private PromotionStrategy strategy;
    
    public PromotionContext() {
        // 默认策略 - 无促销
        this.strategy = new NoPromotionStrategy();
    }
    
    public PromotionContext(PromotionStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void setStrategy(PromotionStrategy strategy) {
        this.strategy = strategy;
    }
    
    public double applyPromotion(ShoppingCart cart) {
        return strategy.applyPromotion(cart);
    }
    
    public String getStrategyName() {
        return strategy.getStrategyName();
    }
    
    public String getStrategyDescription() {
        return strategy.getStrategyDescription();
    }
    
    /**
     * 重置为无促销策略
     */
    public void clearPromotion() {
        this.strategy = new NoPromotionStrategy();
    }
    
    /**
     * 无促销策略
     */
    private static class NoPromotionStrategy implements PromotionStrategy {
        @Override
        public double applyPromotion(ShoppingCart cart) {
            // 无促销，不做任何处理
            return 0;
        }
        
        @Override
        public String getStrategyName() {
            return "无促销";
        }
        
        @Override
        public String getStrategyDescription() {
            return "暂无促销活动";
        }
    }
}