package com.fruitshop.user.dto;

import java.time.LocalDateTime;

public class AdminUserDTO {

    private Long id;
    private String username;
    private String role;
    private Boolean status;
    private LocalDateTime createdAt;

    public AdminUserDTO(Long id,
                        String username,
                        String role,
                        Boolean status,
                        LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getRole() {
        return role;
    }

    public Boolean getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}