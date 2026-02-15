# Lane Assignment Service

Spring Boot backend for lane-to-transporter optimization.

It provides two APIs:
1. Store lane + transporter quote input data
2. Return optimized lane-to-transporter assignment under constraints

## Overview

Given:
- A list of lanes
- A list of transporters
- Lane-wise quotes from transporters (not every transporter quotes every lane)
- A maximum number of transporters (`maxTransporters`)

Find an optimal plan such that:
- Every lane is assigned to exactly one transporter
- Selected transporters count is `<= maxTransporters`
- Total quote cost is minimized

Additional objective:
- Maximize transporter usage up to `maxTransporters` when multiple solutions have same minimum cost

## Tech Stack

- Java 17
- Spring Boot 3.3.x
- Maven
- Spring Web
- Spring Data JPA (Hibernate)
- PostgreSQL (runtime)
- Bean Validation
- Lombok
- JUnit 5 + Spring Boot Test
- H2 (test profile)

## Project Structure

- `src/main/java/com/logistics/laneassignment/controller` - REST controllers
- `src/main/java/com/logistics/laneassignment/service` - business services
- `src/main/java/com/logistics/laneassignment/repository` - JPA repositories
- `src/main/java/com/logistics/laneassignment/model` - entities
- `src/main/java/com/logistics/laneassignment/dto` - request/response DTOs
- `src/main/java/com/logistics/laneassignment/algorithm` - optimization algorithm
- `src/main/java/com/logistics/laneassignment/exception` - exception handling
- `postman` - Postman collection and environment

## Data Model

- `Lane`
  - `id`
  - `origin`
  - `destination`

- `Transporter`
  - `id`
  - `name`

- `LaneQuote`
  - composite key: `transporterId + laneId`
  - `quote`

`LaneQuote` is the many-to-many bridge between `Lane` and `Transporter`.

## API Contracts

Base path: `/api/v1/transporters`

### 1) Submit Input Data

- **Method**: `POST`
- **Path**: `/input`
- **Status**: `200 OK`

Request example:

```json
{
  "lanes": [
    { "id": 1, "origin": "Mumbai", "destination": "Delhi" },
    { "id": 2, "origin": "Delhi", "destination": "Bangalore" }
  ],
  "transporters": [
    {
      "id": 1,
      "name": "Transporter T1",
      "laneQuotes": [
        { "laneId": 1, "quote": 5000 },
        { "laneId": 2, "quote": 6000 }
      ]
    }
  ]
}
```

Success response:

```json
{
  "status": "success",
  "message": "Input data saved successfully."
}
```

Behavior:
- This API **replaces the current dataset** (lanes, transporters, quotes) in one transaction.
- Validates duplicates and invalid lane references in quotes.

### 2) Get Optimized Assignment

- **Method**: `POST`
- **Path**: `/assignment`
- **Status**: `200 OK`

Request:

```json
{
  "maxTransporters": 3
}
```

Success response shape:

```json
{
  "status": "success",
  "totalCost": 75000,
  "assignments": [
    { "laneId": 1, "transporterId": 4 }
  ],
  "selectedTransporters": [4, 6, 3]
}
```

## Validation and Error Handling

- Bean validation for payload shape and required fields
- Custom business validation for:
  - duplicate lane/transporter IDs in input
  - duplicate lane quote within a transporter
  - lane quote referencing unknown lane
  - uncovered lanes / infeasible optimization constraints

Error response format:

```json
{
  "status": "error",
  "message": "Request validation failed",
  "details": [
    "lanes: Lanes cannot be empty"
  ],
  "timestamp": "2026-02-15T12:00:00Z"
}
```

## Optimization Algorithm

Implementation: `CombinationBasedTransporterOptimizer`

Approach:
1. Validate feasibility inputs.
2. Ensure each lane has at least one quote globally.
3. Generate transporter combinations for sizes `1..maxTransporters`.
4. For each combination:
   - verify full lane coverage
   - assign each lane to the cheapest quoted transporter within that combination
   - compute total cost
5. Select best result by tie-break:
   - lower total cost
   - higher number of selected transporters (up to max)
   - lexicographically smaller transporter ID list

Why this approach:
- Deterministic
- Exact for moderate transporter counts
- Easy to validate and maintain

## Complexity

Let:
- `m` = number of transporters
- `n` = number of lanes

Then:
- combinations explored: `sum(C(m, k))` for `k = 1..maxTransporters`
- each combination evaluation: `O(n * k)`

Overall is combinatorial in `m`, practical for small-to-medium problem sizes.

## Configuration

`src/main/resources/application.yml`:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/lane_assignment`)
- `DB_USERNAME` (default: `postgres`)
- `DB_PASSWORD` (default: `postgres`)
- `SERVER_PORT` (default: `8080`)

Test profile (`src/test/resources/application.yml`) uses in-memory H2.

## Universal Run Steps

### Prerequisites

- Java 17 installed and available in `PATH`
- Maven 3.9+ installed and available in `PATH`
- PostgreSQL running locally or reachable remotely

### 1) Create database

Run in PostgreSQL:

```sql
CREATE DATABASE lane_assignment;
```

### 2) Configure environment variables (optional if using defaults)

Default values are already present in `application.yml`. Set variables only if your DB/port is different.

Windows PowerShell:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/lane_assignment"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="postgres"
$env:SERVER_PORT="8080"
```

Windows CMD:

```cmd
set DB_URL=jdbc:postgresql://localhost:5432/lane_assignment
set DB_USERNAME=postgres
set DB_PASSWORD=postgres
set SERVER_PORT=8080
```

macOS/Linux (bash/zsh):

```bash
export DB_URL="jdbc:postgresql://localhost:5432/lane_assignment"
export DB_USERNAME="postgres"
export DB_PASSWORD="postgres"
export SERVER_PORT="8080"
```

### 3) Start the application

```bash
mvn spring-boot:run
```

App base URL:
- `http://localhost:8080` (or your `SERVER_PORT`)

### 4) Quick API smoke test

Submit input data:

```bash
curl -X POST "http://localhost:8080/api/v1/transporters/input" \
  -H "Content-Type: application/json" \
  -d '{
    "lanes":[
      {"id":1,"origin":"Mumbai","destination":"Delhi"},
      {"id":2,"origin":"Delhi","destination":"Bangalore"}
    ],
    "transporters":[
      {
        "id":1,
        "name":"Transporter T1",
        "laneQuotes":[
          {"laneId":1,"quote":5000},
          {"laneId":2,"quote":6000}
        ]
      }
    ]
  }'
```

Get optimized assignment:

```bash
curl -X POST "http://localhost:8080/api/v1/transporters/assignment" \
  -H "Content-Type: application/json" \
  -d '{"maxTransporters":1}'
```

### 5) Run tests

```bash
mvn test
```

## Postman

- Collection: `postman/Lane-Assignment-Service.postman_collection.json`
- Environment: `postman/Lane-Assignment-Service.postman_environment.json`

Usage:
1. Import both files into Postman
2. Select environment `Lane Assignment - Local`
3. Execute requests in order:
   - `1) Submit Input Data`
   - `2) Get Optimized Assignment`

## Assumptions

- Lane IDs and transporter IDs are provided by client.
- Quote values are positive integers.
- At least one lane and one transporter must exist for optimization.
- If no feasible assignment exists within `maxTransporters`, API returns `400 Bad Request`.

## Test Coverage

Includes:
- optimizer unit tests for feasibility, edge cases, tie-breaks, correctness
- integration tests for both APIs and dataset replacement behavior

Command:

```bash
mvn test
```
