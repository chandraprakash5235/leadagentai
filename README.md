# Schema Discovery Module

This Spring Boot application provides a Schema Discovery module that allows users to connect to external data sources (currently MongoDB) and automatically introspect their structure to extract metadata about collections and fields.

## Features

- Connect to external MongoDB instances
- Automatically discover collections and their schema
- Extract field names and data types
- Identify dimensions and measures based on data types
- Store discovered metadata in the application's MongoDB database

## Requirements

- Java 17 or higher
- Maven 3.6 or higher
- MongoDB 4.4 or higher

## Setup

1. Clone the repository
2. Configure MongoDB connection in `src/main/resources/application.properties`
3. Build the application:
   ```
   mvn clean install
   ```
4. Run the application:
   ```
   mvn spring-boot:run
   ```

## API Endpoints

### Discover Schema from Data Source

**Endpoint:** `POST /api/data-sources/discover`

**Authentication:** Basic Auth (admin/admin)

**Request Body:**
```json
{
  "name": "My Analytics Database",
  "connectionString": "mongodb://user:pass@host:port/database?authSource=admin",
  "type": "MONGODB"
}
```

**Response:**
```json
{
  "id": "60f1a5b3e8c7a12345678901",
  "name": "My Analytics Database",
  "connectionString": "mongodb://user:pass@host:port/database?authSource=admin",
  "type": "MONGODB",
  "status": "CONNECTED",
  "createdAt": "2023-07-16T10:15:30.123Z"
}
```

## API Documentation with Swagger

The application includes Swagger UI for API testing and documentation:

1. Start the application
2. Access Swagger UI at: `http://localhost:8080/swagger-ui/index.html`
3. Explore available endpoints, request/response models, and test APIs directly

### Features:
- Interactive API documentation
- Request/response schema visualization
- Try-it-out functionality for testing endpoints
- Authentication support (use admin/admin credentials when prompted)

### Authentication in Swagger UI:
1. Click the "Authorize" button at the top of the Swagger UI
2. Enter the username and password (admin/admin)
3. Click "Authorize" to authenticate your Swagger session

## Data Model

### DataSource
- `id`: String - Unique identifier
- `name`: String - Name of the data source
- `connectionString`: String - Connection string for the data source
- `type`: String - Type of data source (e.g., "MONGODB")
- `status`: String - Connection status (e.g., "CONNECTED", "DISCONNECTED")
- `createdAt`: Instant - Creation timestamp

### DataTable
- `id`: String - Unique identifier
- `name`: String - Name of the table/collection
- `dataSourceId`: String - Reference to the parent data source
- `description`: String - Description of the table

### DataColumn
- `id`: String - Unique identifier
- `name`: String - Name of the column/field
- `dataType`: String - Data type (e.g., "STRING", "INT32", "DOUBLE")
- `tableId`: String - Reference to the parent table
- `isDimension`: Boolean - Whether the column is a dimension
- `isMeasure`: Boolean - Whether the column is a measure

## Security

The API is secured with Spring Security. Only users with the ADMIN role can access the endpoints.

Default credentials:
- Username: admin
- Password: admin

## Error Handling

The application provides comprehensive error handling for:
- Invalid connection strings
- Authentication failures
- Network timeouts
- Validation errors

Appropriate HTTP status codes and error messages are returned for each type of error.