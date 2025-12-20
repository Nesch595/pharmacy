package org.example.repository;

import org.example.dto.SaleItemDetails;
import org.example.entity.SaleItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ISaleItemRepository {
    Long create(Connection conn, SaleItem item) throws SQLException;

    Optional<SaleItem> read(Connection conn, Long id) throws SQLException;

    void deleteByMedicineId(Connection conn, Long medicineId) throws SQLException;

    void deleteByPharmacyMedicineId(Connection conn, Long pmId) throws SQLException;

    List<SaleItem> readBySaleId(Connection conn, Long saleId) throws SQLException;

    List<SaleItem> readAll(Connection conn) throws SQLException;

    void update(Connection conn, SaleItem item) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    void deleteBySaleId(Connection conn, Long saleId) throws SQLException;

    List<SaleItemDetails> readDetailsBySaleId(Connection conn, Long saleId) throws SQLException;
}