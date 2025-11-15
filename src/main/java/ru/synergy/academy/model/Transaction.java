package ru.synergy.academy.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Transaction {
    private String id;
    private LocalDateTime date;
    private double amount;
    private String description;
    private String type;
    private String status;
    private String recipientLogin;

    public Transaction(double amount, String description, String type) {
        this.id = UUID.randomUUID().toString();
        this.date = LocalDateTime.now();
        this.amount = amount;
        this.description = description;
        this.type = type;
        this.status = "SUCCESS";
    }

    // Getters
    public String getId() { return id; }
    public LocalDateTime getDate() { return date; }
    public double getAmount() { return amount; }
    public String getDescription() { return description; }
    public String getType() { return type; }
    public String getStatus() { return status; }
    public String getRecipientLogin() { return recipientLogin; }

    // Setters
    public void setRecipientLogin(String recipientLogin) {
        this.recipientLogin = recipientLogin;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setType(String type) {
        this.type = type;
    }

    @Override
    public String toString() {
        return String.format("%s | %.2f RUB | %s",
                date.format(java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")),
                amount, description);
    }
}