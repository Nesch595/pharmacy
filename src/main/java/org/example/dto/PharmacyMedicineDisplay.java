package org.example.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class PharmacyMedicineDisplay {
    @JsonProperty("id_pm")
    private Long pmId;
    @JsonProperty("id_med")
    private Long medicineId;
    @JsonProperty("med_name")
    private String name;
    @JsonProperty("med_price")
    private Double price;
    @JsonProperty("qty_avail")
    private Integer quantity;

    public PharmacyMedicineDisplay() {}

    public PharmacyMedicineDisplay(Long pmId, Long medicineId, String name, double price, int quantity) {
        this.pmId = pmId;
        this.medicineId = medicineId;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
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

    public Double getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }
}