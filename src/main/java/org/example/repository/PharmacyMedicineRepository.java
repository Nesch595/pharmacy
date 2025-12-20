package org.example.repository;

import org.example.dto.PharmacyMedicineDetails;
import org.example.dto.PharmacyMedicineDisplay;
import org.example.entity.PharmacyMedicine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PharmacyMedicineRepository implements IPharmacyMedicineRepository{
    public Long create(Connection conn, PharmacyMedicine pm) throws SQLException {
        String sql = """
                INSERT INTO "pharmacy_medicine"
                (pharmacy_id, medicine_id, price, quantity)
                VALUES (?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, pm.getPharmacyId());
            stmt.setLong(2, pm.getMedicineId());
            stmt.setBigDecimal(3, pm.getPrice());
            stmt.setInt(4, pm.getQuantity());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1); // always column index 1
                    pm.setId(id);
                    return id;
                }
            }

            throw new SQLException("PharmacyMedicine was not created, no ID returned.");
        }
    }

    public Optional<PharmacyMedicine> read(Connection conn, Long id) throws SQLException {
        String sql = """
                SELECT pharmacy_medicine_id, pharmacy_id, medicine_id, price, quantity
                FROM "pharmacy_medicine"
                WHERE pharmacy_medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public Optional<PharmacyMedicine> readByPharmacyAndMedicine(Connection conn, Long pharmacyId, Long medicineId)
            throws SQLException {

        String sql = """
                SELECT pharmacy_medicine_id, pharmacy_id, medicine_id, price, quantity
                FROM "pharmacy_medicine"
                WHERE pharmacy_id = ? AND medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, pharmacyId);
            stmt.setLong(2, medicineId);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<PharmacyMedicine> readByPharmacyId(Connection conn, Long pharmacyId) throws SQLException {
        String sql = """
                SELECT pharmacy_medicine_id, pharmacy_id, medicine_id, price, quantity
                FROM "pharmacy_medicine"
                WHERE pharmacy_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<PharmacyMedicine> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<PharmacyMedicine> readAll(Connection conn) throws SQLException {
        String sql = """
                SELECT pharmacy_medicine_id, pharmacy_id, medicine_id, price, quantity
                FROM "pharmacy_medicine"
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<PharmacyMedicine> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public void update(Connection conn, PharmacyMedicine pm) throws SQLException {
        String sql = """
                UPDATE "pharmacy_medicine"
                SET pharmacy_id = ?, medicine_id = ?, price = ?, quantity = ?
                WHERE pharmacy_medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, pm.getPharmacyId());
            stmt.setLong(2, pm.getMedicineId());
            stmt.setBigDecimal(3, pm.getPrice());
            stmt.setInt(4, pm.getQuantity());
            stmt.setLong(5, pm.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {
        String sql = """
                DELETE FROM "pharmacy_medicine"
                WHERE pharmacy_medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private PharmacyMedicine map(ResultSet rs) throws SQLException {
        PharmacyMedicine pm = new PharmacyMedicine();

        pm.setId(rs.getLong("pharmacy_medicine_id"));
        pm.setPharmacyId(rs.getLong("pharmacy_id"));
        pm.setMedicineId(rs.getLong("medicine_id"));
        pm.setPrice(rs.getBigDecimal("price"));
        pm.setQuantity(rs.getInt("quantity"));

        return pm;
    }
    public void deleteByMedicineId(Connection conn, Long medicineId) throws SQLException {
        String sql = """
                DELETE FROM "pharmacy_medicine"
                WHERE medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, medicineId);
            stmt.executeUpdate();
        }
    }
    public List<Long> getIdsByMedicineId(Connection conn, Long medicineId) throws SQLException {
        String sql = "SELECT pharmacy_medicine_id FROM pharmacy_medicine WHERE medicine_id = ?";
        List<Long> pmIds = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, medicineId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    pmIds.add(rs.getLong("pharmacy_medicine_id"));
                }
            }
        }
        return pmIds;
    }

    public List<PharmacyMedicine> readByMedicineId(Connection conn, Long medicineId) throws SQLException {
        String sql = """
            SELECT pharmacy_medicine_id, pharmacy_id, medicine_id, price, quantity
            FROM "pharmacy_medicine"
            WHERE medicine_id = ?
            ORDER BY price
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, medicineId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<PharmacyMedicine> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<PharmacyMedicineDetails> readDetailsByPharmacyId(Connection conn, Long pharmacyId) throws SQLException {
        String sql = """
            SELECT 
                pm.pharmacy_medicine_id,
                pm.medicine_id,
                m.name,
                pm.quantity,
                pm.price
            FROM "pharmacy_medicine" pm
            JOIN "medicine" m ON pm.medicine_id = m.medicine_id
            WHERE pm.pharmacy_id = ?
            """;

        List<PharmacyMedicineDetails> list = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    java.math.BigDecimal priceBD = rs.getBigDecimal("price");
                    PharmacyMedicineDetails details = new PharmacyMedicineDetails(
                            rs.getLong("pharmacy_medicine_id"),
                            rs.getLong("medicine_id"),
                            rs.getString("name"),
                            rs.getInt("quantity"),
                            priceBD != null ? priceBD.doubleValue() : 0.0
                    );

                    list.add(details);
                }
            }
        }
        return list;
    }

    public List<PharmacyMedicineDisplay> readAllDisplayByPharmacyId(Connection conn, Long pharmacyId) throws SQLException {
        String sql = """
        SELECT
            pm.pharmacy_medicine_id AS pm_id,
            pm.medicine_id,
            m.name,
            pm.price,
            pm.quantity
        FROM
            pharmacy_medicine pm
        JOIN
            medicine m ON pm.medicine_id = m.medicine_id
        WHERE
            pm.pharmacy_id = ? AND pm.quantity > 0
        ORDER BY
            m.name
        """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<org.example.dto.PharmacyMedicineDisplay> list = new ArrayList<>();
                while (rs.next()) {

                    Double price = rs.getDouble("price");
                    if (rs.wasNull()) price = null; // Если price в БД NULL

                    Integer quantity = rs.getInt("quantity");
                    if (rs.wasNull()) quantity = null; // Если quantity в БД NULL

                    list.add(new org.example.dto.PharmacyMedicineDisplay(
                            rs.getLong("pm_id"),
                            rs.getLong("medicine_id"),
                            rs.getString("name"),
                            price,
                            quantity
                    ));
                }
                return list;
            }
        }
    }
}
