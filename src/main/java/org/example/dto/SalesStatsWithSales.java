package org.example.dto;
import java.util.List;

public record SalesStatsWithSales(
        SalesStats stats,
        List<SaleDetails> sales
) {}
