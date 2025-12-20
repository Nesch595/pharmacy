package org.example.repository;

import org.example.entity.Medicine;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineRepository implements IMedicineRepository{
    public Long create(Connection conn, Medicine medicine) throws SQLException {
        String sql = """
                INSERT INTO medicine
                (name, description, active_substance, form, requires_prescription,
                 created_by_user_id, updated_by_user_id)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, medicine.getName());
            stmt.setString(2, medicine.getDescription());
            stmt.setString(3, medicine.getActiveSubstance());
            stmt.setString(4, medicine.getForm());
            stmt.setBoolean(5, medicine.isRequiresPrescription());
            stmt.setLong(6, medicine.getCreatedByUserId());

            if (medicine.getUpdatedByUserId() != null) {
                stmt.setLong(7, medicine.getUpdatedByUserId());
            } else {
                stmt.setNull(7, Types.BIGINT);
            }

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    medicine.setId(id);
                    return id;
                }
            }

            throw new SQLException("Failed to create medicine, no ID returned.");
        }
    }

    public Optional<Medicine> read(Connection conn, Long id) throws SQLException {

        String sql = """
                SELECT *
                FROM medicine
                WHERE medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Medicine> readAll(Connection conn) throws SQLException {
        String sql = "SELECT * FROM medicine";
        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Medicine> result = new ArrayList<>();
            while (rs.next()) {
                result.add(map(rs));
            }
            return result;
        }
    }

    public List<Medicine> search(Connection conn, String text) throws SQLException {
        String sql = """
                SELECT *
                FROM medicine
                WHERE LOWER(name) LIKE LOWER(?)
                   OR LOWER(active_substance) LIKE LOWER(?)
                   OR LOWER(description) LIKE LOWER(?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            String pattern = "%" + text + "%";

            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);

            try (ResultSet rs = stmt.executeQuery()) {
                List<Medicine> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(map(rs));
                }
                return result;
            }
        }
    }

    public void deleteByCreatorId(Connection conn, Long userId) throws SQLException {
        String sql = """
                DELETE FROM "medicine"
                WHERE created_by_user_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {

        String sql = """
                DELETE FROM medicine
                WHERE medicine_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public void nullifyUpdatedBy(Connection conn, Long userId) throws SQLException {
        String sql = """
            UPDATE "medicine"
            SET updated_by_user_id = NULL
            WHERE updated_by_user_id = ?
            """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            stmt.executeUpdate();
        }
    }

    public List<Long> getMedicineIdsByCreatorId(Connection conn, Long userId) throws SQLException {
        String sql = "SELECT medicine_id FROM medicine WHERE created_by_user_id = ?";
        List<Long> medicineIds = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    medicineIds.add(rs.getLong("medicine_id"));
                }
            }
        }
        return medicineIds;
    }

    private Medicine map(ResultSet rs) throws SQLException {
        Medicine m = new Medicine();

        m.setId(rs.getLong("medicine_id"));
        m.setName(rs.getString("name"));
        m.setDescription(rs.getString("description"));
        m.setActiveSubstance(rs.getString("active_substance"));
        m.setForm(rs.getString("form"));
        m.setRequiresPrescription(rs.getBoolean("requires_prescription"));

        m.setCreatedByUserId(rs.getLong("created_by_user_id"));
        m.setUpdatedByUserId(rs.getObject("updated_by_user_id", Long.class));

        Timestamp createdAt = rs.getTimestamp("created_at");
        m.setCreatedAt(createdAt != null ? createdAt.toLocalDateTime() : null);

        Timestamp updatedAt = rs.getTimestamp("updated_at");
        m.setUpdatedAt(updatedAt != null ? updatedAt.toLocalDateTime() : null);

        return m;
    }
}
