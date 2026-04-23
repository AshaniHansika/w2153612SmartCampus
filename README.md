# Smart Campus Sensor & Room Management API

**Module:** 5COSC022W - Client-Server Architectures (2025/26)

## API Overview
The Smart Campus API is a robust, highly-available RESTful web service built with Java and JAX-RS (Jersey) running on Apache Tomcat. It manages the physical layout of the campus (Rooms) and the array of IoT hardware (Sensors) deployed within them, alongside historical metric tracking (Sensor Readings).

### Key Features:
- **JAX-RS Jersey Implementation**: Built strictly using JAX-RS specifications without Spring Boot.
- **In-Memory Data Store**: Thread-safe HashMaps used to simulate a relational structure.
- **Sub-Resource Locators**: Deep nesting support for `Sensor -> SensorReadings`.
- **Advanced Error Handling**: Exception Mappers intercepting business logic violations to return accurate HTTP Status Codes (409 Conflict, 422 Unprocessable Entity, 403 Forbidden, 500 Global Catch-all).
- **Observable API**: Dedicated `ApiLoggingFilter` tracking all incoming and outgoing requests.

---

## Build & Run Instructions

**Prerequisites:**
- Java 11+
- Apache Maven
- Apache Tomcat (9.x or 10.x depending on standard javax deployment)

**Steps:**
1. Clone this repository to your local machine.
2. Open a terminal in the root directory (where `pom.xml` is located).
3. Build the WAR file using Maven:
   ```bash
   mvn clean package
   ```
4. Deploy the generated `.war` file (located in the `target/` directory) to your Apache Tomcat `webapps` folder, OR open the project in an IDE (IntelliJ/Eclipse) and run it via an integrated Tomcat Server.
5. The API root discovery endpoint will be accessible at: `http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1`

---

## Sample `curl` Commands

Here are 5 commands demonstrating successful interactions with the API:

**1. Discovery Endpoint:**
```bash
curl -X GET http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1
```

**2. Create a Room:**
```bash
curl -X POST http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1/rooms \
-H "Content-Type: application/json" \
-d '{"id": "LIB-301", "name": "Library Quiet Study", "capacity": 50}'
```

**3. Register a Sensor (Linked to Room):**
```bash
curl -X POST http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1/sensors \
-H "Content-Type: application/json" \
-d '{"id": "TEMP-001", "type": "Temperature", "status": "ACTIVE", "currentValue": 22.5, "roomId": "LIB-301"}'
```

**4. Filter Sensors by Type:**
```bash
curl -X GET "http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1/sensors?type=Temperature"
```

**5. Post a nested Sensor Reading:**
```bash
curl -X POST http://localhost:8080/smart-campus-api-1.0-SNAPSHOT/api/v1/sensors/TEMP-001/readings \
-H "Content-Type: application/json" \
-d '{"value": 23.1}'
```

---

## Conceptual Report

**(Answers to the Coursework Brief Questions)**

**Part 1.1: JAX-RS Resource Lifecycle & Data Synchronization**
By default, JAX-RS Resource classes are request-scoped; a new instance is instantiated for every incoming HTTP request. Because of this, instance variables inside the resource class do not persist across requests. To manage and synchronize in-memory data structures without data loss, we must use a central Singleton (e.g., our `DataStore` class). Access to these shared HashMaps must be thread-safe (or managed in a single synchronized point) to prevent race conditions when concurrent requests attempt to modify the campus structure simultaneously.

**Part 1.2: The Benefit of Hypermedia (HATEOAS)**
HATEOAS (Hypermedia As The Engine Of Application State) allows the API to guide the client by providing dynamic navigation links within the response payloads (e.g., related endpoints). It benefits client developers by decoupling the client application from hardcoded URI structures. Instead of relying heavily on static out-of-band documentation, clients simply follow the provided semantic links, making the API more discoverable and highly resilient to backend routing changes over time.

**Part 2.1: Returning IDs vs. Full Objects in Lists**
Returning only IDs significantly reduces the network bandwidth payload size, leading to faster initial load times. However, it places a heavy burden on the client, as they may have to make subsequent "N+1" HTTP requests to fetch details for each specific room ID (increasing latency). Returning full objects consumes more bandwidth but allows the client to immediately render the UI without extra round trips, which is superior for performance when comprehensive initial data is required.

**Part 2.2: Idempotency of the DELETE Operation**
Yes, the `DELETE` operation is idempotent in our implementation. If a client mistakenly sends the exact same `DELETE` request for a room multiple times, the first request will successfully delete the room and return a `200 OK`. Any subsequent `DELETE` requests for that exact same room ID will return a `404 Not Found` because the resource no longer exists. Sending the request multiple times does not result in any additional unintended side effects or state changes on the server, perfectly satisfying the REST definition of idempotence.

**Part 3.1: Mismatched Media Types (@Consumes)**
We explicitly use `@Consumes(MediaType.APPLICATION_JSON)` on the POST method. If a client sends data in an unsupported format (like `text/plain`), the JAX-RS runtime will immediately intercept the request before it even reaches the resource method. It will automatically reject the payload and return an HTTP `415 Unsupported Media Type` error to the client, protecting our method from parsing crashes and ensuring strict contract enforcement.

**Part 3.2: Query Parameters vs. Path Parameters for Filtering**
URL Path Parameters are meant to identify distinct, hierarchical resources (e.g., fetching a specific sensor by ID via `/sensors/TEMP-001`). Filtering modifies *how* a collection is viewed rather than identifying a completely separate distinct resource. Query parameters (`?type=CO2`) are inherently optional, composable, and better suited for searching because you can seamlessly combine multiple filters (e.g., `?type=CO2&status=ACTIVE`) without creating deeply nested, rigid, and non-intuitive URL path hierarchies.

**Part 4.1: Benefits of the Sub-Resource Locator Pattern**
The Sub-Resource Locator pattern prevents the creation of monolithic "God classes" where a single Resource handles hundreds of heavily nested endpoints. By returning `SensorReadingResource.class` from a method inside `SensorResource`, we successfully delegate the entire responsibility of history logs to a dedicated controller. This heavily promotes the Single Responsibility Principle, makes the codebase far easier to navigate and unit test, and logically isolates the sub-context (so the `SensorReadingResource` inherently knows it is scoped to a specific parent `sensorId`).

**Part 5.2: 422 Unprocessable Entity vs 404 Not Found**
A `404 Not Found` typically implies that the primary URI requested by the client does not exist at all. An HTTP `422 Unprocessable Entity` is semantically much more accurate for missing foreign-key references (like providing a fake `roomId` when creating a sensor) because the server *does* understand the content type, and the syntax of the JSON payload is correct, but the server was unable to process the contained business instructions due to semantic logic errors.

**Part 5.4: Cybersecurity Risks of Exposing Stack Traces (500 Errors)**
Exposing raw Java stack traces to external API consumers leaks highly sensitive internal implementation details. A malicious attacker can use the stack trace to gather exact versions of frameworks used (e.g., Tomcat, Jersey versions), database driver packages, and internal file logic flows. This footprinting information greatly aids them in identifying known CVEs associated with those specific library versions and crafting highly targeted exploitation payloads.

**Part 5.5: Advantages of JAX-RS Filters for Logging**
Using JAX-RS filters (like `ContainerRequestFilter`) implements Aspect-Oriented Programming (AOP). It centralizes the cross-cutting concern of observability into a single, highly reusable class. This keeps the core business logic inside the resource methods clean, prevents massive code duplication, and ensures that every single API endpoint—even those created in the future by other developers—is automatically and uniformly logged without relying on humans to remember to add manual `Logger.info()` statements.
