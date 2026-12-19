package com.inventory.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        String url = setting("INVENTORY_DB_URL",
                "jdbc:mysql://localhost:3306/inventory_db?useSSL=false&serverTimezone=UTC");
        String user = setting("INVENTORY_DB_USER", "root");
        String password = setting("INVENTORY_DB_PASSWORD", "");
        return DriverManager.getConnection(url, user, password);
    }

    private static String setting(String name, String fallback) {
        String value = System.getenv(name);
        if (value == null || value.trim().isEmpty()) {
            value = System.getProperty(name);
        }
        return value == null || value.trim().isEmpty() ? fallback : value;
    }
}
