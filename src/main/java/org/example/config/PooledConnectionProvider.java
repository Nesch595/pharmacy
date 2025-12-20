package org.example.config;

import java.sql.Connection;
import java.sql.SQLException;

public class PooledConnectionProvider implements IConnectionProvider {
    @Override
    public Connection getConnection() throws SQLException {
        try {
            return ConnectionPool.getInstance().getConnection();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Поток был прерван при ожидании соединения", e);
        }
    }
}