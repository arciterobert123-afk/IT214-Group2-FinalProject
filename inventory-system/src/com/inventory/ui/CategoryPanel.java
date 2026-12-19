package com.inventory.ui;

import com.inventory.model.Category;
import com.inventory.service.InventoryService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class CategoryPanel extends JPanel {
    private final InventoryService service;
    private final DefaultTableModel model = UiSupport.tableModel("ID", "Category", "Description");
    private final JTable table = UiSupport.table(model);

    public CategoryPanel(InventoryService service) {
        super(new BorderLayout(8, 8));
        this.service = service;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton add = new JButton("Add");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");
        add.addActionListener(event -> editCategory(null));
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
            for (Category category : service.getCategories()) {
                model.addRow(new Object[]{category.getId(), category.getName(), category.getDescription()});
            }
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private Category selected() {
        int row = table.getSelectedRow();
        if (row < 0) return null;
        row = table.convertRowIndexToModel(row);
        return new Category(((Number) model.getValueAt(row, 0)).longValue(),
                (String) model.getValueAt(row, 1), (String) model.getValueAt(row, 2));
    }

    private void editSelected() {
        Category category = selected();
        if (category == null) { JOptionPane.showMessageDialog(this, "Select a category first."); return; }
        editCategory(category);
    }

    private void editCategory(Category category) {
        JTextField name = new JTextField(category == null ? "" : category.getName(), 24);
        JTextField description = new JTextField(category == null ? "" : category.getDescription(), 24);
        JPanel form = UiSupport.formPanel(new String[]{"Name", "Description"},
                new JComponent[]{name, description});
        if (JOptionPane.showConfirmDialog(this, form, category == null ? "Add category" : "Edit category",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Category value = category == null ? new Category() : category;
            value.setName(name.getText());
            value.setDescription(description.getText());
            service.saveCategory(value);
            reload();
        } catch (Exception exception) { UiSupport.error(this, exception); }
    }

    private void deleteSelected() {
        Category category = selected();
        if (category == null) { JOptionPane.showMessageDialog(this, "Select a category first."); return; }
        if (!UiSupport.confirmDelete(this, "category")) return;
        try { service.deleteCategory(category.getId()); reload(); }
        catch (Exception exception) { UiSupport.error(this, exception); }
    }
}
