package com.ventligne.controller;

import com.ventligne.model.Product;
import com.ventligne.service.ProductService;
import com.ventligne.service.CartService;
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
@RequestMapping("/products")
public class ProductController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CartService cartService;
    
    // Afficher tous les produits
    @GetMapping
    public String listProducts(Model model) {
        List<Product> products = productService.getAllProducts();
        System.out.println("========== LISTE PRODUITS ==========");
        System.out.println("Nombre de produits: " + (products != null ? products.size() : 0));
        
        model.addAttribute("products", products);
        model.addAttribute("cartCount", cartService.getItemCount());
        return "product-list";
    }
    
    // Afficher le détail d'un produit
    @GetMapping("/{id}")
    public String viewProduct(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        
        System.out.println("========== DETAIL PRODUIT ==========");
        System.out.println("ID: " + id);
        System.out.println("Produit trouvé: " + (product != null ? product.getName() : "NON"));
        
        if (product == null) {
            return "redirect:/products";
        }
        
        model.addAttribute("product", product);
        model.addAttribute("cartCount", cartService.getItemCount());
        return "product-detail";
    }
    
    // Ajouter un produit (formulaire)
    @GetMapping("/new")
    public String showAddProductForm(Model model) {
        model.addAttribute("product", new Product());
        return "admin-product-form";
    }
    
    // Sauvegarder un produit
    @PostMapping("/save")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam(value = "imageFile", required = false) MultipartFile imageFile,
                              RedirectAttributes redirectAttributes) {
        try {
            // Raha misy sary, tehirizina
            if (imageFile != null && !imageFile.isEmpty()) {
                String fileName = saveImage(imageFile);
                product.setImageUrl("/uploads/" + fileName);
            }
            
            productService.saveProduct(product);
            redirectAttributes.addFlashAttribute("success", "Produit ajouté/modifié avec succès!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
    
    // Modifier un produit
    @GetMapping("/edit/{id}")
    public String showEditProductForm(@PathVariable Long id, Model model) {
        Product product = productService.getProductById(id);
        model.addAttribute("product", product);
        return "admin-product-form";
    }
    
    // Supprimer un produit
    @GetMapping("/delete/{id}")
    public String deleteProduct(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            productService.deleteProduct(id);
            redirectAttributes.addFlashAttribute("success", "Produit supprimé avec succès!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Erreur lors de la suppression: " + e.getMessage());
        }
        return "redirect:/admin/dashboard";
    }
    
    // Méthode pour sauvegarder l'image
    private String saveImage(MultipartFile file) throws IOException {
        String uploadDir = "src/main/resources/static/uploads/";
        Path uploadPath = Paths.get(uploadDir);
        
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
        
        String originalFileName = file.getOriginalFilename();
        String extension = originalFileName.substring(originalFileName.lastIndexOf("."));
        String fileName = UUID.randomUUID().toString() + extension;
        
        Path filePath = uploadPath.resolve(fileName);
        Files.write(filePath, file.getBytes());
        
        return fileName;
    }
}