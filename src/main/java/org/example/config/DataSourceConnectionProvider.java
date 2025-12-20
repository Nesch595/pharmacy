package org.example.config;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceConnectionProvider implements IConnectionProvider {
    @Override
    public Connection getConnection() throws SQLException {
        return DataSourceProvider.getDataSource().getConnection();
    }
}
