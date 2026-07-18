package com.ventligne.service;

import com.ventligne.model.Cart;
import com.ventligne.model.Product;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;

import java.util.ArrayList;
import java.util.List;

@Service
@SessionScope
public class CartService {
    
    private List<Cart> cart = new ArrayList<>();
    
    public void addToCart(Product product, int quantity) {
        for (Cart item : cart) {
            if (item.getProduct().getId().equals(product.getId())) {
                item.setQuantity(item.getQuantity() + quantity);
                return;
            }
        }
        
        Cart newItem = new Cart();
        newItem.setProduct(product);
        newItem.setQuantity(quantity);
        newItem.setPrice(product.getPrice());
        cart.add(newItem);
    }
    
    public List<Cart> getCart() {
        return cart;
    }
    
    public void removeFromCart(Long productId) {
        cart.removeIf(item -> item.getProduct().getId().equals(productId));
    }
    
    // ILAY MODIFIER QUANTITE
    public void updateQuantity(Long productId, int quantity) {
        for (Cart item : cart) {
            if (item.getProduct().getId().equals(productId)) {
                if (quantity <= 0) {
                    cart.remove(item);
                } else {
                    item.setQuantity(quantity);
                }
                return;
            }
        }
    }
    
    public double getTotal() {
        return cart.stream()
                .mapToDouble(item -> item.getPrice() * item.getQuantity())
                .sum();
    }
    
    public void clearCart() {
        cart.clear();
    }
    
    public int getItemCount() {
        return cart.stream().mapToInt(Cart::getQuantity).sum();
    }
}