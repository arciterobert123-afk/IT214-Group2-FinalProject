package com.inventory.ui;

import com.inventory.model.Category;
import com.inventory.model.Product;
import com.inventory.model.Supplier;
import com.inventory.service.InventoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

public class ProductPanel extends JPanel {
    private final InventoryService service;
    private final DefaultTableModel model = UiSupport.tableModel(
            "ID", "SKU", "Product", "Category", "Supplier", "Cost", "Price", "In stock", "Reorder at");
    private final JTable table = UiSupport.table(model);

    public ProductPanel(InventoryService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");
        add.addActionListener(event -> editProduct(null));
        edit.addActionListener(event -> editSelected());
        delete.addActionListener(event -> deleteSelected());
        refresh.addActionListener(event -> reload());
        add(UiSupport.actions(add, edit, delete, refresh), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        reload();
    }

    private void reload() {
        try {
            model.setRowCount(0);
            for (Product product : service.getProducts()) {
                model.addRow(new Object[]{product.getId(), product.getSku(), product.getName(),
                        product.getCategoryName(), product.getSupplierName() == null ? "" : product.getSupplierName(),
                        product.getCostPrice(), product.getUnitPrice(), product.getQuantity(), product.getReorderLevel()});
            }
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private Product selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        row = table.convertRowIndexToModel(row);
        try {
            long id = ((Number) model.getValueAt(row, 0)).longValue();
            for (Product product : service.getProducts()) if (product.getId() == id) return product;
            return null;
        } catch (Exception exception) { UiSupport.error(this, exception); return null; }
    }

    private void editSelected() {
        Product product = selected();
        if (product == null) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
        editProduct(product);
    }

    private void editProduct(Product existing) {
        try {
            List<Category> categories = service.getCategories();
            List<Supplier> suppliers = service.getSuppliers();
            if (categories.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Add a category before creating a product.");
                return;
            }
            JTextField sku = new JTextField(existing == null ? "" : existing.getSku(), 20);
            JTextField name = new JTextField(existing == null ? "" : existing.getName(), 20);
            JComboBox<Category> category = new JComboBox<>(categories.toArray(new Category[0]));
            JComboBox<Supplier> supplier = new JComboBox<>();
            supplier.addItem(null);
            for (Supplier item : suppliers) supplier.addItem(item);
            JTextField cost = new JTextField(existing == null ? "0.00" : existing.getCostPrice().toPlainString(), 20);
            JTextField price = new JTextField(existing == null ? "0.00" : existing.getUnitPrice().toPlainString(), 20);
            JTextField reorder = new JTextField(existing == null ? "0" : Integer.toString(existing.getReorderLevel()), 20);
            if (existing != null) {
                for (int i = 0; i < category.getItemCount(); i++)
                    if (category.getItemAt(i).getId() == existing.getCategoryId()) category.setSelectedIndex(i);
                if (existing.getSupplierId() != null) {
                    for (int i = 1; i < supplier.getItemCount(); i++)
                        if (supplier.getItemAt(i).getId() == existing.getSupplierId()) supplier.setSelectedIndex(i);
                }
            }
            JPanel form = UiSupport.formPanel(
                    new String[]{"SKU", "Name", "Category", "Supplier", "Cost price", "Unit price", "Reorder level"},
                    new JComponent[]{sku, name, category, supplier, cost, price, reorder});
            if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Add product" : "Edit product",
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            Product product = existing == null ? new Product() : existing;
            product.setSku(sku.getText());
            product.setName(name.getText());
            product.setCategoryId(((Category) category.getSelectedItem()).getId());
            Supplier selectedSupplier = (Supplier) supplier.getSelectedItem();
            product.setSupplierId(selectedSupplier == null ? null : selectedSupplier.getId());
            product.setCostPrice(new BigDecimal(cost.getText().trim()));
            product.setUnitPrice(new BigDecimal(price.getText().trim()));
            product.setReorderLevel(Integer.parseInt(reorder.getText().trim()));
            service.saveProduct(product);
            reload();
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this, "Enter valid decimal prices and a whole-number reorder level.",
                    "Invalid product details", JOptionPane.WARNING_MESSAGE);
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private void deleteSelected() {
        Product product = selected();
        if (product == null) { JOptionPane.showMessageDialog(this, "Select a product first."); return; }
        if (!UiSupport.confirmDelete(this, "product")) return;
        try { service.deleteProduct(product.getId()); reload(); }
        catch (Exception exception) { UiSupport.error(this, exception); }
    }
}
