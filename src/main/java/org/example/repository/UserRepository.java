package org.example.repository;

import org.example.entity.Role;
import org.example.entity.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserRepository implements IUserRepository{
    public Long create(Connection conn, User user) throws SQLException {
        String sql = """
                INSERT INTO "user" (login, password_hash, full_name, role, pharmacy_id)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getRole().name().toLowerCase());

            if (user.getPharmacyId() != null)
                stmt.setLong(5, user.getPharmacyId());
            else
                stmt.setNull(5, Types.BIGINT);

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    user.setId(id);
                    return id;
                }
            }
            throw new SQLException("User was not created, no ID returned");
        }
    }

    public Optional<User> readByLogin(Connection conn, String login) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                WHERE login = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, login);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public Optional<User> readById(Connection conn, Long id) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                WHERE user_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        }
    }

    public List<User> findByFullName(Connection conn, String name) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                WHERE LOWER(full_name) LIKE LOWER(?) 
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + name + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<User> findByRole(Connection conn, String role) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                WHERE LOWER(role) = LOWER(?)
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, role);

            try (ResultSet rs = stmt.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<User> findByPharmacy(Connection conn, Long pharmacyId) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                WHERE pharmacy_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, pharmacyId);

            try (ResultSet rs = stmt.executeQuery()) {
                List<User> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(map(rs));
                }
                return list;
            }
        }
    }

    public List<User> findAll(Connection conn) throws SQLException {
        String sql = """
                SELECT user_id, login, password_hash, full_name, role, pharmacy_id, created_at
                FROM "user"
                ORDER BY user_id
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(map(rs));
            }
            return users;
        }
    }

    public List<User> search(Connection conn, String login, String fullName, String role, Long pharmacyId) throws Exception {
        StringBuilder sql = new StringBuilder(
                "SELECT user_id, login, full_name, role, pharmacy_id FROM \"user\" WHERE 1=1 "
        );

        List<Object> params = new ArrayList<>();

        // Поиск по логину
        if (login != null && !login.isBlank()) {
            sql.append("AND login ILIKE ? ");
            params.add("%" + login.trim() + "%");
        }

        // Поиск по ФИО (с пробелами)
        if (fullName != null && !fullName.isBlank()) {
            sql.append("AND full_name ILIKE ? ");
            params.add("%" + fullName.trim() + "%");
        }

        // Поиск по роли
        if (role != null && !role.isBlank()) {
            sql.append("AND role = ? ");
            params.add(role.trim().toLowerCase());
        }

        // Поиск по аптеке
        if (pharmacyId != null) {
            sql.append("AND pharmacy_id = ? ");
            params.add(pharmacyId);
        }

        try (PreparedStatement st = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                st.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = st.executeQuery()) {
                List<User> users = new ArrayList<>();

                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getLong("user_id"));
                    u.setLogin(rs.getString("login"));
                    u.setFullName(rs.getString("full_name"));

                    String roleStr = rs.getString("role");
                    u.setRole(roleStr != null ? Role.valueOf(roleStr.toUpperCase()) : null);

                    u.setPharmacyId((Long) rs.getObject("pharmacy_id"));

                    users.add(u);
                }

                return users;
            }
        }
    }

    public List<User> searchOR(Connection conn, String loginOrName, String role, Long pharmacyId) throws Exception {
        StringBuilder sql = new StringBuilder("""
        SELECT user_id, login, full_name, role, pharmacy_id
        FROM "user"
        WHERE 1=1 
    """);

        List<Object> params = new ArrayList<>();

        if (loginOrName != null && !loginOrName.isBlank()) {
            sql.append(" AND (login ILIKE ? OR full_name ILIKE ?) ");
            params.add("%" + loginOrName + "%");
            params.add("%" + loginOrName + "%");
        }

        if (role != null && !role.isBlank()) {
            sql.append(" AND role = ? ");
            params.add(role.trim().toLowerCase());
        }

        if (pharmacyId != null) {
            sql.append(" AND pharmacy_id = ? ");
            params.add(pharmacyId);
        }

        try (PreparedStatement st = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                st.setObject(i + 1, params.get(i));
            }

            try (ResultSet rs = st.executeQuery()) {
                List<User> users = new ArrayList<>();
                while (rs.next()) {
                    User u = new User();
                    u.setId(rs.getLong("user_id"));
                    u.setLogin(rs.getString("login"));
                    u.setFullName(rs.getString("full_name"));
                    u.setRole(Role.valueOf(rs.getString("role").toUpperCase()));
                    u.setPharmacyId((Long) rs.getObject("pharmacy_id"));
                    users.add(u);
                }
                return users;
            }
        }
    }


    public void update(Connection conn, User user) throws SQLException {
        String sql = """
                UPDATE "user"
                SET login = ?, password_hash = ?, full_name = ?, role = ?, pharmacy_id = ?
                WHERE user_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getLogin());
            stmt.setString(2, user.getPasswordHash());
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getRole().name().toLowerCase());

            if (user.getPharmacyId() != null)
                stmt.setLong(5, user.getPharmacyId());
            else
                stmt.setNull(5, Types.BIGINT);

            stmt.setLong(6, user.getId());

            stmt.executeUpdate();
        }
    }

    public void delete(Connection conn, Long id) throws SQLException {
        String sql = """ 
                DELETE FROM "user" WHERE user_id = ?
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setLong(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean existsByLogin(Connection conn, String login) throws SQLException {
        return readByLogin(conn, login).isPresent();
    }

    private User map(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getLong("user_id"));
        user.setLogin(rs.getString("login"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));

        String roleStr = rs.getString("role");
        user.setRole(roleStr != null ? Role.valueOf(roleStr.toUpperCase()) : null);

        user.setPharmacyId((Long) rs.getObject("pharmacy_id"));

        Timestamp ts = rs.getTimestamp("created_at");
        user.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);

        return user;
    }
}
