package org.example.repository;

import org.example.dto.SaleItemDetails;
import org.example.entity.SaleItem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class SaleItemRepository implements ISaleItemRepository{
    public Long create(Connection conn, SaleItem item) throws SQLException {
        String sql = """
                INSERT INTO "sale_item"
                (sale_id, medicine_id, quantity, pharmacy_medicine_id, prescription_info)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, item.getSaleId());
            stmt.setLong(2, item.getMedicineId());
            stmt.setInt(3, item.getQuantity());

            if (item.getPmId() != null)
                stmt.setLong(4, item.getPmId());
            else
                stmt.setNull(4, Types.BIGINT);

            stmt.setString(5, item.getPrescriptionInfo());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    item.setId(id);
                    return id;
                }
            }

            throw new SQLException("SaleItem was not created, no ID returned.");
        }
    }

    public Optional<SaleItem> read(Connection conn, Long id) throws SQLException {
        String sql = """
                SELECT sale_item_id, sale_id, medicine_id, quantity, pharmacy_medicine_id, prescription_info
                FROM "sale_item"
                WHERE sale_item_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public void deleteByMedicineId(Connection conn, Long medicineId) throws SQLException {
        String sql = """
            DELETE FROM "sale_item"
            WHERE medicine_id = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, medicineId);
            stmt.executeUpdate();
        }
    }

    public void deleteByPharmacyMedicineId(Connection conn, Long pmId) throws SQLException {
        String sql = """
            DELETE FROM "sale_item"
            WHERE pharmacy_medicine_id = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pmId);
            stmt.executeUpdate();
        }
    }

    public List<SaleItem> readBySaleId(Connection conn, Long saleId) throws SQLException {
        String sql = """
                SELECT sale_item_id, sale_id, medicine_id, quantity, pharmacy_medicine_id, prescription_info
                FROM "sale_item"
                WHERE sale_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<SaleItem> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<SaleItem> readAll(Connection conn) throws SQLException {
        String sql = """
                SELECT sale_item_id, sale_id, medicine_id, quantity, pharmacy_medicine_id, prescription_info
                FROM "sale_item"
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<SaleItem> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public void update(Connection conn, SaleItem item) throws SQLException {
        String sql = """
                UPDATE "sale_item"
                SET sale_id = ?, medicine_id = ?, quantity = ?, pharmacy_medicine_id = ?, prescription_info = ?
                WHERE sale_item_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, item.getSaleId());
            stmt.setLong(2, item.getMedicineId());
            stmt.setInt(3, item.getQuantity());

            if (item.getPmId() != null)
                stmt.setLong(4, item.getPmId());
            else
                stmt.setNull(4, Types.BIGINT);

            stmt.setString(5, item.getPrescriptionInfo());
            stmt.setLong(6, item.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {
        String sql = """
                DELETE FROM "sale_item"
                WHERE sale_item_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public void deleteBySaleId(Connection conn, Long saleId) throws SQLException {
        String sql = """
            DELETE FROM "sale_item"
            WHERE sale_id = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, saleId);
            stmt.executeUpdate();
        }
    }

    private SaleItem map(ResultSet rs) throws SQLException {
        SaleItem item = new SaleItem();

        item.setId(rs.getLong("sale_item_id"));
        item.setSaleId(rs.getLong("sale_id"));
        item.setMedicineId(rs.getLong("medicine_id"));
        item.setQuantity(rs.getInt("quantity"));
        item.setPmId((Long) rs.getObject("pharmacy_medicine_id"));
        item.setPrescriptionInfo(rs.getString("prescription_info"));

        return item;
    }

    public List<SaleItemDetails> readDetailsBySaleId(Connection conn, Long saleId) throws SQLException {
        String sql = """
        SELECT
            si.sale_item_id AS id,
            si.sale_id,
            si.medicine_id,
            si.quantity,
            si.pharmacy_medicine_id AS pm_id,
            si.prescription_info,
            pm.price,
            m.name AS medicine_name
        FROM
            sale_item si
        JOIN
            pharmacy_medicine pm ON si.pharmacy_medicine_id = pm.pharmacy_medicine_id
        JOIN
            medicine m ON si.medicine_id = m.medicine_id
        WHERE
            si.sale_id = ?
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, saleId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<SaleItemDetails> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(mapSaleItemDetails(rs));
                }
                return list;
            }
        }
    }

    private SaleItemDetails mapSaleItemDetails(ResultSet rs) throws SQLException {
        return new SaleItemDetails(
                rs.getLong("id"),
                rs.getLong("sale_id"),
                rs.getLong("medicine_id"),
                rs.getLong("pm_id"),
                rs.getString("medicine_name"),
                rs.getInt("quantity"),
                rs.getDouble("price"),
                rs.getString("prescription_info")
        );
    }

}
