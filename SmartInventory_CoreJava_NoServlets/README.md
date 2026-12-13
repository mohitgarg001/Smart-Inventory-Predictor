# Smart Inventory Demand Predictor — Core Java Edition (No Servlets)

## Current CA-3 architecture
- Frontend: HTML, CSS and JavaScript (existing dashboard design retained)
- Backend: Core Java classes (OOP, Collections, Streams, validation and exception handling)
- Browser bridge: Java's built-in `com.sun.net.httpserver.HttpServer`
- Persistence: JSON file using Java file I/O (`data/inventory-data.json`)
- Build: Maven; Java 17+ recommended
- No Servlets, no Tomcat, no JDBC and no MySQL in this CA-3 version.

## Features
- Dashboard metrics and low-stock list
- 12 seeded demo products on first run
- Add, edit, delete and search products
- Stock-in and stock-out / sales recording
- Sales history
- Low-stock notifications and reorder suggestions
- Persistent local file storage; data survives server restarts
- SKU validation, positive quantity checks and insufficient-stock protection

## Run on macOS / VS Code
1. Extract the ZIP and open the `SmartInventory_CoreJava_NoServlets` folder in VS Code.
2. Open Terminal in the folder containing `pom.xml`.
3. Check Java and Maven:
   `java -version`
   `mvn -version`
4. Build:
   `mvn clean package`
5. Run:
   `java -jar target/smart-inventory-jar-with-dependencies.jar`
6. Open `http://localhost:8080/` in Safari/Chrome.

Stop with Ctrl+C. If port 8080 is busy:
`java -jar target/smart-inventory-jar-with-dependencies.jar 8081`
Then open `http://localhost:8081/`.

## Data
All records are saved to `data/inventory-data.json` in the project folder. Back up this file before moving the project. To reset to the original demo data, stop the server and delete that file; the next launch recreates the sample data.

## Important academic note
The Java business logic is implemented in ordinary Core Java classes. The built-in JDK HTTP server is used only to serve the HTML dashboard and exchange JSON requests; it is not a Servlet container and does not use Jakarta Servlet APIs. Please confirm this browser-bridge approach with your instructor if their "Java only" instruction is interpreted as disallowing even the JDK HTTP server.
