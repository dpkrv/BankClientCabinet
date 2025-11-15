package ru.synergy.academy.model;

import java.util.ArrayList;
import java.util.List;

public class Account {
    private String accountNumber;
    private String type;
    private double balance;
    private String ownerLogin;
    private List<Transaction> transactions;

    public Account(String accountNumber, String type, double initialBalance, String ownerLogin) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.balance = initialBalance;
        this.ownerLogin = ownerLogin;
        this.transactions = new ArrayList<>();
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(0, transaction);
        if (transactions.size() > 50) {
            transactions = transactions.subList(0, 50);
        }
    }

    public boolean deposit(double amount, String description) {
        if (amount <= 0) return false;
        balance += amount;
        addTransaction(new Transaction(amount, description, "DEPOSIT"));
        return true;
    }

    public boolean withdraw(double amount, String description) {
        if (amount <= 0 || amount > balance) return false;
        balance -= amount;
        addTransaction(new Transaction(-amount, description, "WITHDRAW"));
        return true;
    }

    public boolean transfer(Account recipient, double amount, String description) {
        if (amount <= 0 || amount > balance || recipient == null) return false;
        if (!this.withdraw(amount, "Перевод на " + recipient.getAccountNumber())) return false;
        recipient.deposit(amount, "Поступление от " + this.getAccountNumber());

        Transaction outgoing = transactions.get(0);
        outgoing.setType("TRANSFER_OUT");
        outgoing.setRecipientLogin(recipient.getOwnerLogin());

        Transaction incoming = recipient.getTransactions().get(0);
        incoming.setType("TRANSFER_IN");
        incoming.setRecipientLogin(this.getOwnerLogin());

        return true;
    }

    // Getters
    public String getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public double getBalance() { return balance; }
    public String getOwnerLogin() { return ownerLogin; }
    public List<Transaction> getTransactions() { return new ArrayList<>(transactions); }
}