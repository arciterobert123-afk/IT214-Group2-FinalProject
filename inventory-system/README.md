# Small Business Inventory System

A Java Swing desktop application backed by MySQL. It provides product, category,
supplier, stock-in/stock-out, inventory valuation, low-stock, and transaction
history screens.

## Requirements

- Java 11 or later
- Maven 3.8+
- MySQL 8.0+

## Setup

1. Create the database and tables by running `database/inventory_db.sql` in MySQL.
2. Configure the database connection. The application reads these environment
   variables (JVM system properties with the same names are also accepted):
   - `INVENTORY_DB_URL` (default: `jdbc:mysql://localhost:3306/inventory_db?useSSL=false&serverTimezone=UTC`)
   - `INVENTORY_DB_USER` (default: `root`)
   - `INVENTORY_DB_PASSWORD` (default: empty)
3. From this directory, launch the application:

   ```text
   mvn clean package
   mvn exec:java -Dexec.mainClass=com.inventory.Main
   ```

   Alternatively, run `com.inventory.Main` from an IDE with Maven dependencies
   resolved.

## Basic workflow

1. Add categories and suppliers.
2. Add products with SKU, prices, category, optional supplier, and reorder level.
   New products start at zero on-hand quantity.
3. Use **Stock transactions** to record stock-in and stock-out. Stock changes
   and their transaction history are saved together; an issue greater than
   available stock is rejected.
4. Review the **Reports** tab for on-hand quantities and cost value, low-stock
   items, or transaction history. Transaction reports accept optional inclusive
   start/end dates in `YYYY-MM-DD` format.

Stock transactions are immutable history records. Correct an entry by recording
a compensating stock transaction rather than editing or deleting history.
