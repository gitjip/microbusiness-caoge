// DiscountStrategy.java - 打折策略
import java.util.List;
public class DiscountStrategy implements PromotionStrategy {
    private double discountRate; // 折扣率，如0.8表示8折
    
    public DiscountStrategy(double discountRate) {
        this.discountRate = discountRate;
    }
    
    @Override
    public double applyPromotion(List<CartItem> items, double originalTotal) {
        return originalTotal * discountRate;
    }
    
    @Override
    public String toString() {
        return (int)((1 - discountRate) * 100) + "%折扣";
    }
}