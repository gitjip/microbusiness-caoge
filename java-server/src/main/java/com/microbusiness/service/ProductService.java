package com.microbusiness.service;

import com.microbusiness.dao.ProductDAO;
import com.microbusiness.exception.ProductNotFoundException;
import com.microbusiness.model.Product;

import java.util.List;

/**
 * 商品服务
 */
public class ProductService {
    
    public List<Product> getAllProducts() {
        return ProductDAO.findAll();
    }
    
    public Product getProductById(int id) {
        Product product = ProductDAO.findById(id);
        if (product == null) {
            throw new ProductNotFoundException(id);
        }
        return product;
    }
    
    public List<Product> getProductsByCategory(String category) {
        return ProductDAO.findByCategory(category);
    }
    
    public List<String> getCategories() {
        return ProductDAO.findCategories();
    }
    
    public void addProduct(Product product) {
        ProductDAO.save(product);
    }
    
    public void updateProduct(Product product) {
        Product existingProduct = getProductById(product.getId());
        ProductDAO.update(product);
    }
    
    public void deleteProduct(int id) {
        Product product = getProductById(id);
        ProductDAO.delete(product);
    }
    
    public void updateStock(int productId, int quantity) {
        Product product = getProductById(productId);
        if (product.getStock() < quantity) {
            throw new IllegalArgumentException("库存不足");
        }
        ProductDAO.updateStock(productId, quantity);
    }
    
    public boolean isProductAvailable(int productId, int quantity) {
        Product product = getProductById(productId);
        return product.getStock() >= quantity;
    }
}