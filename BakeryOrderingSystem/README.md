# Bakery Ordering System (Java Swing + MySQL)

A desktop bakery-management application built with Java Swing and MySQL. The source code is in `src/`; the database setup script is `database/online_bakery_db.sql`.

## Requirements

- Windows 10/11
- JDK 11 or newer (JDK 17 or 21 recommended)
- Visual Studio Code
- VS Code extensions: **Extension Pack for Java** and **Maven for Java**
- XAMPP with MySQL (MariaDB) enabled
- Apache Maven 3.9+ (Maven downloads MySQL Connector/J and Java build plugins automatically)

## 1. Import the database in XAMPP

1. Open the **XAMPP Control Panel**.
2. Click **Start** beside **MySQL**. Apache is not required for the Java application, but you can start it to use phpMyAdmin.
3. Open `http://localhost/phpmyadmin` in your browser.
4. Select the **Import** tab.
5. Click **Choose File** and select `database/online_bakery_db.sql` from this project folder.
6. Keep the format as **SQL**, then click **Import** / **Go**.
7. Confirm that the database `online_bakery_db` appears and contains the tables `staff`, `category`, `product`, `customer`, `orders`, `order_item`, `payment`, `sales`, and `delivery`.

**Important:** the SQL script starts by dropping and recreating `online_bakery_db`. Do not import it over a database containing data you need to keep.

## 2. Check the database login

The default Java connection is:

- Host: `localhost`
- Port: `3306`
- Database: `online_bakery_db`
- Username: `root`
- Password: blank

This is the usual fresh XAMPP setup. If you set a MySQL root password, open `src/data/DatabaseConnection.java` and either update the default values or set the JVM properties below when running:

```text
-Dbakery.db.user=root -Dbakery.db.password=YOUR_PASSWORD
```

The JDBC URL defaults to `jdbc:mysql://localhost:3306/online_bakery_db`.

## 3. Open the project in VS Code

1. Extract the ZIP file to a normal folder, for example `C:\Users\YourName\Documents\BakeryOrderingSystem`.
2. Open VS Code.
3. Choose **File > Open Folder** and select the extracted `BakeryOrderingSystem` folder (the folder containing `pom.xml`).
4. Install **Extension Pack for Java** and **Maven for Java** if VS Code asks.
5. Wait for Maven to finish importing the project and downloading MySQL Connector/J.

## 4. Run the application

**Recommended:** make sure XAMPP MySQL is running, then double-click `run.bat` from File Explorer, or open the VS Code terminal in the project folder and run:

```bash
mvn compile exec:java
```

To build the project:

```bash
mvn clean package
```

The compiled classes are placed under `target/classes`. The Maven dependency supplies the MySQL JDBC driver; do not remove it from `pom.xml`.

## 5. Demo login accounts

| Role | Username | Password |
|---|---|---|
| Administrator | `admin` | `admin123` |
| Sales staff | `sales1` | `sales123` |
| Baker | `baker1` | `baker123` |
| Delivery staff | `delivery1` | `delivery123` |

These are demonstration credentials for a local coursework project. Change them before using the application with real data.

## Troubleshooting

- **Communications link failure:** check that XAMPP MySQL is running and listening on port `3306`.
- **Access denied for user root:** set the correct password in `DatabaseConnection.java` or use the JVM properties described above.
- **No suitable driver / MySQL JDBC Driver not found:** run the project through Maven (`mvn compile exec:java`) and make sure Maven can access the internet to download dependencies.
- **Unknown database `online_bakery_db`:** import `database/online_bakery_db.sql` again in phpMyAdmin.
- **Port 3306 is busy:** resolve the MySQL port conflict in XAMPP or update the JDBC URL and XAMPP MySQL port to match.

## Project structure

```text
BakeryOrderingSystem/
├── .vscode/                 VS Code settings
├── database/
│   └── online_bakery_db.sql Database and demo records
├── src/
│   ├── business/            Business rules and validation
│   ├── data/                JDBC database access
│   ├── model/               Data classes
│   ├── presentation/        Java Swing screens
│   └── Main.java            Application entry point
├── pom.xml                  Maven dependencies and build configuration
├── build.bat                Windows build helper
├── run.bat                  Windows run helper
└── README.md                Setup guide
```

## Notes

- This is a local desktop application; it does not need a web server or PHP backend.
- XAMPP supplies the MySQL/MariaDB database server. Java connects directly to it through MySQL Connector/J.
- The demo stores staff passwords as plain text for simplicity. Do not reuse this authentication design in a production system.
