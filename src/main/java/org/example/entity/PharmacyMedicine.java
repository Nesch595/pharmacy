package org.example.entity;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class PharmacyMedicine extends Entityy {
    private Long pharmacyId;
    private Long medicineId;
    private BigDecimal price;
    private int quantity;

    @Override
    public String toString() {
        return String.format(
                "PharmacyMedicine{id=%d, pharmacyId='%d', medicineId='%d', price=%s, quantity=%s}",
                getId(), pharmacyId, medicineId, price, quantity
        );
    }
}
