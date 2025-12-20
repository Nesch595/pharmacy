package org.example.entity;

import java.math.BigDecimal;

public class PharmacyMedicine extends Entity{
    private Long pharmacyId;
    private Long medicineId;
    private BigDecimal price;
    private int quantity;

    public Long getPharmacyId() {
        return pharmacyId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setPharmacyId(Long pharmacyId) {
        this.pharmacyId = pharmacyId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    @Override
    public String toString() {
        return String.format(
                "PharmacyMedicine{id=%d, pharmacyId='%d', medicineId='%d', price=%s, quantity=%s}",
                getId(), pharmacyId, medicineId, price, quantity
        );
    }
}
