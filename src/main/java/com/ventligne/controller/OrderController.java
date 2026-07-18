package com.ventligne.controller;

import com.ventligne.model.Cart;
import com.ventligne.model.Customer;
import com.ventligne.model.Order;
import com.ventligne.model.Product;
import com.ventligne.repository.CustomerRepository;
import com.ventligne.repository.OrderRepository;
import com.ventligne.repository.ProductRepository;
import com.ventligne.service.CartService;
import com.ventligne.service.EmailService;
import com.ventligne.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrderController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private EmailService emailService;
    
    @GetMapping("/order")
    public String showOrderForm(Model model) {
        if (cartService.getCart().isEmpty()) {
            return "redirect:/cart";
        }
        model.addAttribute("total", cartService.getTotal());
        model.addAttribute("cartCount", cartService.getItemCount());
        return "order-form";
    }
    
    @PostMapping("/order/save")
    public String saveOrder(
            @RequestParam String nom,
            @RequestParam String prenom,
            @RequestParam String email,
            @RequestParam String telephone,
            @RequestParam String localisation,
            @RequestParam String lotLogement,
            @RequestParam String paymentMethod,
            @RequestParam String accountNumber,
            @RequestParam String password,
            Model model,
            RedirectAttributes redirectAttributes) {
        
        try {
            // 1. Vérifier le stock avant tout
            for (Cart item : cartService.getCart()) {
                Product product = item.getProduct();
                int stockActuel = product.getStock();
                int quantiteCommandee = item.getQuantity();
                
                if (stockActuel < quantiteCommandee) {
                    model.addAttribute("error", "Stock insuffisant pour: " + product.getName() + 
                                        " (Stock: " + stockActuel + ", Demandé: " + quantiteCommandee + ")");
                    model.addAttribute("total", cartService.getTotal());
                    return "order-form";
                }
            }
            
            // 2. Sauvegarder le client
            Customer customer = new Customer();
            customer.setNom(nom);
            customer.setPrenom(prenom);
            customer.setEmail(email);
            customer.setTelephone(telephone);
            customer.setLocalisation(localisation);
            customer.setLotLogement(lotLogement);
            customer = customerRepository.save(customer);
            
            // 3. Créer la commande
            Order order = new Order();
            order.setCustomer(customer);
            order.setItems(cartService.getCart());
            order.setTotalAmount(cartService.getTotal());
            order.setPaymentMethod(paymentMethod);
            order = orderRepository.save(order);
            
            // 4. DIMINUER LE STOCK pour chaque produit
            for (Cart item : cartService.getCart()) {
                Product product = item.getProduct();
                int newStock = product.getStock() - item.getQuantity();
                product.setStock(newStock);
                productRepository.save(product);
                System.out.println("Stock mis à jour: " + product.getName() + " - Nouveau stock: " + newStock);
            }
            
            // 5. Traiter le paiement
            PaymentService.PaymentRequest paymentRequest = new PaymentService.PaymentRequest();
            paymentRequest.setMethod(paymentMethod);
            paymentRequest.setAccountNumber(accountNumber);
            paymentRequest.setPassword(password);
            paymentRequest.setAmount(cartService.getTotal());
            
            PaymentService.PaymentResult paymentResult = paymentService.processPayment(paymentRequest);
            
            if (paymentResult.isSuccess()) {
                // 6. Envoyer les emails
                emailService.sendInvoice(email, nom + " " + prenom, order);
                
                // 7. Vider le panier
                cartService.clearCart();
                
                redirectAttributes.addFlashAttribute("message", paymentResult.getMessage());
                return "redirect:/success";
            } else {
                model.addAttribute("error", paymentResult.getMessage());
                model.addAttribute("total", cartService.getTotal());
                return "order-form";
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Erreur lors de la commande: " + e.getMessage());
            model.addAttribute("total", cartService.getTotal());
            return "order-form";
        }
    }
    
    @GetMapping("/success")
    public String success() {
        return "success";
    }
}