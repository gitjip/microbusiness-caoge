// ProductManager.java
import java.util.ArrayList;
import java.util.List;

public class ProductManager {
    private List<Product> products;
    
    public ProductManager() {
        products = new ArrayList<>();
        // 初始化一些示例商品
        products.add(new Product(1, "iPhone 15", 5999.0, 100));
        products.add(new Product(2, "华为Mate 60", 5499.0, 80));
        products.add(new Product(3, "小米14", 3999.0, 120));
        products.add(new Product(4, "三星S24", 4999.0, 60));
    }
    
    public List<Product> getAllProducts() {
        return products;
    }
    
    public Product getProductById(int id) {
        for (Product product : products) {
            if (product.getId() == id) {
                return product;
            }
        }
        return null;
    }
    
    public boolean updateProductStock(int productId, int quantity) {
        Product product = getProductById(productId);
        if (product != null && product.getStock() >= quantity) {
            product.setStock(product.getStock() - quantity);
            return true;
        }
        return false;
    }
}