# SmartPark - Parking Management System

"SmartPark" is a technology company developing an intelligent parking management system for
urban areas. The company is aiming to optimize the use of parking spaces and facilitate easy
navigation for drivers.
## 🚀 Technologies

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Data JPA**
- **H2 Database** (in-memory)
- **Hibernate**
- **JUnit 5** & **MockMvc** for testing
- **Maven**

## 📋 Features

- ✅ Parking lot management with capacity tracking
- ✅ Vehicle registration and tracking
- ✅ Parking session management (check-in/check-out)
- ✅ **Optimistic locking** with `@Version` to handle concurrent parking operations
- ✅ Prevents double booking of parking spaces
- ✅ Real-time parking availability tracking
- ✅ H2 Console for database inspection
- ✅ Comprehensive unit and integration tests

## 🏗️ Architecture

### Entities

#### ParkingLot
```java
- id: Long
- location: String
- capacity: int
- sessions: Set<ParkingSession>
```

#### Vehicle
```java
- id: Long
- plateNumber: String
- vehicleType: VehicleType (CAR, MOTORCYCLE, TRUCK)
- ownerName: String
```

#### ParkingSession
```java
- id: Long
- vehicle: Vehicle
- parkingLot: ParkingLot
- checkInTime: LocalDateTime
- checkOutTime: LocalDateTime
- version: Long (for optimistic locking)
```

### Optimistic Locking Strategy

The system uses `@Version` annotation on `ParkingSession` to handle concurrent operations:
- Prevents race conditions when multiple vehicles try to park simultaneously
- Throws `OptimisticLockException` when version conflicts occur
- Ensures data consistency without database locks

## 🛠️ Setup & Installation

### Prerequisites
- Java 21
- Maven 3.8+

### Installation Steps

1. **Clone the repository**
```bash
git clone <repository-url>
cd smartpark
```

2. **Build the project**
```bash
mvn clean install
```

3. **Run the application**
```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## 📡 API Endpoints

### Parking Lot Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/parking-lot/register` | Register new parking lot |
| GET | `/api/v1/parking-lot/status/{lotID}` | Get parking lot occupancy and availability |

### Vehicle Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/vehicle/register` | Register new vehicle |
| GET | `/api/v1/vehicles/parked/{lotID}` | Get all parked vehicles in a lot |

### Parking Actions Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/parking/check-in` | Check-in a vehicle |
| PUT | `/api/v1/parking/check-out` | Check-out a vehicle |

## 📮 Postman Collection

### Environment Variables
Create a Postman environment with:
```json
{
  "baseUrl": "http://localhost:8080",
  "parkingLotId": "1",
  "vehicleId": "1",
  "sessionId": "1"
}
```

### Sample Requests

#### 1. Register Parking Lot
```
POST {{baseUrl}}/api/v1/parking-lot/register
Content-Type: application/json

{
  "location": "Downtown Plaza",
  "capacity": 50
}
```

#### 2. Register Vehicle
```
POST {{baseUrl}}/api/v1/vehicle/register
Content-Type: application/json

{
  "plateNumber": "ABC-1234",
  "vehicleType": "CAR",
  "ownerName": "John Doe"
}
```

#### 3. Check-In Vehicle
```
POST {{baseUrl}}/api/v1/parking/check-in
Content-Type: application/json

{
  "licensePlate": "1234-ABCD",
  "lotId": 1
}
```

#### 4. Check-Out Vehicle
```
PUT {{baseUrl}}/api/v1/parking/check-out
Content-Type: application/json

{
  "licensePlate": "1234-ABCD",
  "lotId": 1
}
```

#### 5. Get Parking Lot Status
```
GET {{baseUrl}}/api/v1/parking-lot/status/{{lotID}}
```

#### 6. Get Parked Vehicles
```
GET {{baseUrl}}/api/v1/vehicles/parked/{{lotID}}
```

### Import Postman Collection

Save this as `SmartPark.postman_collection.json`:

```json
{
  "info": {
    "_postman_id": "9c7bf8fd-23ce-4d4d-a37d-db0e6477067d",
    "name": "SmartPark",
    "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json",
    "_exporter_id": "51507894",
    "_collection_link": "https://go.postman.co/collection/51507894-9c7bf8fd-23ce-4d4d-a37d-db0e6477067d?source=collection_link"
  },
  "item": [
    {
      "name": "Register",
      "item": [
        {
          "name": "Register Parking Lot",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is 201 Created\", function () {\r",
                  "    pm.response.to.have.status(201);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Response has required fields\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "\r",
                  "    pm.expect(jsonData).to.have.property(\"id\");\r",
                  "    pm.expect(jsonData).to.have.property(\"capacity\");\r",
                  "    pm.expect(jsonData).to.have.property(\"location\");\r",
                  "\r",
                  "    // Set the lotId as a global var, since we're gonna use this on some tests\r",
                  "    pm.environment.set(\"lotId\", jsonData.id);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Location is correct\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.location).to.eql(\"Makati City\");\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Capacity is correct\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.capacity).to.eql(50);\r",
                  "});\r",
                  ""
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [],
            "body": {
              "mode": "raw",
              "raw": "{\r\n  \"location\": \"Makati City\",\r\n  \"capacity\": 50\r\n}",
              "options": {
                "raw": {
                  "language": "json"
                }
              }
            },
            "url": {
              "raw": "{{baseUrl}}/parking-lot/register",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "parking-lot",
                "register"
              ]
            }
          },
          "response": []
        },
        {
          "name": "Register Vehicle",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is 201 Created\", function () {\r",
                  "    pm.response.to.have.status(201);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Response contains generated fields\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "\r",
                  "    pm.expect(jsonData).to.have.property(\"id\");\r",
                  "    pm.expect(jsonData).to.have.property(\"plateNumber\");\r",
                  "    \r",
                  "    // Set the licensePlate as a global var, since we're gonna use this on some tests\r",
                  "    pm.environment.set(\"licensePlate\", jsonData.plateNumber);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Vehicle type and owner are correct\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "\r",
                  "    pm.expect(jsonData.vehicleType).to.eql(\"CAR\");\r",
                  "    pm.expect(jsonData.ownerName).to.eql(\"John Doe\");\r",
                  "});\r",
                  ""
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [],
            "body": {
              "mode": "raw",
              "raw": "{\r\n  \"vehicleType\": \"CAR\",\r\n  \"ownerName\": \"John Doe\"\r\n}",
              "options": {
                "raw": {
                  "language": "json"
                }
              }
            },
            "url": {
              "raw": "{{baseUrl}}/vehicle/register",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "vehicle",
                "register"
              ]
            }
          },
          "response": []
        }
      ]
    },
    {
      "name": "ParkingLotActions",
      "item": [
        {
          "name": "Checkin Vehicle",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is 201 Created\", function () {\r",
                  "    pm.response.to.have.status(201);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Parking record contains check-in data\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "\r",
                  "    pm.expect(jsonData).to.have.property(\"vehicleDTO\");\r",
                  "    pm.expect(jsonData).to.have.property(\"parkingLotDTO\");\r",
                  "    pm.expect(jsonData).to.have.property(\"checkInTime\");\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Vehicle plate is correct\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.vehicleDTO.plateNumber).to.eql(pm.environment.get(\"licensePlate\"));\r",
                  "});"
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "POST",
            "header": [],
            "body": {
              "mode": "raw",
              "raw": "{\r\n  \"lotId\": {{lotId}},\r\n  \"licensePlate\": \"{{licensePlate}}\"\r\n}",
              "options": {
                "raw": {
                  "language": "json"
                }
              }
            },
            "url": {
              "raw": "{{baseUrl}}/parking/check-in",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "parking",
                "check-in"
              ]
            }
          },
          "response": []
        },
        {
          "name": "Get Parked Vehicles",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is 200 OK\", function () {\r",
                  "    pm.response.to.have.status(200);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Response is an array\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData).to.be.an('array');\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Array is not empty\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.length).to.be.above(0);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Vehicles have required fields\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    jsonData.forEach(vehicle => {\r",
                  "        pm.expect(vehicle).to.have.property(\"plateNumber\");\r",
                  "        pm.expect(vehicle).to.have.property(\"vehicleType\");\r",
                  "        pm.expect(vehicle).to.have.property(\"ownerName\");\r",
                  "    });\r",
                  "});\r",
                  ""
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/vehicles/parked/{{lotId}}",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "vehicles",
                "parked",
                "{{lotId}}"
              ]
            }
          },
          "response": []
        },
        {
          "name": "Checkout Vehicle",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is success\", function () {\r",
                  "    pm.expect(pm.response.code).to.be.oneOf([200, 201]);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"License plate matches environment variable\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.vehicleDTO.plateNumber).to.eql(pm.environment.get(\"licensePlate\"));\r",
                  "});"
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "PUT",
            "header": [],
            "body": {
              "mode": "raw",
              "raw": "{\r\n  \"lotId\": {{lotId}},\r\n  \"licensePlate\": \"{{licensePlate}}\"\r\n}",
              "options": {
                "raw": {
                  "language": "json"
                }
              }
            },
            "url": {
              "raw": "{{baseUrl}}/parking/check-out",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "parking",
                "check-out"
              ]
            }
          },
          "response": []
        },
        {
          "name": "Get Parking Lot Status",
          "event": [
            {
              "listen": "test",
              "script": {
                "exec": [
                  "pm.test(\"Status code is 200 OK\", function () {\r",
                  "    pm.response.to.have.status(200);\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Response has required fields\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "\r",
                  "    pm.expect(jsonData).to.have.property(\"lotId\");\r",
                  "    pm.expect(jsonData).to.have.property(\"available\");\r",
                  "    pm.expect(jsonData).to.have.property(\"occupied\");\r",
                  "    pm.expect(jsonData).to.have.property(\"capacity\");\r",
                  "});\r",
                  "\r",
                  "pm.test(\"Lot ID matches environment variable\", function () {\r",
                  "    const jsonData = pm.response.json();\r",
                  "    pm.expect(jsonData.lotId).to.eql(parseInt(pm.environment.get(\"lotId\")));\r",
                  "});\r",
                  ""
                ],
                "type": "text/javascript",
                "packages": {},
                "requests": {}
              }
            }
          ],
          "request": {
            "method": "GET",
            "header": [],
            "url": {
              "raw": "{{baseUrl}}/parking-lot/status/{{lotId}}",
              "host": [
                "{{baseUrl}}"
              ],
              "path": [
                "parking-lot",
                "status",
                "{{lotId}}"
              ]
            }
          },
          "response": []
        }
      ]
    }
  ]
}
```

### Import Postman Environment

Save this as `SmartPark.postman_environment.json`:

```json
{
	"id": "369e0fb1-aa2d-4c53-941b-32c7d778d477",
	"name": "SmartPark-Environment",
	"values": [
		{
			"key": "baseUrl",
			"value": "http://localhost:8080/api/v1/",
			"type": "default",
			"enabled": true
		},
		{
			"key": "lotId",
			"value": "",
			"type": "any",
			"enabled": true
		},
		{
			"key": "licensePlate",
			"value": "",
			"type": "any",
			"enabled": true
		}
	],
	"color": null,
	"_postman_variable_scope": "environment",
	"_postman_exported_at": "2026-01-22T03:10:57.430Z",
	"_postman_exported_using": "Postman/11.81.2"
}
```

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=ParkingSessionServiceTest
```

### Test Coverage

The project includes:

#### Unit Tests
- **Service Layer Tests**: Business logic validation
- **Repository Tests**: Data access layer testing
- **Optimistic Locking Tests**: Concurrent operation handling

#### Integration Tests (MockMvc)
- **Controller Tests**: API endpoint testing
- **End-to-End Scenarios**: Complete workflow testing
- **Error Handling Tests**: Exception and validation testing

## 🔒 Optimistic Locking Example

### Scenario: Two Vehicles Parking Simultaneously

```java
// Thread 1: Vehicle A tries to park
ParkingSession sessionA = parkingService.checkIn(vehicleA, parkingLot);

// Thread 2: Vehicle B tries to park (at same time)
ParkingSession sessionB = parkingService.checkIn(vehicleB, parkingLot);

// Result: First transaction succeeds, second throws OptimisticLockException
// Application can retry or inform user that space was taken
```

### How It Works

1. When reading a `ParkingSession`, Hibernate records the current `version`
2. Before committing, Hibernate checks if `version` changed
3. If changed (another transaction modified it), throws `OptimisticLockException`
4. Application catches exception and handles retry logic

## 📊 Database Schema

```sql
parking_lot_table
├── id (PK)
├── location
└── capacity

vehicle_table
├── id (PK)
├── plate_number
├── car_type
└── owner_name

parking_session_table
├── id (PK)
├── vehicle_license_plate (FK)
├── parking_lot_id (FK)
├── check_in_time
├── check_out_time
└── version (for optimistic locking)
```

## 🐛 Error Handling

| Error | HTTP Status | Description |
|-------|-------------|-------------|
| Vehicle already parked | 400         | Vehicle has active session |
| Parking lot full | 409         | No available spaces |
| Optimistic lock failure | 409         | Concurrent modification detected |
| Resource not found | 404         | Entity doesn't exist |
| Validation error | 400         | Invalid input data |

## 📝 Configuration

### application.yml
```yaml
spring:
  application:
    name: smartpark
  datasource:
    url: jdbc:h2:mem:testdb;MODE=MySQL;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
    driver-class-name: org.h2.Driver
    username: sa
    password:

  jpa:
    hibernate:
      ddl-auto: create-drop
    database-platform: org.hibernate.dialect.H2Dialect
    show-sql: false
    defer-datasource-initialization: true
    properties:
      hibernate:
        format_sql: false
```

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- John Jordan Samaniego - Initial work

## 🙏 Acknowledgments

- Spring Boot team for the excellent framework
- Hibernate for JPA implementation
- H2 Database for easy testing setup