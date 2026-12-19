package com.inventory.dao;

import com.inventory.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public abstract class AbstractJdbcDao<T> implements CrudDao<T> {
    protected Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    protected long generatedId(PreparedStatement statement) throws SQLException {
        try (java.sql.ResultSet keys = statement.getGeneratedKeys()) {
            if (!keys.next()) {
                throw new SQLException("Database did not return a generated identifier.");
            }
            return keys.getLong(1);
        }
    }
}
