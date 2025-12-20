package org.example.dto;

public record MedicineDropdownItem(
        Long pmId,
        Double price,
        Long medId,
        String name,
        Integer quantity
) { }
