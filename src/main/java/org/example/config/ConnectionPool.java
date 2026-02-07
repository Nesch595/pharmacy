package org.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConnectionPool {
    private static ConnectionPool instance;
    private final BlockingQueue<Connection> freeConnections;

    private final String url = "jdbc:postgresql://localhost:5432/Pharmacies";
    private final String user = "postgres";
    private final String pass = "247968";

    private ConnectionPool(int size) {
        freeConnections = new LinkedBlockingQueue<>(size);
        try {
            Class.forName("org.postgresql.Driver");
            for (int i = 0; i < size; i++) {
                freeConnections.add(DriverManager.getConnection(url, user, pass));
            }
        } catch (Exception e) {
            throw new RuntimeException("Ошибка инициализации пула", e);
        }
    }

    public static synchronized ConnectionPool getInstance() {
        if (instance == null) {
            instance = new ConnectionPool(10);
        }
        return instance;
    }

    public Connection getConnection() throws InterruptedException {
        Connection realConn = freeConnections.take();
        return ConnectionProxy.create(realConn, this);
    }

    public void releaseConnection(Connection realConn) {
        freeConnections.offer(realConn);
    }
}