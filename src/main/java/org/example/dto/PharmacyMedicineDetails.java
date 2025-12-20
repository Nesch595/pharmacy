package org.example.dto;

public class PharmacyMedicineDetails {
    private Long pmId;
    private Long medicineId;
    private String name;
    private int quantity;
    private double price;

    public PharmacyMedicineDetails() {}

    public PharmacyMedicineDetails(Long pmId, Long medicineId, String name, int quantity, double price) {
        this.pmId = pmId;
        this.medicineId = medicineId;
        this.name = name;
        this.quantity = quantity;
        this.price = price;
    }

    public Long getPmId() {
        return pmId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public String getName() {
        return name;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getPrice() {
        return price;
    }
}