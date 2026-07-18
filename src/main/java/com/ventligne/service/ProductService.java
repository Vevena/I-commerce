package com.ventligne.service;

import com.ventligne.model.Product;
import com.ventligne.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    public List<Product> getAllProducts() {
        List<Product> products = productRepository.findAll();
        // Raha tsy misy sary, asio default
        for (Product p : products) {
            if (p.getImageUrl() == null || p.getImageUrl().isEmpty()) {
                p.setImageUrl("/images/default.svg");
            }
        }
        return products;
    }
    
    public Product getProductById(Long id) {
        Product product = productRepository.findById(id).orElse(null);
        if (product != null && (product.getImageUrl() == null || product.getImageUrl().isEmpty())) {
            product.setImageUrl("/images/default.svg");
        }
        return product;
    }
    
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isEmpty()) {
            return getAllProducts();
        }
        return productRepository.findByNameContainingIgnoreCase(keyword);
    }
}