package com.inventory.dao;

import com.inventory.model.Category;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CategoryDao extends AbstractJdbcDao<Category> {
    @Override
    public List<Category> findAll() throws Exception {
        String sql = "SELECT id, name, description FROM categories ORDER BY name";
        List<Category> result = new ArrayList<>();
        try (java.sql.Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rows = statement.executeQuery()) {
            while (rows.next()) {
                result.add(new Category(rows.getLong("id"), rows.getString("name"),
                        rows.getString("description")));
            }
        }
        return result;
    }

    @Override
    public Optional<Category> findById(long id) throws Exception {
        try (java.sql.Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT id, name, description FROM categories WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet rows = statement.executeQuery()) {
                return rows.next() ? Optional.of(new Category(rows.getLong("id"), rows.getString("name"),
                        rows.getString("description"))) : Optional.empty();
            }
        }
    }

    @Override
    public void save(Category category) throws Exception {
        if (category.getId() == 0) {
            try (java.sql.Connection connection = getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "INSERT INTO categories(name, description) VALUES (?, ?)", Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, category.getName().trim());
                statement.setString(2, category.getDescription());
                category.setId(generatedIdAfterExecute(statement));
            }
        } else {
            try (java.sql.Connection connection = getConnection();
                 PreparedStatement statement = connection.prepareStatement(
                         "UPDATE categories SET name = ?, description = ? WHERE id = ?")) {
                statement.setString(1, category.getName().trim());
                statement.setString(2, category.getDescription());
                statement.setLong(3, category.getId());
                requireUpdated(statement.executeUpdate());
            }
        }
    }

    private long generatedIdAfterExecute(PreparedStatement statement) throws Exception {
        statement.executeUpdate();
        return generatedId(statement);
    }

    @Override
    public void delete(long id) throws Exception {
        try (java.sql.Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM categories WHERE id = ?")) {
            statement.setLong(1, id);
            requireUpdated(statement.executeUpdate());
        }
    }

    private void requireUpdated(int count) throws java.sql.SQLException {
        if (count != 1) throw new java.sql.SQLException("Category no longer exists.");
    }
}
