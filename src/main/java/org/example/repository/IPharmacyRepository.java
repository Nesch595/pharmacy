package org.example.repository;

import org.example.entity.Pharmacy;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IPharmacyRepository {
    Long create(Connection conn, Pharmacy pharmacy) throws SQLException;

    Optional<Pharmacy> read(Connection conn, Long id) throws SQLException;

    Optional<Pharmacy> readByName(Connection conn, String name) throws SQLException;

    List<Pharmacy> readAll(Connection conn) throws SQLException;

    void update(Connection conn, Pharmacy pharmacy) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    Long readPharmacyIdByPharmacistId(Connection conn, Long pharmacistId) throws SQLException;
}
