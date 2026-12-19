package com.inventory.model;

public class User extends BaseEntity {
    private String username;
    private String passwordHash;

    public User(long id, String username, String passwordHash) {
        super(id);
        this.username = username;
        this.passwordHash = passwordHash;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }
}