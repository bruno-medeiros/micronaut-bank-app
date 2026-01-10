# Notes Webapp - Micronaut vs Quarkus Comparison

This is a multi-module Gradle project containing two identical Notes CRUD web applications:
- **Micronaut Notes** - Port 8080
- **Quarkus Notes** - Port 8081

Both implementations provide the same REST API endpoints for managing notes with in-memory storage.

## Project Structure

```
notes-webapp/
├── micronaut-notes/     # Micronaut implementation
├── quarkus-notes/       # Quarkus implementation
├── build.gradle         # Root build configuration
├── settings.gradle      # Gradle settings
└── README.md           # This file
```

## API Endpoints

Both applications expose the same REST API:

- `GET /api/notes` - Get all notes
- `GET /api/notes/{id}` - Get a note by ID
- `POST /api/notes` - Create a new note
  ```json
  {
    "text": "Your note text here"
  }
  ```
- `PUT /api/notes/{id}` - Update a note by ID
  ```json
  {
    "text": "Updated note text"
  }
  ```
- `DELETE /api/notes/{id}` - Delete a note by ID

## Running the Applications

### Prerequisites

- Java 21 or higher
- The project includes a Gradle Wrapper (`./gradlew`), so no need to install Gradle separately

### Run Micronaut Application

From the root directory:

```bash
./gradlew :micronaut-notes:run
```

Or from the micronaut-notes directory:

```bash
cd micronaut-notes
../gradlew run
```

The application will start on **http://localhost:8080**

### Run Quarkus Application

From the root directory:

```bash
./gradlew :quarkus-notes:quarkusDev
```

Or from the quarkus-notes directory:

```bash
cd quarkus-notes
../gradlew quarkusDev
```

The application will start on **http://localhost:8081**

### Run Both Applications

From the root directory, use two terminals:

```bash
# Terminal 1 - Micronaut
./gradlew :micronaut-notes:run

# Terminal 2 - Quarkus
./gradlew :quarkus-notes:quarkusDev
```

## Building

### Build All Modules

```bash
./gradlew build
```

### Build Individual Modules

```bash
# Build Micronaut module
./gradlew :micronaut-notes:build

# Build Quarkus module
./gradlew :quarkus-notes:build
```

## Testing the API

### Using curl

**Micronaut (port 8080):**

```bash
# Create a note
curl -X POST http://localhost:8080/api/notes \
  -H "Content-Type: application/json" \
  -d '{"text": "My first note"}'

# Get all notes
curl http://localhost:8080/api/notes

# Get note by ID
curl http://localhost:8080/api/notes/1

# Update a note
curl -X PUT http://localhost:8080/api/notes/1 \
  -H "Content-Type: application/json" \
  -d '{"text": "Updated note"}'

# Delete a note
curl -X DELETE http://localhost:8080/api/notes/1
```

**Quarkus (port 8081):**

```bash
# Create a note
curl -X POST http://localhost:8081/api/notes \
  -H "Content-Type: application/json" \
  -d '{"text": "My first note"}'

# Get all notes
curl http://localhost:8081/api/notes

# Get note by ID
curl http://localhost:8081/api/notes/1

# Update a note
curl -X PUT http://localhost:8081/api/notes/1 \
  -H "Content-Type: application/json" \
  -d '{"text": "Updated note"}'

# Delete a note
curl -X DELETE http://localhost:8081/api/notes/1
```

## Key Differences

### Micronaut
- Uses `@Controller` and `@Get`, `@Post`, etc. annotations
- Dependency injection with `@Inject` and `@Singleton`
- Configuration in `application.yml`
- Port: 8080

### Quarkus
- Uses JAX-RS annotations (`@Path`, `@GET`, `@POST`, etc.)
- Dependency injection with `@Inject` and `@ApplicationScoped`
- Configuration in `application.properties`
- Port: 8081

Both implementations use the same in-memory storage pattern with `ConcurrentHashMap` and provide identical functionality.
