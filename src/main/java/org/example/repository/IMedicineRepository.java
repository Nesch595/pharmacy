package org.example.repository;

import org.example.entity.Medicine;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IMedicineRepository {
    Long create(Connection conn, Medicine medicine) throws SQLException;

    Optional<Medicine> read(Connection conn, Long id) throws SQLException;

    List<Medicine> readAll(Connection conn) throws SQLException;

    List<Medicine> search(Connection conn, String text) throws SQLException;

    void deleteByCreatorId(Connection conn, Long userId) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    void nullifyUpdatedBy(Connection conn, Long userId) throws SQLException;

    List<Long> getMedicineIdsByCreatorId(Connection conn, Long userId) throws SQLException;
}
