// SecondItemDiscountStrategy.java - 第二件折扣策略
import java.util.List;
public class SecondItemDiscountStrategy implements PromotionStrategy {
    private double discountRate; // 第二件的折扣率
    
    public SecondItemDiscountStrategy(double discountRate) {
        this.discountRate = discountRate;
    }
    
    @Override
    public double applyPromotion(List<CartItem> items, double originalTotal) {
        double discountedTotal = 0;
        
        for (CartItem item : items) {
            int quantity = item.getQuantity();
            double price = item.getProduct().getPrice();
            
            if (quantity >= 2) {
                // 第一件原价，第二件及之后打折
                discountedTotal += price + (price * discountRate * (quantity - 1));
            } else {
                discountedTotal += price * quantity;
            }
        }
        
        return discountedTotal;
    }
    
    @Override
    public String toString() {
        return "第二件" + (int)((1 - discountRate) * 100) + "%折扣";
    }
}