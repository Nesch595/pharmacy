package org.example.service;

import org.example.repository.ISaleRepository;
import org.example.repository.ISaleItemRepository;
import org.example.repository.IPharmacyMedicineRepository;
import org.example.config.IConnectionProvider;

import org.example.dto.SaleDetails;
import org.example.dto.SaleFullDetails;
import org.example.dto.SaleItemDetails;
import org.example.entity.Sale;
import org.example.entity.SaleItem;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SaleProcessingService implements ISaleProcessingService {
    private final ISaleRepository saleRepository;
    private final ISaleItemRepository saleItemRepository;
    private final IPharmacyMedicineRepository pmRepository;
    private final IConnectionProvider connectionProvider;

    public SaleProcessingService(
            IConnectionProvider connectionProvider,
            ISaleRepository saleRepository,
            ISaleItemRepository saleItemRepository,
            IPharmacyMedicineRepository pmRepository) {

        this.saleRepository = saleRepository;
        this.saleItemRepository = saleItemRepository;
        this.pmRepository = pmRepository;
        this.connectionProvider = connectionProvider;
    }

    @Override
    public Long createSale(Sale sale, List<SaleItem> items) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            Long saleId = saleRepository.create(conn, sale);

            for (SaleItem item : items) {
                item.setSaleId(saleId);

                var pmOpt = pmRepository.read(conn, item.getPmId());
                if (pmOpt.isEmpty()) {
                    throw new RuntimeException("Pharmacy medicine entry not found");
                }

                var pm = pmOpt.get();

                if (pm.getQuantity() < item.getQuantity()) {
                    throw new RuntimeException(
                            "Not enough stock for medicine id = " + item.getMedicineId()
                    );
                }

                saleItemRepository.create(conn, item);

                pm.setQuantity(pm.getQuantity() - item.getQuantity());
                pmRepository.update(conn, pm);
            }

            conn.commit();
            return saleId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to create sale", e);
        }
    }

    @Override
    public Long updateSale(Sale sale, List<SaleItem> newItems) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            Long saleId = sale.getId();
            List<SaleItem> oldItems = saleItemRepository.readBySaleId(conn, saleId);

            Map<Long, SaleItem> oldMap = oldItems.stream()
                    .collect(Collectors.toMap(SaleItem::getId, i -> i));

            Map<Long, SaleItem> newMap = newItems.stream()
                    .filter(i -> i.getId() != null)
                    .collect(Collectors.toMap(SaleItem::getId, i -> i));

            for (SaleItem oldItem : oldItems) {
                if (!newMap.containsKey(oldItem.getId())) {
                    returnToStock(conn, oldItem.getPmId(), oldItem.getQuantity());
                    saleItemRepository.delete(conn, oldItem.getId());
                }
            }

            for (SaleItem newItem : newItems) {
                if (newItem.getId() == null) {
                    continue;
                }

                SaleItem oldItem = oldMap.get(newItem.getId());
                if (oldItem == null) continue;

                int diff = newItem.getQuantity() - oldItem.getQuantity();

                if (diff > 0) {
                    takeFromStock(conn, newItem.getPmId(), diff);
                } else if (diff < 0) {
                    returnToStock(conn, oldItem.getPmId(), -diff);
                }

                oldItem.setQuantity(newItem.getQuantity());
                oldItem.setPrescriptionInfo(newItem.getPrescriptionInfo());

                saleItemRepository.update(conn, oldItem);
            }

            for (SaleItem newItem : newItems) {

                if (newItem.getId() != null) {
                    continue;
                }
                takeFromStock(conn, newItem.getPmId(), newItem.getQuantity());
                newItem.setSaleId(saleId);
                saleItemRepository.create(conn, newItem);
            }
            saleRepository.update(conn, sale);

            conn.commit();
            return saleId;

        } catch (Exception e) {
            throw new RuntimeException("Failed to update sale", e);
        }
    }

    private void takeFromStock(Connection conn, Long pmId, int qty) throws SQLException {
        var pmOpt = pmRepository.read(conn, pmId);
        if (pmOpt.isEmpty()) {
            throw new RuntimeException("Pharmacy medicine not found");
        }
        var pm = pmOpt.get();

        if (pm.getQuantity() < qty) {
            throw new RuntimeException("Not enough stock");
        }

        pm.setQuantity(pm.getQuantity() - qty);
        pmRepository.update(conn, pm);
    }

    private void returnToStock(Connection conn, Long pmId, int qty) throws SQLException {
        var pmOpt = pmRepository.read(conn, pmId);
        if (pmOpt.isPresent()) {
            var pm = pmOpt.get();
            pm.setQuantity(pm.getQuantity() + qty);
            pmRepository.update(conn, pm);
        }
    }

    @Override
    public List<SaleDetails> getSalesByPharmacist(long pharmacistId) {
        try (Connection conn = connectionProvider.getConnection()) {
            return saleRepository.readSaleDetailsByPharmacistId(conn, pharmacistId);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to get sales by pharmacist", e);
        }
    }

    @Override
    public SaleFullDetails getFullSaleDetails(long saleId) {
        try (Connection conn = connectionProvider.getConnection()) {
            var detailsOpt = saleRepository.readSaleDetailsById(conn, saleId);

            SaleDetails details = detailsOpt
                    .orElseThrow(() -> new RuntimeException("Sale not found with ID: " + saleId));

            List<SaleItemDetails> items = saleItemRepository.readDetailsBySaleId(conn, saleId);

            return new SaleFullDetails(
                    details.id(),
                    details.pharmacistId(),
                    details.clientId(),
                    details.saleDate(),
                    details.totalAmount(),
                    items
            );

        } catch (SQLException e) {
            throw new RuntimeException("Failed to get full sale details for ID: " + saleId, e);
        }
    }

    @Override
    public void deleteSale(Long saleId) {
        try (Connection conn = connectionProvider.getConnection()) {
            try {
                conn.setAutoCommit(false);

                saleItemRepository.deleteBySaleId(conn, saleId);
                saleRepository.delete(conn, saleId);

                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw new RuntimeException("Could not delete sale with ID " + saleId, e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Database connection error during sale deletion", e);
        }
    }
}