package org.example.dto;

public class SaleItemDetails {
    private Long id;
    private Long saleId;
    private Long medicineId;
    private Long pmId;
    private String medicineName;
    private Integer quantity;
    private Double price;
    private String prescriptionInfo;

    public SaleItemDetails() {}

    public SaleItemDetails(Long id, Long saleId, Long medicineId, Long pmId, String medicineName, int quantity, double price, String prescriptionInfo) {
        this.id = id;
        this.saleId = saleId;
        this.medicineId = medicineId;
        this.pmId = pmId;
        this.medicineName = medicineName;
        this.quantity = quantity;
        this.price = price;
        this.prescriptionInfo = prescriptionInfo;
    }

    public Long getId() { return id; }
    public Long getSaleId() { return saleId; }
    public Long getMedicineId() { return medicineId; }
    public Long getPmId() { return pmId; }
    public String getMedicineName() { return medicineName; }
    public int getQuantity() { return quantity; }
    public double getPrice() { return price; }
    public String getPrescriptionInfo() { return prescriptionInfo; }
}