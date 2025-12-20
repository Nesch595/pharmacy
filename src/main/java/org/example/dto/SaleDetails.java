package org.example.dto;

import java.time.LocalDateTime;

public record SaleDetails(
        Long id,
        Long pharmacistId,
        Long clientId,
        LocalDateTime saleDate,
        double totalAmount
) {}