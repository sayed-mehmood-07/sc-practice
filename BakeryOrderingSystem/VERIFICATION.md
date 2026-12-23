# Repair and verification notes

The uploaded project contained a malformed `setupLayout` method in `StaffManagementFrame.java` and multiple incompatible API versions across the model, DAO, business, and presentation layers. It also had SQL table/column names that did not match the JDBC queries.

Repairs included:

- Fixed the malformed Java method declaration and restored the staff form layout.
- Added the missing model accessors used by the screens and business/DAO layers.
- Added missing DAO/service operations and corrected payment/order return types expected by the UI.
- Aligned the database schema with the JDBC table and column names (`order_item`, `password_hash`, `image_url`, `is_available`, customer active/loyalty fields, timestamps, etc.).
- Added the missing payment Order ID input.
- Calculated order totals from order items before saving and added a stock-availability check for failed stock updates.
- Added Maven configuration for MySQL Connector/J and Windows helper scripts.
- Added setup instructions specifically for VS Code and XAMPP.

## Build check performed

All Java source files compiled successfully using Java 11 compatibility (`javac --release 11`). The only compiler messages were deprecation notes; there were no compilation errors.

## Not verified in this environment

A live MySQL/XAMPP server was not available here, so database import, login, and GUI-to-database integration could not be executed end-to-end. Follow `README.md` to import the SQL script and run the app on your computer. If XAMPP uses a non-default MySQL password or port, update `src/data/DatabaseConnection.java` or use the documented JVM properties.
