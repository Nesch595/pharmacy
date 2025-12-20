package org.example.entity;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class SaleItem extends Entityy {
    private Long saleId;
    private Long medicineId;
    private int quantity;
    private Long pmId;
    private String prescriptionInfo;

    @Override
    public String toString() {
        return String.format(
                "SaleItem{id=%d, saleId='%d', medicineId='%d', quantity=%s, pmId=%d, prescriptionInfo=%s}",
                getId(), saleId, medicineId, quantity, pmId, prescriptionInfo
        );
    }
}
