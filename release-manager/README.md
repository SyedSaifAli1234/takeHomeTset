# Release Manager

Tracks system versions across microservice deployments. When a service is deployed, the app checks if its version changed; if so, it creates a new system version and links it to all services deployed at that time.

**Run:**

```bash
mvn clean package
java -jar target/release-manager-1.0.0.jar
```

Server runs on http://localhost:8080

**Endpoints:**

- **POST /deploy** — Body: `{"serviceName": "Service A", "serviceVersionNumber": 1}`. Response: system version number (int).
- **GET /services?systemVersion=2** — Response: list of services and their versions for that system version, e.g. `[{"name":"Service A","version":1},{"name":"Service B","version":1}]`

**Stack:** Java 17, H2 (in-memory DB), Gson, JDK HttpServer.
