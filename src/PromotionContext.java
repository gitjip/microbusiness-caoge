// PromotionContext.java - 促销上下文
import java.util.List;

public class PromotionContext {
    private PromotionStrategy strategy;
    
    public PromotionContext(PromotionStrategy strategy) {
        this.strategy = strategy;
    }
    
    public void setStrategy(PromotionStrategy strategy) {
        this.strategy = strategy;
    }
    
    public double executeStrategy(List<CartItem> items, double originalTotal) {
        return strategy.applyPromotion(items, originalTotal);
    }
    
    public String getStrategyName() {
        return strategy.toString();
    }
}