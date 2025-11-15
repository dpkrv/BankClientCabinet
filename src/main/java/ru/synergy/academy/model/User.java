package ru.synergy.academy.model;

public class User {
    private String login;
    private String passwordHash;
    private String fullName;
    private Account account;
    private Role role;

    public User(String login, String passwordHash, String fullName, Account account, Role role) {
        this.login = login;
        this.passwordHash = passwordHash;
        this.fullName = fullName;
        this.account = account;
        this.role = role;
    }

    // Getters
    public String getLogin() { return login; }
    public String getPasswordHash() { return passwordHash; }
    public String getFullName() { return fullName; }
    public Account getAccount() { return account; }
    public Role getRole() { return role; }

    // Setters
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}