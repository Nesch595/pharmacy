package org.example.service;

import org.example.config.IConnectionProvider;
import org.example.repository.ISaleRepository;

import org.example.dto.SaleDetails;
import org.example.dto.SalesStatsWithSales;
import org.example.dto.SalesStats;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public class SalesStatisticsService implements ISalesStatisticsService {
    private final IConnectionProvider connectionProvider;
    private final ISaleRepository saleRepository;

    public SalesStatisticsService(IConnectionProvider connectionProvider, ISaleRepository saleRepository) {
        this.connectionProvider = connectionProvider;
        this.saleRepository = saleRepository;
    }

    @Override
    public SalesStatsWithSales getStats(LocalDateTime from, LocalDateTime to, Long pharmacyId) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            List<SaleDetails> relevantSales = saleRepository.readSaleDetailsByDateRange(conn, from, to, pharmacyId);

            int totalSalesCount = relevantSales.size();
            double totalMoney = 0;

            for (SaleDetails sale : relevantSales) {
                totalMoney += sale.totalAmount();
            }

            int totalItems = saleRepository.calculateTotalItems(conn, from, to, pharmacyId);

            conn.commit();

            SalesStats salesStats = new SalesStats(totalSalesCount, totalItems, totalMoney);
            return new SalesStatsWithSales(salesStats, relevantSales);

        } catch (Exception e) {
            throw new RuntimeException("Failed to calculate statistics", e);
        }
    }

    @Override
    public SalesStatsWithSales getDailyStats(LocalDate day, Long pharmacyId) {
        return getStats(day.atStartOfDay(),
                day.atTime(LocalTime.MAX),
                pharmacyId);
    }

    @Override
    public SalesStatsWithSales getWeeklyStats(LocalDate anyDayInWeek, Long pharmacyId) {
        LocalDate start = anyDayInWeek.minusDays(anyDayInWeek.getDayOfWeek().getValue() - 1);
        LocalDate end = start.plusDays(6);

        return getStats(start.atStartOfDay(),
                end.atTime(LocalTime.MAX),
                pharmacyId);
    }

    @Override
    public SalesStatsWithSales getMonthlyStats(int year, int month, Long pharmacyId) {
        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.plusMonths(1).minusDays(1);

        return getStats(start.atStartOfDay(),
                end.atTime(LocalTime.MAX),
                pharmacyId);
    }

    @Override
    public SalesStatsWithSales getPeriodStats(LocalDateTime from, LocalDateTime to, Long pharmacyId) {
        return getStats(from, to, pharmacyId);
    }
}