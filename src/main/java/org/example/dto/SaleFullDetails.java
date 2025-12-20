package org.example.dto;

import java.time.LocalDateTime;
import java.util.List;

public record SaleFullDetails(
        Long id,
        Long pharmacistId,
        Long clientId,
        LocalDateTime saleDate,
        double totalAmount,
        List<SaleItemDetails> items
) {}