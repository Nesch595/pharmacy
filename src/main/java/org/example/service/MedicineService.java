package org.example.service;

import org.example.repository.IMedicineRepository;
import org.example.repository.IPharmacyMedicineRepository;
import org.example.repository.IPharmacyRepository;
import org.example.config.IConnectionProvider;

import org.example.dto.MedicineWithPricesDTO;
import org.example.dto.PharmacyMedicineDisplay;
import org.example.entity.Medicine;
import org.example.entity.Pharmacy;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MedicineService implements IMedicineService {
    private final IMedicineRepository medicineRepository;
    private final IPharmacyMedicineRepository pmRepository;
    private final IPharmacyRepository pharmacyRepository;
    private final IConnectionProvider connectionProvider;

    public MedicineService(
            IMedicineRepository medicineRepository,
            IPharmacyMedicineRepository pmRepository,
            IPharmacyRepository pharmacyRepository,
            IConnectionProvider connectionProvider) {

        this.medicineRepository = medicineRepository;
        this.pmRepository = pmRepository;
        this.pharmacyRepository = pharmacyRepository;
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Medicine getDetails(Long id) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            Medicine medicine = medicineRepository.read(conn, id)
                    .orElseThrow(() -> new RuntimeException("Medicine not found"));

            conn.commit();
            return medicine;

        } catch (Exception e) {
            throw new RuntimeException("Failed to load medicine details", e);
        }
    }

    @Override
    public String getPharmacyNameById(Long id) {
        try (Connection conn = connectionProvider.getConnection()) {
            Optional<Pharmacy> ph = pharmacyRepository.read(conn, id);
            return ph.map(Pharmacy::getName)
                    .orElse("Не назначена");
        } catch (Exception e) {
            e.printStackTrace();
            return "Не назначена";
        }
    }

    @Override
    public List<MedicineWithPricesDTO> searchWithPrices(String text) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            List<Medicine> meds;
            if (text == null || text.trim().isEmpty()) {
                meds = medicineRepository.readAll(conn);
            } else {
                meds = medicineRepository.search(conn, text);
            }

            var result = new ArrayList<MedicineWithPricesDTO>();

            for (Medicine m : meds) {
                var dto = new MedicineWithPricesDTO();
                dto.name = m.getName();
                dto.description = m.getDescription();
                dto.activeSubstance = m.getActiveSubstance();
                dto.form = m.getForm();
                dto.requiresPrescription = m.isRequiresPrescription();

                var pmList = pmRepository.readByMedicineId(conn, m.getId());

                dto.pharmacies = pmList.stream().map(pm -> {
                    var p = new MedicineWithPricesDTO.PharmacyEntry();
                    p.pharmacyId = pm.getPharmacyId();

                    Pharmacy ph;
                    try {
                        ph = pharmacyRepository.read(conn, pm.getPharmacyId()).orElse(null);
                    } catch (SQLException e) {
                        throw new RuntimeException(e);
                    }
                    if (ph != null) {
                        p.pharmacyName = ph.getName();
                        p.pharmacyAddress = ph.getAddress();
                    }

                    if (pm.getPrice() != null) {
                        p.price = pm.getPrice().doubleValue();
                    }
                    p.quantity = pm.getQuantity();

                    return p;
                }).toList();

                result.add(dto);
            }
            conn.commit();
            return result;
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to search medicine with prices", e);
        }
    }

    @Override
    public Long getPharmacyIdByPharmacistId(Long pharmacistId) {
        if (pharmacistId == null) return null;
        try (Connection conn = connectionProvider.getConnection()) {
            return pharmacyRepository.readPharmacyIdByPharmacistId(conn, pharmacistId);
        } catch (Exception e) {
            System.err.println("Ошибка при поиске Pharmacy ID для фармацевта " + pharmacistId + ": " + e.getMessage());
            return null;
        }
    }

    @Override
    public List<PharmacyMedicineDisplay> getPharmacyMedicinesByPharmacyId(Long pharmacyId) {
        try (Connection conn = connectionProvider.getConnection()) {
            return pmRepository.readAllDisplayByPharmacyId(conn, pharmacyId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get pharmacy medicines for display", e);
        }
    }
}