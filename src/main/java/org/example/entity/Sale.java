package org.example.entity;

import java.time.LocalDateTime;

public class Sale extends Entity{
    private Long pharmacistId;
    private Long clientId;
    private LocalDateTime saleDate;

    public Long getPharmacistId() {
        return pharmacistId;
    }

    public Long getClientId() {
        return clientId;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setPharmacistId(Long pharmacistId) {
        this.pharmacistId = pharmacistId;
    }

    public void setClientId(Long clientId) {
        this.clientId = clientId;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }

    @Override
    public String toString() {
        return String.format(
                "Sale{id=%d, pharmacistId='%d', clientId='%d', saleDate=%s}",
                getId(), pharmacistId, clientId, saleDate
        );
    }
}
