package org.example.service;

import org.example.entity.User;

public interface ILoginService {
    User login(String login, String password) throws RuntimeException;
}
