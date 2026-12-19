# Data model

- **Categories** group products.
- **Suppliers** hold optional vendor/contact details for products.
- **Products** store a unique SKU, category, optional supplier, cost/sale prices,
  current quantity, and reorder threshold.
- **Stock transactions** are append-only `IN` or `OUT` records. A database
  transaction locks the product, checks available stock, updates its quantity,
  and inserts the history row atomically.
- **Users** is reserved for a future authenticated workflow; the desktop app
  does not currently require a login and records stock transactions without a
  user ID.

The low-stock report includes products where on-hand quantity is less than or
equal to the reorder threshold. Inventory value is calculated from cost price
times current quantity (not sale price).
