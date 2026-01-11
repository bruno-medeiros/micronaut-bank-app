# Testing the Authentication Flow

This guide explains how to test the JWT authentication flow in the application.

## Prerequisites

1. **Regenerate OpenAPI Code**: Since we added a new endpoint, you need to regenerate the API interfaces:
   ```bash
   cd micronaut-app
   ./gradlew processMicronaut
   ```

2. **Build the Application**:
   ```bash
   ./gradlew build
   ```

3. **Run the Application**:
   ```bash
   ./gradlew run
   ```
   
   The application will start on `http://localhost:8080` by default.

## Testing Steps

### Step 1: Create a User

First, create a new user with a password:

```bash
curl -X POST http://localhost:8080/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test User",
    "email": "test@example.com",
    "password": "SecurePass123",
    "phoneNumber": "+1234567890",
    "address": {
      "line1": "123 Main St",
      "town": "London",
      "county": "Greater London",
      "postcode": "SW1A 1AA"
    }
  }'
```

**Expected Response** (201 Created):
```json
{
  "id": "usr-...",
  "name": "Test User",
  "email": "test@example.com",
  "phoneNumber": "+1234567890",
  "address": {
    "line1": "123 Main St",
    "town": "London",
    "county": "Greater London",
    "postcode": "SW1A 1AA"
  },
  "createdTimestamp": "2026-01-10T...",
  "updatedTimestamp": "2026-01-10T..."
}
```

**Note**: The password is NOT returned in the response (it's hashed and stored securely).

### Step 2: Authenticate and Get Access Token

Now authenticate with the user's credentials to get a JWT token:

```bash
curl -X POST http://localhost:8080/v1/users/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "SecurePass123"
  }'
```

**Expected Response** (200 OK):
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

**Save the token** for use in the next step:
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### Step 3: Use the Token to Access Protected Endpoints

Now you can use the JWT token to access protected endpoints. For example, to list accounts:

```bash
curl -X GET http://localhost:8080/v1/accounts \
  -H "Authorization: Bearer $TOKEN"
```

Or to fetch a user by ID:

```bash
curl -X GET http://localhost:8080/v1/users/usr-... \
  -H "Authorization: Bearer $TOKEN"
```

