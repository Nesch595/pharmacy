package org.example.entity;

import java.time.LocalDateTime;

public class Medicine extends Entity{
    private String name;
    private String description;
    private String activeSubstance;
    private String form;
    private boolean requiresPrescription;
    private Long createdByUserId;
    private Long updatedByUserId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public String getActiveSubstance() {
        return activeSubstance;
    }

    public String getForm() {
        return form;
    }

    public boolean isRequiresPrescription() {
        return requiresPrescription;
    }

    public Long getCreatedByUserId() {
        return createdByUserId;
    }

    public Long getUpdatedByUserId() {
        return updatedByUserId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public void setActiveSubstance(String activeSubstance) {
        this.activeSubstance = activeSubstance;
    }

    public void setForm(String form) {
        this.form = form;
    }

    public void setRequiresPrescription(boolean requiresPrescription) {
        this.requiresPrescription = requiresPrescription;
    }

    public void setCreatedByUserId(Long createdByUserId) {
        this.createdByUserId = createdByUserId;
    }

    public void setUpdatedByUserId(Long updatedByUserId) {
        this.updatedByUserId = updatedByUserId;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return String.format(
                "Medicine{id=%d, name='%s', description='%s', activeSubstance=%s, form=%s, requiresPrescription=%s, " +
                        "createdByUserId=%d, updatedByUserId=%d,createdAt=%s, updatedAt=%s}",
                getId(), name, description, activeSubstance, form, requiresPrescription,
                createdByUserId,updatedByUserId, createdAt, updatedAt
        );
    }
}
