package org.example.service;

import org.example.config.IConnectionProvider;
import org.example.repository.IUserRepository;
import org.example.entity.Role;
import org.example.entity.User;
import org.example.security.Bcrypt;

import java.sql.Connection;

public class AuthService implements IAuthService {
    private final IUserRepository userRepository;
    private final IConnectionProvider connectionProvider;
    private final ILoginService loginService;

    public AuthService(IUserRepository userRepository,
                       IConnectionProvider connectionProvider,
                       ILoginService loginService) {
        this.userRepository = userRepository;
        this.connectionProvider = connectionProvider;
        this.loginService = loginService;
    }

    public void register(String login, String rawPassword, String fullName, String role, Long pharmacyId) {
        login = login.toLowerCase();

        try (Connection conn = connectionProvider.getConnection()) {
            conn.setAutoCommit(false);

            if (userRepository.existsByLogin(conn, login)) {
                throw new RuntimeException("User with this login already exists");
            }

            String hash = Bcrypt.hashPassword(rawPassword);

            User u = new User();
            u.setLogin(login);
            u.setPasswordHash(hash);
            u.setFullName(fullName);
            try {
                u.setRole(Role.valueOf(role.trim().toUpperCase()));
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid role: " + role);
            }
            u.setPharmacyId(pharmacyId);

            userRepository.create(conn, u);

            conn.commit();
        } catch (Exception e) {
            throw new RuntimeException("Failed to register user", e);
        }
    }

    public User login(String login, String password) {
        return loginService.login(login.toLowerCase(), password);
    }
}