package org.example.service;

import org.example.entity.User;

public interface IAuthService {
    void register(String login, String rawPassword, String fullName, String role, Long pharmacyId) throws RuntimeException;

    User login(String login, String password) throws RuntimeException;
}
