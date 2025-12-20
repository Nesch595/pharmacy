package org.example.service;
import org.example.entity.User;
import org.example.repository.*;

import org.example.config.IConnectionProvider;
import org.example.repository.*;

import java.sql.Connection;
import java.util.List;
import java.util.Optional;

public class UserManagementService implements IUserManagementService{
    private final IUserRepository userRepository;
    private final IConnectionProvider connectionProvider;
    private final IMedicineRepository medicineRepository;
    private final ISaleRepository saleRepository;
    private final IPharmacyMedicineRepository pmRepository;
    private final ISaleItemRepository saleItemRepository;

    public UserManagementService(IUserRepository userRepository, IConnectionProvider connectionProvider,
                                 IMedicineRepository medicineRepository, ISaleRepository saleRepository,
                                 IPharmacyMedicineRepository pmRepository, ISaleItemRepository saleItemRepository) {

        this.userRepository = userRepository;
        this.connectionProvider = connectionProvider;
        this.medicineRepository = medicineRepository;
        this.saleRepository = saleRepository;
        this.pmRepository = pmRepository;
        this.saleItemRepository = saleItemRepository;
    }

    @Override
    public Long createUser(User user) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            if (userRepository.existsByLogin(conn, user.getLogin())) {
                throw new RuntimeException("User with this login already exists");
            }
            Long id = userRepository.create(conn, user);
            conn.commit();
            return id;
        } catch (Exception e) {
            throw new RuntimeException("Failed to create user", e);
        }
    }

    @Override
    public void updateUser(User user) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            userRepository.update(conn, user);
            conn.commit();
        } catch (Exception e) {
            throw new RuntimeException("Failed to update user", e);
        }
    }

    @Override
    public void deleteUser(Long id) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            saleRepository.deleteByUserId(conn, id);
            List<Long> medicineIdsToDelete = medicineRepository.getMedicineIdsByCreatorId(conn, id);

            for (Long medicineId : medicineIdsToDelete) {
                List<Long> pmIdsToDelete = pmRepository.getIdsByMedicineId(conn, medicineId);
                for (Long pmId : pmIdsToDelete) {
                    saleItemRepository.deleteByPharmacyMedicineId(conn, pmId);
                }
                pmRepository.deleteByMedicineId(conn, medicineId);
                saleItemRepository.deleteByMedicineId(conn, medicineId);
            }
            medicineRepository.deleteByCreatorId(conn, id);
            medicineRepository.nullifyUpdatedBy(conn, id);
            userRepository.delete(conn, id);

            conn.commit();
        } catch (Exception e) {
            throw new RuntimeException("Failed to delete user", e);
        }
    }

    public Optional<User> findByLogin(String login) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            Optional<User> result = userRepository.readByLogin(conn, login);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to search by login", e);
        }
    }

    public Optional<User> findById(Long id) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            Optional<User> result = userRepository.readById(conn, id);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to search user by id", e);
        }
    }

    public List<User> findByFullName(String name) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            List<User> result = userRepository.findByFullName(conn, name);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to search by name", e);
        }
    }

    public List<User> findByRole(String role) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            List<User> result = userRepository.findByRole(conn, role);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to search by role", e);
        }
    }

    public List<User> findByPharmacy(Long pharmacyId) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            List<User> result = userRepository.findByPharmacy(conn, pharmacyId);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to search by pharmacy", e);
        }
    }

    public List<User> findAll() {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);
            List<User> result = userRepository.findAll(conn);
            conn.commit();
            return result;
        } catch (Exception e) {
            throw new RuntimeException("Failed to load users", e);
        }
    }

    public List<User> searchUsers(String query, String role, Long pharmacyId) {
        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            if ((query == null || query.isBlank()) &&
                    (role == null || role.isBlank()) &&
                    pharmacyId == null)
            {
                List<User> list = userRepository.findAll(conn);
                conn.commit();
                return list;
            }

            List<User> result;

            if (query == null || query.isBlank()) {
                result = userRepository.search(conn, null, null, role, pharmacyId);
            } else {
                query = query.trim();

                if (query.contains(" ")) {
                    result = userRepository.search(conn, null, query, role, pharmacyId);
                } else {
                    result = userRepository.searchOR(conn, query, role, pharmacyId);
                }
            }

            conn.commit();
            return result;

        } catch (Exception e) {
            throw new RuntimeException("Failed to search users", e);
        }
    }
}