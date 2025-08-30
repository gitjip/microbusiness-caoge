package com.microbusiness.exception;

/**
 * 库存不足异常
 */
public class InsufficientStockException extends BusinessException {
    private int productId;
    private int requested;
    private int available;
    
    public InsufficientStockException(int productId, int requested, int available) {
        super("INSUFFICIENT_STOCK", 
              "商品库存不足: 商品ID=" + productId + 
              ", 请求数量=" + requested + 
              ", 可用数量=" + available);
        this.productId = productId;
        this.requested = requested;
        this.available = available;
    }
    
    public int getProductId() {
        return productId;
    }
    
    public int getRequested() {
        return requested;
    }
    
    public int getAvailable() {
        return available;
    }
}