# Micronaut Notes Webapp

A simple CRUD web application built with Micronaut Framework, Java 21, and Gradle 9. This application provides REST endpoints for managing notes with in-memory storage.

## Prerequisites

- Java 21 or higher
- Gradle 9 (included via wrapper)

## Building the Application

To build the application, run:

```bash
./gradlew build
```

This will compile the code and create a JAR file in the `build/libs` directory.

## Running the Application

### Using Gradle

To run the application directly with Gradle:

```bash
./gradlew run
```

The application will start on `http://localhost:8080`.

### Using the JAR

After building, you can run the application using the generated JAR:

```bash
java -jar build/libs/micronaut-notes-0.1-all.jar
```

## Testing the API

You can test the API using curl or any HTTP client. Here's a complete example workflow:

```bash
# Create a note
curl -X POST http://localhost:8080/notes \
  -H "Content-Type: application/json" \
  -d '{"text": "Hello, World!"}'

# List all notes
curl http://localhost:8080/notes

# Get a specific note (replace 1 with the actual ID)
curl http://localhost:8080/notes/1

# Update a note
curl -X PUT http://localhost:8080/notes/1 \
  -H "Content-Type: application/json" \
  -d '{"text": "Updated text"}'

# Delete a note
curl -X DELETE http://localhost:8080/notes/1
```

## Technology Stack

- **Framework:** Micronaut 4.4.1
- **Java Version:** 21
- **Build Tool:** Gradle 9
- **Storage:** In-memory (ConcurrentHashMap)

## Notes

- Data is stored in-memory and will be lost when the application stops
- The application uses thread-safe in-memory storage suitable for development and testing
- All endpoints return JSON responses
- Request validation is enabled (text field is required and cannot be blank)
