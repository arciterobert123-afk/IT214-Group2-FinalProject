package com.inventory.model;

import java.time.LocalDateTime;

public class StockTransaction extends BaseEntity {
    private long productId;
    private String sku;
    private String productName;
    private String type;
    private int quantity;
    private LocalDateTime transactionDate;
    private String note;

    public StockTransaction() {
    }

    public StockTransaction(long id, long productId, String sku, String productName, String type,
                            int quantity, LocalDateTime transactionDate, String note) {
        super(id);
        this.productId = productId;
        this.sku = sku;
        this.productName = productName;
        this.type = type;
        this.quantity = quantity;
        this.transactionDate = transactionDate;
        this.note = note;
    }

    public long getProductId() { return productId; }
    public void setProductId(long productId) { this.productId = productId; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
}