package org.example.dto;
import java.util.List;

public class MedicineWithPricesDTO {
    public Long id;
    public String name;
    public String description;
    public String activeSubstance;
    public String form;
    public boolean requiresPrescription;

    public List<PharmacyEntry> pharmacies;

    public static class PharmacyEntry {
        public Long pmId;
        public Long pharmacyId;
        public String pharmacyName;
        public String pharmacyAddress;
        public double price;
        public int quantity;
    }
}

