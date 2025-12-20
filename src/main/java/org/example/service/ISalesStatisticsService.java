package org.example.service;

import org.example.dto.SalesStatsWithSales;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface ISalesStatisticsService {
    SalesStatsWithSales getStats(LocalDateTime from, LocalDateTime to, Long pharmacyId) throws RuntimeException;

    SalesStatsWithSales getDailyStats(LocalDate day, Long pharmacyId);

    SalesStatsWithSales getWeeklyStats(LocalDate anyDayInWeek, Long pharmacyId);

    SalesStatsWithSales getMonthlyStats(int year, int month, Long pharmacyId);

    SalesStatsWithSales getPeriodStats(LocalDateTime from, LocalDateTime to, Long pharmacyId);
}
