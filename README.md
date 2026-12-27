# 4GTS Mobile Number Portability (MNP) Backend

Spring Boot backend for managing Mobile Number Portability (MNP) requests between mobile network operators (**Vodafone**, **Orange**, and **Etisalat**), backed by **PostgreSQL**.

## Architecture & Package Structure

```text
src/main/java/com/nis/_gtsbackend/
├── controller/    PortingRequestController, PhoneNumberController
├── service/       PortingRequestService, PhoneNumberService
├── repository/    PortingRequestRepository, PortedNumberRepository, OperatorRepository
├── entity/        PortingRequest, PortedNumber, Operator
├── enums/         PortingStatus
├── dto/
│   ├── request/   CreatePortingRequest, UpdatePortingStatusRequest
│   └── response/  PortingRequestResponse, PhoneNumberResponse
├── mapper/        PortingRequestMapper
├── scheduler/     PortingTimeoutJob
├── security/      OrganizationArgumentResolver, CurrentOrganization
├── exception/     GlobalExceptionHandler, custom exceptions
└── config/        WebConfig, SchedulingConfig
```

## Operator Seed Data

| Operator | `organization` Header | Number Range |
| --- | --- | --- |
| Vodafone | `vodafone` | `01000000000` – `01099999999` |
| Etisalat | `etisalat` | `01100000000` – `01199999999` |
| Orange | `orange` | `01200000000` – `01299999999` |

Database schema and seed data are located in [`db/init.sql`](db/init.sql) and [`src/main/resources/data.sql`](src/main/resources/data.sql).

## Running with Docker Compose

Build and start both PostgreSQL and the Spring Boot application:

```bash
docker compose up --build
```

To run in detached mode:

```bash
docker compose up --build -d
```

To stop and remove containers (add `-v` to also reset the database volume):

```bash
docker compose down
```

Verify the application is healthy:

```bash
curl http://localhost:8080/actuator/health
```

## API Endpoints

All endpoints require the `organization` request header (`vodafone`, `orange`, or `etisalat`).

### 1. Create a Porting Request
```bash
curl -X POST http://localhost:8080/api/v1/porting-requests \
  -H "Content-Type: application/json" \
  -H "organization: orange" \
  -d '{"phoneNumber": "01012345678"}'
```

### 2. List Visible Porting Requests
- If the operator is the **recipient** or **donor**, it sees the request in any status.
- Otherwise, it sees **ACCEPTED** requests only.

```bash
curl http://localhost:8080/api/v1/porting-requests \
  -H "organization: vodafone"
```

### 3. Get a Porting Request by ID
```bash
curl http://localhost:8080/api/v1/porting-requests/1 \
  -H "organization: vodafone"
```

### 4. Accept or Reject a Porting Request (Donor Only)
```bash
curl -X PATCH http://localhost:8080/api/v1/porting-requests/1/status \
  -H "Content-Type: application/json" \
  -H "organization: vodafone" \
  -d '{"status": "ACCEPTED"}'
```

### 5. Query Phone Number Status & Current Holder
```bash
curl http://localhost:8080/api/v1/phone-numbers/01012345678 \
  -H "organization: etisalat"
```

## Timeout Background Job

`PortingTimeoutJob` runs every 15 seconds (configurable via `app.porting.timeout-check-interval-ms`) and automatically cancels `PENDING` requests older than 2 minutes (configurable via `app.porting.timeout-minutes`).

## Running Tests

```bash
./mvnw test
```
