package com.microbusiness.strategy;

import com.microbusiness.model.ShoppingCart;

/**
 * 促销策略接口
 */
public interface PromotionStrategy {
    /**
     * 应用促销策略到购物车
     * @param cart 购物车
     * @return 折扣金额
     */
    double applyPromotion(ShoppingCart cart);
    
    /**
     * 获取策略名称
     * @return 策略名称
     */
    String getStrategyName();
    
    /**
     * 获取策略描述
     * @return 策略描述
     */
    String getStrategyDescription();
}