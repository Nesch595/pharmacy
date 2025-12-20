package org.example.service;

import org.example.dto.SaleDetails;
import org.example.dto.SaleFullDetails;
import org.example.entity.Sale;
import org.example.entity.SaleItem;

import java.util.List;

public interface ISaleProcessingService {
    Long createSale(Sale sale, List<SaleItem> items) throws RuntimeException;

    Long updateSale(Sale sale, List<SaleItem> newItems) throws RuntimeException;

    List<SaleDetails> getSalesByPharmacist(long pharmacistId) throws RuntimeException;

    SaleFullDetails getFullSaleDetails(long saleId) throws RuntimeException;

    void deleteSale(Long saleId) throws RuntimeException;
}
