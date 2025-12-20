package org.example.entity;

import java.time.LocalDateTime;

public class User extends Entity {
    private String login;
    private String passwordHash;
    private String fullName;
    private Role role;
    private Long pharmacyId;
    private LocalDateTime createdAt;

    public String getLogin() {
        return login;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getFullName() {
        return fullName;
    }

    public Role getRole() {
        return role;
    }

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setLogin(String login) {
        this.login = login;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setPharmacyId(Long pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format(
                "User{id=%d, login='%s', fullName='%s', role=%s, pharmacyId=%d, createdAt=%s}",
                getId(), login, fullName, role, pharmacyId, createdAt
        );
    }
}
