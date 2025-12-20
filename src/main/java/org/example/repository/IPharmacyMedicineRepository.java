package org.example.repository;

import org.example.dto.PharmacyMedicineDetails;
import org.example.dto.PharmacyMedicineDisplay;
import org.example.entity.PharmacyMedicine;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IPharmacyMedicineRepository {
    Long create(Connection conn, PharmacyMedicine pm) throws SQLException;

    Optional<PharmacyMedicine> read(Connection conn, Long id) throws SQLException;

    Optional<PharmacyMedicine> readByPharmacyAndMedicine(Connection conn, Long pharmacyId, Long medicineId) throws SQLException;

    List<PharmacyMedicine> readByPharmacyId(Connection conn, Long pharmacyId) throws SQLException;

    List<PharmacyMedicine> readAll(Connection conn) throws SQLException;

    void update(Connection conn, PharmacyMedicine pm) throws SQLException;

    void delete(Connection conn, Long id) throws SQLException;

    void deleteByMedicineId(Connection conn, Long medicineId) throws SQLException;

    List<Long> getIdsByMedicineId(Connection conn, Long medicineId) throws SQLException;

    List<PharmacyMedicine> readByMedicineId(Connection conn, Long medicineId) throws SQLException;

    List<PharmacyMedicineDetails> readDetailsByPharmacyId(Connection conn, Long pharmacyId) throws SQLException;

    List<PharmacyMedicineDisplay> readAllDisplayByPharmacyId(Connection conn, Long pharmacyId) throws SQLException;
}
