// PromotionStrategy.java - 策略接口
import java.util.List;

public interface PromotionStrategy {
    double applyPromotion(List<CartItem> items, double originalTotal);
}