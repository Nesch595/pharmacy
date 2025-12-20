package org.example.repository;

import org.example.dto.SaleDetails;
import org.example.entity.Sale;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SaleRepository implements ISaleRepository{
    public Long create(Connection conn, Sale sale) throws SQLException {
        String sql = """
                INSERT INTO "sale" (pharmacist_id, client_id)
                VALUES (?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, sale.getPharmacistId());
            stmt.setLong(2, sale.getClientId());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    sale.setId(id);
                    return id;
                }
            }
            throw new SQLException("Sale was not created, no ID returned");
        }
    }

    public int calculateTotalItems(
            Connection conn,
            java.time.LocalDateTime from,
            java.time.LocalDateTime to,
            Long pharmacyId
    ) throws SQLException {
        String sql = """
        SELECT
            COALESCE(SUM(si.quantity), 0)
        FROM
            sale_item si
        JOIN
            "sale" s ON si.sale_id = s.sale_id
        JOIN
            "user" u ON s.pharmacist_id = u.user_id
        WHERE
            s.sale_date >= ? AND s.sale_date <= ?
            AND u.pharmacy_id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(from));
            stmt.setTimestamp(2, Timestamp.valueOf(to));
            stmt.setLong(3, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public List<SaleDetails> readSaleDetailsByDateRange(
            Connection conn,
            java.time.LocalDateTime from,
            java.time.LocalDateTime to,
            Long pharmacyId
    ) throws SQLException {
        String sql = """
        SELECT
            s.sale_id,
            s.pharmacist_id,
            s.client_id,
            s.sale_date,
            -- ИСПРАВЛЕНИЕ: Используем pm.price
            COALESCE(SUM(si.quantity * pm.price), 0.0) AS total_amount 
        FROM
            "sale" s
        LEFT JOIN
            sale_item si ON s.sale_id = si.sale_id
        LEFT JOIN
            pharmacy_medicine pm ON si.pharmacy_medicine_id = pm.pharmacy_medicine_id 
        WHERE
            s.sale_date >= ? AND s.sale_date <= ?
            AND s.pharmacist_id IN (
                SELECT user_id FROM "user" WHERE pharmacy_id = ?
            )
        GROUP BY
            s.sale_id, s.pharmacist_id, s.client_id, s.sale_date
        ORDER BY
            s.sale_date DESC
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            // Устанавливаем параметры
            stmt.setTimestamp(1, Timestamp.valueOf(from));
            stmt.setTimestamp(2, Timestamp.valueOf(to));
            stmt.setLong(3, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<org.example.dto.SaleDetails> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapSaleDetails(rs));
                }
                return list;
            }
        }
    }

    private SaleDetails mapSaleDetails(ResultSet rs) throws SQLException {
        Timestamp ts = rs.getTimestamp("sale_date");
        java.time.LocalDateTime saleDate = ts != null ? ts.toLocalDateTime() : null;

        return new org.example.dto.SaleDetails(
                rs.getLong("sale_id"),
                rs.getLong("pharmacist_id"),
                rs.getLong("client_id"),
                saleDate,
                rs.getDouble("total_amount")
        );
    }

    public Optional<Sale> read(Connection conn, Long id) throws SQLException {
        String sql = """
                SELECT sale_id, pharmacist_id, client_id, sale_date
                FROM "sale"
                WHERE sale_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Sale> readAll(Connection conn) throws SQLException {
        String sql = """
                SELECT sale_id, pharmacist_id, client_id, sale_date
                FROM "sale"
                ORDER BY sale_date DESC
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Sale> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public List<Sale> readByPharmacistId(Connection conn, long pharmacistId) throws SQLException {
        String sql = """
            SELECT sale_id, pharmacist_id, client_id, sale_date
            FROM "sale"
            WHERE pharmacist_id = ?
            ORDER BY sale_date DESC
            """;

        List<Sale> sales = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pharmacistId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    sales.add(map(rs));
                }
            }
        }
        return sales;
    }

    public List<Sale> readByClientId(Connection conn, Long clientId) throws SQLException {
        String sql = """
                SELECT sale_id, pharmacist_id, client_id, sale_date
                FROM "sale"
                WHERE client_id = ?
                ORDER BY sale_date DESC
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, clientId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Sale> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public void update(Connection conn, Sale sale) throws SQLException {
        String sql = """
                UPDATE "sale"
                SET pharmacist_id = ?, client_id = ?
                WHERE sale_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, sale.getPharmacistId());
            stmt.setLong(2, sale.getClientId());
            stmt.setLong(3, sale.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {
        String sql = """
                DELETE FROM "sale"
                WHERE sale_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public void deleteByUserId(Connection conn, Long userId) throws SQLException {
        String sql = """
                DELETE FROM "sale"
                WHERE pharmacist_id = ? OR client_id = ?
                """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.setLong(2, userId);
            stmt.executeUpdate();
        }
    }

    public Optional<SaleDetails> readSaleDetailsById(Connection conn, Long saleId) throws SQLException {
        String sql = """
    SELECT
        s.sale_id,
        s.pharmacist_id,
        s.client_id,
        s.sale_date,
        -- Рассчитываем общую сумму: SUM(количество * цена за единицу)
        COALESCE(SUM(si.quantity * pm.price), 0.0) AS total_amount 
    FROM
        "sale" s
    LEFT JOIN
        sale_item si ON s.sale_id = si.sale_id
    LEFT JOIN
        pharmacy_medicine pm ON si.pharmacy_medicine_id = pm.pharmacy_medicine_id
    WHERE
        s.sale_id = ? 
    GROUP BY
        s.sale_id, s.pharmacist_id, s.client_id, s.sale_date
    """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(mapSaleDetails(rs)) : Optional.empty();
            }
        }
    }

    public List<SaleDetails> readSaleDetailsByPharmacistId(Connection conn, long pharmacistId) throws SQLException {
        String sql = """
    SELECT
        s.sale_id,
        s.pharmacist_id,
        s.client_id,
        s.sale_date,
        COALESCE(SUM(si.quantity * pm.price), 0.0) AS total_amount 
    FROM
        "sale" s
    LEFT JOIN
        sale_item si ON s.sale_id = si.sale_id
    LEFT JOIN
        pharmacy_medicine pm ON si.pharmacy_medicine_id = pm.pharmacy_medicine_id 
    WHERE
        s.pharmacist_id = ? 
    GROUP BY
        s.sale_id, s.pharmacist_id, s.client_id, s.sale_date
    ORDER BY
        s.sale_date DESC
    """;

        List<SaleDetails> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pharmacistId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapSaleDetails(rs));
                }
            }
        }
        return list;
    }

    private Sale map(ResultSet rs) throws SQLException {
        Sale sale = new Sale();

        sale.setId(rs.getLong("sale_id"));
        sale.setPharmacistId(rs.getLong("pharmacist_id"));
        sale.setClientId(rs.getLong("client_id"));

        Timestamp ts = rs.getTimestamp("sale_date");
        sale.setSaleDate(ts != null ? ts.toLocalDateTime() : null);

        return sale;
    }
}
