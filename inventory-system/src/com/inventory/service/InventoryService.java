package com.inventory.service;

import com.inventory.dao.CategoryDao;
import com.inventory.dao.ProductDao;
import com.inventory.dao.StockTransactionDao;
import com.inventory.dao.SupplierDao;
import com.inventory.model.Category;
import com.inventory.model.Product;
import com.inventory.model.StockTransaction;
import com.inventory.model.Supplier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class InventoryService {
    private final CategoryDao categories = new CategoryDao();
    private final SupplierDao suppliers = new SupplierDao();
    private final ProductDao products = new ProductDao();
    private final StockTransactionDao transactions = new StockTransactionDao();

    public List<Category> getCategories() throws Exception { return categories.findAll(); }
    public List<Supplier> getSuppliers() throws Exception { return suppliers.findAll(); }
    public List<Product> getProducts() throws Exception { return products.findAll(); }
    public List<Product> getLowStockProducts() throws Exception { return products.findLowStock(); }
    public List<StockTransaction> getTransactions() throws Exception { return transactions.findAll(); }
    public List<StockTransaction> getTransactions(LocalDate from, LocalDate to) throws Exception {
        return transactions.findBetween(from, to);
    }

    public BigDecimal getInventoryValue() throws Exception {
        try (java.sql.Connection connection = com.inventory.config.DBConnection.getConnection();
             java.sql.PreparedStatement statement = connection.prepareStatement(
                     "SELECT COALESCE(SUM(cost_price * quantity), 0) FROM products");
             java.sql.ResultSet result = statement.executeQuery()) {
            result.next();
            return result.getBigDecimal(1);
        }
    }

    public void saveCategory(Category category) throws Exception {
        if (category.getName() == null || category.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Category name is required.");
        }
        categories.save(category);
    }

    public void deleteCategory(long id) throws Exception { categories.delete(id); }

    public void saveSupplier(Supplier supplier) throws Exception {
        if (supplier.getName() == null || supplier.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Supplier name is required.");
        }
        suppliers.save(supplier);
    }

    public void deleteSupplier(long id) throws Exception { suppliers.delete(id); }

    public void saveProduct(Product product) throws Exception {
        if (product.getSku() == null || product.getSku().trim().isEmpty()) {
            throw new IllegalArgumentException("SKU is required.");
        }
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Product name is required.");
        }
        if (product.getCategoryId() <= 0) throw new IllegalArgumentException("Select a category.");
        if (product.getCostPrice() == null || product.getCostPrice().signum() < 0
                || product.getUnitPrice() == null || product.getUnitPrice().signum() < 0) {
            throw new IllegalArgumentException("Prices must be zero or greater.");
        }
        if (product.getReorderLevel() < 0) throw new IllegalArgumentException("Reorder level cannot be negative.");
        products.save(product);
    }

    public void deleteProduct(long id) throws Exception { products.delete(id); }

    public void recordStock(long productId, String type, int quantity, String note) throws Exception {
        transactions.record(productId, type, quantity, note);
    }
}
