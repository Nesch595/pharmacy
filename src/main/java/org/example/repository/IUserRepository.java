package org.example.repository;

import org.example.entity.User;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IUserRepository {
    Long create(Connection conn, User user) throws SQLException;

    Optional<User> readByLogin(Connection conn, String login) throws SQLException;

    Optional<User> readById(Connection conn, Long id) throws SQLException;

    List<User> findByFullName(Connection conn, String name) throws SQLException;

    List<User> findByRole(Connection conn, String role) throws SQLException;

    List<User> findByPharmacy(Connection conn, Long pharmacyId) throws SQLException;

    List<User> findAll(Connection conn) throws SQLException;

    List<User> search(Connection conn, String login, String fullName, String role, Long pharmacyId) throws Exception;

    List<User> searchOR(Connection conn, String loginOrName, String role, Long pharmacyId) throws Exception;

    void update(Connection conn, User user) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    boolean existsByLogin(Connection conn, String login) throws SQLException;
}
