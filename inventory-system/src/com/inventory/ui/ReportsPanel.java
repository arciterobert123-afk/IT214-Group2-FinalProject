package com.inventory.ui;

import com.inventory.model.Product;
import com.inventory.model.StockTransaction;
import com.inventory.service.InventoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class ReportsPanel extends JPanel {
    private final InventoryService service;
    private final JLabel valuation = new JLabel("Inventory cost value: ...");
    private final DefaultTableModel stockModel = UiSupport.tableModel(
            "SKU", "Product", "Category", "On hand", "Reorder at", "Cost value");
    private final DefaultTableModel lowModel = UiSupport.tableModel(
            "SKU", "Product", "Category", "On hand", "Reorder at", "Supplier");
    private final DefaultTableModel transactionModel = UiSupport.tableModel(
            "Date", "SKU", "Product", "Type", "Quantity", "Note");
    private final JTable stockTable = UiSupport.table(stockModel);
    private final JTable lowTable = UiSupport.table(lowModel);
    private final JTable transactionTable = UiSupport.table(transactionModel);
    private final JTextField from = new JTextField(10);
    private final JTextField to = new JTextField(10);

    public ReportsPanel(InventoryService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel header = new JPanel(new BorderLayout());
        valuation.setFont(valuation.getFont().deriveFont(Font.BOLD, 16f));
        header.add(valuation, BorderLayout.WEST);
        JButton refresh = new JButton("Refresh reports");
        refresh.addActionListener(event -> reload());
        header.add(refresh, BorderLayout.EAST);

        JTabbedPane reports = new JTabbedPane();
        reports.addTab("Inventory value", new JScrollPane(stockTable));
        reports.addTab("Low stock", new JScrollPane(lowTable));
        JPanel transactionReport = new JPanel(new BorderLayout(5, 5));
        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("From (YYYY-MM-DD)"));
        filters.add(from);
        filters.add(new JLabel("To (YYYY-MM-DD)"));
        filters.add(to);
        JButton filter = new JButton("Apply");
        filter.addActionListener(event -> reloadTransactions());
        filters.add(filter);
        transactionReport.add(filters, BorderLayout.NORTH);
        transactionReport.add(new JScrollPane(transactionTable), BorderLayout.CENTER);
        reports.addTab("Transactions", transactionReport);
        add(header, BorderLayout.NORTH);
        add(reports, BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        try {
            BigDecimal value = service.getInventoryValue();
            valuation.setText("Inventory cost value: " + value.setScale(2, java.math.RoundingMode.HALF_UP));
            stockModel.setRowCount(0);
            for (Product product : service.getProducts()) {
                BigDecimal lineValue = product.getCostPrice().multiply(BigDecimal.valueOf(product.getQuantity()));
                stockModel.addRow(new Object[]{product.getSku(), product.getName(), product.getCategoryName(),
                        product.getQuantity(), product.getReorderLevel(), lineValue});
            }
            lowModel.setRowCount(0);
            for (Product product : service.getLowStockProducts()) {
                lowModel.addRow(new Object[]{product.getSku(), product.getName(), product.getCategoryName(),
                        product.getQuantity(), product.getReorderLevel(),
                        product.getSupplierName() == null ? "" : product.getSupplierName()});
            }
            reloadTransactions();
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private void reloadTransactions() {
        try {
            LocalDate start = parseDate(from.getText());
            LocalDate end = parseDate(to.getText());
            if (start != null && end != null && end.isBefore(start)) {
                throw new IllegalArgumentException("The end date must be on or after the start date.");
            }
            transactionModel.setRowCount(0);
            for (StockTransaction item : service.getTransactions(start, end)) {
                transactionModel.addRow(new Object[]{item.getTransactionDate(), item.getSku(), item.getProductName(),
                        item.getType(), item.getQuantity(), item.getNote()});
            }
        } catch (DateTimeParseException exception) {
            JOptionPane.showMessageDialog(this, "Use dates in YYYY-MM-DD format, or leave a date blank.",
                    "Invalid date", JOptionPane.WARNING_MESSAGE);
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private LocalDate parseDate(String value) {
        return value == null || value.trim().isEmpty() ? null : LocalDate.parse(value.trim());
    }
}
