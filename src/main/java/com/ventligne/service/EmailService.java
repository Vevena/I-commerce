package com.ventligne.service;

import com.ventligne.model.Cart;
import com.ventligne.model.Order;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    // Email du magasin (responsable)
    private static final String STORE_EMAIL = "razafimahafalyvevena@gmail.com";
    
    // Email de l'expéditeur (celui qui envoie les emails)
    private static final String FROM_EMAIL = "razafimahafalyv@gmail.com";
    
    public void sendInvoice(String clientEmail, String clientName, Order order) {
        
        // 1. Email au CLIENT (facture)
        String clientSubject = "VentLigne - Facture de votre commande #" + order.getId();
        String clientContent = buildClientInvoice(clientName, order);
        sendEmail(clientEmail, clientSubject, clientContent);
        System.out.println("✅ Facture envoyée au client: " + clientEmail);
        
        // 2. Email au MAGASIN / RESPONSABLE (notification)
        String storeSubject = "🔔 NOUVELLE COMMANDE #" + order.getId() + " - " + clientName;
        String storeContent = buildStoreNotification(clientName, clientEmail, order);
        sendEmail(STORE_EMAIL, storeSubject, storeContent);
        System.out.println("✅ Notification envoyée au magasin: " + STORE_EMAIL);
    }
    
    private String buildClientInvoice(String clientName, Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════════════════════╗\n");
        sb.append("║                   VENTLIGNE - FACTURE                        ║\n");
        sb.append("╚══════════════════════════════════════════════════════════════╝\n\n");
        
        sb.append("Bonjour ").append(clientName).append(",\n\n");
        sb.append("Merci d'avoir commandé sur VentLigne !\n\n");
        
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("COMMANDE N°: ").append(order.getId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        sb.append("📦 DÉTAIL DE VOTRE COMMANDE:\n");
        sb.append("────────────────────────────────────────────────────────────────\n");
        
        for (Cart item : order.getItems()) {
            sb.append(String.format("• %s\n      x%d = Ar %,.0f\n",
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPrice() * item.getQuantity()));
        }
        
        sb.append("────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("💰 TOTAL: Ar %,.0f\n", order.getTotalAmount()));
        sb.append("💳 PAIEMENT: ").append(order.getPaymentMethod()).append("\n");
        sb.append("────────────────────────────────────────────────────────────────\n\n");
        
        sb.append("🚚 Livraison prévue dans 3-5 jours ouvrables.\n\n");
        sb.append("Merci de votre confiance !\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("VentLigne - Vente de produits informatiques\n");
        sb.append("📧 ").append(STORE_EMAIL).append(" | 📞 034 00 000 00\n");
        
        return sb.toString();
    }
    
    private String buildStoreNotification(String clientName, String clientEmail, Order order) {
        StringBuilder sb = new StringBuilder();
        sb.append("🔔 NOUVELLE COMMANDE REÇUE ! 🔔\n\n");
        
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
        sb.append("COMMANDE N°: ").append(order.getId()).append("\n");
        sb.append("Date: ").append(order.getOrderDate()).append("\n");
        sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
        
        sb.append("👤 INFORMATIONS CLIENT:\n");
        sb.append("   Nom: ").append(clientName).append("\n");
        sb.append("   Email: ").append(clientEmail).append("\n");
        sb.append("   Téléphone: ").append(order.getCustomer().getTelephone()).append("\n");
        sb.append("   Localisation: ").append(order.getCustomer().getLocalisation()).append("\n");
        sb.append("   Adresse: ").append(order.getCustomer().getLotLogement()).append("\n\n");
        
        sb.append("📦 ARTICLES COMMANDÉS:\n");
        sb.append("────────────────────────────────────────────────────────────────\n");
        
        for (Cart item : order.getItems()) {
            sb.append(String.format("   %s\n      Quantité: %d | Total: Ar %,.0f\n",
                item.getProduct().getName(),
                item.getQuantity(),
                item.getPrice() * item.getQuantity()));
        }
        
        sb.append("────────────────────────────────────────────────────────────────\n");
        sb.append(String.format("💰 TOTAL: Ar %,.0f\n", order.getTotalAmount()));
        sb.append("💳 PAIEMENT: ").append(order.getPaymentMethod()).append("\n");
        sb.append("────────────────────────────────────────────────────────────────\n\n");
        
        sb.append("✅ Action: Préparer la commande pour livraison.\n");
        
        return sb.toString();
    }
    
    private void sendEmail(String to, String subject, String content) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(FROM_EMAIL);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(content);
            mailSender.send(message);
            System.out.println("📧 Email envoyé avec succès à: " + to);
        } catch (Exception e) {
            System.err.println("❌ Erreur envoi email à " + to + ": " + e.getMessage());
        }
    }
}