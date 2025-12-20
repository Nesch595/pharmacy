package org.example.entity;

public class SaleItem extends Entity{
    private Long saleId;
    private Long medicineId;
    private int quantity;
    private Long pmId;
    private String prescriptionInfo;

    public Long getSaleId() {
        return saleId;
    }

    public Long getMedicineId() {
        return medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public Long getPmId() {
        return pmId;
    }

    public String getPrescriptionInfo() {
        return prescriptionInfo;
    }

    public void setSaleId(Long saleId) {
        this.saleId = saleId;
    }

    public void setMedicineId(Long medicineId) {
        this.medicineId = medicineId;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public void setPmId(Long pmId) {
        this.pmId = pmId;
    }

    public void setPrescriptionInfo(String prescriptionInfo) {
        this.prescriptionInfo = prescriptionInfo;
    }

    @Override
    public String toString() {
        return String.format(
                "SaleItem{id=%d, saleId='%d', medicineId='%d', quantity=%s, pmId=%d, prescriptionInfo=%s}",
                getId(), saleId, medicineId, quantity, pmId, prescriptionInfo
        );
    }
}
