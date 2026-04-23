# Smart Campus API - Daily Implementation Plan

This document outlines a structured, multi-day plan to complete the "Smart Campus" Client-Server Architectures coursework. By following this schedule, you can build the application incrementally, allowing you to test carefully in Postman and make logical, bite-sized Git commits each day.

## Rules & Constraints
* **Technology**: Java, JAX-RS (Jersey), and Apache Tomcat.
* **Storage**: In-memory data structures only (`HashMap`, `ArrayList`). **No database (No SQL Server, MySQL, etc.)**.
* **Frameworks**: Strictly JAX-RS. **No Spring Boot allowed**.
* **Testing**: Use Postman to verify all endpoints manually before committing.

---

## Day 1: Project Setup & Service Architecture (Part 1)
**Goal:** Initialize the Maven project, configure Jersey to run on Tomcat, and build the root Discovery endpoint.

**Tasks:**
1. Generate a Maven Web Application project (packaging type `war`).
2. Add Jersey dependencies to your `pom.xml`.
3. Create `SmartCampusApplication.java` extending `javax.ws.rs.core.Application` with `@ApplicationPath("/api/v1")`.
4. Create a centralized `DataStore` class (Singleton pattern or static fields) containing `HashMap`s for Rooms, Sensors, and Readings.
5. Create `DiscoveryResource.java` to handle `GET /api/v1` and return API metadata.
6. Build and deploy to Tomcat. Test `http://localhost:8080/YourProjectName/api/v1` in Postman.

**Git Commit:**
`git add .`
`git commit -m "Day 1: Setup Maven project, JAX-RS config, and Discovery endpoint"`

---

## Day 2: Room Management (Part 2)
**Goal:** Implement the POJO and Resource for managing physical Rooms.

**Tasks:**
1. Create the `Room` POJO with fields: `id`, `name`, `capacity`, and `sensorIds` (List). Add getters and setters.
2. Create `RoomResource.java` mapped to `@Path("/rooms")`.
3. Implement `GET /` to return all rooms.
4. Implement `POST /` to create a new room.
5. Implement `GET /{roomId}` to fetch a specific room.
6. Implement `DELETE /{roomId}`. Add basic logic to reject deletion if the `sensorIds` list is not empty (we'll add the custom Exception Mapping later).
7. Test all Room endpoints in Postman.

**Git Commit:**
`git add .`
`git commit -m "Day 2: Room POJO and RoomResource CRUD operations"`

---

## Day 3: Sensor Operations & Linking (Part 3)
**Goal:** Implement Sensors and link them to existing Rooms.

**Tasks:**
1. Create the `Sensor` POJO with fields: `id`, `type`, `status`, `currentValue`, `roomId`.
2. Create `SensorResource.java` mapped to `@Path("/sensors")`.
3. Implement `POST /` to register a new sensor. Check the `DataStore` to ensure the given `roomId` exists. If valid, add the `sensorId` to the Room's `sensorIds` list.
4. Implement `GET /` to fetch all sensors. Enhance it with an optional `@QueryParam("type")` to filter results (e.g., `?type=CO2`).
5. Verify Room Deletion safety: Ensure that your logic from Day 2 properly prevents room deletion if a Sensor is linked to it.
6. Test Sensor creation, linking, and filtering in Postman.

**Git Commit:**
`git add .`
`git commit -m "Day 3: Sensor operations, Room linking, and Query filtering"`

---

## Day 4: Deep Nesting with Sub-Resources (Part 4)
**Goal:** Use JAX-RS Sub-Resource Locators to manage Sensor Readings.

**Tasks:**
1. Create the `SensorReading` POJO with fields: `id`, `timestamp`, `value`.
2. Create `SensorReadingResource.java` (Notice: Do **not** use an `@Path` annotation at the class level here).
3. In `SensorResource.java`, add a sub-resource locator:
   ```java
   @Path("/{sensorId}/readings")
   public SensorReadingResource getSensorReadingResource(@PathParam("sensorId") String sensorId) {
       return new SensorReadingResource(sensorId);
   }
   ```
4. In `SensorReadingResource.java`, implement `GET /` to return the reading history for that specific sensor.
5. Implement `POST /` to append a new reading. **Crucial:** When a reading is posted, find the parent `Sensor` in the `DataStore` and update its `currentValue`.
6. Test nested routes in Postman (e.g., `POST /api/v1/sensors/TEMP-001/readings`).

**Git Commit:**
`git add .`
`git commit -m "Day 4: SensorReading sub-resources and history updates"`

---

## Day 5: Advanced Error Handling & Logging (Part 5)
**Goal:** Polish the API to make it robust, observable, and strictly follow the required HTTP error codes.

**Tasks:**
1. Create Custom Exceptions: `RoomNotEmptyException`, `LinkedResourceNotFoundException`, and `SensorUnavailableException`.
2. Implement JAX-RS `ExceptionMapper` classes for each of those exceptions to return 409, 422, and 403 HTTP status codes with JSON error messages.
3. Implement a global `ExceptionMapper<Throwable>` to catch any unhandled exceptions and return a clean HTTP 500.
4. Update your Resource classes (from Days 2, 3, and 4) to throw these exceptions when business rules are violated.
5. Create a `LoggingFilter` class implementing `ContainerRequestFilter` and `ContainerResponseFilter` to log all incoming requests and outgoing responses using `java.util.logging.Logger`.
6. Test error scenarios in Postman to ensure you receive JSON error bodies instead of raw Tomcat HTML/Java stack traces.

**Git Commit:**
`git add .`
`git commit -m "Day 5: Exception Mappers, Error Handling, and Logging filters"`

---

## Day 6: Final Documentation & Video Demonstration
**Goal:** Prepare the final deliverables according to the marking criteria.

**Tasks:**
1. Open the existing `README.md` file in the GitHub repository.
2. Add API overview, build instructions, and the required 5 sample `curl` commands.
3. Add the **Conceptual Report** section to `README.md` and carefully answer the 7 specific questions asked throughout the coursework brief.
4. Open Postman, configure your screen recorder (with microphone active), and record the 10-minute maximum demonstration testing the endpoints.
5. Double-check that no zip files are generated/submitted; rely fully on the GitHub repository link.

**Git Commit:**
`git add README.md`
`git commit -m "Day 6: Finalize README report and documentation"`
