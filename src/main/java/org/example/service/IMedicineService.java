package org.example.service;

import org.example.dto.MedicineWithPricesDTO;
import org.example.dto.PharmacyMedicineDisplay;
import org.example.entity.Medicine;

import java.util.List;

public interface IMedicineService {

    Medicine getDetails(Long id) throws RuntimeException;

    String getPharmacyNameById(Long id) throws Exception;

    List<MedicineWithPricesDTO> searchWithPrices(String text) throws RuntimeException;

    Long getPharmacyIdByPharmacistId(Long pharmacistId);

    List<PharmacyMedicineDisplay> getPharmacyMedicinesByPharmacyId(Long pharmacyId) throws RuntimeException;
}
