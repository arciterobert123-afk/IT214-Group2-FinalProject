package com.inventory.ui;

import com.inventory.service.InventoryService;

import javax.swing.*;
import java.awt.*;

public class MainDashboardFrame extends JFrame {
    public MainDashboardFrame() {
        super("Small Business Inventory System");
        InventoryService service = new InventoryService();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setSize(1100, 700);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Products", new ProductPanel(service));
        tabs.addTab("Categories", new CategoryPanel(service));
        tabs.addTab("Suppliers", new SupplierPanel(service));
        tabs.addTab("Stock transactions", new StockTransactionPanel(service));
        tabs.addTab("Reports", new ReportsPanel(service));
        add(tabs, BorderLayout.CENTER);
    }
}
