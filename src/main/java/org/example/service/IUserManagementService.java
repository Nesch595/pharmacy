package org.example.service;

import org.example.entity.User;
import java.util.List;
import java.util.Optional;

public interface IUserManagementService {
    Long createUser(User user) throws RuntimeException;

    void updateUser(User user) throws RuntimeException;

    void deleteUser(Long id) throws RuntimeException;

    Optional<User> findByLogin(String login) throws RuntimeException;

    Optional<User> findById(Long id) throws RuntimeException;

    List<User> findByFullName(String name) throws RuntimeException;

    List<User> findByRole(String role) throws RuntimeException;

    List<User> findByPharmacy(Long pharmacyId) throws RuntimeException;

    List<User> findAll() throws RuntimeException;

    List<User> searchUsers(String query, String role, Long pharmacyId) throws RuntimeException;
}
