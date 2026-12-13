# Viva Notes — Smart Inventory Demand Predictor

**Core Java:** Product, Sale, InventoryService, FileStorage and InventoryData are ordinary Java classes.

**OOP:** Product and Sale encapsulate fields with getters/setters. InventoryService groups business operations.

**Collections:** LinkedHashMap stores products by ID; ArrayList stores sales history.

**Exception handling:** InventoryException reports invalid products, duplicate SKUs, invalid quantities and insufficient stock. The HTTP boundary returns readable error messages.

**File handling:** FileStorage reads/writes `data/inventory-data.json`, so records persist after restart.

**Streams:** Stream operations calculate stock totals, low-stock products, category lists and search results.

**Concurrency:** HttpServer uses a thread pool; service methods are synchronized to protect shared inventory data.

**No Servlets:** The project does not import `jakarta.servlet` or run on Tomcat. The JDK's built-in HttpServer only connects browser requests to the Java service layer.

**Database:** JDBC/MySQL is intentionally deferred for the later evaluation, following the current instructor message.
