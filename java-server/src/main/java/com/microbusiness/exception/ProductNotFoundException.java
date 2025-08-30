package com.microbusiness.exception;

/**
 * 商品未找到异常
 */
public class ProductNotFoundException extends BusinessException {
    private int productId;
    
    public ProductNotFoundException(int productId) {
        super("PRODUCT_NOT_FOUND", "商品不存在: " + productId);
        this.productId = productId;
    }
    
    public ProductNotFoundException(int productId, String message) {
        super("PRODUCT_NOT_FOUND", message);
        this.productId = productId;
    }
    
    public int getProductId() {
        return productId;
    }
}