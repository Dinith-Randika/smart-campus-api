# Smart Campus Sensor & Room Management API

This project is my JAX-RS coursework implementation for the **Client-Server Architectures** module.  
It is a REST API for managing campus rooms, sensors inside those rooms, and sensor readings.

The project follows the coursework rules:
- **JAX-RS only**
- **No Spring Boot**
- **No database**
- **In-memory storage only** using Java collections
- API base path is **`/api/v1`**

## What the API does

The API has three main resource types:

- **Room**
- **Sensor**
- **SensorReading**

Main features:
- list, create, view, and delete rooms
- create and list sensors
- validate that a sensor can only be created for an existing room
- filter sensors by type using a query parameter
- add and view readings for a specific sensor
- update the parent sensor's `currentValue` when a new reading is added
- block room deletion if sensors are still assigned to that room
- block new readings for sensors in `MAINTENANCE`
- return structured JSON errors instead of stack traces
- log incoming requests and outgoing responses

## Technologies used

- Java
- JAX-RS (Jersey)
- Maven
- Apache Tomcat 9
- `HashMap`, `ArrayList`, and concurrent Java collections for storage

## API base URL

If deployed with the default context path:

```text
http://localhost:8080/smart-campus-api/api/v1
```

## Main endpoints

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/v1` | discovery endpoint |
| GET | `/api/v1/rooms` | list all rooms |
| POST | `/api/v1/rooms` | create a room |
| GET | `/api/v1/rooms/{roomId}` | get one room |
| DELETE | `/api/v1/rooms/{roomId}` | delete a room if it has no sensors |
| GET | `/api/v1/sensors` | list all sensors |
| GET | `/api/v1/sensors?type=CO2` | filter sensors by type |
| POST | `/api/v1/sensors` | create a sensor |
| GET | `/api/v1/sensors/{sensorId}` | get one sensor |
| GET | `/api/v1/sensors/{sensorId}/readings` | get all readings for a sensor |
| GET | `/api/v1/sensors/{sensorId}/readings/{readingId}` | get one reading |
| POST | `/api/v1/sensors/{sensorId}/readings` | create a new reading |

## How to run the project

### Option 1: NetBeans + Tomcat 9
This is the easiest way and also the most suitable one for the coursework.

1. Open **Apache NetBeans**.
2. Make sure **Apache Tomcat 9** is already added in NetBeans.
3. Open this project as a **Maven Web Application**.
4. Wait until Maven finishes loading dependencies.
5. Right-click the project and select **Clean and Build**.
6. Right-click the project and select **Run**.
7. NetBeans will deploy the project to Tomcat.
8. Open this URL in the browser or Postman:

```text
http://localhost:8080/smart-campus-api/api/v1
```

### Option 2: Build WAR manually
If needed, the project can also be packaged using Maven:

```bash
mvn clean package
```

That creates:

```text
target/smart-campus-api.war
```

Then copy the WAR into Tomcat's `webapps` folder and start Tomcat.

## Seed data

The project starts with some sample data so the API can be tested immediately.

### Rooms
- `LIB-301` - Library Quiet Study
- `ENG-102` - Engineering Sensor Lab
- `HUM-201` - Humanities Seminar Room

### Sensors
- `CO2-001` - type `CO2`, status `ACTIVE`, room `LIB-301`
- `TEMP-001` - type `Temperature`, status `MAINTENANCE`, room `ENG-102`

This helps when demonstrating:
- normal GET requests
- sensor filtering
- 409 conflict for deleting a room that still has sensors
- 403 forbidden for posting a reading to a maintenance sensor

## Sample curl commands

### 1. Discovery endpoint
```bash
curl -i http://localhost:8080/smart-campus-api/api/v1
```

### 2. Get all rooms
```bash
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms
```

### 3. Create a room
```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "SCI-405",
    "name": "Science Seminar Room",
    "capacity": 55
  }'
```

### 4. Get one room
```bash
curl -i http://localhost:8080/smart-campus-api/api/v1/rooms/SCI-405
```

### 5. Create a valid sensor
```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "OCC-101",
    "type": "Occupancy",
    "status": "ACTIVE",
    "currentValue": 0,
    "roomId": "SCI-405"
  }'
```

### 6. Create an invalid sensor to show linked room validation
```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "BAD-001",
    "type": "CO2",
    "status": "ACTIVE",
    "currentValue": 400,
    "roomId": "NO-SUCH-ROOM"
  }'
```

### 7. Filter sensors by type
```bash
curl -i "http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2"
```

### 8. Add a reading to an active sensor
```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 436.8
  }'
```

### 9. Try to add a reading to a maintenance sensor
```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{
    "value": 23.1
  }'
```

### 10. Try to delete a room that still has sensors
```bash
curl -i -X DELETE http://localhost:8080/smart-campus-api/api/v1/rooms/LIB-301
```

## Notes about the implementation

- The API uses resource-based URLs instead of action-style URLs.
- Sensor filtering is done with `@QueryParam`, which fits collection filtering better than putting the filter in the path.
- Sensor readings are handled through a sub-resource locator under:
  - `/sensors/{sensorId}/readings`
- Error handling is done with custom `ExceptionMapper` classes.
- Request/response logging is handled through JAX-RS filters.
- The project is intentionally kept database-free because the coursework requires in-memory data structures only.

## Files included for submission

For the final coursework version, the important items are:

- source code
- `README.md`
- public GitHub repository
- separate PDF report with written answers
- video demonstration uploaded separately

## Coursework reminder

This project was built to match the coursework brief:
- only JAX-RS is used
- no Spring Boot
- no database
- data is stored in memory only
- the README includes build steps and curl examples
