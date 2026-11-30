### Payment Service
A Java 25 and Spring Boot project demonstrating reliable payment processing and event-driven communication.<br>
An idempotent payment REST API with asynchronous Kafka publishing using the Transactional Outbox Pattern, and a workflow supporting limited ISO 20022 pain.001.001.12 and pain.002.001.14.<br>
The project includes comprehensive observability, automated testing, Docker-based infrastructure, and a Jenkins CI pipeline.

### Overview
1. The service exposes a REST API for creating and retrieving payments, with request validation and idempotent payment creation using the Idempotency-Key request header. Both JSON and ISO 20022 XML input formats are supported.
2. The service supports limited, project-specific XML profiles based on ISO 20022 `pain.001.001.12` and `pain.002.001.14`. Incoming payment messages are validated against the corresponding limited XSD profile, mapped to the application's payment model, and processed through the existing payment creation flow. Responses are returned as structured `pain.002` XML messages.
3. Payment data and corresponding events are persisted atomically within a single PostgreSQL transaction using the Transactional Outbox Pattern.
4. Pending outbox events are published asynchronously to Apache Kafka in configurable batches using two configurable publishing modes: SINGLE single-worker publishing with keyset scrolling and CONCURRENT multi-worker publishing with atomic event claiming using ForUpdateSkipLocked. Both modes support exponential backoff and a configurable retry limit. Events are marked as published only after broker acknowledgment.
5. A lightweight Kafka consumer demonstrates idempotent event processing and duplicate message handling.
6. Implemented application observability with health checks and business metrics on Grafana dashboards, end-to-end correlation ID tracking across synchronous and asynchronous communication flows.
7. Containerized the application and its supporting infrastructure using Docker to provide a consistent and reproducible environment. Implemented a Jenkins CI pipeline from build to code coverage validation and container image creation.
8. Comprehensive testing and test coverage.
   ![Unit](https://img.shields.io/badge/Unit-179-brightgreen)
![Web MVC](https://img.shields.io/badge/Web%20MVC-9-blue)
![Integration](https://img.shields.io/badge/Integration-27-yellow)
![E2E](https://img.shields.io/badge/E2E-19-purple)
   ![Line Coverage](https://img.shields.io/badge/Line%20Coverage-96.22%25-brightgreen) [Download Test Summary (PDF)](docs/test_summary_report_2026_11_30.pdf)

The ISO 20022 implementation intentionally supports a limited subset of message structures and fields. The project-specific XSD profiles are based on the corresponding ISO 20022 schemas but do not cover the full range of ISO 20022 or SEPA business rules. The implementation focuses on the requirements and scope of this project.

<br>

<!-- another option for visualisation
| **Current Scope** | **Tech Stack** |
|---|---|
| 1. REST API for creating and retrieving payments | **Language:** Java 25 |
| 2. Request validation and error handling | **Framework:** Spring Boot 4.1.1 |
| 3. Idempotent payment creation using idempotency keys | **Database:** PostgreSQL |
| 4. PostgreSQL persistence with Liquibase database migrations | **Database Migrations:** Liquibase 5.0.4 |
| 5. Transactional Outbox Pattern for reliable event publishing | **Data Access:** Spring Data JPA, Spring Jdbc |
| 6. Kafka publisher with synchronous and asynchronous failure handling | **Messaging:** Apache Kafka, Spring for Apache Kafka |
| 7. Async event publishing with acknowledgement-based outbox updates |**Testing:** JUnit, Mockito,  WebMvcTest, SpringBootTest, Testcontainers|
| 8. Idempotent Kafka consumer  | **Build Tool:** Maven |
| 9. Configurable outbox batch processing with keyset scrolling, exponential backoff and retry limits| **Infrastructure:** Docker |
| 10. Unit and integration tests | 
-->

<br>
<table>
  <tr>
    <td width="55%" valign="top">

<h3 align="center">Current Scope</h3>

1. REST API for creating payments supporting both JSON and XML requests
2. Request validation and centralized error handling
3. Idempotent payment creation using idempotency keys
4. Limited ISO 20022 pain.001.001.12 XML input with XSD validation and payment data mapping.
5. Limited ISO 20022 pain.002.001.14 XML status reporting.
6. PostgreSQL persistence using Spring Data JPA and JDBC, with Liquibase database migrations
7. Transactional Outbox Pattern for reliable event publishing
8. Asynchronous Kafka event publishing with acknowledgement-based outbox updates
9. Kafka publisher with synchronous and asynchronous failure handling
10. Configurable outbox SINGLE mode or CONCURRENT mode (multi-thread) batch processing with exponential backoff and retry limits
11. A lightweight idempotent Kafka event consumer with concurrent duplicate protection
12. OpenAPI 3.x specification documented in a YAML file, integrated with Swagger UI
13. Unit, integration and end-to-end tests including concurrent event processing
14. Application observability with Spring Boot Actuator, Micrometer, Prometheus, Grafana dashboards
15. Logging with Logback, including Correlation ID propagation across HTTP requests, transactional outbox processing, and Kafka events. and sensitive payment data protection
16. Application and infrastructure containerization using Docker and Docker Compose, including PostgreSQL, Kafka, Kafka UI, Prometheus, and Grafana.
17. Jenkins CI pipeline with automated build, unit, integration and end-to-end tests, JaCoCo coverage verification, application packaging, and Docker image creation.

</td>
<td width="45%" valign="top">

<h3 align="center">Tech Stack</h3>

- **Language:** Java 25
- **Framework:** Spring Boot 4.1.1
- **Database:** PostgreSQL
- **Database Migrations:** Liquibase 5.0.4
- **Data Access:** Spring Data JPA, Spring JDBC
- **Messaging:** Apache Kafka, Spring for Apache Kafka
- **XML Processing:** JAXB, XML Schema (XSD)
- **Observability:** Spring Boot Actuator, Micrometer, Prometheus, Grafana
- **Logging:** SLF4J, Logback, MDC
- **Testing:** JUnit, Mockito, WebMvcTest, SpringBootTest, Testcontainers (PostgreSQL 18, Kafka 4.1.1)
- **Build Tool:** Maven
- **Containerization:** Docker, Docker Compose
- **CI**: Jenkins
- **API Documentation:** OpenAPI 3.1, Swagger UI

**Tools & Development Environment**:
- IDE: IntelliJ IDEA
- Database Management: pgAdmin
- Containers: Docker, Docker Compose
- Version Control: Git, GitHub
- API manual tests: Postman

</td>
</tr>
</table>


<h3 align="center"> Screenshots </h3>
<!--screenshots-->
<table>
  <tr>
    <td width="50%">
      <img src="https://raw.githubusercontent.com/Pawel-Iskra/Media/master/swagger.png" width="100%" />
    </td>
    <td width="50%">
      <img src="https://raw.githubusercontent.com/Pawel-Iskra/Media/master/docker.png" width="100%" />
    </td>
  </tr>
  <tr>
    <td width="50%">
      <img src="https://raw.githubusercontent.com/Pawel-Iskra/Media/master/grafana.png" width="100%" />
    </td>
    <td width="50%">
      <img src="https://raw.githubusercontent.com/Pawel-Iskra/Media/master/jenkins.png" width="100%" />
    </td>
  </tr>
</table>


<h3 align="center"> Known Limitations </h3>
This project is my personal implementation of a Payment Service, designed to demonstrate payment processing concepts, application architecture, persistence, idempotency, messaging, and ISO 20022 integration. Most implemented solutions follow production-oriented design principles and practices. However, given the scope and nature of a personal project, some mechanisms have been intentionally simplified or remain limited in functionality.

<br>The following aspects are intentionally simplified:

- **Response handling:** The original `pain.002` response is not persisted. Repeated requests may produce a newly generated response with a different message ID and creation timestamp.
- **Pain001 request processing:** For `pain.001` requests, XML parsing and mapping take place before the existing payment creation service checks the idempotency key. Repeated requests therefore still incur parsing and mapping overhead.
- **Payload consistency:** The service does not verify whether a reused idempotency key belongs to the same original request payload. Reusing a key with different payment data is therefore not fully handled.
- **ISO 20022 scope:** The `limited-pain001.xsd` and `limited-pain002.xsd` schemas define restricted message profiles for the fields and structures supported by this project. They do not implement the full set of ISO 20022 or SEPA business rules.
- **Payment lifecycle:** A positive `pain.002` status such as `ACTC` indicates successful technical validation, not that a payment has been executed or settled by a bank.

These limitations reflect the scope of this personal project, a production-grade system would require further business, operational, security, and compliance enhancements.

<h3 align="center"> Project Roadmap</h3>

| Task                                                  | Description                                                                                                                                                   |
|:------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------------------------|
| **✅ Task 01 — Basic Payment REST API**               | Implemented payment creation with request validation, DTOs, service-layer logic, persistence, and unit tests.                                                 |
| **✅ Task 02 — Payment Retrieval**                    | Added payment retrieval by ID, handling of missing payments with HTTP 404, and centralized exception handling.                                                |
| **✅ Task 03 — MVC Tests**                            | Added controller tests covering successful requests, validation, and error responses.                                                                         |
| **✅ Task 04 — PostgreSQL Persistence**               | Integrated PostgreSQL, JDBC, Liquibase, and Testcontainers.                                                                                                   |
| **✅ Task 05 — Idempotent Payment Creation**          | Implemented idempotent payment creation using `Idempotency-Key` and database constraints.                                                                     |
| **✅ Task 06 — Kafka Integration**                    | Added asynchronous Kafka event publishing and consumption.                                                                                                    |
| **✅ Task 07 — Transactional Outbox Pattern**         | Ensured payment data and outbox events are saved atomically and events are marked as published after Kafka acknowledgement.                                   |
| **✅ Task 08 — Spring Data JPA Migration**            | Migrated payment and outbox persistence to Spring Data JPA while preserving atomic idempotent payment creation.                                               |
| **✅ Task 09 — Idempotent Kafka Consumer**            | Prevent duplicate consumed event processing through event identification and deduplication.                                                                   |
| **✅ Task 10 — Outbox Reliability & Retry Policy**    | Improve event publishing with configurable batch size, retries, backoff, and failure tracking.                                                                |
| **✅ Task 11 — ISO 20022 Payment Messages**           | Add selected ISO 20022 pain.001 and pain.002 message structures with a limited set of fields and validation.                                                  |
| **✅ Task 12 — OpenAPI Contract**                     | Define the REST API contract in openapi.yaml, covering endpoints, schemas, validation rules, error responses, and examples.                                   |
| **✅ Task 13 — Test Coverage & End-to-End Testing**   | Add JaCoCo with an 90% line coverage target and end-to-end tests using Kafka Testcontainers.                                                                  |
| **✅ Task 14 — Observability & Logging**              | Add Actuator health checks, Micrometer metrics, Prometheus, Grafana dashboards, correlation IDs, and secure Logback logging.                                  |
| **✅ Task 15 — DevOps & CI/CD**                       | Containerize the application stack with Docker Compose and implement Jenkins CI/CD for automated builds, tests, coverage checks, and Docker image creation.   |
| **✅ Task 16 — Concurrent outbox event publishing**   | Implement concurrent multi-worker outbox publishing with atomic event claiming, lease-based recovery, and retry handling.                                     |
<br>



### Possible Future Extensions 
<p align="left"><em>Ideas under consideration for future development.</em></p>

- **Extended Consumer Business Logic** — implement more realistic payment event processing and downstream business workflows.
- **Payment Lifecycle Management** — add payment cancellation, reversal, and additional state-transition endpoints.
- **Angular Frontend** — build a web interface for creating payments, retrieving their status, and exploring payment events.
- **API Security & Authorization** — introduce JWT-based authentication and authorization to protect payment resources and restrict access.
- **Payment Audit Trail** — maintain a traceable history of payment state transitions and business operations.
- **Failed Event Recovery & Dead-Letter Handling** — implement controlled recovery for failed outbox events and route unprocessable Kafka messages to a dead-letter topic for investigation and reprocessing.
  <br>

### Completed Tasks

#### Task 01 — Basic Payment REST API
**Goal:** Build the initial payment creation endpoint and establish a layered application structure.

- REST endpoint for payment creation (`POST /api/payments`) with request and response DTOs.
- Separation of Controller, Service, and Storage layers.
- Payment domain model, payment status, and unit tests.

#### Task 02 — Payment Retrieval and Error Handling
**Goal:** Retrieve payments by ID and handle missing resources consistently.

- Payment retrieval with `GET /api/payments/{paymentId}` and `Optional`.
- Custom exception handling for missing payments (`404 Not Found`).
- Centralized exception handling with `@ControllerAdvice`.

#### Task 03 — Web Layer Testing
**Goal:** Verify controller behavior, HTTP responses, and request validation at the MVC layer.

- MVC tests using `@WebMvcTest` and `MockMvc`.
- Tests for successful payment creation and retrieval.
- Tests for invalid requests and missing payments.

#### Task 04 — PostgreSQL Persistence
**Goal:** Replace in-memory storage with persistent database storage.

- PostgreSQL integration using Spring JDBC and `JdbcTemplate`.
- Database schema management with Liquibase changesets.
- PostgreSQL integration tests using Testcontainers.

#### Task 05 — Idempotent Payment Creation
**Goal:** Prevent duplicate payments when clients retry requests.

- Idempotency-Key handling and database-level uniqueness constraints.
- Duplicate request handling and consistent HTTP responses.
- Tests for repeated requests and concurrent inserts.

#### Task 06 — Kafka Event-Driven Communication
**Goal:** Publish payment creation events and consume them asynchronously.

- Kafka producer and consumer using Spring Kafka.
- Asynchronous message publishing with acknowledgement and error handling.
- Tests for publishing outcomes and prevention of duplicate events on idempotent replays.

#### Task 07 — Transactional Outbox Pattern
**Goal:** Ensure atomic persistence of payments and outbox events, with reliable asynchronous publication to Kafka.

- Separate payment and outbox storage.
- Single database transaction for payment and outbox event persistence.
- Publish events asynchronously to Kafka and collect IDs of successfully acknowledged events.
- Handle synchronous and asynchronous publishing failures without interrupting the processing of other events.

#### Task 08 — Spring Daja JPA migration
**Goal:**  Migrate payment and outbox persistence to Spring Data JPA while preserving atomic idempotent payment creation.

- Introduced PaymentEntity and OutboxEventEntity with Spring Data JPA repositories.
- Replaced PaymentStorageJdbc and OutboxStorageJdbc with JPA-based persistence.
- JDBC retained as a custom repository implementation for atomic INSERT ... ON CONFLICT DO NOTHING RETURNING payment creation.

#### Task 09 — Idempotent Kafka Consumer
**Goal:** Prevent duplicate consumed event processing through event identification and deduplication.

- Implemented a lightweight Kafka consumer to demonstrate idempotent event processing (while keeping the primary focus on the REST API and reliable event publishing).
- Implemented atomic duplicate detection using INSERT ... ON CONFLICT DO NOTHING RETURNING, ensuring safe handling of concurrent duplicate deliveries.
- Added unit and integration tests covering successful processing, duplicate events, invalid payloads, and concurrent event delivery.

#### Task 10 – Outbox Reliability & Retry Policy
**Goal:** Improve event publishing with configurable batch size, retries, backoff, and failure tracking.

- Implemented configurable batch publishing using Spring Data JPA keyset scrolling, with configurable batch size and scheduler interval.
- Implemented exponential backoff, retry tracking, maximum attempt limits and failed-event handling.
- Added unit tests and PostgreSQL Testcontainers integration tests covering batch processing, retry scheduling, database filtering and outbox state updates.

#### Task 11 — ISO 20022 Payment Messages
**Goal:** Enable XML-based payment initiation and status reporting using validated, limited ISO 20022 pain.001 and pain.002 message profiles.

- Added XML payment initiation using limited ISO 20022 pain.001.001.12 with XSD validation and support for a single payment transaction.
- Implemented JAXB-based XML parsing and mapping of selected payment fields to the application model.
- Added limited ISO pain.002.001.14 status report generation with original payment references and a limited response profile supporting ACTC and RJCT.
- Added tests covering XML validation, parsing, mapping, and response generation against official and limited XSD schemas.

#### Task 12 — OpenAPI Contract Documentation
**Goal:** Define and document the REST API contract using an OpenAPI specification.

- Created an OpenAPI 3.1 specification in YAML covering API endpoints, request and response schemas, HTTP status codes, and error responses.
- Added request and response examples, including JSON payment requests and ISO 20022 XML messages.
- Integrated the YAML specification with Swagger UI to provide interactive API documentation, accessible at `http://localhost:8080/swagger-ui/index.html`

#### Task 13 — Test Coverage and End-to-End Testing
**Goal:** Improve test coverage and implement end-to-end tests using Kafka Testcontainers.

- Added and expanded automated tests covering core business logic, REST API endpoints, and payment processing services.
- Implemented end-to-end tests verifying JSON- and XML-based payment initiation and payment retrieval workflows.
- Verified transactional outbox processing, event persistence, and duplicate event handling.
- Added test infrastructure using Testcontainers to run integration and end-to-end tests against PostgreSQL and Kafka.
  
#### Task 14 — Observability and Logging
**Goal:** Implement application monitoring, health checks, business metrics, and secure logging.

- Integrated Spring Boot Actuator and Micrometer to expose application health checks and metrics.
- Implemented custom business metrics for payment creation and Kafka event publishing, including failed publishing attempts.
- Configured Prometheus to scrape application metrics and Grafana to visualize them using a version-controlled dashboard with automatic provisioning.
- Implemented correlation ID generation and propagation across HTTP requests, transactional outbox processing, and Kafka events.
- Configured Logback logging with correlation IDs and ensured sensitive payment data is excluded from application logs.

#### Task 15 — Containerization and CI/CD
**Goal:** Containerize the application stack and automate the build, testing, and Docker image creation process using Jenkins.

- Configured Docker Compose to run the application stack, including PostgreSQL, Kafka, Kafka UI, Prometheus, and Grafana, with persistent volumes and service health checks.
- Prepared a dedicated Docker Compose configuration for Jenkins and its inbound build agent, including Docker CLI and Testcontainers support.
- Implemented a Jenkins pipeline covering stages checkout, compilation, unit and integration tests, end-to-end tests, JaCoCo coverage check, application packaging, and Docker image creation.

#### Task 16 — Concurrent Outbox Event Publishing
**Goal:** Implement concurrent processing of outbox events to improve publishing throughput with event claiming and reliable message delivery.

- Implemented a configurable publishing mode supporting both single-worker and concurrent event publishing, with a dedicated thread pool for parallel processing.
- Introduced atomic event claiming using PostgreSQL `ForUpdateSkipLocked`, allowing multiple workers to process separate batches without claiming the same events.
- Implemented a lease-based locking mechanism with worker identifiers, expiration timestamps, and unique claim tokens to prevent workers from updating events claimed by other workers.
- Added PostgreSQL Testcontainers integration tests to verify concurrent event claiming, worker coordination, and processing without duplicate claims.<br>

<hr>

  _**The project is part of my ongoing effort to strengthen and expand my backend development skills, with a particular focus on reliable data processing, transactional consistency, idempotency, and production-oriented design patterns.**_
