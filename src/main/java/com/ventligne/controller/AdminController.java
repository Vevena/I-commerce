package com.ventligne.controller;

import com.ventligne.model.Product;
import com.ventligne.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private ProductService productService;
    
    private static final String ADMIN_PASSWORD = "admin123";
    
    @GetMapping("/login")
    public String loginForm() {
        return "admin-login";
    }
    
    @PostMapping("/login")
    public String login(@RequestParam String password, 
                        RedirectAttributes redirectAttributes) {
        if (ADMIN_PASSWORD.equals(password)) {
            return "redirect:/admin/dashboard";
        } else {
            redirectAttributes.addFlashAttribute("error", "Mot de passe incorrect");
            return "redirect:/admin/login";
        }
    }
    
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "admin-dashboard";
    }
    
    @GetMapping("/product/new")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin-product-form";
    }
    
    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(required = false) MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) {
        try {
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageName = saveImage(imageFile);
                product.setImageUrl("/images/produits/" + imageName);
            }
            
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "Produit ajouté avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
    
    @GetMapping("/product/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "admin-product-form";
    }
    
    @PostMapping("/product/update/{id}")
    public String updateProduct(@PathVariable Long id,
                                @ModelAttribute Product product,
                                @RequestParam(required = false) MultipartFile imageFile,
                                RedirectAttributes redirectAttributes) {
        try {
            Product existingProduct = productService.getProductById(id);
            product.setId(id);
            
            if (imageFile != null && !imageFile.isEmpty()) {
                String imageName = saveImage(imageFile);
                product.setImageUrl("/images/produits/" + imageName);
            } else {
                product.setImageUrl(existingProduct.getImageUrl());
            }
            
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "Produit modifié avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
    
    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé avec succès !");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
    
    private String saveImage(MultipartFile file) throws IOException {
        String uploadDir = "src/main/resources/static/images/produits/";
        Path uploadPath = Paths.get(uploadDir);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String fileName = System.currentTimeMillis() + "_" + UUID.randomUUID().toString().substring(0, 8) + extension;
        
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        
        return fileName;
    }
}