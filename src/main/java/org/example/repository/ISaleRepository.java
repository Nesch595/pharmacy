package org.example.repository;

import org.example.dto.SaleDetails;
import org.example.entity.Sale;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ISaleRepository {
    Long create(Connection conn, Sale sale) throws SQLException;

    int calculateTotalItems(Connection conn, LocalDateTime from, LocalDateTime to, Long pharmacyId) throws SQLException;

    List<SaleDetails> readSaleDetailsByDateRange(Connection conn, LocalDateTime from, LocalDateTime to, Long pharmacyId) throws SQLException;

    Optional<Sale> read(Connection conn, Long id) throws SQLException;

    List<Sale> readAll(Connection conn) throws SQLException;

    List<Sale> readByPharmacistId(Connection conn, long pharmacistId) throws SQLException;

    List<Sale> readByClientId(Connection conn, Long clientId) throws SQLException;

    void update(Connection conn, Sale sale) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    void deleteByUserId(Connection conn, Long userId) throws SQLException;

    Optional<SaleDetails> readSaleDetailsById(Connection conn, Long saleId) throws SQLException;

    List<SaleDetails> readSaleDetailsByPharmacistId(Connection conn, long pharmacistId) throws SQLException;
}
