package com.ventligne.controller;

import com.ventligne.model.Cart;
import com.ventligne.model.Product;
import com.ventligne.service.CartService;
import com.ventligne.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private ProductService productService;
    
    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cart", cartService.getCart());
        model.addAttribute("total", cartService.getTotal());
        model.addAttribute("cartCount", cartService.getItemCount());
        return "cart";
    }
    
    @PostMapping("/add/{id}")
    public String addToCart(@PathVariable Long id, 
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        Product product = productService.getProductById(id);
        if (product != null) {
            cartService.addToCart(product, quantity);
            redirectAttributes.addFlashAttribute("success", "Produit ajouté au panier !");
        }
        return "redirect:/products/" + id;
    }
    
    // Mettre à jour la quantité - ILAY MODIFIER PRODUIT
    @PostMapping("/update/{id}")
    public String updateCart(@PathVariable Long id, 
                             @RequestParam int quantity,
                             RedirectAttributes redirectAttributes) {
        if (quantity <= 0) {
            cartService.removeFromCart(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé du panier !");
        } else {
            cartService.updateQuantity(id, quantity);
            redirectAttributes.addFlashAttribute("success", "Quantité mise à jour !");
        }
        return "redirect:/cart";
    }
    
    @GetMapping("/remove/{id}")
    public String removeFromCart(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        cartService.removeFromCart(id);
        redirectAttributes.addFlashAttribute("success", "Produit supprimé du panier !");
        return "redirect:/cart";
    }
    
    @GetMapping("/clear")
    public String clearCart(RedirectAttributes redirectAttributes) {
        cartService.clearCart();
        redirectAttributes.addFlashAttribute("success", "Panier vidé !");
        return "redirect:/cart";
    }
}