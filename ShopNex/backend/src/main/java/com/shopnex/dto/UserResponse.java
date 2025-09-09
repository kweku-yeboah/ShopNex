package com.shopnex.dto;

public class UserResponse {
    private Long id;
    private String email;
    private String name;
    private String avatar;
    private String createdAt;

    public UserResponse() {} // No-args constructor

    public UserResponse(Long id, String email, String name, String avatar, String createdAt) {
        this.id = id;
        this.email = email;
        this.name = name;
        this.avatar = avatar;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}