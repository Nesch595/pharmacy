package org.example.service;

import org.example.config.IConnectionProvider;
import org.example.entity.User;
import org.example.repository.IUserRepository;
import org.example.security.Bcrypt;

import java.sql.Connection;
import java.util.Optional;

public class LoginService implements ILoginService{
    private final IUserRepository userRepository;
    private final IConnectionProvider connectionProvider;

    public LoginService(IUserRepository userRepository, IConnectionProvider connectionProvider) {
        this.userRepository = userRepository;
        this.connectionProvider = connectionProvider;
    }

    public User login(String login, String password) {
        Connection conn = null;
        try {
            conn = connectionProvider.getConnection();
            conn.setAutoCommit(false);
            Optional<User> found = userRepository.readByLogin(conn, login);

            if (found.isEmpty()) {
                throw new RuntimeException("Пользователь с таким логином не найден");
            }
            User dbUser = found.get();

            if (!Bcrypt.verifyPassword(password, dbUser.getPasswordHash())) {
                throw new RuntimeException("Неверный пароль");
            }
            conn.commit();
            return dbUser;
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception ignored) {}
            }
            throw new RuntimeException("Ошибка входа", e);
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception ignored) {}
            }
        }
    }
}