package com.ventligne.service;

import org.springframework.stereotype.Service;
import java.util.HashMap;
import java.util.Map;

@Service
public class PaymentService {
    
    private static final Map<String, String> COMPANY_ACCOUNT = new HashMap<>();
    
    static {
        COMPANY_ACCOUNT.put("BANK", "B12VV9870000");
        COMPANY_ACCOUNT.put("MVOLA", "0387471722");
        COMPANY_ACCOUNT.put("AIRTEL", "0332558966");
        COMPANY_ACCOUNT.put("ORANGE", "0324567899");
    }
    
    public PaymentResult processPayment(PaymentRequest request) {
        PaymentResult result = new PaymentResult();
        
        // Vérification du mot de passe
        if (!verifyPassword(request.getPassword())) {
            result.setSuccess(false);
            result.setMessage("Mot de passe incorrect");
            return result;
        }
        
        // Vérification du mode de paiement
        String companyAccount = COMPANY_ACCOUNT.get(request.getMethod());
        if (companyAccount == null) {
            result.setSuccess(false);
            result.setMessage("Méthode de paiement invalide");
            return result;
        }
        
        // Paiement réussi
        result.setSuccess(true);
        result.setTransactionId("TXN" + System.currentTimeMillis());
        result.setMessage("Votre transfert réussi ! Vérifiez votre email pour la facture. La livraison est en cours.");
        
        return result;
    }
    
    private boolean verifyPassword(String password) {
        return password != null && password.length() >= 4;
    }
    
    // Classe PaymentRequest
    public static class PaymentRequest {
        private String method;
        private String accountNumber;
        private String password;
        private Double amount;
        
        public String getMethod() { return method; }
        public void setMethod(String method) { this.method = method; }
        public String getAccountNumber() { return accountNumber; }
        public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
        public Double getAmount() { return amount; }
        public void setAmount(Double amount) { this.amount = amount; }
    }
    
    // Classe PaymentResult
    public static class PaymentResult {
        private boolean success;
        private String message;
        private String transactionId;
        
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        public String getTransactionId() { return transactionId; }
        public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    }
}