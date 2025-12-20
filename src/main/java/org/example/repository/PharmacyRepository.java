package org.example.repository;

import org.example.entity.Pharmacy;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PharmacyRepository implements IPharmacyRepository{
    public Long create(Connection conn, Pharmacy pharmacy) throws SQLException {
        String sql = """
                INSERT INTO "pharmacy" (name, address)
                VALUES (?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, pharmacy.getName());
            stmt.setString(2, pharmacy.getAddress());

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    pharmacy.setId(id);
                    return id;
                }
            }

            throw new SQLException("Pharmacy was not created, no ID returned.");
        }
    }

    public Optional<Pharmacy> read(Connection conn, Long id) throws SQLException {
        String sql = """
                SELECT pharmacy_id, name, address
                FROM "pharmacy"
                WHERE pharmacy_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public Optional<Pharmacy> readByName(Connection conn, String name) throws SQLException {
        String sql = """
                SELECT pharmacy_id, name, address
                FROM "pharmacy"
                WHERE name = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, name);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<Pharmacy> readAll(Connection conn) throws SQLException {
        String sql = """
                SELECT pharmacy_id, name, address
                FROM "pharmacy"
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<Pharmacy> list = new ArrayList<>();
            while (rs.next()) {
                list.add(map(rs));
            }
            return list;
        }
    }

    public void update(Connection conn, Pharmacy pharmacy) throws SQLException {
        String sql = """
                UPDATE "pharmacy"
                SET name = ?, address = ?
                WHERE pharmacy_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, pharmacy.getName());
            stmt.setString(2, pharmacy.getAddress());
            stmt.setLong(3, pharmacy.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {
        String sql = """
                DELETE FROM "pharmacy"
                WHERE pharmacy_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    private Pharmacy map(ResultSet rs) throws SQLException {
        Pharmacy pharmacy = new Pharmacy();

        pharmacy.setId(rs.getLong("pharmacy_id"));
        pharmacy.setName(rs.getString("name"));
        pharmacy.setAddress(rs.getString("address"));

        return pharmacy;
    }

    public Long readPharmacyIdByPharmacistId(Connection conn, Long pharmacistId) throws SQLException {
        String sql = "SELECT pharmacy_id FROM \"user\" WHERE user_id = ? AND role = 'pharmacist'";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, pharmacistId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    long id = rs.getLong("pharmacy_id");
                    return rs.wasNull() ? null : id;
                }
                return null;
            }
        }
    }
}
